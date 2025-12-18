package com.bank.app.api;

import com.bank.app.auth.JWTConfig;
import com.bank.app.cluster.ClusterManagerHolder;
import com.bank.app.service.AccountService;
import com.bank.app.transaction.TxAddresses;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.authorization.AuthorizationProvider;
import io.vertx.ext.auth.authorization.PermissionBasedAuthorization;
import io.vertx.ext.auth.authorization.RoleBasedAuthorization;
import io.vertx.ext.auth.jwt.JWTAuth;
import io.vertx.ext.auth.jwt.authorization.JWTAuthorization;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.AuthorizationHandler;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.JWTAuthHandler;
import io.vertx.spi.cluster.hazelcast.HazelcastClusterManager;

public class BankApiVerticle extends AbstractVerticle {

    private AccountService accountService;

    @Override
    public void start() {

        JWTAuth jwtAuth = JWTConfig.create(vertx);

        //service proxy (talks over event bus)
        accountService = AccountService.createProxy(vertx, AccountService.ADDRESS);

        Router rootRouter = Router.router(vertx);
        Router apiV1 = Router.router(vertx);


        apiV1.route().handler(BodyHandler.create());


        apiV1.route().handler(JWTAuthHandler.create(jwtAuth));


        apiV1.route().handler(ctx -> {
            AuthorizationProvider provider = JWTAuthorization.create("authorities");

            provider.getAuthorizations(ctx.user())
                    .onSuccess(v -> {
                        System.out.println("User authorizations: " + ctx.user().authorizations());
                        ctx.next();
                    })
                    .onFailure(ctx::fail);
        });


        apiV1.route().handler(
                AuthorizationHandler.create(
                        PermissionBasedAuthorization.create("USER")
                )
        );

        apiV1.get("/health").handler(this::health);
        apiV1.post("/accounts").handler(this::createAccount);
        apiV1.get("/accounts/:id").handler(this::getAccount);
        apiV1.post("/transactions").handler(this::createTransaction);


        apiV1.route().handler(this::logRequest);
        apiV1.errorHandler(500, this::handleError);

        rootRouter.mountSubRouter("/api/v1", apiV1);


        vertx.createHttpServer()
                .requestHandler(rootRouter)
                .listen(8080, ar -> {
                    if (ar.succeeded()) {
                        System.out.println("HTTP server started on port 8080");
                    } else {
                        ar.cause().printStackTrace();
                    }
                });
    }


    private void health(RoutingContext ctx) {
        ctx.json(new JsonObject().put("status", "UP"));
    }

    private void createAccount(RoutingContext ctx) {
        var body = ctx.body().asJsonObject();
        logNode("HTTP create account request received");

        String accountNum = "ACC-" + System.currentTimeMillis();
        String roleName = ctx.user().principal().getString("sub");
        String accountName = body.getString("accountName");
        Double balance = body.getDouble("balance");

        accountService
                .createAccount(accountNum, accountName, balance, ar -> {
                    if (ar.succeeded()) {
                        ctx.json(new JsonObject()
                                .put("accountNum", accountNum)
                                .put("accountName", accountName)
                                .put("balance", balance));
                    } else {
                        ctx.response().setStatusCode(500).end(ar.cause().getMessage());
                    }
                });
    }


    private void getAccount(RoutingContext ctx) {
        String accountId = ctx.pathParam("id");
        var user = ctx.user();
        logNode("HTTP get acccount request received");

        accountService
                .getAccount(accountId, ar -> {
                    if (ar.succeeded()) {
                        JsonObject result = ar.result();
                        ctx.json(result);
                    }
                    else {
                        ctx.response()
                                .setStatusCode(404).
                                end(ar.cause().getMessage());

                    }
                });
    }

    private void createTransaction(RoutingContext ctx) {

        JsonObject body = ctx.body().asJsonObject();

        String idempotencyKey =
                ctx.request().getHeader("Idempotency-Key");

        if (idempotencyKey == null) {
            ctx.response().setStatusCode(400)
                    .end("Missing Idempotency-Key");
            return;
        }

        JsonObject txCmd = new JsonObject()
                .put("transactionId", "TXN-" + System.currentTimeMillis())
                .put("fromAccount", body.getString("fromAccount"))
                .put("toAccount", body.getString("toAccount"))
                .put("amount", body.getDouble("amount"))
                .put("idempotencyKey", idempotencyKey)
                .put("user", ctx.user().principal().getString("sub"));

        // 1️⃣ Fraud check
        vertx.eventBus().request(
                TxAddresses.FRAUD_CHECK,
                txCmd,
                fraudRes -> {
                    if (fraudRes.failed()) {
                        ctx.response()
                                .setStatusCode(403)
                                .end(fraudRes.cause().getMessage());
                        return;
                    }

                    // 2️⃣ Transaction execution
                    vertx.eventBus().request(
                            TxAddresses.TX_TRANSFER,
                            txCmd,
                            txRes -> {
                                if (txRes.succeeded()) {
                                    ctx.json((JsonObject) txRes.result().body());
                                } else {
                                    ctx.response()
                                            .setStatusCode(400)
                                            .end(txRes.cause().getMessage());
                                }
                            }
                    );
                }
        );
    }

    private void logRequest(RoutingContext ctx) {
        System.out.println(
                "HTTP " + ctx.request().method() + " " +
                        ctx.request().path() +
                        " | user=" + (ctx.user() != null)
        );

        ctx.next();
    }

    private void handleError(RoutingContext ctx) {
        ctx.json(
                new io.vertx.core.json.JsonObject()
                        .put("error", "Internal Server Error")
        );
    }

    private void logNode(String msg) {
        var mgr = ClusterManagerHolder.get();

        if (mgr != null) {
            System.out.println(
                    msg + " on node " +
                            mgr.getHazelcastInstance()
                                    .getCluster()
                                    .getLocalMember()
                                    .getUuid()
            );
        }
    }
}

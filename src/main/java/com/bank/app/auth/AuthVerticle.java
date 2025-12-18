package com.bank.app.auth;

import io.vertx.core.AbstractVerticle;
import io.vertx.ext.auth.jwt.JWTAuth;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;

public class AuthVerticle extends AbstractVerticle {

    private JWTAuth jwtAuth;

    @Override
    public void start() throws Exception {

        jwtAuth = JWTConfig.create(vertx);

        Router router = Router.router(vertx);
        router.route().handler(BodyHandler.create());
        router.post("/api/v1/auth/login").handler(this::login);

        vertx.createHttpServer()
                .requestHandler(router)
                .listen(8081,res -> {
                    if (res.succeeded()) {
                        System.out.println("Auth server started on 8081");
                    }
                });
    }

    private  void login(RoutingContext ctx) {
        var body = ctx.body().asJsonObject();
        String username =  body.getString("username");
        String password = body.getString("password");

        if (!"user".equals(username) || !"password".equals(password)) {
            ctx.response().setStatusCode(401).end("Invalid credentials");
            return;
        }

        String token = jwtAuth.generateToken(
                new io.vertx.core.json.JsonObject()
                        .put("sub", username)
                        .put("authorities", new io.vertx.core.json.JsonArray().add("USER")),
                JWTConfig.tokenOptions()
        );

        ctx.json(
                new io.vertx.core.json.JsonObject()
                        .put("access_token",token)
        );
    }


}

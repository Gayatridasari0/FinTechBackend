package com.bank.app.service;

import io.vertx.codegen.annotations.ProxyGen;
import io.vertx.codegen.annotations.VertxGen;
import io.vertx.core.AsyncResult;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.serviceproxy.ServiceBinder;


@VertxGen
@ProxyGen
public interface AccountService {
    String ADDRESS = "service.account";

    static AccountService createProxy(Vertx vertx, String address) {
        return new AccountServiceVertxEBProxy(vertx, address);
    }

    static void register(Vertx vertx, AccountService service) {
        new ServiceBinder(vertx)
                .setAddress(ADDRESS)
                .register(AccountService.class,service);
    }

    void createAccount(String accountNum, String accountName, double balance,
                       Handler<AsyncResult<Void>> resultHandler);

    void getAccount(String accountNum,
                    Handler<AsyncResult<JsonObject>> resultHandler);
}


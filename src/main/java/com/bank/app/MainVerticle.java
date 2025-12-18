package com.bank.app;

import com.bank.app.api.BankApiVerticle;
import com.bank.app.auth.AuthVerticle;
import com.bank.app.mq.AccountEventConsumerVerticle;
import com.bank.app.service.AccountServiceVerticle;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.DeploymentOptions;
import io.vertx.core.Vertx;

public class MainVerticle extends AbstractVerticle {

//    public static void main(String[] args) {
//        Vertx vertx = Vertx.vertx();
//        vertx.deployVerticle(new MainVerticle(), res -> {
//            if (res.succeeded()) {
//                System.out.println("MainVerticle deployed");
//            } else {
//                res.cause().printStackTrace();
//            }
//        });
//    }

    @Override
    public void start() {
//        System.out.println("MainVerticle started on thread: " + Thread.currentThread().getName());

//        vertx.deployVerticle(new EventLoopVerticle());
//        vertx.deployVerticle(new WorkerVerticle());
//        vertx.deployVerticle(new EventBusVerticle());

        vertx.deployVerticle(new AuthVerticle(), res -> {
                    if (res.succeeded()) {
                        System.out.println("AuthVerticle deployed");
                    } else {
                        System.err.println("Failed to deploy AuthVerticle");
                        res.cause().printStackTrace();
                    }
                });

        vertx.deployVerticle(new AccountServiceVerticle());
        vertx.deployVerticle(new AccountEventConsumerVerticle());
        // Deploy Bank API service
        vertx.deployVerticle(new BankApiVerticle(),  res -> {
            if (res.succeeded()) {
                System.out.println("BankApiVerticle deployed");
            } else {
                System.err.println("Failed to deploy BankApiVerticle");
                res.cause().printStackTrace();
            }
        });
    }
}

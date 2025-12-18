package com.bank.app;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;

public class WorkerVerticle extends AbstractVerticle {

    @Override
    public void start(Promise<Void> startPromise) {

        vertx.executeBlocking(promise -> {
            System.out.println("Blocking work on thread: " +
                    Thread.currentThread().getName());
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                promise.fail(e);
                return;
            }

            promise.complete("DONE");

        }, res -> {
            System.out.println("Result handled on thread: "
                    + Thread.currentThread().getName());

            startPromise.complete();
        });
    }
}

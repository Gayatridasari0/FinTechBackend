package com.bank.app;

import io.vertx.core.AbstractVerticle;

public class EventLoopVerticle extends AbstractVerticle {

    @Override
    public void start() {

        System.out.println("EventLoopVerticle started on thread: " + Thread.currentThread().getName());

        vertx.setPeriodic(1000, id -> {
            System.out.println("Event loop tick on thread: " + Thread.currentThread().getName());
        });
    }
}

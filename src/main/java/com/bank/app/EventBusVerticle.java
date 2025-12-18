package com.bank.app;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.eventbus.EventBus;

public class EventBusVerticle extends AbstractVerticle {

    private static final String ADDRESS = "bank.transactions";

    @Override
    public void start() throws Exception {
        EventBus eventBus = vertx.eventBus();

        //consumer
        eventBus.consumer(ADDRESS, message -> {
            System.out.println("Recieved message: "+ message.body()
            + " on thread: "+Thread.currentThread().getName());
            message.reply("Transaction processed");
        });

        //producer
        vertx.setTimer(2000,id -> {
            eventBus.request(ADDRESS,"TXN-1001", reply -> {
                if (reply.succeeded()) {
                    System.out.println("Reply: "+reply.result().body());
                }
            });
        });
    }
}

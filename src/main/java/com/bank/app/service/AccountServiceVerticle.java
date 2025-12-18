package com.bank.app.service;

import com.bank.app.cluster.ClusterManagerHolder;
import com.bank.app.db.AccountRepository;
import com.bank.app.db.DbClientProvider;
import com.bank.app.mq.KafkaProducerProvider;
import io.vertx.core.AbstractVerticle;
import io.vertx.kafka.client.producer.KafkaProducer;
import io.vertx.sqlclient.SqlClient;

public class AccountServiceVerticle extends AbstractVerticle {

    @Override
    public void start() throws Exception {

        SqlClient client = DbClientProvider.create(vertx);
        AccountRepository repo = new AccountRepository(client,vertx);

        KafkaProducer<String, String> producer = KafkaProducerProvider.create(vertx);
        AccountService service =  new AccountServiceImpl(repo, producer);

        AccountService.register(vertx,service);
        logNode("AccountServiceVerticle started");

        client
                .query("SELECT 1")
                .execute(ar -> {
                    if (ar.succeeded()) {
                        System.out.println("DB CONNECTED OK");
                    } else {
                        ar.cause().printStackTrace();
                    }
                });

        System.out.println("AccountServiceVerticle deployed");
    }

    private void logNode(String msg) {
        var mgr = ClusterManagerHolder.get();
        System.out.println(
                msg + " on node " +
                        mgr.getHazelcastInstance()
                                .getCluster()
                                .getLocalMember()
                                .getUuid()
        );
    }
}

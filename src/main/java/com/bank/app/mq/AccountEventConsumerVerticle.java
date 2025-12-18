package com.bank.app.mq;

import com.bank.app.cluster.ClusterManagerHolder;
import com.bank.app.db.AccountRepository;
import com.bank.app.db.DbClientProvider;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.kafka.client.consumer.KafkaConsumer;
import io.vertx.spi.cluster.hazelcast.HazelcastClusterManager;
import io.vertx.sqlclient.SqlClient;

import java.util.HashMap;
import java.util.Map;

public class AccountEventConsumerVerticle extends AbstractVerticle {

    @Override
    public void start() throws Exception {
        SqlClient client = DbClientProvider.create(vertx);
        AccountRepository repo = new AccountRepository(client,vertx);

        Map<String, String> config = new HashMap<>();
        config.put("bootstrap.servers", "localhost:9092");
        config.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        config.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        config.put("group.id", "account-db-writer");
        config.put("auto.offset.reset", "earliest");
        config.put("enable.auto.commit", "false");

        KafkaConsumer<String, String> consumer = KafkaConsumer.create(vertx, config);

        consumer.subscribe("account-events");

        consumer.handler(record -> {
            JsonObject event = new JsonObject(record.value());
            logNode("Kafka record consumed, key=" + record.key());
            if("ACCOUNT_CREATED".equals(event.getString("type"))) {
                repo.createAccount(
                        event.getString("accountNum"),
                        event.getString("accountName"),
                        event.getDouble("balance")
                ).onSuccess(v -> {
                    consumer.commit();
                }).onFailure(err -> {
                    err.printStackTrace();
                });
            }
        });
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

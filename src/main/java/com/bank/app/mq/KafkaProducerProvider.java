package com.bank.app.mq;

import io.vertx.core.Vertx;
import io.vertx.kafka.client.producer.KafkaProducer;
import io.vertx.kafka.client.producer.KafkaProducerRecord;

import java.util.HashMap;
import java.util.Map;

public class KafkaProducerProvider {

    public static KafkaProducer<String, String> create(Vertx vertx) {
        Map<String, String> config = new HashMap<>();
        config.put("bootstrap.servers", "localhost:9092");
        config.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        config.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        config.put("acks", "all");
        config.put("retries", "5");
        config.put("enable.idempotence", "true");
        config.put("max.in.flight.requests.per.connection", "5");

        return KafkaProducer.create(vertx, config);
    }

    public static KafkaProducerRecord<String, String> record(
            String topic, String key, String value) {
        return KafkaProducerRecord.create(topic, key, value);
    }
}

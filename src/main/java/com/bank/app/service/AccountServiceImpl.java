package com.bank.app.service;

import com.bank.app.db.AccountRepository;
import com.bank.app.mq.AccountEvent;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.json.JsonObject;
import io.vertx.kafka.client.producer.KafkaProducer;
import io.vertx.kafka.client.producer.KafkaProducerRecord;
import io.vertx.spi.cluster.hazelcast.HazelcastClusterManager;

public class AccountServiceImpl implements AccountService {
    private final AccountRepository repo;
    private final KafkaProducer<String, String> producer;

    public AccountServiceImpl(AccountRepository repo,
                              KafkaProducer<String, String> producer) {
        this.repo = repo;
        this.producer=producer;

    }

    @Override
    public void createAccount(String accountNum, String accountName, double balance, Handler<AsyncResult<Void>> resultHandler) {

        KafkaProducerRecord<String, String> kafkaRecord =
                KafkaProducerRecord.create(
                        AccountEvent.TOPIC,
                        accountNum,
                        AccountEvent.accountCreated(accountNum, accountName, balance).encode()
                );
        producer.send(kafkaRecord, ar -> {
            if (ar.failed()) {
                resultHandler.handle(Future.failedFuture(ar.cause()));
                return;
            }
            resultHandler.handle(Future.succeededFuture());
        });
    }

    @Override
    public void getAccount(String accountNum, Handler<AsyncResult<JsonObject>> resultHandler) {
            repo.getAccount(accountNum)
                    .onComplete(ar -> {
                        if (ar.succeeded()) {
                            resultHandler.handle(Future.succeededFuture(ar.result()));
                        } else {
                            resultHandler.handle(Future.failedFuture(ar.cause()));
                        }
                    });
    }
}

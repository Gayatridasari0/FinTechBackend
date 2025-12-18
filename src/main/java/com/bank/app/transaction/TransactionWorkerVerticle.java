package com.bank.app.transaction;

import com.bank.app.db.AccountRepository;
import com.bank.app.db.DbClientProvider;
import com.bank.app.transaction.TxAddresses;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.json.JsonObject;
import io.vertx.sqlclient.SqlClient;

public class TransactionWorkerVerticle extends AbstractVerticle {

    private AccountRepository repo;

    @Override
    public void start() {

        SqlClient sqlClient = DbClientProvider.create(vertx);
        repo = new AccountRepository(sqlClient, vertx);

        vertx.eventBus().consumer(
                TxAddresses.TX_TRANSFER,
                msg -> {

                    JsonObject cmd = (JsonObject) msg.body();

                    repo.transferMoney(
                                    cmd.getString("transactionId"),
                                    cmd.getString("fromAccount"),
                                    cmd.getString("toAccount"),
                                    cmd.getDouble("amount"),
                                    cmd.getString("idempotencyKey")
                            )
                            .onSuccess(msg::reply)
                            .onFailure(err ->
                                    msg.fail(400, err.getMessage()));
                }
        );
    }
}

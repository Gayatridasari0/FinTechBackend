package com.bank.app.db;

import com.bank.app.resilience.ResilienceConfig;
import io.vertx.circuitbreaker.CircuitBreaker;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.SqlClient;
import io.vertx.sqlclient.SqlConnection;
import io.vertx.sqlclient.Tuple;

public class AccountRepository {

    private final SqlClient client;
    private final CircuitBreaker cb;

    public AccountRepository(SqlClient client, Vertx vertx) {
        this.client = client;
        this.cb = ResilienceConfig.dbCircuitBreaker(vertx);
    }

    //create (async)
    public Future<Void> createAccount(String accountNum, String accountName, double balance) {
        return cb.execute(promise ->
                client
                        .preparedQuery(
                                "INSERT INTO accounts (accountnum,accountname,balance) VALUES ($1,$2,$3)"
                        )
                        .execute(Tuple.of(accountNum, accountName, balance))
                        .onSuccess(v -> promise.complete())
                        .onFailure(promise::fail)
        );

    }

    //read (async)
    public Future<JsonObject> getAccount(String accountNum) {

        return cb.<JsonObject>execute(promise ->
                client
                        .preparedQuery(
                                "SELECT accountnum, accountname, balance FROM accounts WHERE accountnum = $1"
                        )
                        .execute(Tuple.of(accountNum))
                        .onSuccess(rows -> {
                            System.out.println("Query executed, row count: " + rows.size());

                            if (!rows.iterator().hasNext()) {
                                promise.fail("Account not found");
                                return;
                            }

                            Row row = rows.iterator().next();

                            String accNum = row.getString("accountnum");
                            String accName = row.getString("accountname");
                            Double bal = row.getDouble("balance");

                            JsonObject result = new JsonObject()
                                    .put("accountNum", accNum)
                                    .put("accountName", accName)
                                    .put("balance", bal);

                            promise.complete(result);
                        })
                        .onFailure(promise::fail)
        )
                .recover(err -> {
            System.out.println("DB fallback triggered: " + err.getMessage());
            return Future.succeededFuture(
                    new JsonObject()
                            .put("accountNum", accountNum)
                            .put("status", "TEMPORARILY_UNAVAILABLE")
            );
        });
    }

    public Future<JsonObject> transferMoney(
            String txnId,
            String fromAccount,
            String toAccount,
            double amount,
            String idempotencyKey
    ) {

        return cb.execute(promise -> {

            ((io.vertx.sqlclient.Pool) client).getConnection(connAr -> {
                if (connAr.failed()) {
                    promise.fail(connAr.cause());
                    return;
                }

                SqlConnection conn = connAr.result();

                conn.begin(txAr -> {
                    if (txAr.failed()) {
                        conn.close();
                        promise.fail(txAr.cause());
                        return;
                    }

                    // STEP 1: Idempotency check
                    conn
                            .preparedQuery(
                                    "SELECT result FROM idempotency WHERE idempotency_key = $1"
                            )
                            .execute(Tuple.of(idempotencyKey))
                            .compose(rows -> {
                                if (rows.iterator().hasNext()) {
                                    JsonObject cached =
                                            rows.iterator().next().getJsonObject("result");
                                    return Future.succeededFuture(cached);
                                }

                                //  STEP 2: Lock sender
                                return conn
                                        .preparedQuery(
                                                "SELECT balance FROM accounts WHERE accountnum=$1 FOR UPDATE"
                                        )
                                        .execute(Tuple.of(fromAccount))
                                        .compose(senderRows -> {
                                            if (!senderRows.iterator().hasNext()) {
                                                return Future.failedFuture("SENDER_NOT_FOUND");
                                            }

                                            double senderBal =
                                                    senderRows.iterator().next().getDouble("balance");

                                            if (senderBal < amount) {
                                                return Future.failedFuture("INSUFFICIENT_FUNDS");
                                            }

                                            // STEP 3: Lock receiver
                                            return conn
                                                    .preparedQuery(
                                                            "SELECT balance FROM accounts WHERE accountnum=$1 FOR UPDATE"
                                                    )
                                                    .execute(Tuple.of(toAccount))
                                                    .compose(receiverRows -> {
                                                        if (!receiverRows.iterator().hasNext()) {
                                                            return Future.failedFuture("RECEIVER_NOT_FOUND");
                                                        }

                                                        // STEP 4: Update balances
                                                        return conn
                                                                .preparedQuery(
                                                                        "UPDATE accounts SET balance = balance - $1 WHERE accountnum = $2"
                                                                )
                                                                .execute(Tuple.of(amount, fromAccount))
                                                                .compose(v ->
                                                                        conn.preparedQuery(
                                                                                "UPDATE accounts SET balance = balance + $1 WHERE accountnum = $2"
                                                                        ).execute(Tuple.of(amount, toAccount))
                                                                )
                                                                .compose(v -> {

                                                                    JsonObject result =
                                                                            new JsonObject()
                                                                                    .put("status", "SUCCESS")
                                                                                    .put("transactionId", txnId)
                                                                                    .put("amount", amount);

                                                                    // STEP 5: Save idempotency
                                                                    return conn
                                                                            .preparedQuery(
                                                                                    "INSERT INTO idempotency VALUES ($1, $2)"
                                                                            )
                                                                            .execute(Tuple.of(
                                                                                    idempotencyKey,
                                                                                    result
                                                                            ))
                                                                            .map(result);
                                                                });
                                                    });
                                        });
                            })
                            .onSuccess(result ->
                                    txAr.result().commit(v -> {
                                        conn.close();
                                        promise.complete(result);
                                    })
                            )
                            .onFailure(err ->
                                    txAr.result().rollback(v -> {
                                        conn.close();
                                        promise.fail(err);
                                    })
                            );
                });
            });
        });
    }

}

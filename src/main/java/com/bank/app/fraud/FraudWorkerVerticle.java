package com.bank.app.fraud;

import com.bank.app.transaction.TxAddresses;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.json.JsonObject;

public class FraudWorkerVerticle extends AbstractVerticle {

    @Override
    public void start() {

        vertx.eventBus().consumer(
                TxAddresses.FRAUD_CHECK,
                msg -> {

                    JsonObject tx = (JsonObject) msg.body();

                    double amount = tx.getDouble("amount");

                    if (amount <= 0) {
                        msg.fail(400, "INVALID_AMOUNT");
                        return;
                    }

                    if (amount > 50_000) {
                        msg.fail(403, "FRAUD_LIMIT_EXCEEDED");
                        return;
                    }

                    msg.reply(tx);
                }
        );
    }
}

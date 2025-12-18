package com.bank.app.mq;

import io.vertx.core.json.JsonObject;

public class AccountEvent {
    public static final String TOPIC = "account-events";

    public static JsonObject accountCreated(String accountNum, String accountName, double balance) {
        return new JsonObject()
                .put("type","ACCOUNT_CREATED")
                .put("accountNum",accountNum)
                .put("accountName",accountName)
                .put("balance",balance)
                .put("timestamp",System.currentTimeMillis());
    }
}

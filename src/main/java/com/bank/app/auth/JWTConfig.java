package com.bank.app.auth;

import io.vertx.core.Vertx;
import io.vertx.ext.auth.JWTOptions;
import io.vertx.ext.auth.PubSecKeyOptions;
import io.vertx.ext.auth.jwt.JWTAuth;
import io.vertx.ext.auth.jwt.JWTAuthOptions;

public class JWTConfig {

    public static JWTAuth create(Vertx vertx) {
        return JWTAuth.create(vertx, new JWTAuthOptions()
                .addPubSecKey(new PubSecKeyOptions()
                        .setAlgorithm("HS256")
                        .setBuffer("my-super-secret-key-that-is-very-long-123456")));
    }

    public static JWTOptions tokenOptions() {
        return new JWTOptions()
                .setIssuer("bank-api")
                .setExpiresInMinutes(60);
    }
}

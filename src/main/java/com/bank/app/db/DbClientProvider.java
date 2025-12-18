package com.bank.app.db;

import io.vertx.core.Vertx;
import io.vertx.pgclient.PgBuilder;
import io.vertx.pgclient.PgConnectOptions;
import io.vertx.pgclient.PgPool;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.PoolOptions;
import io.vertx.sqlclient.SqlClient;

public class DbClientProvider {

    public static SqlClient create(Vertx vertx) {
        PgConnectOptions connectOptions = new PgConnectOptions()
                .setPort(5432)
                .setHost("localhost")
                .setDatabase("bankdb")
                .setUser("postgres")
                .setPassword("postgres123");

        PoolOptions poolOptions = new PoolOptions()
                .setMaxSize(10);

        return PgPool.pool(vertx, connectOptions, poolOptions);
    }
}

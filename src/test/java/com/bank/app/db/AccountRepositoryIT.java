package com.bank.app.db;

import io.vertx.core.Vertx;
import io.vertx.junit5.VertxTestContext;
import io.vertx.pgclient.PgBuilder;
import io.vertx.pgclient.PgConnectOptions;
import io.vertx.pgclient.PgPool;
import io.vertx.sqlclient.PoolOptions;
import io.vertx.sqlclient.SqlClient;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccountRepositoryIT {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:15")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

//    @Test
//    void getAccount_fromRealDB(Vertx vertx,
//                               VertxTestContext ctx) {
//
//        PgConnectOptions connect =
//                new PgConnectOptions()
//                        .setHost(postgres.getHost())
//                        .setPort(postgres.getMappedPort(5432))
//                        .setDatabase(postgres.getDatabaseName())
//                        .setUser(postgres.getUsername())
//                        .setPassword(postgres.getPassword());
//        PoolOptions poolOptions = new PoolOptions()
//                .setMaxSize(10);
//        SqlClient client =
//                PgPool.pool(vertx, connect, poolOptions);
//
//        AccountRepository repo =
//                new AccountRepository(client, vertx);
//
//        // Insert test data
//        client.query(
//                        "INSERT INTO accounts VALUES ('ACC-1','John',1000)")
//                .execute(ar -> {
//
//                    repo.getAccount("ACC-1")
//                            .onSuccess(acc -> {
//                                assertEquals("ACC-1",
//                                        acc.getString("accountNum"));
//                                ctx.completeNow();
//                            });
//                });
//    }

}

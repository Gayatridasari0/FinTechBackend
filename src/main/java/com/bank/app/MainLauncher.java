package com.bank.app;

import com.bank.app.api.BankApiVerticle;
import com.bank.app.auth.AuthVerticle;
import com.bank.app.cluster.ClusterManagerHolder;
import com.bank.app.fraud.FraudWorkerVerticle;
import com.bank.app.mq.AccountEventConsumerVerticle;
import com.bank.app.service.AccountServiceVerticle;
import com.bank.app.transaction.TransactionWorkerVerticle;
import io.vertx.core.DeploymentOptions;
import io.vertx.core.Vertx;
import io.vertx.core.VertxOptions;
import io.vertx.spi.cluster.hazelcast.HazelcastClusterManager;

public class MainLauncher {

    public static void main(String[] args) {
        HazelcastClusterManager clusterManager =
                new HazelcastClusterManager();

        ClusterManagerHolder.set(clusterManager);

        VertxOptions options = new VertxOptions()
                .setClusterManager(clusterManager);

        Vertx.clusteredVertx(options, res -> {
            if (res.failed()) {
                res.cause().printStackTrace();
                return;
            }

            res.result().deployVerticle(AuthVerticle::new, new DeploymentOptions().setInstances(1), resp -> {
                if (resp.succeeded()) {
                    System.out.println("AuthVerticle deployed");
                } else {
                    System.err.println("Failed to deploy AuthVerticle");
                    resp.cause().printStackTrace();
                }
            });

            res.result().deployVerticle(AccountServiceVerticle::new, new DeploymentOptions().setInstances(4));
            res.result().deployVerticle(AccountEventConsumerVerticle::new, new DeploymentOptions().setInstances(4));
            res.result().deployVerticle(
                    FraudWorkerVerticle::new,
                    new DeploymentOptions()
                            .setWorker(true)
                            .setInstances(4),
                    ar -> {
                        if (ar.failed()) {
                            System.err.println("Failed to deploy FraudWorkerVerticle");
                            ar.cause().printStackTrace();

                        }
                    });

            res.result().deployVerticle(
                    TransactionWorkerVerticle::new,
                    new DeploymentOptions()
                            .setWorker(true)
                            .setInstances(4),
                    ar2 -> {
                        if (ar2.failed()) {
                            System.err.println("Failed to deploy TransactionWorkerVerticle");
                            ar2.cause().printStackTrace();

                        }
                    });

            // Deploy Bank API service
            res.result().deployVerticle(BankApiVerticle::new, new DeploymentOptions().setInstances(4), resp -> {
                if (resp.succeeded()) {
                    System.out.println("BankApiVerticle deployed");
                } else {
                    System.err.println("Failed to deploy BankApiVerticle");
                    resp.cause().printStackTrace();
                }
            });
        });
    }
}

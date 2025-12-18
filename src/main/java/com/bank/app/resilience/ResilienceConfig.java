package com.bank.app.resilience;

import io.vertx.circuitbreaker.CircuitBreaker;
import io.vertx.circuitbreaker.CircuitBreakerOptions;
import io.vertx.core.Vertx;

public class ResilienceConfig {

    public static CircuitBreaker dbCircuitBreaker(Vertx vertx) {
        return CircuitBreaker.create(
                "db-circuit",
                vertx,
                new CircuitBreakerOptions()
                        .setMaxFailures(5)
                        .setTimeout(3000) //3s per attempt
                        .setResetTimeout(10000) //10s before half-open
                        .setFallbackOnFailure(true)
        );
    }
}

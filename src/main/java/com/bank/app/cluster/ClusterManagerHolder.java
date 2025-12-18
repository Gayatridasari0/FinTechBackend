package com.bank.app.cluster;

import io.vertx.spi.cluster.hazelcast.HazelcastClusterManager;

public class ClusterManagerHolder {

    private static HazelcastClusterManager clusterManager;

    public static void set(HazelcastClusterManager mgr) {
        clusterManager = mgr;
    }

    public static HazelcastClusterManager get() {
        return clusterManager;
    }
}

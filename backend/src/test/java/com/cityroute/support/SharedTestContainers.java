package com.cityroute.support;

import org.testcontainers.containers.MySQLContainer;

final class SharedTestContainers {

    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("city_route_test")
            .withReuse(true);

    static {
        MYSQL.start();
    }

    private SharedTestContainers() {
    }
}

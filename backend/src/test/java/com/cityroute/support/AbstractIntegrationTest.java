package com.cityroute.support;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

@SpringBootTest
@TestPropertySource(properties = {
        "cityroute.seed.enabled=false",
        "cityroute.osm.enabled=false",
        "cityroute.geocode.enabled=false",
        "cityroute.llm.api-key="
})
public abstract class AbstractIntegrationTest {

    private static final List<String> TABLES = List.of(
            "notifications",
            "itinerary_skips",
            "itinerary_stops",
            "itineraries",
            "disruptions",
            "event_occurrences",
            "place_opening_hours",
            "places",
            "users");

    static {
        if (!"true".equalsIgnoreCase(System.getenv("CR_IT_EXTERNAL"))) {
            System.setProperty("spring.datasource.url", SharedTestContainers.MYSQL.getJdbcUrl());
            System.setProperty("spring.datasource.username", SharedTestContainers.MYSQL.getUsername());
            System.setProperty("spring.datasource.password", SharedTestContainers.MYSQL.getPassword());
        }
    }

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void clearSharedTables() {
        jdbc.execute("SET FOREIGN_KEY_CHECKS = 0");
        for (String table : TABLES) {
            jdbc.execute("DELETE FROM " + table);
        }
        jdbc.execute("SET FOREIGN_KEY_CHECKS = 1");
    }
}

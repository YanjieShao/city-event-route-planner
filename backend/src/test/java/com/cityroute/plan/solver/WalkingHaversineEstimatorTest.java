package com.cityroute.plan.solver;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class WalkingHaversineEstimatorTest {

    private final WalkingHaversineEstimator walking = new WalkingHaversineEstimator();

    @Test
    void samePointIsZero() {
        assertThat(walking.between(GeoPoint.GRAFTON_STREET, GeoPoint.GRAFTON_STREET)).isEqualTo(Duration.ZERO);
    }

    @Test
    void howthIsFarMoreThanAFortyFiveMinuteLeg() {
        GeoPoint howth = new GeoPoint(53.3890, -6.0636);
        Duration walk = walking.between(GeoPoint.GRAFTON_STREET, howth);
        assertThat(walk.toMinutes()).isGreaterThan(45);
    }

    @Test
    void trinityIsAShortWalkFromGrafton() {
        GeoPoint trinity = new GeoPoint(53.3438, -6.2546);
        Duration walk = walking.between(GeoPoint.GRAFTON_STREET, trinity);
        assertThat(walk.toMinutes()).isBetween(1L, 20L);
    }
}

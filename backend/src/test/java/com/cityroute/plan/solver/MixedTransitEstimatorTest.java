package com.cityroute.plan.solver;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class MixedTransitEstimatorTest {

    private final MixedTransitEstimator travel = new MixedTransitEstimator();
    private static final GeoPoint GRAFTON = new GeoPoint(53.3420, -6.2597);

    @Test
    void nearbyStaysOnFoot() {
        TravelEstimate leg = travel.estimate(GRAFTON, new GeoPoint(53.3438, -6.2546));
        assertThat(leg.mode()).isEqualTo(TravelMode.WALK);
        assertThat(leg.minutes()).isLessThanOrEqualTo(18);
    }

    @Test
    void kilmainhamSwitchesToTransitAndBeatsALongWalk() {
        GeoPoint gaol = new GeoPoint(53.3419, -6.3098);
        Duration walk = new WalkingHaversineEstimator().between(GRAFTON, gaol);
        TravelEstimate leg = travel.estimate(GRAFTON, gaol);
        assertThat(walk.toMinutes()).isGreaterThan(18);
        assertThat(leg.mode()).isEqualTo(TravelMode.TRANSIT);
        assertThat(leg.minutes()).isLessThan((int) walk.toMinutes());
        assertThat(leg.minutes()).isLessThanOrEqualTo(45);
    }
}

package com.cityroute.plan.solver;

import java.time.Duration;

/** Test double: every distinct pair of points takes a fixed walk. */
public final class FixedTravelTimeEstimator implements TravelTimeEstimator {

    private final Duration leg;

    public FixedTravelTimeEstimator(Duration leg) {
        this.leg = leg;
    }

    @Override
    public TravelEstimate estimate(GeoPoint from, GeoPoint to) {
        return new TravelEstimate(TravelMode.WALK, between(from, to));
    }

    @Override
    public Duration between(GeoPoint from, GeoPoint to) {
        if (from.equals(to)) {
            return Duration.ZERO;
        }
        return leg;
    }
}

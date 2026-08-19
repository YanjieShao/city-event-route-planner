package com.cityroute.plan.solver;

import java.time.Duration;

/**
 * Short hops stay on foot. Longer hops switch to an estimated public-transport
 * ride (Luas / tram / city bus) using Haversine at a higher speed plus a short
 * wait. Not a GTFS timetable; the port is where a real router would go.
 */
public final class MixedTransitEstimator implements TravelTimeEstimator {

    static final int WALK_UP_TO_MINUTES = 18;
    static final double TRANSIT_KM_PER_HOUR = 16.0;
    static final int TRANSIT_WAIT_MINUTES = 6;

    private final WalkingHaversineEstimator walking;

    public MixedTransitEstimator() {
        this(new WalkingHaversineEstimator());
    }

    public MixedTransitEstimator(WalkingHaversineEstimator walking) {
        this.walking = walking;
    }

    @Override
    public TravelEstimate estimate(GeoPoint from, GeoPoint to) {
        Duration walk = walking.between(from, to);
        long walkMin = walk.toMinutes();
        if (walkMin <= WALK_UP_TO_MINUTES) {
            return new TravelEstimate(TravelMode.WALK, walk);
        }
        double km = WalkingHaversineEstimator.haversineKm(from, to);
        long ride = Math.max(8L, (long) Math.ceil(km / TRANSIT_KM_PER_HOUR * 60.0) + TRANSIT_WAIT_MINUTES);
        return new TravelEstimate(TravelMode.TRANSIT, Duration.ofMinutes(ride));
    }
}

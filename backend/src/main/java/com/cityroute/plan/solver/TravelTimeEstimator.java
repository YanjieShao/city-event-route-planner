package com.cityroute.plan.solver;

import java.time.Duration;

/**
 * Travel time between two points. v1 estimates walking for short hops and
 * public transport for longer ones; a street router (OSRM) can replace this
 * later without touching the solver.
 */
public interface TravelTimeEstimator {

    TravelEstimate estimate(GeoPoint from, GeoPoint to);

    default Duration between(GeoPoint from, GeoPoint to) {
        return estimate(from, to).duration();
    }
}

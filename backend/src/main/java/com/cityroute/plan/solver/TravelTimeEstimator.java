package com.cityroute.plan.solver;

import java.time.Duration;

/**
 * Walking time between two points. v1 is a straight-line Haversine estimate at
 * a constant pace; a street router (OSRM) can replace this later without
 * touching the solver.
 */
public interface TravelTimeEstimator {

    Duration between(GeoPoint from, GeoPoint to);
}

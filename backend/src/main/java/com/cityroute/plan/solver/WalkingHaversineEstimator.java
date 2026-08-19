package com.cityroute.plan.solver;

import java.time.Duration;

/**
 * Straight-line distance converted at 4.5 km/h. Dublin streets are not
 * straight, so this underestimates a little; it is good enough to decide
 * whether Kilmainham is a stretch and Howth is impossible on foot.
 */
public final class WalkingHaversineEstimator implements TravelTimeEstimator {

    public static final double DEFAULT_KM_PER_HOUR = 4.5;
    private static final double EARTH_RADIUS_KM = 6371.0;

    private final double kmPerHour;

    public WalkingHaversineEstimator() {
        this(DEFAULT_KM_PER_HOUR);
    }

    public WalkingHaversineEstimator(double kmPerHour) {
        if (kmPerHour <= 0) {
            throw new IllegalArgumentException("Walking speed must be positive");
        }
        this.kmPerHour = kmPerHour;
    }

    @Override
    public TravelEstimate estimate(GeoPoint from, GeoPoint to) {
        double km = haversineKm(from, to);
        if (km < 0.01) {
            return new TravelEstimate(TravelMode.WALK, Duration.ZERO);
        }
        long minutes = (long) Math.ceil(km / kmPerHour * 60.0);
        return new TravelEstimate(TravelMode.WALK, Duration.ofMinutes(Math.max(1, minutes)));
    }

    @Override
    public Duration between(GeoPoint from, GeoPoint to) {
        return estimate(from, to).duration();
    }

    public static double haversineKm(GeoPoint from, GeoPoint to) {
        double lat1 = Math.toRadians(from.lat());
        double lat2 = Math.toRadians(to.lat());
        double dLat = lat2 - lat1;
        double dLng = Math.toRadians(to.lng() - from.lng());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }
}

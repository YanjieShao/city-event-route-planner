package com.cityroute.plan.solver;

public record GeoPoint(double lat, double lng) {

    public static final GeoPoint GRAFTON_STREET = new GeoPoint(53.3420, -6.2597);
}

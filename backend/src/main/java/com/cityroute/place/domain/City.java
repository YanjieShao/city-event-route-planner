package com.cityroute.place.domain;

import com.cityroute.plan.solver.GeoPoint;

import java.time.ZoneId;

/**
 * Four curated cities. Legs mix walking with estimated public transport.
 */
public enum City {
    DUBLIN("Dublin", "Ireland", "Europe/Dublin", "EUR", 53.3420, -6.2597, "Grafton Street"),
    AMSTERDAM("Amsterdam", "Netherlands", "Europe/Amsterdam", "EUR", 52.3731, 4.8922, "Dam Square"),
    PRAGUE("Prague", "Czechia", "Europe/Prague", "CZK", 50.0870, 14.4208, "Old Town Square"),
    KYOTO("Kyoto", "Japan", "Asia/Tokyo", "JPY", 35.0037, 135.7680, "Kawaramachi");

    private final String displayName;
    private final String country;
    private final String timezone;
    private final String currency;
    private final double originLat;
    private final double originLng;
    private final String originName;

    City(String displayName,
         String country,
         String timezone,
         String currency,
         double originLat,
         double originLng,
         String originName) {
        this.displayName = displayName;
        this.country = country;
        this.timezone = timezone;
        this.currency = currency;
        this.originLat = originLat;
        this.originLng = originLng;
        this.originName = originName;
    }

    public String displayName() {
        return displayName;
    }

    public String country() {
        return country;
    }

    public ZoneId zone() {
        return ZoneId.of(timezone);
    }

    public String timezone() {
        return timezone;
    }

    public String currency() {
        return currency;
    }

    public GeoPoint origin() {
        return new GeoPoint(originLat, originLng);
    }

    public String originName() {
        return originName;
    }

    public String transitName() {
        return switch (this) {
            case DUBLIN -> "Luas";
            case AMSTERDAM -> "tram";
            case PRAGUE -> "tram";
            case KYOTO -> "city bus";
        };
    }

    public String countryCode() {
        return switch (this) {
            case DUBLIN -> "ie";
            case AMSTERDAM -> "nl";
            case PRAGUE -> "cz";
            case KYOTO -> "jp";
        };
    }

    /** Nominatim viewbox: west,north,east,south. */
    public String nominatimViewBox() {
        return switch (this) {
            case DUBLIN -> "-6.45,53.45,-6.05,53.25";
            case AMSTERDAM -> "4.75,52.43,5.05,52.30";
            case PRAGUE -> "14.30,50.15,14.55,50.00";
            case KYOTO -> "135.68,35.08,135.85,34.93";
        };
    }
}

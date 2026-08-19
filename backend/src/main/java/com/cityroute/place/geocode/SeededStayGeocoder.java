package com.cityroute.place.geocode;

import com.cityroute.place.domain.City;

import java.util.List;
import java.util.Locale;

/**
 * Named hotels with real coordinates. The Leave-from list is stays, not
 * catalogue sights. Nominatim can append extra addresses when enabled.
 */
public final class SeededStayGeocoder implements StayGeocoder {

    @Override
    public List<StayHit> search(City city, String query) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return hotels(city).stream()
                .filter(hit -> needle.isEmpty() || hit.name().toLowerCase(Locale.ROOT).contains(needle))
                .toList();
    }

    static List<StayHit> hotels(City city) {
        return switch (city) {
            case DUBLIN -> List.of(
                    new StayHit("The Shelbourne", 53.3389, -6.2564),
                    new StayHit("The Merrion Hotel", 53.3384, -6.2526),
                    new StayHit("The Dean Dublin", 53.3340, -6.2630),
                    new StayHit("The Marker Hotel", 53.3444, -6.2394),
                    new StayHit("Ashling Hotel", 53.3478, -6.2905),
                    new StayHit("Generator Dublin", 53.3483, -6.2780));
            case AMSTERDAM -> List.of(
                    new StayHit("Hotel de l'Europe", 52.3677, 4.8945),
                    new StayHit("NH Collection Grand Hotel Krasnapolsky", 52.3729, 4.8937),
                    new StayHit("Conservatorium Hotel", 52.3598, 4.8812),
                    new StayHit("Lloyd Hotel", 52.3768, 4.9268),
                    new StayHit("Motel One Amsterdam", 52.3785, 4.9008),
                    new StayHit("Hotel Okura Amsterdam", 52.3486, 4.8937));
            case PRAGUE -> List.of(
                    new StayHit("Hotel Paris Prague", 50.0876, 14.4272),
                    new StayHit("Augustine Hotel", 50.0886, 14.4058),
                    new StayHit("Grand Hotel Bohemia", 50.0870, 14.4238),
                    new StayHit("Hotel Josef", 50.0903, 14.4275),
                    new StayHit("Mosaic House", 50.0755, 14.4169),
                    new StayHit("Hotel Clement", 50.0944, 14.4360));
            case KYOTO -> List.of(
                    new StayHit("Hotel Granvia Kyoto", 34.9858, 135.7581),
                    new StayHit("The Thousand Kyoto", 34.9872, 135.7590),
                    new StayHit("Hiiragiya Ryokan", 35.0078, 135.7715),
                    new StayHit("Cross Hotel Kyoto", 35.0045, 135.7688),
                    new StayHit("Hotel Kanra Kyoto", 35.0028, 135.7665),
                    new StayHit("Piece Hostel Sanjo", 35.0090, 135.7685));
        };
    }
}

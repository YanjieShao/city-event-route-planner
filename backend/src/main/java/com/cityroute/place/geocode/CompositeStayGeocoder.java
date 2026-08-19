package com.cityroute.place.geocode;

import com.cityroute.place.domain.City;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Seeded hotels first. Live Nominatim only after two typed characters.
 */
public final class CompositeStayGeocoder implements StayGeocoder {

    private final StayGeocoder seeded;
    private final StayGeocoder lookup;

    public CompositeStayGeocoder(StayGeocoder seeded, StayGeocoder lookup) {
        this.seeded = seeded;
        this.lookup = lookup;
    }

    @Override
    public List<StayHit> search(City city, String query) {
        List<StayHit> hotels = seeded.search(city, query);
        String needle = query == null ? "" : query.trim();
        if (needle.length() < 2) {
            return hotels;
        }
        Set<String> seen = new LinkedHashSet<>();
        List<StayHit> out = new ArrayList<>();
        for (StayHit hit : hotels) {
            seen.add(key(hit));
            out.add(hit);
        }
        for (StayHit hit : lookup.search(city, needle)) {
            if (seen.add(key(hit))) {
                out.add(hit);
            }
        }
        return out;
    }

    private static String key(StayHit hit) {
        return String.format(Locale.ROOT, "%.4f|%.4f", hit.lat(), hit.lng());
    }
}

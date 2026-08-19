package com.cityroute.search;

import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
import com.cityroute.place.domain.DailyHours;
import com.cityroute.place.domain.PlaceCategory;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;

public record CatalogItem(
        String id,
        String kind,
        City city,
        String name,
        PlaceCategory category,
        Area area,
        double lat,
        double lng,
        String description,
        boolean free,
        BigDecimal admissionEur,
        int stayMinutes,
        int priority,
        String locationKey,
        List<HoursJson> hours,
        Instant startsAt,
        Instant endsAt,
        boolean repeatsDaily,
        Instant seriesEndsAt
) {

    public record HoursJson(int dayOfWeek, LocalTime opensAt, LocalTime closesAt) {
        static HoursJson from(DailyHours hours) {
            return new HoursJson(hours.dayOfWeek(), hours.opensAt(), hours.closesAt());
        }
    }
}

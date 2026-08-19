package com.cityroute.plan.solver;

import com.cityroute.place.domain.City;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record TripPlan(
        City city,
        GeoPoint origin,
        LocalDate startDate,
        int dayCount,
        OptimizationMode mode,
        int score,
        int totalWalkMinutes,
        List<DayPlan> days,
        List<SkippedStop> skipped,
        List<String> hints
) {

    public TripPlan {
        days = List.copyOf(days);
        skipped = List.copyOf(skipped);
        hints = hints == null ? List.of() : List.copyOf(hints);
        if (mode == null) {
            mode = OptimizationMode.PRIORITY_FIRST;
        }
    }

    public ItineraryPlan firstDayAsPlan() {
        DayPlan day = days.isEmpty()
                ? new DayPlan(0, startDate, Instant.EPOCH, Instant.EPOCH, 0, 0, List.of())
                : days.getFirst();
        return new ItineraryPlan(
                origin,
                day.startAt(),
                day.latestReturnAt(),
                mode,
                score,
                totalWalkMinutes,
                days.stream().flatMap(item -> item.stops().stream()).toList(),
                skipped);
    }
}

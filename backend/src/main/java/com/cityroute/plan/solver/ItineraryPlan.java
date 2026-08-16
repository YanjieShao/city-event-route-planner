package com.cityroute.plan.solver;

import java.time.Instant;
import java.util.List;

public record ItineraryPlan(
        GeoPoint origin,
        Instant startAt,
        Instant latestReturnAt,
        OptimizationMode mode,
        int score,
        int totalWalkMinutes,
        List<PlannedStop> stops,
        List<SkippedStop> skipped
) {

    public ItineraryPlan {
        if (mode == null) {
            mode = OptimizationMode.PRIORITY_FIRST;
        }
        stops = List.copyOf(stops);
        skipped = List.copyOf(skipped);
    }
}

package com.cityroute.plan.solver;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record DayPlan(
        int dayIndex,
        LocalDate date,
        Instant startAt,
        Instant latestReturnAt,
        int score,
        int walkMinutes,
        List<PlannedStop> stops
) {

    public DayPlan {
        stops = List.copyOf(stops);
    }
}

package com.cityroute.plan.solver;

import java.time.Instant;

public record PlannedStop(
        String candidateId,
        String name,
        GeoPoint point,
        Instant arriveAt,
        Instant departAt,
        int walkMinutes,
        int waitMinutes,
        int stayMinutes
) {
}

package com.cityroute.plan.solver;

import com.cityroute.place.domain.PlaceCategory;

import java.time.Instant;

public record PlannedStop(
        String candidateId,
        String name,
        GeoPoint point,
        Instant arriveAt,
        Instant departAt,
        int walkMinutes,
        int waitMinutes,
        int stayMinutes,
        PlaceCategory category,
        TravelMode travelMode,
        String description,
        IncludeReason includeReason,
        String includeDetail
) {

    public PlannedStop(
            String candidateId,
            String name,
            GeoPoint point,
            Instant arriveAt,
            Instant departAt,
            int walkMinutes,
            int waitMinutes,
            int stayMinutes
    ) {
        this(candidateId, name, point, arriveAt, departAt, walkMinutes, waitMinutes, stayMinutes,
                null, TravelMode.WALK, "", IncludeReason.CITY_RANKING, "");
    }

    public PlannedStop withInclude(IncludeReason reason, String detail) {
        return new PlannedStop(candidateId, name, point, arriveAt, departAt, walkMinutes, waitMinutes,
                stayMinutes, category, travelMode, description, reason, detail == null ? "" : detail);
    }
}

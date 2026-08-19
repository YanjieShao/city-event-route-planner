package com.cityroute.plan.solver;

import com.cityroute.place.domain.PlaceCategory;

public record SkippedStop(
        String candidateId,
        String name,
        SkipReason reason,
        String detail,
        PlaceCategory category
) {

    public SkippedStop(String candidateId, String name, SkipReason reason, String detail) {
        this(candidateId, name, reason, detail, null);
    }
}

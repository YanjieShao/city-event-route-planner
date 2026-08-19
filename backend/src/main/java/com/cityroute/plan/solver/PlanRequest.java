package com.cityroute.plan.solver;

import com.cityroute.place.domain.PlaceCategory;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public record PlanRequest(
        GeoPoint origin,
        Instant startAt,
        Instant latestReturnAt,
        List<StopCandidate> candidates,
        Set<PlaceCategory> preferredCategories,
        int maxLegWalkMinutes,
        OptimizationMode mode,
        int localStartHour,
        Set<String> lockedIds
) {

    public PlanRequest {
        candidates = List.copyOf(candidates);
        preferredCategories = Set.copyOf(preferredCategories);
        lockedIds = lockedIds == null ? Set.of() : Set.copyOf(lockedIds);
        if (maxLegWalkMinutes <= 0) {
            throw new IllegalArgumentException("maxLegWalkMinutes must be positive");
        }
        if (mode == null) {
            mode = OptimizationMode.PRIORITY_FIRST;
        }
    }

    public PlanRequest(
            GeoPoint origin,
            Instant startAt,
            Instant latestReturnAt,
            List<StopCandidate> candidates,
            Set<PlaceCategory> preferredCategories,
            int maxLegWalkMinutes,
            OptimizationMode mode
    ) {
        this(origin, startAt, latestReturnAt, candidates, preferredCategories, maxLegWalkMinutes, mode, -1, Set.of());
    }

    public PlanRequest(
            GeoPoint origin,
            Instant startAt,
            Instant latestReturnAt,
            List<StopCandidate> candidates,
            Set<PlaceCategory> preferredCategories,
            int maxLegWalkMinutes,
            OptimizationMode mode,
            int localStartHour
    ) {
        this(origin, startAt, latestReturnAt, candidates, preferredCategories, maxLegWalkMinutes, mode,
                localStartHour, Set.of());
    }
}

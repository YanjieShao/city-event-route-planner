package com.cityroute.plan.solver;

import com.cityroute.place.domain.PlaceCategory;

import java.time.Duration;
import java.util.List;

public record StopCandidate(
        String id,
        String name,
        PlaceCategory category,
        String locationKey,
        GeoPoint point,
        Duration stay,
        int priority,
        List<TimeWindow> windows,
        String description
) {

    public StopCandidate {
        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException("Priority must be 1..5");
        }
        windows = List.copyOf(windows);
        description = description == null ? "" : description;
    }

    public StopCandidate(
            String id,
            String name,
            PlaceCategory category,
            String locationKey,
            GeoPoint point,
            Duration stay,
            int priority,
            List<TimeWindow> windows
    ) {
        this(id, name, category, locationKey, point, stay, priority, windows, "");
    }
}

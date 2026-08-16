package com.cityroute.plan.solver;

import com.cityroute.place.domain.PlaceCategory;

import java.time.Duration;
import java.util.Objects;

/**
 * Default dwell times. Events use the occurrence length unless the caller
 * overrides stay on the candidate itself.
 */
public final class StayDurations {

    private StayDurations() {
    }

    public static Duration of(PlaceCategory category) {
        Objects.requireNonNull(category);
        return switch (category) {
            case LANDMARK, PARK -> Duration.ofMinutes(45);
            case MUSEUM, GALLERY -> Duration.ofMinutes(90);
            case EXHIBITION -> Duration.ofMinutes(60);
            case CAFE, FOOD -> Duration.ofMinutes(30);
            case PUB -> Duration.ofMinutes(45);
            case EVENT -> Duration.ofMinutes(60);
        };
    }
}

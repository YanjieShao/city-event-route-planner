package com.cityroute.notification.impact;

import com.cityroute.place.domain.Area;

import java.time.Instant;

/**
 * A city incident that may hit a walking day. {@code area == null} means
 * city-wide (typical of weather).
 */
public record DisruptionFact(
        String key,
        DisruptionType type,
        Area area,
        Instant startsAt,
        Instant endsAt,
        int extraWalkMinutes,
        String title
) {
}

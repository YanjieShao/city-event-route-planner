package com.cityroute.notification.impact;

import com.cityroute.place.domain.Area;

public record VisitedStop(String candidateId, String name, Area area) {
}

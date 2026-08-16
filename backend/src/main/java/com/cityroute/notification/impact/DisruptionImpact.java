package com.cityroute.notification.impact;

import java.util.List;

public record DisruptionImpact(DisruptionFact disruption, List<VisitedStop> affectedStops) {

    public DisruptionImpact {
        affectedStops = List.copyOf(affectedStops);
    }

    public int extraWalkMinutes() {
        return disruption.extraWalkMinutes();
    }
}

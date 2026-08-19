package com.cityroute.notification.impact;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Decides which saved stops a disruption actually hits. No Spring, no clock:
 * the itinerary window and the incident window are both passed in.
 */
public final class DisruptionMatcher {

    public List<DisruptionImpact> match(Instant dayStart,
                                        Instant dayEnd,
                                        List<VisitedStop> stops,
                                        List<DisruptionFact> disruptions) {
        if (dayStart == null || dayEnd == null || !dayStart.isBefore(dayEnd)) {
            return List.of();
        }
        List<DisruptionImpact> hits = new ArrayList<>();
        for (DisruptionFact disruption : disruptions) {
            if (!overlaps(dayStart, dayEnd, disruption.startsAt(), disruption.endsAt())) {
                continue;
            }
            List<VisitedStop> affected = new ArrayList<>();
            for (VisitedStop stop : stops) {
                if (stop.area() != null && hitsStop(disruption, stop)) {
                    affected.add(stop);
                }
            }
            if (!affected.isEmpty()) {
                hits.add(new DisruptionImpact(disruption, affected));
            }
        }
        return List.copyOf(hits);
    }

    private static boolean hitsStop(DisruptionFact disruption, VisitedStop stop) {
        if (disruption.area() == null) {
            return true;
        }
        if (disruption.area() == stop.area()) {
            return true;
        }
        return disruption.type() == DisruptionType.TRANSIT && stop.usedTransit();
    }

    private static boolean overlaps(Instant aStart, Instant aEnd, Instant bStart, Instant bEnd) {
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }
}

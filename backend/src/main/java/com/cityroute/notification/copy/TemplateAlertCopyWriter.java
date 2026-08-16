package com.cityroute.notification.copy;

import com.cityroute.notification.impact.DisruptionImpact;
import com.cityroute.notification.impact.VisitedStop;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Deterministic SMS copy. Uses only the matcher numbers; never invents minutes.
 */
@Component
public class TemplateAlertCopyWriter implements AlertCopyWriter {

    @Override
    public AlertCopy write(String itineraryTitle, String destination, DisruptionImpact impact) {
        String stops = impact.affectedStops().stream()
                .map(VisitedStop::name)
                .collect(Collectors.joining(", "));
        String body = impact.disruption().title()
                + " adds "
                + impact.extraWalkMinutes()
                + " walking minutes to "
                + itineraryTitle
                + ". Affected: "
                + stops
                + ". Mock SMS to "
                + destination
                + ".";
        return new AlertCopy(impact.disruption().title(), body, "TEMPLATE");
    }
}

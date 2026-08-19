package com.cityroute.notification.copy;

import com.cityroute.notification.impact.DisruptionImpact;
import com.cityroute.notification.impact.DisruptionType;
import com.cityroute.notification.impact.VisitedStop;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * Deterministic alert copy. Uses only matcher numbers; never invents minutes.
 */
@Component
public class TemplateAlertCopyWriter implements AlertCopyWriter {

    @Override
    public AlertCopy write(String itineraryTitle, Instant dayStart, String destination, DisruptionImpact impact) {
        return write(itineraryTitle, dayStart, destination, impact, ZoneId.of("Europe/Dublin"));
    }

    @Override
    public AlertCopy write(String itineraryTitle,
                           Instant dayStart,
                           String destination,
                           DisruptionImpact impact,
                           ZoneId zone) {
        Objects.requireNonNull(destination, "destination");
        ZoneId clock = zone == null ? ZoneId.of("Europe/Dublin") : zone;
        DateTimeFormatter dayFormat = DateTimeFormatter.ofPattern("d MMM").withZone(clock);
        List<String> names = impact.affectedStops().stream().map(VisitedStop::name).toList();
        String stops = names.size() <= 3
                ? String.join(", ", names)
                : String.join(", ", names.subList(0, 3)) + " and " + (names.size() - 3) + " more";
        String extra = impact.disruption().type() == DisruptionType.TRANSIT
                ? impact.extraWalkMinutes() + " extra minutes on public transport"
                : impact.extraWalkMinutes() + " extra minutes on the way";
        String body = impact.disruption().title()
                + " may make "
                + stops
                + " harder to reach on "
                + dayFormat.format(dayStart)
                + " (“"
                + itineraryTitle
                + "”). About "
                + extra
                + ".";
        return new AlertCopy(impact.disruption().title(), body, "TEMPLATE");
    }
}

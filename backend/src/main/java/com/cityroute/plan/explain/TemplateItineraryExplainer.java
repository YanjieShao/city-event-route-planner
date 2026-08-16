package com.cityroute.plan.explain;

import com.cityroute.plan.solver.ItineraryPlan;
import com.cityroute.plan.solver.PlannedStop;
import com.cityroute.plan.solver.SkippedStop;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Deterministic copy. Uses only numbers already on the plan; never invents times.
 */
@Component
public class TemplateItineraryExplainer implements ItineraryExplainer {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Europe/Dublin"));

    @Override
    public Explanation explain(ItineraryPlan plan) {
        StringBuilder text = new StringBuilder();
        if (plan.stops().isEmpty()) {
            text.append("No stops fitted inside the day. ");
        } else {
            text.append("This ").append(plan.mode().label())
                    .append(" day scores ").append(plan.score())
                    .append(" with ").append(plan.totalWalkMinutes())
                    .append(" minutes of walking including the return to the start. ");
            text.append("The order is ");
            for (int i = 0; i < plan.stops().size(); i++) {
                PlannedStop stop = plan.stops().get(i);
                if (i > 0) {
                    text.append(", then ");
                }
                text.append(stop.name())
                        .append(" (arrive ")
                        .append(TIME.format(stop.arriveAt()));
                if (stop.waitMinutes() > 0) {
                    text.append(", wait ").append(stop.waitMinutes()).append(" min");
                }
                text.append(", leave ").append(TIME.format(stop.departAt())).append(")");
            }
            text.append(". ");
        }
        if (!plan.skipped().isEmpty()) {
            text.append("Skipped: ");
            for (int i = 0; i < plan.skipped().size(); i++) {
                SkippedStop skip = plan.skipped().get(i);
                if (i > 0) {
                    text.append("; ");
                }
                text.append(skip.name()).append(" (").append(skip.reason()).append(" — ").append(skip.detail()).append(")");
            }
            text.append(".");
        }
        return new Explanation(text.toString().trim(), "TEMPLATE");
    }
}

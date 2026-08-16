package com.cityroute.plan.explain;

import com.cityroute.plan.solver.GeoPoint;
import com.cityroute.plan.solver.ItineraryPlan;
import com.cityroute.plan.solver.OptimizationMode;
import com.cityroute.plan.solver.PlannedStop;
import com.cityroute.plan.solver.SkipReason;
import com.cityroute.plan.solver.SkippedStop;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TemplateItineraryExplainerTest {

    private final TemplateItineraryExplainer explainer = new TemplateItineraryExplainer();

    @Test
    void usesOnlyNumbersFromThePlan() {
        Instant arrive = Instant.parse("2026-08-17T09:10:00Z");
        Instant depart = Instant.parse("2026-08-17T10:40:00Z");
        ItineraryPlan plan = new ItineraryPlan(
                GeoPoint.GRAFTON_STREET,
                Instant.parse("2026-08-17T09:00:00Z"),
                Instant.parse("2026-08-17T18:00:00Z"),
                OptimizationMode.PRIORITY_FIRST,
                50,
                22,
                List.of(new PlannedStop("place:1", "Trinity College", GeoPoint.GRAFTON_STREET,
                        arrive, depart, 8, 0, 90)),
                List.of(new SkippedStop("place:2", "Howth Harbour", SkipReason.TOO_FAR, "Walking from the start would take 180 minutes")));

        ItineraryExplainer.Explanation explanation = explainer.explain(plan);

        assertThat(explanation.generatedBy()).isEqualTo("TEMPLATE");
        assertThat(explanation.content()).contains("50").contains("22").contains("Trinity College").contains("Howth Harbour");
        assertThat(explanation.content()).doesNotContain("invent");
    }
}

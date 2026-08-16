package com.cityroute.notification.copy;

import com.cityroute.notification.impact.DisruptionFact;
import com.cityroute.notification.impact.DisruptionImpact;
import com.cityroute.notification.impact.DisruptionType;
import com.cityroute.notification.impact.VisitedStop;
import com.cityroute.place.domain.Area;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TemplateAlertCopyWriterTest {

    private final TemplateAlertCopyWriter writer = new TemplateAlertCopyWriter();

    @Test
    void usesOnlyMatcherNumbers() {
        DisruptionFact fact = new DisruptionFact(
                "temple-bar-works",
                DisruptionType.ROAD_CLOSURE,
                Area.TEMPLE_BAR,
                Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2027-01-01T00:00:00Z"),
                20,
                "Temple Bar street works");
        DisruptionImpact impact = new DisruptionImpact(
                fact, List.of(new VisitedStop("place:1", "The Palace Bar", Area.TEMPLE_BAR)));

        AlertCopy copy = writer.write("Grafton loop", "+353870000001", impact);

        assertThat(copy.generatedBy()).isEqualTo("TEMPLATE");
        assertThat(copy.body()).contains("20").contains("The Palace Bar").contains("+353870000001");
        assertThat(copy.body()).doesNotContain("invent");
    }
}

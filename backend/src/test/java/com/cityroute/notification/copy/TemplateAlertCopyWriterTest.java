package com.cityroute.notification.copy;

import com.cityroute.notification.impact.DisruptionFact;
import com.cityroute.notification.impact.DisruptionImpact;
import com.cityroute.notification.impact.DisruptionType;
import com.cityroute.notification.impact.VisitedStop;
import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TemplateAlertCopyWriterTest {

    private final TemplateAlertCopyWriter writer = new TemplateAlertCopyWriter();

    @Test
    void usesOnlyMatcherNumbers() {
        DisruptionFact fact = new DisruptionFact(
                "temple-bar-works",
                DisruptionType.ROAD_CLOSURE,
                City.DUBLIN,
                Area.TEMPLE_BAR,
                Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2027-01-01T00:00:00Z"),
                20,
                "Temple Bar street works");
        DisruptionImpact impact = new DisruptionImpact(
                fact, List.of(new VisitedStop("place:1", "The Palace Bar", Area.TEMPLE_BAR)));

        AlertCopy copy = writer.write(
                "Grafton loop", Instant.parse("2026-08-17T08:00:00Z"), "+353870000001", impact);

        assertThat(copy.generatedBy()).isEqualTo("TEMPLATE");
        assertThat(copy.body()).contains("20").contains("The Palace Bar").contains("17 Aug");
        assertThat(copy.body()).doesNotContain("invent").doesNotContain("Mock SMS").doesNotContain("+353");
    }

    @Test
    void transitCopyAndCityTimezone() {
        DisruptionFact fact = new DisruptionFact(
                "higashiyama-bus",
                DisruptionType.TRANSIT,
                City.KYOTO,
                Area.HIGASHIYAMA,
                Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2027-01-01T00:00:00Z"),
                12,
                "Higashiyama city-bus delay");
        DisruptionImpact impact = new DisruptionImpact(
                fact, List.of(new VisitedStop("place:9", "Kiyomizu-dera", Area.HIGASHIYAMA, true)));

        AlertCopy copy = writer.write(
                "Kyoto loop",
                Instant.parse("2026-08-17T15:00:00Z"),
                "+353870000001",
                impact,
                ZoneId.of("Asia/Tokyo"));

        assertThat(copy.body()).contains("12").contains("public transport").contains("18 Aug");
        assertThat(copy.body()).doesNotContain("17 Aug");
    }

    @Test
    void moreThanThreeStopsAreFolded() {
        DisruptionFact fact = new DisruptionFact(
                "city-rain",
                DisruptionType.WEATHER,
                City.DUBLIN,
                null,
                Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2027-01-01T00:00:00Z"),
                8,
                "City-wide rain");
        DisruptionImpact impact = new DisruptionImpact(fact, List.of(
                new VisitedStop("a", "Alpha", Area.GRAFTON),
                new VisitedStop("b", "Bravo", Area.GRAFTON),
                new VisitedStop("c", "Charlie", Area.GRAFTON),
                new VisitedStop("d", "Delta", Area.GRAFTON)));
        AlertCopy copy = writer.write("Loop", Instant.parse("2026-08-17T08:00:00Z"), "+353870000001", impact);
        assertThat(copy.body()).contains("Alpha, Bravo, Charlie and 1 more").contains("8 extra minutes on the way");
    }
}

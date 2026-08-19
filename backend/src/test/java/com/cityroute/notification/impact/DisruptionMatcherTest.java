package com.cityroute.notification.impact;

import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DisruptionMatcherTest {

    private final DisruptionMatcher matcher = new DisruptionMatcher();
    private static final Instant DAY_START = Instant.parse("2026-08-17T08:00:00Z");
    private static final Instant DAY_END = Instant.parse("2026-08-17T18:00:00Z");

    @Test
    void roadClosureHitsOnlyThatArea() {
        VisitedStop palace = new VisitedStop("place:1", "The Palace Bar", Area.TEMPLE_BAR);
        VisitedStop trinity = new VisitedStop("place:2", "Trinity College", Area.GRAFTON);
        DisruptionFact works = fact("temple-bar-works", DisruptionType.ROAD_CLOSURE, Area.TEMPLE_BAR, 20);

        List<DisruptionImpact> hits = matcher.match(DAY_START, DAY_END, List.of(palace, trinity), List.of(works));

        assertThat(hits).hasSize(1);
        assertThat(hits.getFirst().affectedStops()).extracting(VisitedStop::name).containsExactly("The Palace Bar");
        assertThat(hits.getFirst().extraWalkMinutes()).isEqualTo(20);
    }

    @Test
    void cityWideWeatherHitsEveryStop() {
        VisitedStop park = new VisitedStop("place:3", "Phoenix Park", Area.PHOENIX_PARK);
        DisruptionFact rain = fact("atlantic-rain", DisruptionType.WEATHER, null, 10);

        List<DisruptionImpact> hits = matcher.match(DAY_START, DAY_END, List.of(park), List.of(rain));

        assertThat(hits).singleElement().extracting(DisruptionImpact::extraWalkMinutes).isEqualTo(10);
        assertThat(hits.getFirst().affectedStops()).extracting(VisitedStop::name).containsExactly("Phoenix Park");
    }

    @Test
    void transitOutageMissesADifferentNeighbourhoodOnFoot() {
        VisitedStop kilmainham = new VisitedStop("place:4", "Kilmainham Gaol", Area.KILMAINHAM);
        DisruptionFact luas = fact("luas-green-line", DisruptionType.TRANSIT, Area.GRAFTON, 15);

        assertThat(matcher.match(DAY_START, DAY_END, List.of(kilmainham), List.of(luas))).isEmpty();
    }

    @Test
    void transitOutageHitsWhenTheLegUsedTransit() {
        VisitedStop kilmainham = new VisitedStop("place:4", "Kilmainham Gaol", Area.KILMAINHAM, true);
        DisruptionFact luas = fact("luas-green-line", DisruptionType.TRANSIT, Area.GRAFTON, 15);

        List<DisruptionImpact> hits = matcher.match(DAY_START, DAY_END, List.of(kilmainham), List.of(luas));

        assertThat(hits).singleElement().extracting(DisruptionImpact::extraWalkMinutes).isEqualTo(15);
        assertThat(hits.getFirst().affectedStops()).extracting(VisitedStop::name).containsExactly("Kilmainham Gaol");
    }

    @Test
    void ignoresIncidentsOutsideTheWalkingDay() {
        VisitedStop palace = new VisitedStop("place:1", "The Palace Bar", Area.TEMPLE_BAR);
        DisruptionFact later = new DisruptionFact(
                "night-works",
                DisruptionType.ROAD_CLOSURE,
                City.DUBLIN,
                Area.TEMPLE_BAR,
                Instant.parse("2026-08-18T00:00:00Z"),
                Instant.parse("2026-08-18T06:00:00Z"),
                25,
                "Night works");

        assertThat(matcher.match(DAY_START, DAY_END, List.of(palace), List.of(later))).isEmpty();
    }

    @Test
    void emptyStopsOrInvalidWindowYieldNothing() {
        DisruptionFact rain = fact("atlantic-rain", DisruptionType.WEATHER, null, 10);
        assertThat(matcher.match(DAY_START, DAY_END, List.of(), List.of(rain))).isEmpty();
        assertThat(matcher.match(DAY_END, DAY_START, List.of(
                new VisitedStop("place:1", "X", Area.GRAFTON)), List.of(rain))).isEmpty();
    }

    private static DisruptionFact fact(String key, DisruptionType type, Area area, int extra) {
        return new DisruptionFact(
                key,
                type,
                City.DUBLIN,
                area,
                Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2027-12-31T00:00:00Z"),
                extra,
                key);
    }
}

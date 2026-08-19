package com.cityroute.plan.solver;

import com.cityroute.place.domain.City;
import com.cityroute.place.domain.PlaceCategory;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SolverContractsTest {

    private static final GeoPoint ORIGIN = new GeoPoint(53.34, -6.26);
    private static final Instant T0 = Instant.parse("2026-08-17T10:00:00Z");
    private static final Instant T1 = Instant.parse("2026-08-17T18:00:00Z");

    @Test
    void compactConstructorsAndNullModeFallBackToPriorityFirst() {
        PlanRequest seven = new PlanRequest(ORIGIN, T0, T1, List.of(), Set.of(), 45, null);
        assertThat(seven.mode()).isEqualTo(OptimizationMode.PRIORITY_FIRST);
        assertThat(seven.lockedIds()).isEmpty();
        PlanRequest eight = new PlanRequest(ORIGIN, T0, T1, List.of(), Set.of(), 45, OptimizationMode.SHORTEST_DISTANCE, 9);
        assertThat(eight.localStartHour()).isEqualTo(9);
        assertThatThrownBy(() -> new PlanRequest(ORIGIN, T0, T1, List.of(), Set.of(), 0, null))
                .isInstanceOf(IllegalArgumentException.class);

        ItineraryPlan plan = new ItineraryPlan(ORIGIN, T0, T1, null, 0, 0, List.of(), List.of());
        assertThat(plan.mode()).isEqualTo(OptimizationMode.PRIORITY_FIRST);

        TripPlan emptyDays = new TripPlan(City.DUBLIN, ORIGIN, LocalDate.of(2026, 8, 17), 1, null,
                0, 0, List.of(), List.of(), null);
        assertThat(emptyDays.mode()).isEqualTo(OptimizationMode.PRIORITY_FIRST);
        assertThat(emptyDays.hints()).isEmpty();
        assertThat(emptyDays.firstDayAsPlan().stops()).isEmpty();
    }

    @Test
    void plannedStopCompactConstructorAndIncludeOverride() {
        PlannedStop stop = new PlannedStop("place:1", "Trinity", ORIGIN, T0, T1, 8, 2, 45);
        assertThat(stop.travelMode()).isEqualTo(TravelMode.WALK);
        assertThat(stop.includeReason()).isEqualTo(IncludeReason.CITY_RANKING);
        PlannedStop lunch = stop.withInclude(IncludeReason.LUNCH, null);
        assertThat(lunch.includeReason()).isEqualTo(IncludeReason.LUNCH);
        assertThat(lunch.includeDetail()).isEmpty();
    }

    @Test
    void invalidPriorityAndTimeWindowAreRejected() {
        assertThatThrownBy(() -> new StopCandidate("x", "x", PlaceCategory.PARK, "x", ORIGIN,
                Duration.ofMinutes(30), 0, List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TimeWindow(T0, T0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new WalkingHaversineEstimator(0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void modesExposeLabelsAndPreferLessWaitWhenScoreAndWalkTie() {
        ItinerarySolver.Route lessWait = new ItinerarySolver.Route(10, 20, 2, List.of());
        ItinerarySolver.Route moreWait = new ItinerarySolver.Route(10, 20, 9, List.of());
        assertThat(ItinerarySolver.Route.empty().stopCount()).isZero();
        assertThat(lessWait.selectedIds()).isEmpty();
        for (OptimizationMode mode : OptimizationMode.values()) {
            assertThat(mode.prefers(lessWait, null)).isTrue();
            assertThat(mode.prefers(lessWait, moreWait)).isTrue();
            assertThat(mode.skipDetail()).isNotBlank();
            assertThat(mode.label()).isNotBlank();
        }
    }

    @Test
    void mixedTransitDefaultBetweenUsesTheInterface() {
        TravelTimeEstimator travel = new MixedTransitEstimator();
        assertThat(travel.between(ORIGIN, ORIGIN)).isEqualTo(Duration.ZERO);
        GeoPoint howth = new GeoPoint(53.3890, -6.0636);
        TravelEstimate hop = travel.estimate(ORIGIN, howth);
        assertThat(hop.mode()).isEqualTo(TravelMode.TRANSIT);
        assertThat(hop.duration().toMinutes()).isGreaterThan(18);
    }
}

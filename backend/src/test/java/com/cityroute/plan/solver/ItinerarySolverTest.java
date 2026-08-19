package com.cityroute.plan.solver;

import com.cityroute.place.domain.PlaceCategory;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ItinerarySolverTest {

    private static final GeoPoint ORIGIN = new GeoPoint(53.34, -6.26);
    private static final GeoPoint NEAR = new GeoPoint(53.341, -6.261);
    private static final GeoPoint ALSO_NEAR = new GeoPoint(53.342, -6.262);

    private final ItinerarySolver solver = new ItinerarySolver(new FixedTravelTimeEstimator(Duration.ofMinutes(10)));

    @Test
    void waitsUntilOpenThenFinishesBeforeClose() {
        Instant start = utc(2026, 8, 17, 9, 0);
        StopCandidate museum = candidate("place:1", "Museum", PlaceCategory.MUSEUM, "place:1", NEAR,
                90, 5, window(utc(2026, 8, 17, 10, 0), utc(2026, 8, 17, 17, 0)));

        ItineraryPlan plan = solver.solve(request(start, utc(2026, 8, 17, 18, 0), List.of(museum)));

        assertThat(plan.stops()).hasSize(1);
        PlannedStop stop = plan.stops().getFirst();
        assertThat(stop.arriveAt()).isEqualTo(start.plus(Duration.ofMinutes(10)));
        assertThat(stop.waitMinutes()).isEqualTo(50);
        assertThat(stop.departAt()).isEqualTo(utc(2026, 8, 17, 11, 30));
        assertThat(plan.skipped()).isEmpty();
    }

    @Test
    void aLongHotelCommuteCountsBeforeDoorWait() {
        ItinerarySolver far = new ItinerarySolver(new FixedTravelTimeEstimator(Duration.ofMinutes(90)));
        Instant start = utc(2026, 8, 17, 9, 0);
        StopCandidate market = candidate("place:1", "Market", PlaceCategory.FOOD, "place:1", NEAR,
                45, 5, window(utc(2026, 8, 17, 11, 0), utc(2026, 8, 17, 17, 0)));

        ItineraryPlan plan = far.solve(request(start, utc(2026, 8, 17, 18, 0), List.of(market)));

        PlannedStop stop = plan.stops().getFirst();
        assertThat(stop.walkMinutes()).isEqualTo(90);
        assertThat(stop.arriveAt()).isEqualTo(utc(2026, 8, 17, 10, 30));
        assertThat(stop.waitMinutes()).isEqualTo(30);
        assertThat(stop.departAt()).isEqualTo(utc(2026, 8, 17, 11, 45));
    }

    @Test
    void stayThatCannotFinishBeforeCloseIsSkipped() {
        Instant start = utc(2026, 8, 17, 9, 0);
        StopCandidate tight = candidate("place:1", "Tiny hours", PlaceCategory.MUSEUM, "place:1", NEAR,
                90, 5, window(utc(2026, 8, 17, 10, 0), utc(2026, 8, 17, 11, 0)));

        ItineraryPlan plan = solver.solve(request(start, utc(2026, 8, 17, 18, 0), List.of(tight)));

        assertThat(plan.stops()).isEmpty();
        assertThat(plan.skipped()).singleElement().extracting(SkippedStop::reason)
                .isEqualTo(SkipReason.STAY_PAST_CLOSE);
    }

    @Test
    void dropsLowerPriorityWhenTheDayCannotFitEveryone() {
        Instant start = utc(2026, 8, 17, 10, 0);
        Instant end = utc(2026, 8, 17, 14, 0);
        TimeWindow day = window(utc(2026, 8, 17, 10, 0), utc(2026, 8, 17, 18, 0));
        StopCandidate a = candidate("place:a", "High A", PlaceCategory.MUSEUM, "place:a", NEAR, 90, 5, day);
        StopCandidate b = candidate("place:b", "High B", PlaceCategory.MUSEUM, "place:b", ALSO_NEAR, 90, 5, day);
        StopCandidate c = candidate("place:c", "Low C", PlaceCategory.MUSEUM, "place:c", NEAR, 90, 1, day);

        ItineraryPlan plan = solver.solve(request(start, end, List.of(a, b, c)));

        assertThat(plan.stops()).extracting(PlannedStop::candidateId)
                .containsExactlyInAnyOrder("place:a", "place:b");
        assertThat(plan.skipped()).extracting(SkippedStop::candidateId).contains("place:c");
        assertThat(plan.skipped()).extracting(SkippedStop::reason).contains(SkipReason.LOWER_PRIORITY);
    }

    @Test
    void keepsTheHigherScoringEventWhenTwoSlotsClash() {
        Instant start = utc(2026, 8, 17, 10, 0);
        Instant end = utc(2026, 8, 17, 18, 0);
        StopCandidate trad = candidate("event:trad", "Trad session", PlaceCategory.EVENT, "geo:trad", NEAR,
                120, 5, window(utc(2026, 8, 17, 12, 0), utc(2026, 8, 17, 14, 0)));
        StopCandidate talk = candidate("event:talk", "Lunch talk", PlaceCategory.EVENT, "geo:talk", ALSO_NEAR,
                120, 3, window(utc(2026, 8, 17, 12, 0), utc(2026, 8, 17, 14, 0)));

        ItineraryPlan plan = solver.solve(request(start, end, List.of(trad, talk)));

        assertThat(plan.stops()).extracting(PlannedStop::candidateId).containsExactly("event:trad");
        assertThat(plan.skipped()).singleElement().satisfies(skip -> {
            assertThat(skip.candidateId()).isEqualTo("event:talk");
            assertThat(skip.reason()).isEqualTo(SkipReason.TIME_CONFLICT);
        });
    }

    @Test
    void refusesAStopThatWouldOvershootLatestReturn() {
        Instant start = utc(2026, 8, 17, 17, 0);
        Instant end = utc(2026, 8, 17, 18, 0);
        StopCandidate museum = candidate("place:1", "Museum", PlaceCategory.MUSEUM, "place:1", NEAR,
                90, 5, window(utc(2026, 8, 17, 9, 0), utc(2026, 8, 17, 22, 0)));

        ItineraryPlan plan = solver.solve(request(start, end, List.of(museum)));

        assertThat(plan.stops()).isEmpty();
        assertThat(plan.skipped()).extracting(SkippedStop::reason).contains(SkipReason.CANNOT_RETURN);
    }

    @Test
    void emptyCandidatesYieldAnEmptyFeasiblePlan() {
        Instant start = utc(2026, 8, 17, 10, 0);
        ItineraryPlan plan = solver.solve(request(start, utc(2026, 8, 17, 18, 0), List.of()));

        assertThat(plan.stops()).isEmpty();
        assertThat(plan.skipped()).isEmpty();
        assertThat(plan.score()).isZero();
        assertThat(plan.totalWalkMinutes()).isZero();
    }

    @Test
    void dedupsPlaceAndEventAtTheSameLocation() {
        Instant start = utc(2026, 8, 17, 10, 0);
        TimeWindow day = window(utc(2026, 8, 17, 10, 0), utc(2026, 8, 17, 18, 0));
        StopCandidate place = candidate("place:1", "Palace Bar", PlaceCategory.PUB, "place:1", NEAR, 45, 3, day);
        StopCandidate event = candidate("event:1", "Trad at the Palace", PlaceCategory.EVENT, "place:1", NEAR,
                120, 5, window(utc(2026, 8, 17, 19, 30), utc(2026, 8, 17, 21, 30)));

        ItineraryPlan plan = solver.solve(request(start, utc(2026, 8, 17, 23, 0), List.of(place, event)));

        assertThat(plan.stops()).extracting(PlannedStop::candidateId).containsExactly("event:1");
        assertThat(plan.skipped()).singleElement().satisfies(skip -> {
            assertThat(skip.candidateId()).isEqualTo("place:1");
            assertThat(skip.reason()).isEqualTo(SkipReason.DUPLICATE_LOCATION);
        });
    }

    @Test
    void marksAWalkThatExceedsTheLegCapAsTooFar() {
        Instant start = utc(2026, 8, 17, 10, 0);
        StopCandidate far = candidate("place:howth", "Howth", PlaceCategory.LANDMARK, "place:howth",
                new GeoPoint(53.39, -6.06), 45, 2,
                window(utc(2026, 8, 17, 8, 0), utc(2026, 8, 17, 20, 0)));
        ItinerarySolver longHop = new ItinerarySolver(new FixedTravelTimeEstimator(Duration.ofMinutes(150)));

        ItineraryPlan plan = longHop.solve(new PlanRequest(
                ORIGIN, start, utc(2026, 8, 17, 18, 0), List.of(far), Set.of(), 45, null));

        assertThat(plan.stops()).isEmpty();
        assertThat(plan.skipped()).extracting(SkippedStop::reason).contains(SkipReason.TOO_FAR);
    }

    @Test
    void closedVenueHasNoWindow() {
        Instant start = utc(2026, 8, 17, 10, 0);
        StopCandidate closed = new StopCandidate("place:1", "Closed Mon", PlaceCategory.MUSEUM, "place:1",
                NEAR, Duration.ofMinutes(90), 4, List.of());

        ItineraryPlan plan = solver.solve(request(start, utc(2026, 8, 17, 18, 0), List.of(closed)));

        assertThat(plan.skipped()).extracting(SkippedStop::reason).contains(SkipReason.CLOSED);
    }

    @Test
    void startNotBeforeReturnIsInfeasible() {
        Instant t = utc(2026, 8, 17, 10, 0);
        assertThatThrownBy(() -> solver.solve(request(t, t, List.of())))
                .isInstanceOf(InfeasiblePlanException.class);
    }

    @Test
    void preferredCategoryAddsScoreAndWinsTies() {
        Instant start = utc(2026, 8, 17, 10, 0);
        Instant end = utc(2026, 8, 17, 13, 0);
        TimeWindow day = window(utc(2026, 8, 17, 10, 0), utc(2026, 8, 17, 18, 0));
        StopCandidate museum = candidate("place:m", "Museum", PlaceCategory.MUSEUM, "place:m", NEAR, 90, 3, day);
        StopCandidate park = candidate("place:p", "Park", PlaceCategory.PARK, "place:p", ALSO_NEAR, 90, 3, day);

        ItineraryPlan plan = solver.solve(new PlanRequest(
                ORIGIN, start, end, List.of(museum, park), Set.of(PlaceCategory.MUSEUM), 45, null));

        assertThat(plan.stops()).extracting(PlannedStop::candidateId).containsExactly("place:m");
    }

    @Test
    void heuristicPathStillMaximisesScoreWhenThereAreMoreThanTenStops() {
        Instant start = utc(2026, 8, 17, 9, 0);
        Instant end = utc(2026, 8, 17, 12, 0);
        TimeWindow day = window(utc(2026, 8, 17, 9, 0), utc(2026, 8, 17, 18, 0));
        List<StopCandidate> many = new java.util.ArrayList<>();
        for (int i = 0; i < 12; i++) {
            many.add(candidate("place:" + i, "Stop " + i, PlaceCategory.LANDMARK, "place:" + i,
                    new GeoPoint(53.34 + i * 0.0001, -6.26), 45, i == 0 ? 5 : 1, day));
        }

        ItineraryPlan plan = solver.solve(request(start, end, many));

        assertThat(plan.stops()).extracting(PlannedStop::candidateId).contains("place:0");
        assertThat(plan.stops().size()).isLessThan(12);
    }

    @Test
    void modesDivergeWhenTwoLongMuseumsCompeteWithFourShortParks() {
        Instant start = utc(2026, 8, 17, 10, 0);
        Instant end = utc(2026, 8, 17, 13, 30);
        TimeWindow day = window(utc(2026, 8, 17, 10, 0), utc(2026, 8, 17, 18, 0));
        StopCandidate m1 = candidate("place:m1", "Museum A", PlaceCategory.MUSEUM, "place:m1", NEAR, 90, 5, day);
        StopCandidate m2 = candidate("place:m2", "Museum B", PlaceCategory.MUSEUM, "place:m2", ALSO_NEAR, 90, 5, day);
        List<StopCandidate> parks = new java.util.ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            parks.add(candidate("place:p" + i, "Park " + i, PlaceCategory.PARK, "place:p" + i,
                    new GeoPoint(53.341 + i * 0.0004, -6.261), 30, 1, day));
        }
        List<StopCandidate> all = new java.util.ArrayList<>();
        all.add(m1);
        all.add(m2);
        all.addAll(parks);

        ItineraryPlan priority = solver.solve(request(start, end, all, OptimizationMode.PRIORITY_FIRST));
        ItineraryPlan maximum = solver.solve(request(start, end, all, OptimizationMode.MAXIMUM_ATTRACTIONS));
        ItineraryPlan shortest = solver.solve(request(start, end, all, OptimizationMode.SHORTEST_DISTANCE));

        assertThat(priority.mode()).isEqualTo(OptimizationMode.PRIORITY_FIRST);
        assertThat(priority.stops()).extracting(PlannedStop::candidateId)
                .containsExactlyInAnyOrder("place:m1", "place:m2");
        assertThat(maximum.stops()).extracting(PlannedStop::candidateId)
                .containsExactlyInAnyOrder("place:p1", "place:p2", "place:p3", "place:p4");
        assertThat(shortest.stops()).extracting(PlannedStop::candidateId)
                .containsExactlyInAnyOrder("place:p1", "place:p2", "place:p3", "place:p4");
        assertThat(maximum.skipped()).extracting(SkippedStop::detail)
                .anyMatch(detail -> detail.contains("more stops"));
    }

    @Test
    void shortestDistancePrefersTheCompactSetWhenStopCountsTie() {
        ItinerarySolver geo = new ItinerarySolver(new WalkingHaversineEstimator());
        Instant start = utc(2026, 8, 17, 10, 0);
        Instant end = utc(2026, 8, 17, 13, 30);
        TimeWindow day = window(utc(2026, 8, 17, 9, 0), utc(2026, 8, 17, 18, 0));
        List<StopCandidate> compact = List.of(
                candidate("place:c1", "Near A", PlaceCategory.PARK, "place:c1",
                        new GeoPoint(53.3405, -6.2605), 50, 1, day),
                candidate("place:c2", "Near B", PlaceCategory.PARK, "place:c2",
                        new GeoPoint(53.3408, -6.2608), 50, 1, day),
                candidate("place:c3", "Near C", PlaceCategory.PARK, "place:c3",
                        new GeoPoint(53.3402, -6.2602), 50, 1, day));
        List<StopCandidate> spread = List.of(
                candidate("place:s1", "Far A", PlaceCategory.LANDMARK, "place:s1",
                        new GeoPoint(53.345, -6.254), 50, 5, day),
                candidate("place:s2", "Far B", PlaceCategory.LANDMARK, "place:s2",
                        new GeoPoint(53.337, -6.268), 50, 5, day),
                candidate("place:s3", "Far C", PlaceCategory.LANDMARK, "place:s3",
                        new GeoPoint(53.348, -6.255), 50, 5, day));
        List<StopCandidate> all = new java.util.ArrayList<>();
        all.addAll(compact);
        all.addAll(spread);

        ItineraryPlan shortest = geo.solve(new PlanRequest(
                ORIGIN, start, end, all, Set.of(), 45, OptimizationMode.SHORTEST_DISTANCE));
        ItineraryPlan priority = geo.solve(new PlanRequest(
                ORIGIN, start, end, all, Set.of(), 45, OptimizationMode.PRIORITY_FIRST));
        ItineraryPlan maximum = geo.solve(new PlanRequest(
                ORIGIN, start, end, all, Set.of(), 45, OptimizationMode.MAXIMUM_ATTRACTIONS));

        assertThat(shortest.stops()).extracting(PlannedStop::candidateId)
                .containsExactlyInAnyOrder("place:c1", "place:c2", "place:c3");
        assertThat(priority.stops()).extracting(PlannedStop::candidateId)
                .containsExactlyInAnyOrder("place:s1", "place:s2", "place:s3");
        assertThat(maximum.stops()).extracting(PlannedStop::candidateId)
                .containsExactlyInAnyOrder("place:s1", "place:s2", "place:s3");
        assertThat(shortest.totalWalkMinutes()).isLessThan(priority.totalWalkMinutes());
    }

    private PlanRequest request(Instant start, Instant end, List<StopCandidate> candidates) {
        return request(start, end, candidates, OptimizationMode.PRIORITY_FIRST);
    }

    private PlanRequest request(Instant start, Instant end, List<StopCandidate> candidates, OptimizationMode mode) {
        return new PlanRequest(ORIGIN, start, end, candidates, Set.of(), 45, mode);
    }

    private static StopCandidate candidate(String id, String name, PlaceCategory category, String locationKey,
                                           GeoPoint point, int stayMinutes, int priority, TimeWindow window) {
        return new StopCandidate(id, name, category, locationKey, point, Duration.ofMinutes(stayMinutes),
                priority, List.of(window));
    }

    private static TimeWindow window(Instant open, Instant close) {
        return new TimeWindow(open, close);
    }

    private static Instant utc(int year, int month, int day, int hour, int minute) {
        return LocalDate.of(year, month, day).atTime(LocalTime.of(hour, minute)).toInstant(ZoneOffset.UTC);
    }
}

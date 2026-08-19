package com.cityroute.plan.solver;

import com.cityroute.place.domain.City;
import com.cityroute.place.domain.PlaceCategory;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MultiDayPlannerTest {

    private final MultiDayPlanner planner = new MultiDayPlanner(
            new ItinerarySolver(new WalkingHaversineEstimator()));

    @Test
    void splitsAStayAcrossDaysInsteadOfDumpingEverythingOnDayOne() {
        StopCandidate eastA = stop("east-a", 53.344, -6.24, 5);
        StopCandidate eastB = stop("east-b", 53.345, -6.241, 4);
        StopCandidate westA = stop("west-a", 53.343, -6.29, 5);
        StopCandidate westB = stop("west-b", 53.342, -6.288, 4);
        List<StopCandidate> all = List.of(eastA, eastB, westA, westB);
        TripPlan trip = planner.plan(request(3, Set.of(), all, all, all));

        assertThat(trip.dayCount()).isEqualTo(3);
        long usedDays = trip.days().stream().filter(day -> !day.stops().isEmpty()).count();
        assertThat(usedDays).isGreaterThanOrEqualTo(2);
        assertThat(trip.days().stream().flatMap(day -> day.stops().stream()).map(PlannedStop::candidateId).distinct())
                .hasSizeGreaterThanOrEqualTo(3);
    }

    @Test
    void packsPinnedMustSeesFirst() {
        StopCandidate must = stop("must", 53.343, -6.255, 5);
        StopCandidate filler = stop("filler", 53.344, -6.256, 2);
        TripPlan trip = planner.plan(request(1, Set.of("must"), List.of(must, filler), List.of(), List.of()));

        assertThat(trip.days().getFirst().stops()).extracting(PlannedStop::candidateId).contains("must");
    }

    @Test
    void nearestFillAttachesExtrasToTheMustSeeCluster() {
        StopCandidate mustEast = stop("must-east", 53.344, -6.24, 5);
        StopCandidate fillerEast = stop("fill-east", 53.345, -6.241, 3);
        StopCandidate fillerWest = stop("fill-west", 53.343, -6.29, 3);
        TripPlan trip = planner.plan(request(
                1,
                Set.of("must-east"),
                List.of(mustEast, fillerEast, fillerWest),
                List.of(),
                List.of()));
        assertThat(trip.days().getFirst().stops()).extracting(PlannedStop::candidateId).contains("must-east");
    }

    @Test
    void leftoverHoursTakePreferredParksInsteadOfExtraMuseums() {
        StopCandidate must = stop("must", 53.343, -6.255, 5, PlaceCategory.LANDMARK);
        StopCandidate extraMuseum = stop("extra-museum", 53.344, -6.256, 5, PlaceCategory.MUSEUM);
        StopCandidate park = stop("park", 53.3435, -6.2555, 3, PlaceCategory.PARK);
        List<StopCandidate> all = List.of(must, extraMuseum, park);
        TripPlan trip = planner.plan(new MultiDayPlanner.TripRequest(
                City.DUBLIN,
                City.DUBLIN.origin(),
                2,
                Set.of(PlaceCategory.PARK),
                45,
                OptimizationMode.PRIORITY_FIRST,
                Set.of("must"),
                windows(2, all),
                true,
                false));

        List<String> ids = trip.days().stream()
                .flatMap(day -> day.stops().stream())
                .map(PlannedStop::candidateId)
                .toList();
        assertThat(ids).contains("must", "park");
        assertThat(ids).doesNotContain("extra-museum");
    }

    @Test
    void emptyVisitListStillSplitsSightsAndAddsBreaksLater() {
        StopCandidate east = stop("east", 53.344, -6.24, 5, PlaceCategory.MUSEUM);
        StopCandidate west = stop("west", 53.343, -6.29, 5, PlaceCategory.MUSEUM);
        StopCandidate cafe = stop("cafe", 53.344, -6.241, 2, PlaceCategory.CAFE);
        TripPlan trip = planner.plan(new MultiDayPlanner.TripRequest(
                City.DUBLIN,
                City.DUBLIN.origin(),
                2,
                Set.of(),
                45,
                OptimizationMode.PRIORITY_FIRST,
                Set.of(),
                windows(2, List.of(east, west, cafe)),
                true,
                false));
        List<String> ids = trip.days().stream()
                .flatMap(day -> day.stops().stream())
                .map(PlannedStop::candidateId)
                .toList();
        assertThat(ids).contains("east", "west");
        assertThat(ids).contains("cafe");
    }

    @Test
    void leftoverBreaksSplitAcrossDaysInsteadOfDumpingOnDayOne() {
        StopCandidate west = stop("west-must", 53.343, -6.29, 5, PlaceCategory.MUSEUM);
        StopCandidate east = stop("east-must", 53.344, -6.24, 5, PlaceCategory.MUSEUM);
        List<StopCandidate> cafes = new java.util.ArrayList<>();
        for (int i = 0; i < 6; i++) {
            cafes.add(stop("cafe-" + i, 53.342, -6.29 + i * 0.001, 2, PlaceCategory.CAFE));
        }
        List<StopCandidate> all = new java.util.ArrayList<>();
        all.add(west);
        all.add(east);
        all.addAll(cafes);
        TripPlan trip = planner.plan(new MultiDayPlanner.TripRequest(
                City.DUBLIN,
                City.DUBLIN.origin(),
                2,
                Set.of(),
                45,
                OptimizationMode.PRIORITY_FIRST,
                Set.of("west-must", "east-must"),
                windows(2, all),
                true,
                false));

        int day0 = trip.days().get(0).stops().size();
        int day1 = trip.days().get(1).stops().size();
        assertThat(day0).isLessThanOrEqualTo(4);
        assertThat(day1).isGreaterThanOrEqualTo(1);
        assertThat(Math.abs(day0 - day1)).isLessThanOrEqualTo(3);
        assertThat(trip.days().stream().flatMap(day -> day.stops().stream()).map(PlannedStop::candidateId))
                .contains("west-must", "east-must");
    }

    @Test
    void rejectsMismatchedDayWindows() {
        StopCandidate only = stop("only", 53.34, -6.26, 3);
        MultiDayPlanner.TripRequest broken = new MultiDayPlanner.TripRequest(
                City.DUBLIN,
                City.DUBLIN.origin(),
                2,
                Set.of(),
                45,
                OptimizationMode.PRIORITY_FIRST,
                Set.of(),
                List.of(new MultiDayPlanner.DayWindow(
                        LocalDate.of(2026, 8, 18),
                        LocalDate.of(2026, 8, 18).atTime(LocalTime.of(9, 0))
                                .atZone(ZoneId.of("Europe/Dublin")).toInstant(),
                        LocalDate.of(2026, 8, 18).atTime(LocalTime.of(18, 0))
                                .atZone(ZoneId.of("Europe/Dublin")).toInstant(),
                        List.of(only))));
        assertThatThrownBy(() -> planner.plan(broken)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void eastPairStaysTogetherWhenAWesternMustSeeIsPinned() {
        StopCandidate guinness = stop("guinness", 53.3419, -6.2867, 5);
        StopCandidate epic = stop("epic", 53.3483, -6.2478, 4);
        StopCandidate market = stop("market", 53.3445, -6.2377, 3, PlaceCategory.FOOD);
        TripPlan trip = planner.plan(request(
                2,
                Set.of("guinness", "epic", "market"),
                List.of(guinness, epic, market),
                List.of(guinness, epic, market),
                List.of()));
        List<String> day0 = trip.days().get(0).stops().stream().map(PlannedStop::candidateId).toList();
        List<String> day1 = trip.days().get(1).stops().stream().map(PlannedStop::candidateId).toList();
        boolean eastTogether = (day0.contains("epic") && day0.contains("market"))
                || (day1.contains("epic") && day1.contains("market"));
        assertThat(eastTogether).isTrue();
        assertThat(trip.days().stream().flatMap(day -> day.stops().stream()).map(PlannedStop::candidateId))
                .contains("guinness", "epic", "market");
    }

    @Test
    void capsUnpickedFillMealsAtTwoPerDay() {
        StopCandidate must = stop("must", 53.343, -6.255, 5, PlaceCategory.MUSEUM);
        StopCandidate cafeA = stop("cafe-a", 53.3432, -6.2552, 2, PlaceCategory.CAFE);
        StopCandidate cafeB = stop("cafe-b", 53.3434, -6.2554, 2, PlaceCategory.FOOD);
        StopCandidate cafeC = stop("cafe-c", 53.3431, -6.2551, 2, PlaceCategory.CAFE);
        TripPlan trip = planner.plan(new MultiDayPlanner.TripRequest(
                City.DUBLIN,
                City.DUBLIN.origin(),
                1,
                Set.of(),
                45,
                OptimizationMode.PRIORITY_FIRST,
                Set.of("must"),
                windows(1, List.of(must, cafeA, cafeB, cafeC)),
                true,
                false));
        long meals = trip.days().getFirst().stops().stream()
                .filter(stop -> stop.category() == PlaceCategory.CAFE || stop.category() == PlaceCategory.FOOD)
                .count();
        assertThat(meals).isLessThanOrEqualTo(2);
        assertThat(trip.days().getFirst().stops()).extracting(PlannedStop::candidateId).contains("must");
    }

    @Test
    void aMustSeeThatMissesDayOneIsCarriedForward() {
        ZoneId zone = ZoneId.of("Europe/Dublin");
        LocalDate day0 = LocalDate.of(2026, 8, 18);
        LocalDate day1 = LocalDate.of(2026, 8, 19);
        LocalDate day2 = LocalDate.of(2026, 8, 20);
        StopCandidate today = stop("today", 53.343, -6.29, 5);
        StopCandidate later = new StopCandidate(
                "later",
                "later",
                PlaceCategory.MUSEUM,
                "later",
                new GeoPoint(53.342, -6.288),
                Duration.ofMinutes(60),
                5,
                List.of(new TimeWindow(
                        day2.atTime(LocalTime.of(9, 0)).atZone(zone).toInstant(),
                        day2.atTime(LocalTime.of(18, 0)).atZone(zone).toInstant())));
        StopCandidate farCafe = stop("howth-cafe", 53.3890, -6.0636, 2, PlaceCategory.CAFE);
        List<StopCandidate> pool = List.of(today, later, farCafe);
        List<MultiDayPlanner.DayWindow> days = List.of(
                windowOn(day0, LocalTime.of(11, 0), pool, zone),
                windowOn(day1, LocalTime.of(9, 0), pool, zone),
                windowOn(day2, LocalTime.of(9, 0), pool, zone));
        TripPlan trip = planner.plan(new MultiDayPlanner.TripRequest(
                City.DUBLIN,
                City.DUBLIN.origin(),
                3,
                Set.of(),
                45,
                OptimizationMode.SHORTEST_DISTANCE,
                Set.of("today", "later"),
                days,
                true,
                true,
                false));
        assertThat(trip.days().stream().flatMap(day -> day.stops().stream()).map(PlannedStop::candidateId))
                .contains("later");
        assertThat(trip.hints()).anyMatch(hint -> hint.contains("late start"));
    }

    @Test
    void nullModeFallsBackToPriorityFirst() {
        StopCandidate only = stop("only", 53.34, -6.26, 3);
        TripPlan trip = planner.plan(new MultiDayPlanner.TripRequest(
                City.DUBLIN,
                City.DUBLIN.origin(),
                1,
                Set.of(),
                45,
                null,
                Set.of(),
                windows(1, List.of(only))));
        assertThat(trip.mode()).isEqualTo(OptimizationMode.PRIORITY_FIRST);
    }

    @Test
    void frontLoadFillPutsANearbyMealOnTheEarlierDay() {
        StopCandidate south = stop("south", 53.3420, -6.2600, 5);
        StopCandidate north = stop("north", 53.3480, -6.2600, 5);
        StopCandidate cafe = stop("cafe", 53.3475, -6.2600, 2, PlaceCategory.CAFE);
        List<StopCandidate> pool = List.of(south, north, cafe);
        MultiDayPlanner.TripRequest evenReq = new MultiDayPlanner.TripRequest(
                City.DUBLIN, City.DUBLIN.origin(), 2, Set.of(), 45,
                OptimizationMode.PRIORITY_FIRST, Set.of("south", "north"), windows(2, pool),
                true, false, false);
        MultiDayPlanner.TripRequest frontReq = new MultiDayPlanner.TripRequest(
                City.DUBLIN, City.DUBLIN.origin(), 2, Set.of(), 45,
                OptimizationMode.PRIORITY_FIRST, Set.of("south", "north"), windows(2, pool),
                true, false, true);
        TripPlan even = planner.plan(evenReq);
        TripPlan front = planner.plan(frontReq);
        boolean evenCafeOnNorth = even.days().stream()
                .anyMatch(day -> day.stops().stream().map(PlannedStop::candidateId).toList()
                        .containsAll(List.of("north", "cafe")));
        boolean frontCafeOnSouth = front.days().stream()
                .anyMatch(day -> day.stops().stream().map(PlannedStop::candidateId).toList()
                        .containsAll(List.of("south", "cafe")));
        assertThat(evenCafeOnNorth).isTrue();
        assertThat(frontCafeOnSouth).isTrue();
    }

    private static MultiDayPlanner.DayWindow windowOn(LocalDate date, LocalTime start, List<StopCandidate> pool, ZoneId zone) {
        return new MultiDayPlanner.DayWindow(
                date,
                date.atTime(start).atZone(zone).toInstant(),
                date.atTime(LocalTime.of(18, 0)).atZone(zone).toInstant(),
                pool);
    }

    private static List<MultiDayPlanner.DayWindow> windows(int days, List<StopCandidate> pool) {
        LocalDate start = LocalDate.of(2026, 8, 18);
        ZoneId zone = ZoneId.of("Europe/Dublin");
        List<MultiDayPlanner.DayWindow> out = new java.util.ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = start.plusDays(i);
            out.add(new MultiDayPlanner.DayWindow(
                    date,
                    date.atTime(LocalTime.of(9, 0)).atZone(zone).toInstant(),
                    date.atTime(LocalTime.of(18, 0)).atZone(zone).toInstant(),
                    pool));
        }
        return out;
    }

    private static MultiDayPlanner.TripRequest request(int days,
                                                       Set<String> mustSee,
                                                       List<StopCandidate> day0,
                                                       List<StopCandidate> day1,
                                                       List<StopCandidate> day2) {
        LocalDate start = LocalDate.of(2026, 8, 18);
        ZoneId zone = ZoneId.of("Europe/Dublin");
        List<MultiDayPlanner.DayWindow> windows = new java.util.ArrayList<>();
        List<List<StopCandidate>> pools = List.of(day0, day1, day2);
        for (int i = 0; i < days; i++) {
            LocalDate date = start.plusDays(i);
            windows.add(new MultiDayPlanner.DayWindow(
                    date,
                    date.atTime(LocalTime.of(9, 0)).atZone(zone).toInstant(),
                    date.atTime(LocalTime.of(18, 0)).atZone(zone).toInstant(),
                    i < pools.size() ? pools.get(i) : day0));
        }
        return new MultiDayPlanner.TripRequest(
                City.DUBLIN,
                City.DUBLIN.origin(),
                days,
                Set.of(),
                45,
                OptimizationMode.PRIORITY_FIRST,
                mustSee,
                windows);
    }

    private static StopCandidate stop(String id, double lat, double lng, int priority) {
        return stop(id, lat, lng, priority, PlaceCategory.MUSEUM);
    }

    private static StopCandidate stop(String id, double lat, double lng, int priority, PlaceCategory category) {
        ZoneId zone = ZoneId.of("Europe/Dublin");
        return new StopCandidate(
                id,
                id,
                category,
                id,
                new GeoPoint(lat, lng),
                Duration.ofMinutes(60),
                priority,
                List.of(new TimeWindow(
                        LocalDate.of(2026, 8, 18).atTime(LocalTime.of(8, 0)).atZone(zone).toInstant(),
                        LocalDate.of(2026, 8, 22).atTime(LocalTime.of(20, 0)).atZone(zone).toInstant())));
    }
}

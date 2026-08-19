package com.cityroute.plan.solver;

import com.cityroute.place.domain.City;
import com.cityroute.place.domain.PlaceCategory;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Splits a stay into days. Visit-list / must-sees (or an automatic
 * geographic split) are packed first. Leftover hours are a second pass:
 * preferred categories plus café / food / pub breaks.
 */
public final class MultiDayPlanner {

    private static final Set<PlaceCategory> BREAKS = Set.of(
            PlaceCategory.CAFE, PlaceCategory.FOOD, PlaceCategory.PUB);
    private static final int MAX_BREAKS_PER_DAY = 2;
    private static final int MAX_OTHER_FILL_PER_DAY = 3;
    private static final double FILL_NEAR_KM = 1.25;

    private final ItinerarySolver solver;

    public MultiDayPlanner(ItinerarySolver solver) {
        this.solver = solver;
    }

    public TripPlan plan(TripRequest request) {
        int days = Math.max(1, Math.min(5, request.dayCount()));
        Set<String> mustIds = new HashSet<>(request.mustSeeIds());
        List<DayWindow> windows = request.days();
        if (windows.size() != days) {
            throw new IllegalArgumentException("Day windows must match dayCount");
        }

        Map<String, StopCandidate> byId = new HashMap<>();
        for (DayWindow window : windows) {
            for (StopCandidate candidate : window.candidates()) {
                byId.putIfAbsent(candidate.id(), candidate);
            }
        }

        List<StopCandidate> must = mustIds.stream()
                .map(byId::get)
                .filter(item -> item != null)
                .toList();
        List<StopCandidate> core = new ArrayList<>();
        List<StopCandidate> fill = new ArrayList<>();
        for (StopCandidate candidate : byId.values()) {
            if (mustIds.contains(candidate.id())) {
                continue;
            }
            if (isFill(candidate, request)) {
                fill.add(candidate);
            } else if (mustIds.isEmpty()) {
                core.add(candidate);
            }
        }

        List<List<StopCandidate>> coreBuckets = mustIds.isEmpty()
                ? GeoClusterer.partition(core, days)
                : GeoClusterer.partition(must, days);

        Set<String> used = new HashSet<>();
        List<StopCandidate> pendingMust = new ArrayList<>();
        Map<String, SkippedStop> skips = new HashMap<>();
        List<DayPlan> plannedDays = new ArrayList<>();
        int score = 0;
        int walk = 0;

        List<ItineraryPlan> firstPass = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            DayWindow window = windows.get(i);
            List<StopCandidate> dayCore = new ArrayList<>();
            addIfUnused(dayCore, coreBuckets.get(i), used);
            addIfUnused(dayCore, pendingMust, used);
            pendingMust.clear();
            List<StopCandidate> pool = withWindows(dayCore, window, mustIds);
            int hour = window.startAt().atZone(request.city().zone()).getHour();
            ItineraryPlan day = solver.solve(new PlanRequest(
                    request.origin(),
                    window.startAt(),
                    window.latestReturnAt(),
                    pool,
                    request.preferredCategories(),
                    request.maxLegWalkMinutes(),
                    request.mode(),
                    hour,
                    mustIds));
            for (PlannedStop stop : day.stops()) {
                used.add(stop.candidateId());
            }
            for (SkippedStop skip : day.skipped()) {
                skips.put(skip.candidateId(), skip);
                if (mustIds.contains(skip.candidateId()) && i < days - 1) {
                    StopCandidate again = byId.get(skip.candidateId());
                    if (again != null && !used.contains(again.id())) {
                        pendingMust.add(again);
                    }
                }
            }
            firstPass.add(day);
        }

        pendingMust.clear();
        List<List<StopCandidate>> fillByDay = assignFill(fill, firstPass, coreBuckets, request.origin(), days, request);
        for (int i = 0; i < days; i++) {
            DayWindow window = windows.get(i);
            ItineraryPlan packed = firstPass.get(i);
            Set<String> required = new HashSet<>();
            packed.stops().forEach(stop -> required.add(stop.candidateId()));
            List<StopCandidate> combined = new ArrayList<>();
            for (PlannedStop stop : packed.stops()) {
                StopCandidate candidate = byId.get(stop.candidateId());
                if (candidate != null) {
                    combined.add(mustIds.contains(candidate.id()) ? boost(candidate) : candidate);
                }
            }
            combined.addAll(fillByDay.get(i));
            combined = withWindows(combined, window, mustIds);
            int hour = window.startAt().atZone(request.city().zone()).getHour();
            ItineraryPlan withFill = solver.solve(new PlanRequest(
                    request.origin(),
                    window.startAt(),
                    window.latestReturnAt(),
                    combined,
                    request.preferredCategories(),
                    request.maxLegWalkMinutes(),
                    request.mode(),
                    hour,
                    mustIds));
            boolean keptRequired = withFill.stops().stream()
                    .map(PlannedStop::candidateId)
                    .collect(HashSet::new, Set::add, Set::addAll)
                    .containsAll(required);
            ItineraryPlan chosen = keptRequired ? withFill : packed;
            if (chosen == withFill) {
                for (PlannedStop stop : packed.stops()) {
                    used.remove(stop.candidateId());
                }
                for (PlannedStop stop : chosen.stops()) {
                    used.add(stop.candidateId());
                }
            }
            for (SkippedStop skip : chosen.skipped()) {
                skips.put(skip.candidateId(), skip);
            }
            plannedDays.add(new DayPlan(
                    i,
                    window.date(),
                    window.startAt(),
                    window.latestReturnAt(),
                    chosen.score(),
                    chosen.totalWalkMinutes(),
                    chosen.stops()));
            score += chosen.score();
            walk += chosen.totalWalkMinutes();
        }

        List<SkippedStop> leftover = new ArrayList<>();
        for (StopCandidate candidate : byId.values()) {
            if (!used.contains(candidate.id())) {
                leftover.add(skips.getOrDefault(candidate.id(),
                        new SkippedStop(candidate.id(), candidate.name(), SkipReason.LOWER_PRIORITY,
                                "Left out so the visit list and leftover-hour stops could fit",
                                candidate.category())));
            }
        }
        return new TripPlan(
                request.city(),
                request.origin(),
                windows.getFirst().date(),
                days,
                request.mode(),
                score,
                walk,
                plannedDays,
                leftover,
                hints(plannedDays, request));
    }

    private boolean isFill(StopCandidate candidate, TripRequest request) {
        if (request.rankingSpareHours() && !request.mustSeeIds().isEmpty()) {
            return true;
        }
        if (request.preferredCategories().contains(candidate.category())) {
            return true;
        }
        return request.includeBreaks() && BREAKS.contains(candidate.category());
    }

    /**
     * Give leftover cafés to the nearest day's packed stops, and only if they
     * sit on that cluster. A famous café on the other side of town is not
     * worth a detour unless the user pinned it.
     */
    private static List<List<StopCandidate>> assignFill(List<StopCandidate> fill,
                                                        List<ItineraryPlan> packed,
                                                        List<List<StopCandidate>> coreBuckets,
                                                        GeoPoint origin,
                                                        int days,
                                                        TripRequest request) {
        List<GeoPoint> centers = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            List<PlannedStop> stops = packed.get(i).stops();
            if (!stops.isEmpty()) {
                double lat = 0;
                double lng = 0;
                for (PlannedStop stop : stops) {
                    lat += stop.point().lat();
                    lng += stop.point().lng();
                }
                centers.add(new GeoPoint(lat / stops.size(), lng / stops.size()));
            } else if (i < coreBuckets.size() && !coreBuckets.get(i).isEmpty()) {
                centers.add(GeoClusterer.centroid(coreBuckets.get(i), origin));
            } else {
                centers.add(origin);
            }
        }
        List<List<StopCandidate>> assigned = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            assigned.add(new ArrayList<>());
        }
        for (StopCandidate candidate : fill) {
            int best = -1;
            double bestKm = Double.POSITIVE_INFINITY;
            for (int i = 0; i < days; i++) {
                double km = WalkingHaversineEstimator.haversineKm(candidate.point(), centers.get(i));
                if (km > FILL_NEAR_KM) {
                    continue;
                }
                if (request.frontLoadFill()) {
                    if (best < 0 || i < best) {
                        best = i;
                        bestKm = km;
                    }
                } else if (km < bestKm) {
                    bestKm = km;
                    best = i;
                }
            }
            if (best < 0) {
                continue;
            }
            assigned.get(best).add(candidate);
        }
        int maxOther = switch (request.mode()) {
            case MAXIMUM_ATTRACTIONS -> MAX_OTHER_FILL_PER_DAY;
            case SHORTEST_DISTANCE -> 1;
            case PRIORITY_FIRST -> request.rankingSpareHours() ? 2 : 1;
        };
        for (int i = 0; i < days; i++) {
            assigned.set(i, capFill(assigned.get(i), centers.get(i), maxOther));
        }
        return assigned;
    }

    private static List<StopCandidate> capFill(List<StopCandidate> candidates, GeoPoint center, int maxOther) {
        List<StopCandidate> sorted = new ArrayList<>(candidates);
        sorted.sort((a, b) -> Double.compare(
                WalkingHaversineEstimator.haversineKm(a.point(), center),
                WalkingHaversineEstimator.haversineKm(b.point(), center)));
        int breaks = 0;
        int other = 0;
        List<StopCandidate> kept = new ArrayList<>();
        for (StopCandidate candidate : sorted) {
            if (BREAKS.contains(candidate.category())) {
                if (breaks >= MAX_BREAKS_PER_DAY) {
                    continue;
                }
                breaks++;
            } else {
                if (other >= maxOther) {
                    continue;
                }
                other++;
            }
            kept.add(candidate);
        }
        return kept;
    }

    private static void addIfUnused(List<StopCandidate> target, List<StopCandidate> source, Set<String> used) {
        for (StopCandidate candidate : source) {
            if (!used.contains(candidate.id()) && !containsId(target, candidate.id())) {
                target.add(candidate);
            }
        }
    }

    private static List<StopCandidate> withWindows(List<StopCandidate> pool,
                                                   DayWindow window,
                                                   Set<String> mustIds) {
        Map<String, StopCandidate> forDay = new HashMap<>();
        for (StopCandidate candidate : window.candidates()) {
            forDay.put(candidate.id(), candidate);
        }
        List<StopCandidate> out = new ArrayList<>();
        for (StopCandidate candidate : pool) {
            StopCandidate today = forDay.getOrDefault(candidate.id(), candidate);
            out.add(mustIds.contains(today.id()) ? boost(today) : today);
        }
        return out;
    }

    private static boolean containsId(List<StopCandidate> pool, String id) {
        return pool.stream().anyMatch(item -> item.id().equals(id));
    }

    private static StopCandidate boost(StopCandidate candidate) {
        return new StopCandidate(
                candidate.id(),
                candidate.name(),
                candidate.category(),
                candidate.locationKey(),
                candidate.point(),
                candidate.stay(),
                5,
                candidate.windows(),
                candidate.description());
    }

    private static List<String> hints(List<DayPlan> days, TripRequest request) {
        List<String> out = new ArrayList<>();
        if (days.size() > 1) {
            int minStay = Integer.MAX_VALUE;
            int maxStay = 0;
            for (DayPlan day : days) {
                int stay = day.stops().stream().mapToInt(PlannedStop::stayMinutes).sum();
                minStay = Math.min(minStay, stay);
                maxStay = Math.max(maxStay, stay);
            }
            if (maxStay - minStay >= 60) {
                out.add("Days are grouped by area so the route does not cross the city twice. A lighter day is a smaller cluster, not leftover stops dumped on day 1.");
            }
        }
        for (DayPlan day : days) {
            if (day.stops().isEmpty()) {
                continue;
            }
            PlannedStop first = day.stops().getFirst();
            if (first.waitMinutes() >= 15) {
                out.add("Day " + (day.dayIndex() + 1) + " waits " + first.waitMinutes()
                        + " min at the first door after the commute from the origin. Leave "
                        + first.waitMinutes() + " min later instead of standing at a closed door.");
            }
        }
        int hour = request.days().getFirst().startAt().atZone(request.city().zone()).getHour();
        if (hour >= 11) {
            out.add("A late start can add walking to beat closing times. An earlier morning usually makes a tighter loop.");
        }
        return out;
    }

    public record TripRequest(
            City city,
            GeoPoint origin,
            int dayCount,
            Set<PlaceCategory> preferredCategories,
            int maxLegWalkMinutes,
            OptimizationMode mode,
            Set<String> mustSeeIds,
            List<DayWindow> days,
            boolean includeBreaks,
            boolean rankingSpareHours,
            boolean frontLoadFill
    ) {
        public TripRequest {
            preferredCategories = Set.copyOf(preferredCategories);
            mustSeeIds = Set.copyOf(mustSeeIds);
            days = List.copyOf(days);
            if (mode == null) {
                mode = OptimizationMode.PRIORITY_FIRST;
            }
        }

        public TripRequest(
                City city,
                GeoPoint origin,
                int dayCount,
                Set<PlaceCategory> preferredCategories,
                int maxLegWalkMinutes,
                OptimizationMode mode,
                Set<String> mustSeeIds,
                List<DayWindow> days
        ) {
            this(city, origin, dayCount, preferredCategories, maxLegWalkMinutes, mode,
                    mustSeeIds, days, true, false, false);
        }

        public TripRequest(
                City city,
                GeoPoint origin,
                int dayCount,
                Set<PlaceCategory> preferredCategories,
                int maxLegWalkMinutes,
                OptimizationMode mode,
                Set<String> mustSeeIds,
                List<DayWindow> days,
                boolean includeBreaks,
                boolean rankingSpareHours
        ) {
            this(city, origin, dayCount, preferredCategories, maxLegWalkMinutes, mode,
                    mustSeeIds, days, includeBreaks, rankingSpareHours, false);
        }
    }

    public record DayWindow(
            LocalDate date,
            Instant startAt,
            Instant latestReturnAt,
            List<StopCandidate> candidates
    ) {
        public DayWindow {
            candidates = List.copyOf(candidates);
        }
    }
}

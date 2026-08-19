package com.cityroute.plan.solver;

import com.cityroute.place.domain.PlaceCategory;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Orienteering with time windows for a single pedestrian. Constraints never
 * change; {@link OptimizationMode} only reorders which feasible route wins.
 *
 * <p>n ≤ {@link #EXACT_LIMIT} is exhaustive DFS with mode-aware pruning.
 * Larger sets use greedy insertion plus 2-opt. Neither path talks to Spring.
 */
public final class ItinerarySolver {

    public static final int EXACT_LIMIT = 10;
    public static final int DEFAULT_MAX_LEG_WALK_MINUTES = 45;
    static final int DFS_NODE_BUDGET = 250_000;

    private final TravelTimeEstimator travel;

    public ItinerarySolver(TravelTimeEstimator travel) {
        this.travel = Objects.requireNonNull(travel);
    }

    public ItineraryPlan solve(PlanRequest request) {
        Objects.requireNonNull(request);
        if (!request.startAt().isBefore(request.latestReturnAt())) {
            throw new InfeasiblePlanException("Start must be before the latest return time");
        }

        DedupResult dedup = dedup(request.candidates());
        List<StopCandidate> unique = dedup.kept();
        List<SkippedStop> skipped = new ArrayList<>(dedup.duplicates());

        Route best = unique.size() <= EXACT_LIMIT
                ? searchExact(request, unique)
                : searchHeuristic(request, unique);

        Set<String> selected = best.selectedIds();
        for (StopCandidate candidate : unique) {
            if (!selected.contains(candidate.id())) {
                skipped.add(explainSkip(request, candidate, best));
            }
        }
        skipped.sort(Comparator.comparing(SkippedStop::name));

        return new ItineraryPlan(
                request.origin(),
                request.startAt(),
                request.latestReturnAt(),
                request.mode(),
                best.score(),
                best.walkMinutes(),
                best.stops(),
                skipped);
    }

    public static int scoreOf(StopCandidate candidate, PlanRequest request) {
        int match = request.preferredCategories().contains(candidate.category()) ? 5 : 0;
        return candidate.priority() * 10 + match + closingBonus(candidate, request.startAt());
    }

    private static int closingBonus(StopCandidate candidate, Instant startAt) {
        if (candidate.stay().toMinutes() < 60) {
            return 0;
        }
        int best = 0;
        for (TimeWindow window : candidate.windows()) {
            Instant lastStart = window.close().minus(candidate.stay());
            if (lastStart.isBefore(startAt)) {
                continue;
            }
            long slack = Duration.between(startAt, lastStart).toMinutes();
            if (slack <= 150) {
                best = Math.max(best, 12);
            }
        }
        return best;
    }

    private Route searchExact(PlanRequest request, List<StopCandidate> candidates) {
        int n = candidates.size();
        int[] scores = new int[n];
        int totalScore = 0;
        for (int i = 0; i < n; i++) {
            scores[i] = scoreOf(candidates.get(i), request);
            totalScore += scores[i];
        }
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            order.add(i);
        }
        order.sort(Comparator.comparingInt((Integer i) -> scores[i]).reversed());

        SearchState state = new SearchState();
        state.best = Route.empty();
        dfs(request, candidates, scores, totalScore, order, 0, request.origin(), request.startAt(),
                0, 0, 0, new ArrayList<>(), state);
        if (state.nodes >= DFS_NODE_BUDGET) {
            Route heuristic = searchHeuristic(request, candidates);
            if (request.mode().prefers(heuristic, state.best)) {
                return heuristic;
            }
        }
        return state.best;
    }

    private void dfs(PlanRequest request,
                     List<StopCandidate> candidates,
                     int[] scores,
                     int totalScore,
                     List<Integer> order,
                     int visited,
                     GeoPoint pos,
                     Instant now,
                     int score,
                     int walkMinutes,
                     int depth,
                     List<PlannedStop> path,
                     SearchState state) {
        if (state.nodes++ > DFS_NODE_BUDGET) {
            return;
        }
        considerFinish(request, pos, now, score, walkMinutes, path, state);

        int remainingStops = candidates.size() - Integer.bitCount(visited);
        if (request.mode() == OptimizationMode.PRIORITY_FIRST) {
            int remaining = totalScore;
            int bits = visited;
            while (bits != 0) {
                int i = Integer.numberOfTrailingZeros(bits);
                remaining -= scores[i];
                bits &= bits - 1;
            }
            if (score + remaining < state.best.score()) {
                return;
            }
        } else if (depth + remainingStops < state.best.stopCount()) {
            return;
        }

        for (int idx : order) {
            if ((visited & (1 << idx)) != 0) {
                continue;
            }
            StopCandidate candidate = candidates.get(idx);
            if (extraFillMeal(request, path, candidate)) {
                continue;
            }
            Leg leg = tryLeg(request, pos, now, candidate);
            if (leg == null) {
                continue;
            }
            path.add(leg.stop());
            dfs(request, candidates, scores, totalScore, order, visited | (1 << idx), candidate.point(),
                    leg.stop().departAt(), score + scores[idx], walkMinutes + leg.stop().walkMinutes(),
                    depth + 1, path, state);
            path.removeLast();
        }
    }

    private void considerFinish(PlanRequest request,
                                GeoPoint pos,
                                Instant now,
                                int score,
                                int walkMinutes,
                                List<PlannedStop> path,
                                SearchState state) {
        int home = path.isEmpty() ? 0 : travel.estimate(pos, request.origin()).minutes();
        if (!path.isEmpty() && home > legLimit(request, pos, request.origin())) {
            return;
        }
        Instant back = now.plus(Duration.ofMinutes(home));
        if (back.isAfter(request.latestReturnAt())) {
            return;
        }
        int wait = path.stream().mapToInt(PlannedStop::waitMinutes).sum();
        Route candidate = new Route(score, walkMinutes + (path.isEmpty() ? 0 : home), wait, List.copyOf(path));
        if (request.mode().prefers(candidate, state.best)) {
            state.best = candidate;
        }
    }

    private Route searchHeuristic(PlanRequest request, List<StopCandidate> candidates) {
        List<StopCandidate> ordered = new ArrayList<>();
        boolean improved = true;
        while (improved) {
            improved = false;
            Insertion best = null;
            for (StopCandidate candidate : candidates) {
                if (containsId(ordered, candidate.id())) {
                    continue;
                }
                for (int pos = 0; pos <= ordered.size(); pos++) {
                    List<StopCandidate> trial = new ArrayList<>(ordered);
                    trial.add(pos, candidate);
                    Route route = simulate(request, trial);
                    if (route == null) {
                        continue;
                    }
                    Insertion insertion = new Insertion(route, trial);
                    if (best == null || request.mode().prefers(insertion.route(), best.route())) {
                        best = insertion;
                    }
                }
            }
            Route current = ordered.isEmpty() ? Route.empty() : simulate(request, ordered);
            if (best != null && (ordered.isEmpty() || request.mode().prefers(best.route(), current))) {
                ordered = best.ordered();
                improved = true;
            }
        }

        Route current = simulate(request, ordered);
        if (current == null) {
            return Route.empty();
        }
        boolean swapped = true;
        while (swapped) {
            swapped = false;
            for (int i = 0; i < ordered.size(); i++) {
                for (int j = i + 1; j < ordered.size(); j++) {
                    List<StopCandidate> trial = new ArrayList<>(ordered);
                    reverse(trial, i, j);
                    Route route = simulate(request, trial);
                    if (route != null && request.mode().prefers(route, current)) {
                        ordered = trial;
                        current = route;
                        swapped = true;
                    }
                }
            }
        }
        return current;
    }

    private static void reverse(List<StopCandidate> list, int i, int j) {
        while (i < j) {
            StopCandidate tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
            i++;
            j--;
        }
    }

    private static boolean containsId(List<StopCandidate> ordered, String id) {
        for (StopCandidate candidate : ordered) {
            if (candidate.id().equals(id)) {
                return true;
            }
        }
        return false;
    }

    Route simulate(PlanRequest request, List<StopCandidate> ordered) {
        if (tooManyFillMeals(request, ordered)) {
            return null;
        }
        GeoPoint pos = request.origin();
        Instant now = request.startAt();
        int score = 0;
        int walk = 0;
        int wait = 0;
        List<PlannedStop> stops = new ArrayList<>();
        for (StopCandidate candidate : ordered) {
            Leg leg = tryLeg(request, pos, now, candidate);
            if (leg == null) {
                return null;
            }
            stops.add(leg.stop());
            score += scoreOf(candidate, request);
            walk += leg.stop().walkMinutes();
            wait += leg.stop().waitMinutes();
            pos = candidate.point();
            now = leg.stop().departAt();
        }
        int home = stops.isEmpty() ? 0 : travel.estimate(pos, request.origin()).minutes();
        if (!stops.isEmpty() && home > legLimit(request, pos, request.origin())) {
            return null;
        }
        Instant back = now.plus(Duration.ofMinutes(home));
        if (back.isAfter(request.latestReturnAt())) {
            return null;
        }
        return new Route(score, walk + home, wait, List.copyOf(stops));
    }

    private Leg tryLeg(PlanRequest request, GeoPoint from, Instant now, StopCandidate candidate) {
        TravelEstimate legTravel = travel.estimate(from, candidate.point());
        int walkMin = legTravel.minutes();
        if (walkMin > legLimit(request, from, candidate.point())) {
            return null;
        }
        Instant arrival = now.plus(Duration.ofMinutes(walkMin));
        Fit fit = earliestFit(candidate, arrival);
        if (fit == null) {
            return null;
        }
        int home = travel.estimate(candidate.point(), request.origin()).minutes();
        if (home > legLimit(request, candidate.point(), request.origin())) {
            return null;
        }
        if (fit.depart().plus(Duration.ofMinutes(home)).isAfter(request.latestReturnAt())) {
            return null;
        }
        IncludeReason reason = IncludeReason.CITY_RANKING;
        String detail = "Recommended from the city catalogue.";
        if (closingBonus(candidate, request.startAt()) > 0) {
            reason = IncludeReason.CLOSING_SOON;
            detail = "Closes early enough that it needs a slot before other stops.";
        }
        PlannedStop stop = new PlannedStop(
                candidate.id(),
                candidate.name(),
                candidate.point(),
                arrival,
                fit.depart(),
                walkMin,
                fit.waitMinutes(),
                (int) candidate.stay().toMinutes(),
                candidate.category(),
                legTravel.mode(),
                candidate.description(),
                reason,
                detail);
        return new Leg(stop);
    }

    static Fit earliestFit(StopCandidate candidate, Instant arrival) {
        Fit best = null;
        for (TimeWindow window : candidate.windows()) {
            Instant startVisit = arrival.isBefore(window.open()) ? window.open() : arrival;
            Instant depart = startVisit.plus(candidate.stay());
            if (!depart.isAfter(window.close())) {
                int wait = (int) Duration.between(arrival, startVisit).toMinutes();
                if (best == null || startVisit.isBefore(best.startVisit())) {
                    best = new Fit(startVisit, depart, wait);
                }
            }
        }
        return best;
    }

    private SkippedStop explainSkip(PlanRequest request, StopCandidate candidate, Route best) {
        int fromOrigin = travel.estimate(request.origin(), candidate.point()).minutes();
        boolean anyWindow = false;
        boolean stayFitsSomewhere = false;
        for (TimeWindow window : candidate.windows()) {
            if (window.close().isAfter(request.startAt()) && window.open().isBefore(request.latestReturnAt())) {
                anyWindow = true;
            }
            Instant arrive = request.startAt().plus(Duration.ofMinutes(fromOrigin));
            Instant startVisit = arrive.isBefore(window.open()) ? window.open() : arrive;
            Instant depart = startVisit.plus(candidate.stay());
            if (!depart.isAfter(window.close())) {
                stayFitsSomewhere = true;
            }
        }
        if (!anyWindow) {
            return skip(candidate, SkipReason.CLOSED,
                    "Not open in this day's start/return window. Check the event or opening hours on the map.");
        }
        if (fromOrigin > legLimit(request, request.origin(), candidate.point())) {
            return skip(candidate, SkipReason.TOO_FAR,
                    "Travel from the start would take " + fromOrigin + " minutes");
        }
        if (!stayFitsSomewhere) {
            return skip(candidate, SkipReason.STAY_PAST_CLOSE,
                    "The stay does not fit inside opening hours");
        }
        Leg alone = tryLeg(request, request.origin(), request.startAt(), candidate);
        if (alone == null) {
            return skip(candidate, SkipReason.CANNOT_RETURN,
                    "Visiting this stop would overshoot the latest return");
        }
        if (timedConflict(candidate, best)) {
            return skip(candidate, SkipReason.TIME_CONFLICT,
                    "Clashes with the times of the selected stops");
        }
        return skip(candidate, SkipReason.LOWER_PRIORITY, request.mode().skipDetail());
    }

    private static boolean extraFillMeal(PlanRequest request,
                                         List<PlannedStop> path,
                                         StopCandidate candidate) {
        if (!isMeal(candidate.category()) || request.lockedIds().contains(candidate.id())) {
            return false;
        }
        long fillMeals = path.stream()
                .filter(stop -> isMeal(stop.category()) && !request.lockedIds().contains(stop.candidateId()))
                .count();
        if (fillMeals >= 2) {
            return true;
        }
        return !path.isEmpty() && isMeal(path.getLast().category());
    }

    private static boolean tooManyFillMeals(PlanRequest request, List<StopCandidate> ordered) {
        int fillMeals = 0;
        StopCandidate previous = null;
        for (StopCandidate candidate : ordered) {
            if (!isMeal(candidate.category())) {
                previous = candidate;
                continue;
            }
            if (!request.lockedIds().contains(candidate.id())) {
                fillMeals++;
            }
            if (previous != null && isMeal(previous.category()) && !request.lockedIds().contains(candidate.id())) {
                return true;
            }
            previous = candidate;
        }
        return fillMeals > 2;
    }

    /**
     * Hotel / meeting-point commutes may be longer than a hop between sights.
     */
    static int legLimit(PlanRequest request, GeoPoint from, GeoPoint to) {
        if (from.equals(request.origin()) || to.equals(request.origin())) {
            return Math.max(request.maxLegWalkMinutes(), 120);
        }
        return request.maxLegWalkMinutes();
    }

    private static boolean isMeal(PlaceCategory category) {
        return category == PlaceCategory.CAFE || category == PlaceCategory.FOOD;
    }

    private static SkippedStop skip(StopCandidate candidate, SkipReason reason, String detail) {
        return new SkippedStop(candidate.id(), candidate.name(), reason, detail, candidate.category());
    }

    /**
     * A tight window (typical of a timed event) that overlaps a selected visit
     * is a clash, not merely a full day. All-day museums overlapping other
     * visits are {@link SkipReason#LOWER_PRIORITY} instead.
     */
    private static boolean timedConflict(StopCandidate extra, Route best) {
        for (TimeWindow window : extra.windows()) {
            long slack = Duration.between(window.open(), window.close()).minus(extra.stay()).toMinutes();
            if (slack > 30) {
                continue;
            }
            for (PlannedStop stop : best.stops()) {
                if (stop.arriveAt().isBefore(window.close()) && stop.departAt().isAfter(window.open())) {
                    return true;
                }
            }
        }
        return false;
    }

    private DedupResult dedup(List<StopCandidate> candidates) {
        Map<String, StopCandidate> bestByLocation = new HashMap<>();
        List<SkippedStop> duplicates = new ArrayList<>();
        for (StopCandidate candidate : candidates) {
            StopCandidate existing = bestByLocation.get(candidate.locationKey());
            if (existing == null) {
                bestByLocation.put(candidate.locationKey(), candidate);
                continue;
            }
            StopCandidate winner;
            StopCandidate loser;
            if (candidate.priority() > existing.priority()
                    || (candidate.priority() == existing.priority()
                    && candidate.stay().compareTo(existing.stay()) > 0)) {
                winner = candidate;
                loser = existing;
            } else {
                winner = existing;
                loser = candidate;
            }
            bestByLocation.put(candidate.locationKey(), winner);
            duplicates.add(new SkippedStop(loser.id(), loser.name(), SkipReason.DUPLICATE_LOCATION,
                    "Same location as " + winner.name(), loser.category()));
        }
        return new DedupResult(new ArrayList<>(bestByLocation.values()), duplicates);
    }

    private static int minutes(Duration duration) {
        return (int) duration.toMinutes();
    }

    record Fit(Instant startVisit, Instant depart, int waitMinutes) {
    }

    private record Leg(PlannedStop stop) {
    }

    private record Insertion(Route route, List<StopCandidate> ordered) {
    }

    private record DedupResult(List<StopCandidate> kept, List<SkippedStop> duplicates) {
    }

    private static final class SearchState {
        Route best = Route.empty();
        int nodes;
    }

    record Route(int score, int walkMinutes, int waitMinutes, List<PlannedStop> stops) {

        static Route empty() {
            return new Route(0, 0, 0, List.of());
        }

        int stopCount() {
            return stops.size();
        }

        Set<String> selectedIds() {
            return stops.stream().map(PlannedStop::candidateId).collect(Collectors.toSet());
        }
    }
}

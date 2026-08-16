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

    public static int scoreOf(StopCandidate candidate, Set<PlaceCategory> preferred) {
        int match = preferred.contains(candidate.category()) ? 5 : 0;
        return candidate.priority() * 10 + match;
    }

    private Route searchExact(PlanRequest request, List<StopCandidate> candidates) {
        int n = candidates.size();
        int[] scores = new int[n];
        int totalScore = 0;
        for (int i = 0; i < n; i++) {
            scores[i] = scoreOf(candidates.get(i), request.preferredCategories());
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
        int home = minutes(travel.between(pos, request.origin()));
        if (!path.isEmpty() && home > request.maxLegWalkMinutes()) {
            return;
        }
        Instant back = now.plus(Duration.ofMinutes(home));
        if (back.isAfter(request.latestReturnAt())) {
            return;
        }
        Route candidate = new Route(score, walkMinutes + (path.isEmpty() ? 0 : home), List.copyOf(path));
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
        GeoPoint pos = request.origin();
        Instant now = request.startAt();
        int score = 0;
        int walk = 0;
        List<PlannedStop> stops = new ArrayList<>();
        for (StopCandidate candidate : ordered) {
            Leg leg = tryLeg(request, pos, now, candidate);
            if (leg == null) {
                return null;
            }
            stops.add(leg.stop());
            score += scoreOf(candidate, request.preferredCategories());
            walk += leg.stop().walkMinutes();
            pos = candidate.point();
            now = leg.stop().departAt();
        }
        int home = stops.isEmpty() ? 0 : minutes(travel.between(pos, request.origin()));
        if (!stops.isEmpty() && home > request.maxLegWalkMinutes()) {
            return null;
        }
        Instant back = now.plus(Duration.ofMinutes(home));
        if (back.isAfter(request.latestReturnAt())) {
            return null;
        }
        return new Route(score, walk + home, List.copyOf(stops));
    }

    private Leg tryLeg(PlanRequest request, GeoPoint from, Instant now, StopCandidate candidate) {
        int walkMin = minutes(travel.between(from, candidate.point()));
        if (walkMin > request.maxLegWalkMinutes()) {
            return null;
        }
        Instant arrival = now.plus(Duration.ofMinutes(walkMin));
        Fit fit = earliestFit(candidate, arrival);
        if (fit == null) {
            return null;
        }
        int home = minutes(travel.between(candidate.point(), request.origin()));
        if (fit.depart().plus(Duration.ofMinutes(home)).isAfter(request.latestReturnAt())) {
            return null;
        }
        PlannedStop stop = new PlannedStop(
                candidate.id(),
                candidate.name(),
                candidate.point(),
                arrival,
                fit.depart(),
                walkMin,
                fit.waitMinutes(),
                (int) candidate.stay().toMinutes());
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
        int fromOrigin = minutes(travel.between(request.origin(), candidate.point()));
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
            return new SkippedStop(candidate.id(), candidate.name(), SkipReason.CLOSED,
                    "Not open during this day's window");
        }
        if (fromOrigin > request.maxLegWalkMinutes()) {
            return new SkippedStop(candidate.id(), candidate.name(), SkipReason.TOO_FAR,
                    "Walking from the start would take " + fromOrigin + " minutes");
        }
        if (!stayFitsSomewhere) {
            return new SkippedStop(candidate.id(), candidate.name(), SkipReason.STAY_PAST_CLOSE,
                    "The stay does not fit inside opening hours");
        }
        Leg alone = tryLeg(request, request.origin(), request.startAt(), candidate);
        if (alone == null) {
            return new SkippedStop(candidate.id(), candidate.name(), SkipReason.CANNOT_RETURN,
                    "Visiting this stop would overshoot the latest return");
        }
        if (timedConflict(candidate, best)) {
            return new SkippedStop(candidate.id(), candidate.name(), SkipReason.TIME_CONFLICT,
                    "Clashes with the times of the selected stops");
        }
        return new SkippedStop(candidate.id(), candidate.name(), SkipReason.LOWER_PRIORITY,
                request.mode().skipDetail());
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
                    "Same location as " + winner.name()));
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

    record Route(int score, int walkMinutes, List<PlannedStop> stops) {

        static Route empty() {
            return new Route(0, 0, List.of());
        }

        int stopCount() {
            return stops.size();
        }

        Set<String> selectedIds() {
            return stops.stream().map(PlannedStop::candidateId).collect(Collectors.toSet());
        }
    }
}

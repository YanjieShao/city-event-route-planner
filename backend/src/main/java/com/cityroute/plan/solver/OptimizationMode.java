package com.cityroute.plan.solver;

/**
 * Same search, different lexicographic objective. Empty is never preferred
 * when a feasible stop exists: even {@link #SHORTEST_DISTANCE} maximises
 * stop count first, otherwise the empty route (0 walk) would always win.
 */
public enum OptimizationMode {

    /**
     * Keep high-priority stops even if that means fewer of them.
     * Compare: score, then walking time.
     */
    PRIORITY_FIRST,

    /**
     * Pack the day, then prefer the geographically compact set.
     * Compare: stop count, then walking time, then score.
     */
    SHORTEST_DISTANCE,

    /**
     * Pack the day, then keep the higher-priority packing.
     * Compare: stop count, then score, then walking time.
     */
    MAXIMUM_ATTRACTIONS;

    public boolean prefers(ItinerarySolver.Route candidate, ItinerarySolver.Route incumbent) {
        if (incumbent == null) {
            return true;
        }
        int count = Integer.compare(candidate.stopCount(), incumbent.stopCount());
        int score = Integer.compare(candidate.score(), incumbent.score());
        int shorterWalk = Integer.compare(incumbent.walkMinutes(), candidate.walkMinutes());
        int lessWait = Integer.compare(incumbent.waitMinutes(), candidate.waitMinutes());
        return switch (this) {
            case PRIORITY_FIRST -> score != 0 ? score > 0
                    : (shorterWalk != 0 ? shorterWalk > 0 : lessWait > 0);
            case MAXIMUM_ATTRACTIONS -> count != 0 ? count > 0
                    : (score != 0 ? score > 0 : (shorterWalk != 0 ? shorterWalk > 0 : lessWait > 0));
            case SHORTEST_DISTANCE -> count != 0 ? count > 0
                    : (shorterWalk != 0 ? shorterWalk > 0 : (score != 0 ? score > 0 : lessWait > 0));
        };
    }

    public String skipDetail() {
        return switch (this) {
            case PRIORITY_FIRST -> "Left out so higher-priority stops could fit";
            case MAXIMUM_ATTRACTIONS -> "Left out so more stops could fit";
            case SHORTEST_DISTANCE -> "Left out of the tighter walking loop";
        };
    }

    public String label() {
        return switch (this) {
            case PRIORITY_FIRST -> "priority-first";
            case MAXIMUM_ATTRACTIONS -> "maximum-attractions";
            case SHORTEST_DISTANCE -> "shortest-distance";
        };
    }
}

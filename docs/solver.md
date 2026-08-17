# Solver

`ItinerarySolver` is a plain Java class. It receives `startAt` and a
`TravelTimeEstimator`; it never reads `LocalDateTime.now()`.

Walking time is Haversine × 4.5 km/h (`WalkingHaversineEstimator`). That is
a straight-line stand-in. Streets are not straight; the port is where an
OSRM client would go later. A leg over `maxLegWalkMinutes` (default 45) is
`TOO_FAR`. The last stop must still walk home before `latestReturnAt`.

You may wait at the door until opening. The stay must finish before close.

## Objectives

Constraints never change. `OptimizationMode` only decides which feasible
route wins. Empty is never preferred when a stop is feasible — otherwise
shortest-distance would always return nothing.

| Mode | Compare order |
| --- | --- |
| `PRIORITY_FIRST` (default) | score, then walking time |
| `MAXIMUM_ATTRACTIONS` | stop count, then score, then walking time |
| `SHORTEST_DISTANCE` | stop count, then walking time, then score |

Score = `priority * 10`, plus 5 if the category matches a preference.
Walking includes the return to the origin.

Same `locationKey` is deduped; the higher priority stays, the other is
`DUPLICATE_LOCATION`.

## Search

- n ≤ 10: pruned DFS (`PRIORITY_FIRST` prunes on remaining score; the
  packing modes prune on remaining stop count). A node budget falls back
  to the heuristic.
- n > 10: greedy insertion under the current mode, then 2-opt.

`ItinerarySolverTest` includes a fixture where two 90-minute museums beat
four 30-minute parks under priority-first and lose under the packing modes.

## Skip reasons

`CLOSED` · `STAY_PAST_CLOSE` · `TOO_FAR` · `CANNOT_RETURN` ·
`TIME_CONFLICT` · `LOWER_PRIORITY` · `DUPLICATE_LOCATION`

Stay defaults (the user can override per stop): Landmark/Park 45 min,
Museum/Gallery 90, Exhibition 60, Cafe/Food 30, Pub 45. Events use the
occurrence length.

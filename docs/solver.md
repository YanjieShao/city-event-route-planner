# Solver

`ItinerarySolver` is a plain Java class. It receives `startAt` and a
`TravelTimeEstimator`; it never reads `LocalDateTime.now()`. One call
plans **one day**.

This is **orienteering with time windows** (select a subset, then order
it), not a classical VRPTW that must visit every customer. Distance,
opening hours, event clocks, stay duration, and priority all constrain
feasibility. `OptimizationMode` only ranks feasible days.

`MultiDayPlanner` is also a plain Java class. It splits a stay of 1–5 days:

1. The visit list (`mustSeeIds`) is packed first. Geographic buckets cut
   on the largest gaps (latitude or longitude, whichever spans more), so
   Docklands stays with Docklands and a north-shore wharf is not paired
   with a south-bank courtyard. A must-see that does not fit is carried
   to a later day. An empty visit list splits the city's sights the same
   way. A lighter day is a smaller cluster, not leftover filler dumped on
   day 1.
2. A second pass fills leftover hours. Unpicked café / food stops are
   capped at **two per day**, must sit within about 1.25 km of that day's
   cluster, and are not placed back-to-back. A famous café across town is
   skipped unless it is on the visit list. `frontLoadFill` (optional) puts
   leftover fill on the earliest day that is still near; the default is
   even-by-area (nearest centroid). Must-sees always split geographically.
3. `candidateIds`, when set, still restricts the pool (plus nearby breaks
   if requested). Empty `candidateIds` uses the whole city catalogue so
   leftover hours can add stops that were not on the visit list.

Each day still has to return home before that day’s `latestReturnAt`.

Travel time is `MixedTransitEstimator`: a hop of 18 minutes or less stays
on foot (Haversine × 4.5 km/h). Longer hops become an estimated
Luas / tram / city-bus ride (faster Haversine + a short wait). Streets
are not straight; the port is where an OSRM or GTFS client would go later.
A hop **between sights** over `maxLegWalkMinutes` (default 45) is `TOO_FAR`.
The commute **from or back to the origin** (hotel or city meeting point,
chosen in Plan **Leave from** by typing a name — not by clicking the map)
may be up to 120 minutes so a stay outside the core still plans. The last
stop must still get home before `latestReturnAt`.

`waitMinutes` is idle **at the door after that hop**. If the hotel is 90
minutes away and the first sight opens 108 minutes after you leave, wait
is 18 minutes — not 108. The UI says leave those 18 minutes later. Wait
is not Disney-style queue time and is not included in `stayMinutes`.

A long stay that would barely finish before close is pulled forward
(`CLOSING_SOON`) only among already-chosen or leftover-fill candidates;
it does not justify a city-wide zigzag.

Preferred leftover categories are applied on the second pass. They do
not drop a stop from the visit list.

## Objectives

Constraints never change. `OptimizationMode` only decides which feasible
route wins. Empty is never preferred when a stop is feasible — otherwise
shortest-distance would always return nothing. With only the visit list
pinned, the three modes often produce the same days; leftover sights are
where they diverge.

| Mode | Compare order |
| --- | --- |
| `PRIORITY_FIRST` (default) | score, then travel time, then wait |
| `MAXIMUM_ATTRACTIONS` | stop count, then score, then travel time |
| `SHORTEST_DISTANCE` | stop count, then travel time, then score |

Score = `priority * 10`, plus 5 if the category matches a preference,
plus a closing-soon bonus when that applies.
Travel includes the return to the origin.

Same `locationKey` is deduped; the higher priority stays, the other is
`DUPLICATE_LOCATION`.

## Search

- n ≤ 10: pruned DFS (`PRIORITY_FIRST` prunes on remaining score; the
  packing modes prune on remaining stop count). A node budget falls back
  to the heuristic.
- n > 10: greedy insertion under the current mode, then 2-opt.

`ItinerarySolverTest` includes a fixture where two 90-minute museums beat
four 30-minute parks under priority-first and lose under the packing modes.
`MultiDayPlannerTest` covers a three-day split, east/west and north/south
gap clustering, and a cap of two fill meals. Solver unit tests inject
`WalkingHaversineEstimator` so the TOO_FAR fixtures stay stable; the
running app uses mixed transit. A hotel-commute fixture uses a 90-minute
fixed hop so door wait shrinks by the travel time.

## Skip reasons

`CLOSED` · `STAY_PAST_CLOSE` · `TOO_FAR` · `CANNOT_RETURN` ·
`TIME_CONFLICT` · `LOWER_PRIORITY` · `DUPLICATE_LOCATION`

Stay defaults (the user can override per stop): Landmark/Park 45 min,
Museum/Gallery 90, Exhibition 60, Cafe/Food 30, Pub 45. Events use the
occurrence length.

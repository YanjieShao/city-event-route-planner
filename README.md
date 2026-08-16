# City Event Route Planner

A Dublin walking-day planner. It is not a shortest-path demo. Given a start
time, a latest return, and a bag of museums, parks, and timed events, it
**picks a subset** and **orders them** so opening hours, stay time, and the
walk home still fit. The search is the same orienteering problem with time
windows; you switch only the objective.

That is the interview story. Ireland interviewers can open the map, recognise
Trinity and the Guinness Storehouse, and see a skip reason such as "Howth is
too far to walk from Grafton Street". Switch **Priority first**, **Shortest
distance**, and **Maximum attractions** on the same candidate set to get
three different feasible days.

This is the map-based counterpart to [Fair Ticketing Platform](../fair-ticketing-platform):
that project is concurrency and fairness; this one is constraints and
explainable search.

## What "optimal" means here

Constraints never change. `OptimizationMode` only reorders which feasible
route wins. Each comparison is lexicographic, and the empty route never wins
when a stop is feasible (otherwise shortest-distance would always return
nothing).

| Mode | Tie-break order |
| --- | --- |
| `PRIORITY_FIRST` (default) | score, then walking time |
| `MAXIMUM_ATTRACTIONS` | stop count, then score, then walking time |
| `SHORTEST_DISTANCE` | stop count, then walking time, then score |

Score = `priority * 10` + 5 when the category matches a preference. Walking
includes the walk back to the start. Every dropped stop carries a reason:
`CLOSED`, `STAY_PAST_CLOSE`, `TOO_FAR`, `CANNOT_RETURN`, `TIME_CONFLICT`,
`LOWER_PRIORITY`, or `DUPLICATE_LOCATION`.

The solver is a plain Java class. Spring only loads catalog rows and returns
JSON. n ≤ 10 is pruned DFS; larger sets use greedy insertion plus 2-opt.
`ItinerarySolverTest` has a fixture where two 90-minute museums beat four
30-minute parks under priority-first, and lose under the packing modes.

Walking time is Haversine × 4.5 km/h. Streets are not straight; the
`TravelTimeEstimator` port is where an OSRM client would go later.

## Disruption alerts (not live transit)

The walking day is still planned offline. A separate matcher watches saved
itineraries against seeded incidents: weather, road closures, and a Luas
stoppage. If a stop's area overlaps, the user gets an inbox row and a
**mock SMS** (logged, never Twilio). Copy is built from extra walk minutes
and stop names; the LLM only rephrases when `OPENAI_API_KEY` is set.

This is the "user is not looking at the map" path the brief asked for, without
pretending we have real Dublin Bus or Met Éireann feeds.

## Quickstart

Java 21, Node 22+, Colima (or any Docker engine). Maven must run on 21:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
export DOCKER_HOST="unix://$HOME/.colima/default/docker.sock"
export TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock

cd city-event-route-planner
docker compose up -d
cd backend && ./mvnw spring-boot:run
```

In another terminal:

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. MySQL is on **3307** so it does not collide with
Fair Ticketing on 3306. `docker compose up --build` also starts the API image
on 8080 if you do not want to run Maven locally.

Demo account: `walker@cityroute.local` / `password123`. You can generate a
plan without signing in; saving requires an account.

## Demo path (about 30 seconds)

1. Explore: filter Temple Bar / free / open today. Click markers.
2. Plan a day: start 09:00, return 18:00, prefer Museums, generate.
3. Switch to Maximum attractions and generate again; the map should pack more
   short stops. Switch to Shortest distance for a tighter loop.
4. Read the timeline and the skip list (Howth, Phoenix Park, clashing events).
5. Sign in and save. Open Alerts: a seeded Temple Bar closure / Luas stop /
   rain incident should have written a mock SMS (numbers from the matcher,
   wording from the template or LLM).

## Stack

- Java 21, Spring Boot 4.1, MySQL 8.4, Flyway (`spring-boot-flyway` is
  required on Boot 4; `flyway-core` alone does nothing)
- JWT via Spring Authorization `oauth2-resource-server` / Nimbus (not jjwt)
- React 19, Vite, TypeScript, TanStack Query, Leaflet
- Tests: JUnit 5 + AssertJ on the solver and disruption matcher, Testcontainers
  MySQL for API tests, Vitest on skip reasons and alert labels
- JaCoCo gate 90% line coverage on `plan.solver` + `notification.impact`
  (unit tests; Spring controllers are covered by ITs, not the percentage)
- CI: GitHub Actions `./mvnw verify` + `npm test`. This repo also has a
  `Jenkinsfile` (backend tests, frontend tests, Docker image) so one of the
  four projects uses Jenkins as requested.

OSM Overpass and the LLM explainer are behind flags and **off the solve
path**. Tests never enable them. `cityroute.osm.enabled=true` imports extra
POIs; a blank `OPENAI_API_KEY` keeps the template briefing.

## Layout

```
backend/   Spring modular monolith (com.cityroute.*)
frontend/  Vite app; API calls live in src/api/
docs/      architecture notes
```

## Non-goals

Real tickets, Google Maps, driving, live transit APIs, multi-day trips, Kafka,
SpotBugs, real SMS. Cloud deploy is last (image is ready; AWS/Azure later).

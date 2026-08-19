# City Event Route Planner

A trip planner for four curated cities: **Dublin**, **Amsterdam**,
**Prague**, and **Kyoto**. You say how many days you have (1–5), when you
leave each morning, **from which stay** (type a hotel or address and pick
it from the list — or keep the city meeting point), and when you must be back there. Pin
must-sees if you have them. The planner assigns those first across the
days, then fills leftover hours — including up to two nearby cafés — and mixes **walking**
with **estimated public transport** (Luas / tram / city bus). Starting
later can put lunch first; a sight that closes early can be pulled forward.

This is not shortest-path. The same candidates can produce three different
feasible stays:

- **Priority first** — keep high-priority stops even if that means fewer of them
- **Maximum attractions** — fit as many stops as the hours allow
- **Shortest distance** — pack the days, then keep the tightest loops

Each stop on the day says *why it is there* (you picked it, city ranking,
leftover hours, a meal break). Other catalogue places that did not fit are
folded away, not the main copy. Save a stay and **Alerts** can fire a mock
SMS if seeded street works, rain, or a transit stoppage hits that route —
including a Luas/tram/bus leg, not only walking through the incident area.

## Run it

Need Java 21, Node 22+, and Docker (Colima is fine). Maven must use 21:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
docker compose up -d
cd backend && ./mvnw spring-boot:run
```

```bash
cd frontend && npm install && npm run dev
```

Open http://localhost:5173. The UI proxies `/api` to port 8080. MySQL is
mapped to **3307**.

| | |
| --- | --- |
| Demo login | `walker@cityroute.local` / `password123` |
| Guest | Can generate a plan |
| Signed in | Can save a trip and see alerts |

To run the API and UI as images instead of Maven + Vite:
`docker compose -f docker-compose.yml -f docker-compose.app.yml up --build`.
Open http://localhost. Do not also run `./mvnw spring-boot:run` — both bind
8080. Cloud VM steps: [docs/deploy.md](docs/deploy.md).

## Walk through

1. Pick a city in the header (Dublin / Amsterdam / Prague / Kyoto).
2. **Explore** — the visit list is at the top and stays if you leave the
   page. Filter, open a marker for the intro, add places, then **Plan a
   route for these**.
3. **Plan** — same list (or leave it empty for an automatic split), set
   1–5 days, the morning leave time, and **Leave from** (type a hotel name
   such as Hotel Paris Prague, or pick the meeting point; you can change
   it later). Choose leftover
   packing and whether extras should stay even-by-area, then generate.
4. Switch **Fit more stops** or **Shorter hops**, generate again.
5. Read the day tabs. Each hop names the previous point (or the hotel).
   Wait is leftover time at the door after that hop.
6. Sign in, save, open **Trips** and **Alerts**. Alerts are city notices
   with trip links when a saved stay is hit; sent mock SMS stays if you
   delete the trip.

## More detail

| | |
| --- | --- |
| [docs/](docs/README.md) | Solver, alerts, env, tests, HTTP, deploy |
| [backend/](backend/README.md) | Spring Boot API |
| [frontend/](frontend/README.md) | Vite + React map UI |

v1 is four cities, 1–5 days, estimated walk + transit (no GTFS), no real
tickets, Google Maps, driving, live feeds, or real SMS.

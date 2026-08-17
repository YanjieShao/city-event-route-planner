# City Event Route Planner

A one-day walking planner for Dublin. You set when you leave and when you
must be back, optionally pick a category (museums, parks, pubs, events),
and the app builds a route that still fits opening hours, stay time, and
the walk home.

This is not shortest-path. The same candidates can produce three different
feasible days:

- **Priority first** — keep high-priority stops even if that means fewer of them
- **Maximum attractions** — fit as many stops as the day allows
- **Shortest distance** — pack the day, then keep the tightest walking loop

Anything left out has a reason (closed, too far, would miss the return,
lower priority, and so on). Save a day and **Alerts** can fire a mock SMS
if seeded street works, rain, or a Luas stoppage hits that route.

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
| Signed in | Can save a day and see alerts |

To run the API as an image instead of Maven:
`docker compose --profile api up --build`. Do not also run
`./mvnw spring-boot:run` — both bind 8080.

## Walk through

1. **Explore** — filter Temple Bar / free / open today. Click markers.
2. **Plan a day** — 09:00–18:00, prefer Museums, generate.
3. Switch **Maximum attractions**, then **Shortest distance**, generate again.
4. Read the timeline and the skip list.
5. Sign in, save, open **Alerts**.

## More detail

| | |
| --- | --- |
| [docs/](docs/README.md) | Solver, alerts, env, tests, HTTP |
| [backend/](backend/README.md) | Spring Boot API |
| [frontend/](frontend/README.md) | Vite + React map UI |

v1 is Dublin, one day, walking. No real tickets, Google Maps, driving,
live transit, or real SMS.

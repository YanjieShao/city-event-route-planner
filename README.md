# City Event Route Planner

Plan a walking day in Dublin. You pick a start time, a latest return, and
the places you care about. The app chooses a subset that still fits opening
hours, stay time, and the walk home — then draws the day on a map.

It is not a shortest-path toy. The same search can prefer must-see stops,
pack more attractions, or keep the loop short. Skipped places always say
why (closed, too far, would miss the return, and so on).

Save a day and the inbox can warn you if seeded street works, rain, or a
Luas stoppage hits that route. Those alerts are mock SMS, not live transit.

## Run it

Java 21, Node 22+, and a Docker engine (Colima is fine). Maven must use 21:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
docker compose up -d
cd backend && ./mvnw spring-boot:run
```

```bash
cd frontend && npm install && npm run dev
```

Open http://localhost:5173. The UI proxies `/api` to port 8080. MySQL is on
**3307** so it can sit next to another project on 3306.

Demo login: `walker@cityroute.local` / `password123`. Planning works without
an account; saving and alerts need one.

To run the API as an image instead of Maven: `docker compose --profile api up --build`.
Do not also start `./mvnw spring-boot:run` — both bind 8080.

Ports, env vars, and Colima notes: [docs/configuration.md](docs/configuration.md).

## Walk through

1. Explore: filter Temple Bar / free / open today. Click markers.
2. Plan a day: 09:00–18:00, prefer Museums, generate.
3. Switch **Maximum attractions** and **Shortest distance** on the same list.
4. Read the timeline and the skip list.
5. Sign in, save, open **Alerts**.

## In this repo

| Path | What it is |
| --- | --- |
| [docs/](docs/README.md) | Solver, alerts, configuration, tests, HTTP |
| [backend/](backend/README.md) | Spring Boot API |
| [frontend/](frontend/README.md) | Vite + React map UI |

Not in v1: real tickets, Google Maps, driving, live bus/weather feeds, real
SMS, multi-day trips.

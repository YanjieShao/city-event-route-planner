# Deploy

This project can go to a cloud VM on its own. Do not wait for other side
projects to exist.

## Two ways to run

**Laptop / demo with hot reload:** Compose for MySQL only, then
`./mvnw spring-boot:run` and `npm run dev`. The UI is http://localhost:5173
and Vite proxies `/api` to :8080. That is the [root README](../README.md)
quickstart.

**Application images:** the root `Dockerfile` (Temurin 21 API) and
`frontend/Dockerfile` (Node 22 build, nginx 1.27). The UI is on port 80 and
proxies `/api/` to the API container. CORS does not matter for that path.

```bash
cp .env.example .env   # set a private CR_JWT_SECRET
docker compose -f docker-compose.yml -f docker-compose.app.yml up --build
```

Open http://localhost. The first start writes city catalogues when the
tables are empty. Later starts skip seeding. Leave-from hotels come from the
seeded named list; extra Nominatim hits need outbound HTTPS
(`CR_GEOCODE_ENABLED=true`).

`docker-compose.app.yml` points JDBC at the Compose `mysql` service and sets
`CR_CORS_ORIGINS` to `http://localhost` for the nginx UI on port 80.

## Images on GitHub

GitHub Actions builds both images on every PR. A push to `main` publishes:

- `ghcr.io/<you>/city-event-route-planner-api:latest`
- `ghcr.io/<you>/city-event-route-planner-web:latest`

`<you>` is the GitHub owner in **lowercase**. Make the packages public, or
`docker login ghcr.io` on the VM.

To run published images instead of building on the VM, pull and retag:

```bash
docker pull ghcr.io/<you>/city-event-route-planner-api:latest
docker pull ghcr.io/<you>/city-event-route-planner-web:latest
docker tag ghcr.io/<you>/city-event-route-planner-api:latest city-event-route-planner:local
docker tag ghcr.io/<you>/city-event-route-planner-web:latest city-event-route-web:local
docker compose -f docker-compose.yml -f docker-compose.app.yml up -d
```

## Cloud VM (AWS Lightsail, EC2, or Azure)

1. Open ports 80 (and 22 for SSH).
2. Install Docker and the Compose plugin.
3. Copy this repository, or pull/retag the GHCR images as above.
4. Put a production `CR_JWT_SECRET` in `.env`. If the browser will call
   `:8080` directly, set `CR_CORS_ORIGINS` to that public origin.
5. Run the same Compose overlay command.

A managed MySQL plus two container apps is a later hardening step, not
required to show that the images run off your laptop.

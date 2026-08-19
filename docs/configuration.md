# Configuration

Copy [.env.example](../.env.example) if you want a local file. The API also
reads the process environment. Demo secrets in Compose and
`application.yml` are for this machine only.

## Ports

| What | Where |
| --- | --- |
| Vite UI | http://localhost:5173 (proxies `/api` → 8080) |
| nginx UI (images) | http://localhost (proxies `/api` → API container) |
| API | http://localhost:8080 |
| MySQL | localhost **3307** → container 3306 |

## Compose

```bash
docker compose up -d                         # MySQL only
docker compose -f docker-compose.yml -f docker-compose.app.yml up --build
# MySQL + API image + nginx UI on :80
```

The overlay is how a cloud VM runs the app. Laptop demos can keep using
MySQL from Compose and Maven / Vite from the [README](../README.md).

On Colima, Testcontainers needs both of these (the second is for Ryuk):

```bash
export DOCKER_HOST="unix://$HOME/.colima/default/docker.sock"
export TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock
```

If Maven is not on Java 21:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
```

## Environment

| Variable | Default | Meaning |
| --- | --- | --- |
| `CR_JWT_SECRET` | dev string in `application.yml` | HMAC secret, ≥ 32 bytes |
| `CR_CORS_ORIGINS` | `http://localhost:5173` | Allowed browser origins |
| `CR_SEED_ENABLED` | `true` | Write city catalogs + incidents when that city’s tables are empty |
| `CR_OSM_ENABLED` | `false` | Call Overpass and insert extra POIs |
| `CR_OVERPASS_URL` | `https://overpass-api.de/api/interpreter` | Overpass endpoint |
| `CR_GEOCODE_ENABLED` | `true` | Extra Nominatim hotel/address hits on `GET /api/stays` after two typed characters. Seeded named hotels are always returned |
| `CR_NOMINATIM_URL` | `https://nominatim.openstreetmap.org/search` | Nominatim search endpoint |
| `OPENAI_API_KEY` | empty | Blank → template copy for briefings and SMS |
| `CR_LLM_BASE_URL` | `https://api.openai.com/v1` | Chat completions host |
| `CR_LLM_MODEL` | `gpt-4o-mini` | Model id |
| `SPRING_DATASOURCE_*` | localhost:3307 / `cityroute` | Set by the `api` Compose service to `mysql:3306` |

Integration tests force `cityroute.seed.enabled=false`, OSM off, geocode
off, and a blank LLM key via `@TestPropertySource`. Do not rely on a
clean shell. Unit tests parse Nominatim JSON fixtures; they do not call
the live search API.

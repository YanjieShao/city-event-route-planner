# Architecture

```
catalog search ──► candidates
prefs + mode   ──► ItinerarySolver (pure Java)
                     ├─ planned stops (arrive / wait / leave / walk)
                     └─ skipped[] with a reason
                 ──► Leaflet map + timeline
                 ──► save (JWT) ──► DisruptionMatcher ──► inbox + mock SMS
```

`com.cityroute` is a modular monolith. Spring loads catalog rows and returns
JSON. The solver and the disruption matcher do not depend on Spring.

| Package | Role |
| --- | --- |
| `common` | `Clock`, `{code, message, timestamp}` errors |
| `auth` | Register / login / JWT (Nimbus, not jjwt) |
| `place` | Dublin seed; `PoiCatalog` port for OSM Overpass |
| `search` | Keyword / category / area / free / open-today, sort, page. The seed set is small, so filtering runs in memory |
| `plan` | `ItinerarySolver`, `OptimizationMode`, Haversine walker, template/LLM explainer |
| `itinerary` | Persist a generated day as `SAVED` (the `DRAFT` enum value is unused). Delete is allowed |
| `notification` | Seeded incidents, matcher, inbox, `SmsGateway` |

Time is stored UTC and shown as `Europe/Dublin`. Default origin is Grafton
Street `(53.3420, -6.2597)`. Ticket prices in the catalog are euro.

Overpass (`cityroute.osm.enabled`) and the LLM (`OPENAI_API_KEY`) are off
the solve path. Tests never turn them on. A blank API key keeps template
copy for both the itinerary briefing and disruption SMS.

Solver rules: [solver.md](solver.md). Alerts: [alerts.md](alerts.md).
HTTP: [api.md](api.md).

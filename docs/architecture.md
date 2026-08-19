# Architecture

```
city + days + must-sees ──► MultiDayPlanner (pure Java)
                              ├─ GeoClusterer splits the stay
                              └─ ItinerarySolver per day
                                   ├─ planned stops (arrive / wait / leave / walk or transit)
                                   └─ skipped[] with a reason + category
                           ──► Leaflet map (left) + day tabs (right)
                           ──► save (JWT) ──► DisruptionMatcher ──► inbox + mock SMS
```

`com.cityroute` is a modular monolith. Spring loads catalog rows and returns
JSON. The solver, the multi-day planner, and the disruption matcher do not
depend on Spring.

| Package | Role |
| --- | --- |
| `common` | `Clock`, `{code, message, timestamp}` errors |
| `auth` | Register / login / JWT (Nimbus, not jjwt) |
| `place` | Four-city seed; `City` enum; `PoiCatalog` port for OSM Overpass; `StayGeocoder` (seeded named hotels, optional Nominatim) |
| `search` | Keyword / category / area / free / open-today, sort, page, `?city=` |
| `plan` | `ItinerarySolver`, `MultiDayPlanner`, `OptimizationMode`, mixed walk/transit estimator |
| `itinerary` | Persist a generated stay as `SAVED` (the `DRAFT` enum value is unused). Delete is allowed |
| `notification` | Seeded incidents per city, matcher, inbox, `SmsGateway` |

Time is stored UTC and shown in that city’s timezone (Dublin, Amsterdam,
Prague, Kyoto — Kyoto uses `Asia/Tokyo`). Each city has its own default
meeting point (Grafton Street, Dam Square, Old Town Square, Kawaramachi).
Plan **Leave from** is a typeahead for that meeting point or a named hotel
(seeded list per city; Nominatim can add extra addresses when enabled).
Catalogue sights are not stays. The map only draws the chosen star; it is
not how you pick the origin. Catalog prices use the city’s
currency (`EUR` / `CZK` / `JPY`); the column is still `admission_eur`.

Overpass (`cityroute.osm.enabled`) and Nominatim (`cityroute.geocode.enabled`)
and the LLM (`OPENAI_API_KEY`) are off the solve path. Tests never turn
Overpass or Nominatim on. A blank API key keeps template
copy for disruption SMS. The plan response explanation is a short numeric
summary, not a wall of skip lines.

Solver rules: [solver.md](solver.md). Alerts: [alerts.md](alerts.md).
HTTP: [api.md](api.md).

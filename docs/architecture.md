# Architecture

```
search ──► catalog items
prefs + mode ──► ItinerarySolver (pure Java)
             ├─ planned stops (arrive / wait / leave / walk)
             └─ skipped[] with reasons
         ──► Leaflet map + timeline
         ──► optional save (JWT)
         ──► DisruptionMatcher → mock SMS + inbox
```

Packages:

- `common` — clock, `{code,message,timestamp}` errors
- `auth` — register / login / JWT
- `place` — Dublin seed, OSM port (`PoiCatalog`)
- `search` — filter / sort / page over ~50 seed rows in memory (honest for
  this catalog; SQL would replace it if the set grew)
- `plan` — `ItinerarySolver`, `OptimizationMode`, Haversine walker, template/LLM explainer
- `itinerary` — `DRAFT → SAVED` (delete is allowed)

Time is stored UTC and shown in `Europe/Dublin`. Default origin is Grafton
Street (53.3420, -6.2597).

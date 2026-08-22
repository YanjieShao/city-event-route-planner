# Frontend

Vite + React 19 + TypeScript. Leaflet draws the map. HTTP lives in
`src/api/`; pages do not call `fetch` themselves.

```bash
npm install
npm run dev      # http://localhost:5173, proxies /api → :8080
npm test -- --coverage
npm run lint
npm run build
```

| Route | Page |
| --- | --- |
| `/` | Explore / search |
| `/plan` | Multi-day stay: **Leave from** named hotels + meeting point, must-sees, leftover hours, map left / itinerary right |
| `/saved`, `/saved/:id` | Saved trips (signed in) |
| `/alerts` | Disruption inbox (signed in) |
| `/login`, `/register` | Auth |

The API must already be running. How to start it is in the root
[README](../README.md). Coverage gate: `src/api` and `src/auth`, 95% lines
(same shape as the ticketing and procurement apps). A cloud VM serves this
build from nginx: [docs/deploy.md](../docs/deploy.md).

# Frontend

Vite + React 19 + TypeScript. Leaflet draws the map. HTTP lives in
`src/api/`; pages do not call `fetch` themselves.

```bash
npm install
npm run dev      # http://localhost:5173, proxies /api → :8080
npm test
npm run lint
npm run build
```

| Route | Page |
| --- | --- |
| `/` | Explore / search |
| `/plan` | Generate a day, switch optimisation mode |
| `/saved`, `/saved/:id` | Saved itineraries (signed in) |
| `/alerts` | Disruption inbox (signed in) |
| `/login`, `/register` | Auth |

The backend must already be running. How to start it is in the root
[README](../README.md).

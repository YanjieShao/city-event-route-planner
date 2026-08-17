# HTTP

Errors are `{code, message, timestamp}`. `code` is what the client
branches on. Auth failures from the filter use the same shape.

Anonymous: `POST /api/auth/register`, `POST /api/auth/login`,
`GET /api/catalog`, `POST /api/plans`. Everything else needs
`Authorization: Bearer`.

| Method | Path | Notes |
| --- | --- | --- |
| POST | `/api/auth/register` | Returns an access token |
| POST | `/api/auth/login` | Same |
| GET | `/api/catalog` | Query: `q`, `category`, `area`, `free`, `openOn`, `sort` (`name` / `stay` / `price` / `priority`), `page`, `size` |
| POST | `/api/plans` | Body includes `startAt`, `latestReturnAt`, optional `candidateIds`, `preferredCategories`, `mode` |
| GET | `/api/itineraries` | Current user's saved days |
| GET | `/api/itineraries/{id}` | Detail + skips |
| POST | `/api/itineraries` | `{title, plan}` — plan shape matches `/api/plans` |
| DELETE | `/api/itineraries/{id}` | |
| GET | `/api/notifications` | Newest first |
| GET | `/api/notifications/unread-count` | `{unread}` |
| POST | `/api/notifications/{id}/read` | |

`POST /api/plans` with `start >= latestReturn` is **409**
`ITINERARY_INFEASIBLE`. An empty but feasible day (every candidate
skipped) is **200** with skip reasons. Unknown catalog ids are **404**
`CATALOG_ITEM_NOT_FOUND`.

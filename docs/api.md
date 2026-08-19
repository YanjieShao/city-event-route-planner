# HTTP

Errors are `{code, message, timestamp}`. `code` is what the client
branches on. Auth failures from the filter use the same shape.

Anonymous: `POST /api/auth/register`, `POST /api/auth/login`,
`GET /api/catalog`, `GET /api/cities`, `GET /api/disruptions`,
`GET /api/stays`, `POST /api/plans`. Everything else
needs `Authorization: Bearer`.

| Method | Path | Notes |
| --- | --- | --- |
| POST | `/api/auth/register` | Returns an access token |
| POST | `/api/auth/login` | Same |
| GET | `/api/cities` | Dublin, Amsterdam, Prague, Kyoto (origin, timezone, currency, transit name) |
| GET | `/api/disruptions` | Query `city`. Seeded notices (no login). Signed-in callers also get `affectedTrips` for saved stays that the matcher hits |
| GET | `/api/catalog` | Query: `city`, `q`, `category`, `area`, `free`, `openOn`, `sort` (`name` / `stay` / `price` / `priority`), `page`, `size` |
| GET | `/api/stays` | Named hotels for that city (empty `q` = full list). Optional extra Nominatim hits when geocode is on and `q` has 2+ characters. Not Google Maps, not catalogue sights |
| POST | `/api/plans` | `city`, `origin` `{lat,lng}`, `originName` (hotel / meeting point), `startDate`, `dayCount` (1–5), `windowStart` / `windowEnd`, optional `mustSeeIds`, `candidateIds`, `preferredCategories`, `includeBreaks`, `rankingSpareHours`, `frontLoadFill` (leftover fill onto earlier days), `mode`. Legacy `startAt` / `latestReturnAt` still forces one day |
| GET | `/api/itineraries` | Current user's saved stays |
| GET | `/api/itineraries/{id}` | Detail + skips |
| POST | `/api/itineraries` | `{title, plan}` — plan shape matches `/api/plans` |
| DELETE | `/api/itineraries/{id}` | Inbox rows stay; `itineraryId` is set null |
| GET | `/api/notifications` | Newest first |
| GET | `/api/notifications/unread-count` | `{unread}` |
| POST | `/api/notifications/{id}/read` | |

Stops on a plan include `travelMode`, `description`, `includeReason`, and
`includeDetail`. The visit list is a frontend concern (localStorage per
city) and is sent as `mustSeeIds`. Empty `mustSeeIds` plus empty
`candidateIds` uses that city’s full catalogue and splits sights across
the days, then adds leftover-hour stops. A non-empty visit list is packed
first; leftover hours follow `preferredCategories` and café / food / pub
breaks. `candidateIds` restricts the pool when you only want the places
you picked.

`POST /api/plans` with a window that cannot start before it must return is
**409** `ITINERARY_INFEASIBLE`. An empty but feasible stay (every
candidate skipped) is **200** with skip reasons. Unknown catalog ids on
the visit list are ignored (stale event copies after a catalogue collapse)
instead of failing the request.

# Alerts

One notice list per city in the header, same three kinds everywhere
(street works, transit, rain). `GET /api/disruptions?city=` is public.
If you are signed in, each notice includes `affectedTrips` for saved
stays in that city that the matcher hits — those cards carry a trip
link. That is the live list; it is not a second copy of Trips.

**Sent messages** (`GET /api/notifications`) are the mock SMS copies
written when you saved a stay. They are mail: deleting the trip does
not retract them. The foreign key is `ON DELETE SET NULL`, so a deleted
trip shows as “Saved trip was deleted” instead of a dead link.

`DisruptionMatcher` is a pure class. An incident hits a stay when its
city matches, its time window overlaps the itinerary, and either a stop
is in that area (`area == null` means city-wide) **or** the incident is
`TRANSIT` and the stop was reached by public transport. Extra minutes
come from the incident row, not from the LLM.

On save, a matching incident writes one inbox row (`channel = SMS`) and
calls `SmsGateway`. The v1 gateway only logs
(`Mock SMS to +353870000001: …`). The demo account uses that number.
Duplicates are blocked by
`(user, itinerary, disruption, SMS)`.

Copy is `AlertCopyWriter`: template by default, using the itinerary
city's timezone; with `OPENAI_API_KEY` the LLM may rephrase the same
minutes and stop names. The prompt forbids inventing streets or times.
Dublin, Amsterdam, Prague, and Kyoto use the same sentence pattern.

Mark-read is `POST /api/notifications/{id}/read`.

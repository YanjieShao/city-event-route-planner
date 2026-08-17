# Alerts

Saved itineraries are checked against a small seed of Dublin incidents:
Temple Bar street works, a Luas Green Line stoppage, and city-wide rain.
There is no live Dublin Bus, Met Éireann, or Luas feed.

`DisruptionMatcher` is a pure class. An incident hits a day when its time
window overlaps the itinerary and at least one stop is in that area
(`area == null` means city-wide). Extra walk minutes come from the
incident row, not from the LLM.

On save, a matching incident writes one inbox row (`channel = SMS`) and
calls `SmsGateway`. The v1 gateway only logs
(`Mock SMS to +353870000001: …`). The demo account uses that number.
Duplicates are blocked by
`(user, itinerary, disruption, SMS)`.

Copy is `AlertCopyWriter`: template by default; with `OPENAI_API_KEY` the
LLM may rephrase the same minutes and stop names. The prompt forbids
inventing streets or times.

The Alerts page lists those rows. Mark-read is `POST /api/notifications/{id}/read`.

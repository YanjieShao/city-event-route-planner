import { formatTime } from '../api/dublinTime'
import { hopLabel, includeTag, waitLabel } from '../api/labels'
import type { PlanStop } from '../api/types'

const REST = new Set(['CAFE', 'FOOD', 'PUB'])

export function Timeline({
  stops,
  timeZone = 'Europe/Dublin',
  transitName = 'transit',
  visitIds,
  categories,
  originName,
}: {
  stops: PlanStop[]
  timeZone?: string
  transitName?: string
  visitIds?: Set<string>
  categories?: Map<string, string>
  originName?: string
}) {
  if (stops.length === 0) {
    return <p className="muted">No stops fitted this window.</p>
  }
  return (
    <ol className="timeline">
      {stops.map((stop, index) => {
        const category = stop.category ?? categories?.get(stop.candidateId)
        const tag = includeTag(stop.includeReason)
          ?? (visitIds && visitIds.size > 0
            ? visitIds.has(stop.candidateId)
              ? 'On your list'
              : REST.has(category ?? '')
                ? 'Break'
                : 'Leftover hours'
            : REST.has(category ?? '')
              ? 'Break'
              : null)
        const fromName = index === 0 ? originName : stops[index - 1]?.name
        return (
          <li key={stop.candidateId}>
            <strong>
              {index + 1}. {stop.name}
            </strong>
            {tag ? <span className="stop-tag">{tag}</span> : null}
            {stop.includeDetail ? <p className="stop-why">{stop.includeDetail}</p> : null}
            {stop.description ? <p className="stop-intro">{stop.description}</p> : null}
            <div className="muted">
              {formatTime(stop.arriveAt, timeZone)}–{formatTime(stop.departAt, timeZone)}
              {' · '}
              {hopLabel(fromName, stop.walkMinutes, stop.travelMode, transitName)}
              {waitLabel(stop.waitMinutes)}
              {' · '}
              stay {stop.stayMinutes} min
            </div>
          </li>
        )
      })}
    </ol>
  )
}

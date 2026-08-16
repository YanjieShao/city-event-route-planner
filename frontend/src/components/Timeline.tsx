import { formatDublinTime } from '../api/dublinTime'
import type { PlanStop } from '../api/types'

export function Timeline({ stops }: { stops: PlanStop[] }) {
  if (stops.length === 0) {
    return <p className="muted">No stops fitted this window.</p>
  }
  return (
    <ol className="timeline">
      {stops.map((stop, index) => (
        <li key={stop.candidateId}>
          <strong>
            {index + 1}. {stop.name}
          </strong>
          <div className="muted">
            {formatDublinTime(stop.arriveAt)}–{formatDublinTime(stop.departAt)} · walk {stop.walkMinutes} min
            {stop.waitMinutes > 0 ? ` · wait ${stop.waitMinutes} min` : ''}
          </div>
        </li>
      ))}
    </ol>
  )
}

import { catalogKindLine, catalogStayAndPrice, catalogWhen } from '../api/catalogWhen'
import { hopLabel, includeTag, waitLabel } from '../api/labels'
import { formatTime } from '../api/dublinTime'
import type { CatalogItem, PlanStop } from '../api/types'

export function PlaceDetails({
  item,
  stop,
  fromName,
  currency = 'EUR',
  timeZone = 'Europe/Dublin',
  transitName = 'transit',
}: {
  item?: CatalogItem | null
  stop?: PlanStop | null
  fromName?: string
  currency?: string
  timeZone?: string
  transitName?: string
}) {
  const name = stop?.name ?? item?.name ?? ''
  const description = stop?.description || item?.description || ''
  const when = item ? catalogWhen(item, timeZone) : ''
  return (
    <div className="place-details">
      <strong>{name}</strong>
      {item ? <div>{catalogKindLine(item)}</div> : null}
      {includeTag(stop?.includeReason) ? <div>{includeTag(stop?.includeReason)}</div> : null}
      {stop?.includeDetail ? <p className="map-blurb">{stop.includeDetail}</p> : null}
      {description ? <p className="map-blurb">{description}</p> : null}
      {when ? <div>{when}</div> : null}
      {item ? <div>{catalogStayAndPrice(item, currency)}</div> : null}
      {stop ? (
        <>
          <div>
            {formatTime(stop.arriveAt, timeZone)}–{formatTime(stop.departAt, timeZone)}
          </div>
          <div>
            {hopLabel(fromName, stop.walkMinutes, stop.travelMode, transitName)}
            {waitLabel(stop.waitMinutes)}
            {` · stay ${stop.stayMinutes} min`}
          </div>
        </>
      ) : null}
    </div>
  )
}

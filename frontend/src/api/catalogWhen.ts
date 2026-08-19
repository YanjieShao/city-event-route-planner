import { formatDay, formatShortDay, formatTime } from './dublinTime'
import { CATEGORY_LABELS, areaLabel, priceLabel } from './labels'
import type { CatalogItem } from './types'

function clock(value: string): string {
  return value.length >= 5 ? value.slice(0, 5) : value
}

export function catalogWhen(item: CatalogItem, timeZone = 'Europe/Dublin'): string {
  if (item.startsAt && item.endsAt) {
    const span = `${formatTime(item.startsAt, timeZone)}–${formatTime(item.endsAt, timeZone)}`
    const until = item.seriesEndsAt ?? item.endsAt
    const startDay = formatShortDay(item.startsAt, timeZone)
    const endDay = formatShortDay(until, timeZone)
    if (item.repeatsDaily) {
      return startDay === endDay ? `Daily ${span}` : `${startDay}–${endDay}, daily ${span}`
    }
    return `${formatDay(item.startsAt, timeZone)}, ${span}`
  }
  if (item.hours.length === 0) {
    return ''
  }
  const first = item.hours[0]
  const same = item.hours.every(
    (hours) => hours.opensAt === first.opensAt && hours.closesAt === first.closesAt,
  )
  if (same) {
    return `Open ${clock(first.opensAt)}–${clock(first.closesAt)} daily`
  }
  return `Open ${item.hours.length} days a week`
}

export function catalogStayAndPrice(item: CatalogItem, currency: string): string {
  const price = priceLabel(item, currency)
  const stay = `${item.stayMinutes} min stay`
  return price ? `${stay} · ${price}` : stay
}

export function catalogKindLine(item: CatalogItem): string {
  const kind = item.kind === 'EVENT' ? 'Timed event' : 'Place'
  return `${kind} · ${CATEGORY_LABELS[item.category]} · ${areaLabel(item.area)}`
}

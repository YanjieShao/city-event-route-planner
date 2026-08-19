import { CATEGORY_LABELS } from './labels'
import type { PlaceCategory, PlanSkip } from './types'

export type SkipGroup = {
  heading: string
  names: string[]
}

const REASON_ORDER = [
  'LOWER_PRIORITY',
  'TOO_FAR',
  'CLOSED',
  'STAY_PAST_CLOSE',
  'CANNOT_RETURN',
  'TIME_CONFLICT',
  'DUPLICATE_LOCATION',
]

function pluralCategory(category: PlaceCategory | null): string {
  if (!category) {
    return 'places'
  }
  const label = CATEGORY_LABELS[category].toLowerCase()
  if (label.endsWith('y')) {
    return `${label.slice(0, -1)}ies`
  }
  if (label.endsWith('s')) {
    return label
  }
  return `${label}s`
}

function heading(reason: string, names: string[], category: PlaceCategory | null): string {
  const list = names.join(', ')
  switch (reason) {
    case 'LOWER_PRIORITY':
      return `Besides the stops kept on this stay, these ${pluralCategory(category)} were left out: ${list}. Their must-see rank is lower, so with limited time they are not worth squeezing in.`
    case 'TOO_FAR':
      return `Too far to walk in this loop: ${list}.`
    case 'CLOSED':
      return `Closed during the stay: ${list}.`
    case 'STAY_PAST_CLOSE':
      return `Would run past closing time: ${list}.`
    case 'CANNOT_RETURN':
      return `Would miss the latest return: ${list}.`
    case 'TIME_CONFLICT':
      return `Clashes with a stop already in the day: ${list}.`
    case 'DUPLICATE_LOCATION':
      return `Same place as another stop: ${list}.`
    default:
      return `${list} were left out.`
  }
}

export function groupSkips(skipped: PlanSkip[]): SkipGroup[] {
  const buckets = new Map<string, PlanSkip[]>()
  for (const skip of skipped) {
    const key = skip.reason === 'LOWER_PRIORITY'
      ? `${skip.reason}:${skip.category ?? 'NONE'}`
      : skip.reason
    const current = buckets.get(key) ?? []
    current.push(skip)
    buckets.set(key, current)
  }
  const ordered = [...buckets.entries()].sort((a, b) => {
    const reasonA = a[0].split(':')[0]
    const reasonB = b[0].split(':')[0]
    return REASON_ORDER.indexOf(reasonA) - REASON_ORDER.indexOf(reasonB)
  })
  return ordered.map(([, items]) => ({
    heading: heading(items[0].reason, items.map((item) => item.name), items[0].category),
    names: items.map((item) => item.name),
  }))
}

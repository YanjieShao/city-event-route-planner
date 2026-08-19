import type { CityInfo } from '../api/types'
import type { StayHit } from '../api/stays'
import type { StoredOrigin } from './originStore'

export type StaySuggestion = {
  id: string
  name: string
  detail: string
  lat: number
  lng: number
  kind: StoredOrigin['kind']
}

export function meetingPointSuggestion(city: CityInfo): StaySuggestion {
  return {
    id: 'city',
    name: city.originName,
    detail: `City meeting point · ${city.name}`,
    lat: city.originLat,
    lng: city.originLng,
    kind: 'city',
  }
}

export function localStaySuggestions(query: string, city: CityInfo): StaySuggestion[] {
  const meeting = meetingPointSuggestion(city)
  const needle = query.trim().toLowerCase()
  if (needle.length === 0 || meeting.name.toLowerCase().includes(needle)) {
    return [meeting]
  }
  return []
}

export function remoteStaySuggestions(hits: StayHit[]): StaySuggestion[] {
  return hits.map((hit, index) => ({
    id: `search:${hit.lat},${hit.lng}:${index}`,
    name: hit.name,
    detail: 'Hotel',
    lat: hit.lat,
    lng: hit.lng,
    kind: 'search' as const,
  }))
}

export function mergeStaySuggestions(
  local: StaySuggestion[],
  remote: StaySuggestion[],
): StaySuggestion[] {
  const seen = new Set(local.map((row) => `${row.lat.toFixed(4)}|${row.lng.toFixed(4)}`))
  const extra = remote.filter((row) => {
    const key = `${row.lat.toFixed(4)}|${row.lng.toFixed(4)}`
    if (seen.has(key)) {
      return false
    }
    seen.add(key)
    return true
  })
  return [...local, ...extra]
}

export function suggestionToOrigin(row: StaySuggestion): StoredOrigin {
  return { name: row.name, lat: row.lat, lng: row.lng, kind: row.kind }
}

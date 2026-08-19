import type { CatalogItem, CityInfo } from '../api/types'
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

export function localStaySuggestions(
  query: string,
  city: CityInfo,
  catalog: CatalogItem[],
): StaySuggestion[] {
  const needle = query.trim().toLowerCase()
  const meeting: StaySuggestion = {
    id: 'city',
    name: city.originName,
    detail: `City meeting point · ${city.name}`,
    lat: city.originLat,
    lng: city.originLng,
    kind: 'city',
  }
  const places = catalog
    .filter((item) => item.kind !== 'EVENT')
    .filter((item) => needle.length === 0 || item.name.toLowerCase().includes(needle))
    .slice(0, 8)
    .map((item) => ({
      id: item.id,
      name: item.name,
      detail: 'In the catalogue',
      lat: item.lat,
      lng: item.lng,
      kind: 'catalog' as const,
    }))
  return [meeting, ...places]
}

export function remoteStaySuggestions(hits: StayHit[]): StaySuggestion[] {
  return hits.map((hit, index) => ({
    id: `search:${hit.lat},${hit.lng}:${index}`,
    name: hit.name,
    detail: 'Hotel / address',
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

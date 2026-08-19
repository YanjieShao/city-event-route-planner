import type { CityId, CityInfo } from '../api/types'

export const ORIGIN_STORAGE = 'cityroute.origins'

export type StoredOrigin = {
  name: string
  lat: number
  lng: number
  kind: 'city' | 'catalog' | 'search'
}

export type OriginMap = Partial<Record<CityId, StoredOrigin>>

const CITIES: CityId[] = ['DUBLIN', 'AMSTERDAM', 'PRAGUE', 'KYOTO']

export function cityMeetingPoint(city: CityInfo): StoredOrigin {
  return {
    name: city.originName,
    lat: city.originLat,
    lng: city.originLng,
    kind: 'city',
  }
}

export function parseOrigins(raw: string | null): OriginMap {
  if (!raw) {
    return {}
  }
  try {
    const parsed = JSON.parse(raw) as OriginMap
    const out: OriginMap = {}
    for (const city of CITIES) {
      const row = parsed[city]
      if (!row || typeof row.name !== 'string' || typeof row.lat !== 'number' || typeof row.lng !== 'number') {
        continue
      }
      out[city] = {
        name: row.name,
        lat: row.lat,
        lng: row.lng,
        kind: row.kind === 'city' ? 'city' : row.kind === 'catalog' ? 'catalog' : 'search',
      }
    }
    return out
  } catch {
    return {}
  }
}

export function originForCity(city: CityInfo, stored: OriginMap): StoredOrigin {
  return stored[city.id] ?? cityMeetingPoint(city)
}

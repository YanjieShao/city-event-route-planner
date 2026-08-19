import { api } from './client'
import type { CityId } from './types'

export type StayHit = {
  name: string
  lat: number
  lng: number
}

export function searchStays(city: CityId, q: string): Promise<StayHit[]> {
  const query = q.trim()
  if (query.length < 2) {
    return Promise.resolve([])
  }
  return api(`/api/stays?city=${encodeURIComponent(city)}&q=${encodeURIComponent(query)}`)
}

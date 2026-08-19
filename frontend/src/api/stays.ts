import { api } from './client'
import type { CityId } from './types'

export type StayHit = {
  name: string
  lat: number
  lng: number
}

export function searchStays(city: CityId, q = ''): Promise<StayHit[]> {
  const query = q.trim()
  return api(`/api/stays?city=${encodeURIComponent(city)}&q=${encodeURIComponent(query)}`)
}

import { api } from './client'
import type { CityInfo } from './types'

export function listCities(): Promise<CityInfo[]> {
  return api('/api/cities')
}

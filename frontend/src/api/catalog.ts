import { api } from './client'
import type { Area, CatalogItem, CityId, PlaceCategory, SpringPage } from './types'

export type CatalogQuery = {
  city?: CityId
  q?: string
  category?: PlaceCategory | ''
  area?: Area | ''
  free?: '' | 'true' | 'false'
  openOn?: string
  sort?: string
  page?: number
  size?: number
}

export function searchCatalog(query: CatalogQuery): Promise<SpringPage<CatalogItem>> {
  const params = new URLSearchParams()
  if (query.city) params.set('city', query.city)
  if (query.q) params.set('q', query.q)
  if (query.category) params.set('category', query.category)
  if (query.area) params.set('area', query.area)
  if (query.free) params.set('free', query.free)
  if (query.openOn) params.set('openOn', query.openOn)
  if (query.sort) params.set('sort', query.sort)
  params.set('page', String(query.page ?? 0))
  params.set('size', String(query.size ?? 20))
  return api(`/api/catalog?${params}`)
}

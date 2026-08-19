import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import type { CatalogItem, CityId, PlaceCategory } from '../api/types'
import { useCity } from './CityContext'

export const VISIT_STORAGE = 'cityroute.visitLists'

export type VisitPlace = {
  id: string
  name: string
  description: string
  category: PlaceCategory
  lat: number
  lng: number
  kind?: CatalogItem['kind']
  area?: string
  stayMinutes?: number
  free?: boolean
  admissionEur?: number | null
  hours?: CatalogItem['hours']
  startsAt?: string | null
  endsAt?: string | null
  repeatsDaily?: boolean
  seriesEndsAt?: string | null
}

export type VisitLists = Partial<Record<CityId, VisitPlace[]>>

type VisitState = {
  items: VisitPlace[]
  ids: string[]
  toggle: (item: CatalogItem | VisitPlace) => void
  remove: (id: string) => void
  addFromCatalog: (ids: string[], catalog: CatalogItem[]) => void
  reconcileWithCatalog: (catalog: CatalogItem[]) => void
  clear: () => void
}

const VisitListContext = createContext<VisitState | null>(null)

const EMPTY: VisitPlace[] = []
const CITIES: CityId[] = ['DUBLIN', 'AMSTERDAM', 'PRAGUE', 'KYOTO']

export function seriesKey(item: { name: string; lat: number; lng: number }): string {
  return `${item.name}|${Math.round(item.lat * 10_000)}|${Math.round(item.lng * 10_000)}`
}

export function reconcileVisitPlaces(stored: VisitPlace[], catalog: CatalogItem[]): VisitPlace[] {
  const byId = new Map(catalog.map((item) => [item.id, item]))
  const byKey = new Map(catalog.map((item) => [seriesKey(item), item]))
  const byName = new Map<string, CatalogItem[]>()
  for (const item of catalog) {
    const rows = byName.get(item.name) ?? []
    rows.push(item)
    byName.set(item.name, rows)
  }
  const out: VisitPlace[] = []
  const seen = new Set<string>()
  for (const row of stored) {
    const named = byName.get(row.name)
    const fresh = byId.get(row.id)
      ?? byKey.get(seriesKey(row))
      ?? (named && named.length === 1 ? named[0] : undefined)
    if (!fresh || seen.has(fresh.id)) {
      continue
    }
    seen.add(fresh.id)
    out.push(fromCatalog(fresh))
  }
  return out
}

function sameVisitIds(left: VisitPlace[], right: VisitPlace[]): boolean {
  return left.length === right.length && left.every((row, index) => row.id === right[index].id)
}

export function fromCatalog(item: CatalogItem): VisitPlace {
  return {
    id: item.id,
    name: item.name,
    description: item.description ?? '',
    category: item.category,
    lat: item.lat,
    lng: item.lng,
    kind: item.kind,
    area: item.area,
    stayMinutes: item.stayMinutes,
    free: item.free,
    admissionEur: item.admissionEur,
    hours: item.hours,
    startsAt: item.startsAt,
    endsAt: item.endsAt,
    repeatsDaily: item.repeatsDaily,
    seriesEndsAt: item.seriesEndsAt,
  }
}

export function parseVisitLists(raw: string | null): VisitLists {
  if (!raw) {
    return {}
  }
  try {
    const parsed = JSON.parse(raw) as VisitLists
    const lists: VisitLists = {}
    for (const city of CITIES) {
      const rows = parsed[city]
      if (!Array.isArray(rows)) {
        continue
      }
      lists[city] = rows
        .filter((row) => row && typeof row.id === 'string' && typeof row.name === 'string')
        .map((row) => ({
          id: row.id,
          name: row.name,
          description: typeof row.description === 'string' ? row.description : '',
          category: row.category ?? 'LANDMARK',
          lat: typeof row.lat === 'number' ? row.lat : 0,
          lng: typeof row.lng === 'number' ? row.lng : 0,
        }))
    }
    return lists
  } catch {
    return {}
  }
}

export function VisitListProvider({ children }: { children: ReactNode }) {
  const { city } = useCity()
  const [lists, setLists] = useState<VisitLists>(() => parseVisitLists(localStorage.getItem(VISIT_STORAGE)))

  useEffect(() => {
    localStorage.setItem(VISIT_STORAGE, JSON.stringify(lists))
  }, [lists])

  const items = lists[city.id] ?? EMPTY
  const ids = useMemo(() => items.map((item) => item.id), [items])

  const toggle = useCallback((item: CatalogItem | VisitPlace) => {
    const place = 'locationKey' in item ? fromCatalog(item) : item
    setLists((current) => {
      const existing = current[city.id] ?? []
      const next = existing.some((row) => row.id === place.id)
        ? existing.filter((row) => row.id !== place.id)
        : [...existing, place]
      return { ...current, [city.id]: next }
    })
  }, [city.id])

  const remove = useCallback((id: string) => {
    setLists((current) => ({
      ...current,
      [city.id]: (current[city.id] ?? []).filter((row) => row.id !== id),
    }))
  }, [city.id])

  const addFromCatalog = useCallback((incoming: string[], catalog: CatalogItem[]) => {
    if (incoming.length === 0) {
      return
    }
    const byCatalog = new Map(catalog.map((item) => [item.id, item]))
    setLists((current) => {
      const existing = current[city.id] ?? []
      const seen = new Set(existing.map((row) => row.id))
      const next = [...existing]
      let changed = false
      for (const id of incoming) {
        const fresh = byCatalog.get(id)
        const index = next.findIndex((row) => row.id === id)
        if (fresh) {
          const mapped = fromCatalog(fresh)
          if (index >= 0) {
            if (!next[index].description && mapped.description) {
              next[index] = mapped
              changed = true
            }
          } else {
            next.push(mapped)
            changed = true
          }
        } else if (!seen.has(id)) {
          // Unknown ids are dropped; collapse may have replaced event:24 with event:20.
        }
        seen.add(id)
      }
      return changed ? { ...current, [city.id]: next } : current
    })
  }, [city.id])

  const reconcileWithCatalog = useCallback((catalog: CatalogItem[]) => {
    if (catalog.length === 0) {
      return
    }
    setLists((current) => {
      const existing = current[city.id] ?? []
      if (existing.length === 0) {
        return current
      }
      const next = reconcileVisitPlaces(existing, catalog)
      return sameVisitIds(existing, next) ? current : { ...current, [city.id]: next }
    })
  }, [city.id])

  const clear = useCallback(() => {
    setLists((current) => ({ ...current, [city.id]: [] }))
  }, [city.id])

  const value = useMemo(
    () => ({ items, ids, toggle, remove, addFromCatalog, reconcileWithCatalog, clear }),
    [items, ids, toggle, remove, addFromCatalog, reconcileWithCatalog, clear],
  )

  return <VisitListContext.Provider value={value}>{children}</VisitListContext.Provider>
}

export function useVisitList() {
  const value = useContext(VisitListContext)
  if (!value) {
    throw new Error('useVisitList must be used inside VisitListProvider')
  }
  return value
}

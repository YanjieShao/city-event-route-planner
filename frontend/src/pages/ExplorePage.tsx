import { useQuery } from '@tanstack/react-query'
import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { searchCatalog } from '../api/catalog'
import { catalogWhen } from '../api/catalogWhen'
import { AREA_LABELS, CATEGORY_LABELS, CITY_AREAS, SORT_OPTIONS, areaLabel, priceLabel } from '../api/labels'
import type { CatalogItem, PlaceCategory } from '../api/types'
import { useCity } from '../city/CityContext'
import { useVisitList, type VisitPlace } from '../city/VisitListContext'
import { CityMap } from '../components/CityMap'

const CATEGORIES: PlaceCategory[] = [
  'LANDMARK',
  'PARK',
  'MUSEUM',
  'GALLERY',
  'EXHIBITION',
  'CAFE',
  'FOOD',
  'PUB',
  'EVENT',
]

function asCatalog(item: VisitPlace, cityId: CatalogItem['city']): CatalogItem {
  return {
    id: item.id,
    kind: item.kind ?? 'PLACE',
    city: cityId,
    name: item.name,
    category: item.category,
    area: (item.area as CatalogItem['area']) || 'GRAFTON',
    lat: item.lat,
    lng: item.lng,
    description: item.description,
    free: item.free ?? true,
    admissionEur: item.admissionEur ?? null,
    stayMinutes: item.stayMinutes ?? 45,
    priority: 3,
    locationKey: item.id,
    hours: item.hours ?? [],
    startsAt: item.startsAt ?? null,
    endsAt: item.endsAt ?? null,
    repeatsDaily: item.repeatsDaily,
    seriesEndsAt: item.seriesEndsAt ?? null,
  }
}

export function ExplorePage() {
  const { city } = useCity()
  const visit = useVisitList()
  const navigate = useNavigate()
  const [q, setQ] = useState('')
  const [category, setCategory] = useState<PlaceCategory | ''>('')
  const [area, setArea] = useState<string | ''>('')
  const [free, setFree] = useState<'' | 'true' | 'false'>('')
  const [openOn, setOpenOn] = useState('')
  const [sort, setSort] = useState('name')
  const [page, setPage] = useState(0)

  const areas = CITY_AREAS[city.id]

  useEffect(() => {
    setArea('')
    setPage(0)
  }, [city.id])

  const query = useQuery({
    queryKey: ['catalog', city.id, q, category, area, free, openOn, sort, page],
    queryFn: () => searchCatalog({ city: city.id, q, category, area, free, openOn, sort, page, size: 20 }),
  })

  const items = query.data?.content ?? []
  const selectedSet = useMemo(() => new Set(visit.ids), [visit.ids])
  const byId = useMemo(() => {
    const map = new Map(visit.items.map((item) => [item.id, asCatalog(item, city.id)]))
    for (const item of items) {
      map.set(item.id, item)
    }
    return map
  }, [visit.items, items, city.id])

  const mapItems = useMemo(() => {
    const seen = new Set(items.map((item) => item.id))
    const extras = visit.items
      .filter((item) => !seen.has(item.id) && (item.lat !== 0 || item.lng !== 0))
      .map((item) => asCatalog(item, city.id))
    return [...items, ...extras]
  }, [items, visit.items, city.id])

  function toggle(id: string) {
    const item = byId.get(id)
    if (!item) {
      visit.remove(id)
      return
    }
    visit.toggle(item)
  }

  function planPicked() {
    const ids = visit.ids.join(',')
    navigate(ids ? `/plan?stops=${encodeURIComponent(ids)}` : '/plan')
  }

  return (
    <div className="workspace">
      <aside className="panel">
        <h1>{city.name}</h1>
        <p className="muted">
          Filter the catalogue, open a marker for the intro, and add what you want to see.
          The visit list stays when you switch to Plan. Legs mix walking with {city.transitName ?? 'transit'}.
        </p>
        <section className="visit-panel">
          <h2>Visit list</h2>
          <div className="chips">
            {visit.items.map((item) => (
              <button key={item.id} type="button" className="chip-btn" onClick={() => visit.remove(item.id)}>
                {item.name} ×
              </button>
            ))}
            {visit.items.length === 0 ? (
              <span className="muted">Empty — add places from the list or the map.</span>
            ) : null}
          </div>
          <div className="explore-cta">
            <button type="button" onClick={planPicked} disabled={visit.items.length === 0}>
              Plan a route for these
            </button>
            <button type="button" className="secondary" onClick={() => navigate('/plan')}>
              Open Plan
            </button>
            {visit.items.length > 0 ? (
              <button type="button" className="secondary" onClick={() => visit.clear()}>
                Clear list
              </button>
            ) : null}
          </div>
        </section>
        <div className="filters">
          <label>
            Search
            <input value={q} onChange={(e) => { setQ(e.target.value); setPage(0) }} placeholder="Museum, park, café…" />
          </label>
          <label>
            Category
            <select value={category} onChange={(e) => { setCategory(e.target.value as PlaceCategory | ''); setPage(0) }}>
              <option value="">Any</option>
              {CATEGORIES.map((item) => (
                <option key={item} value={item}>
                  {CATEGORY_LABELS[item]}
                </option>
              ))}
            </select>
          </label>
          <label>
            Area
            <select value={area} onChange={(e) => { setArea(e.target.value); setPage(0) }}>
              <option value="">Any</option>
              {areas.map((item) => (
                <option key={item} value={item}>
                  {AREA_LABELS[item] ?? areaLabel(item)}
                </option>
              ))}
            </select>
          </label>
          <label>
            Price
            <select value={free} onChange={(e) => { setFree(e.target.value as '' | 'true' | 'false'); setPage(0) }}>
              <option value="">Any</option>
              <option value="true">Free</option>
              <option value="false">Paid</option>
            </select>
          </label>
          <label>
            Open on
            <input type="date" value={openOn} onChange={(e) => { setOpenOn(e.target.value); setPage(0) }} />
          </label>
          <label>
            Sort
            <select value={sort} onChange={(e) => { setSort(e.target.value); setPage(0) }}>
              {SORT_OPTIONS.map((option) => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
          </label>
        </div>
        {query.isError ? <p className="banner">Could not load the catalog.</p> : null}
        <ul className="place-list">
          {items.map((item) => {
            const price = priceLabel(item, city.currency)
            return (
              <li key={item.id} className={selectedSet.has(item.id) ? 'selected' : undefined}>
                <button type="button" className="row" onClick={() => toggle(item.id)}>
                  <span className="chip">{item.kind}</span>
                  <strong>{item.name}</strong>
                  <div className="muted">
                    {areaLabel(item.area)} · {CATEGORY_LABELS[item.category]} · {item.stayMinutes} min
                    {price ? ` · ${price}` : ''}
                  </div>
                  {catalogWhen(item, city.timezone) ? (
                    <div className="muted">{catalogWhen(item, city.timezone)}</div>
                  ) : null}
                  {item.description ? <p className="blurb">{item.description}</p> : null}
                </button>
              </li>
            )
          })}
        </ul>
        <div className="pager">
          <button type="button" className="secondary" disabled={page === 0} onClick={() => setPage((p) => p - 1)}>
            Previous
          </button>
          <span className="muted">
            Page {page + 1} of {Math.max(1, query.data?.totalPages ?? 1)}
          </span>
          <button
            type="button"
            className="secondary"
            disabled={page + 1 >= (query.data?.totalPages ?? 1)}
            onClick={() => setPage((p) => p + 1)}
          >
            Next
          </button>
        </div>
      </aside>
      <CityMap
        items={mapItems}
        selectedIds={selectedSet}
        onToggle={toggle}
        center={[city.originLat, city.originLng]}
        timeZone={city.timezone}
        transitName={city.transitName ?? 'transit'}
        currency={city.currency}
      />
    </div>
  )
}

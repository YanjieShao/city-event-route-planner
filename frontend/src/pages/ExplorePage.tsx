import { useQuery } from '@tanstack/react-query'
import { useMemo, useState } from 'react'
import { searchCatalog } from '../api/catalog'
import type { Area, PlaceCategory } from '../api/types'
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
const AREAS: Area[] = [
  'GRAFTON',
  'TEMPLE_BAR',
  'DOCKLANDS',
  'PHOENIX_PARK',
  'SMITHFIELD',
  'ST_STEPHENS_GREEN',
  'GEORGIAN',
  'KILMAINHAM',
]

export function ExplorePage() {
  const [q, setQ] = useState('')
  const [category, setCategory] = useState<PlaceCategory | ''>('')
  const [area, setArea] = useState<Area | ''>('')
  const [free, setFree] = useState<'' | 'true' | 'false'>('')
  const [openOn, setOpenOn] = useState('')
  const [sort, setSort] = useState('name')
  const [page, setPage] = useState(0)
  const [selected, setSelected] = useState<string[]>([])

  const query = useQuery({
    queryKey: ['catalog', q, category, area, free, openOn, sort, page],
    queryFn: () => searchCatalog({ q, category, area, free, openOn, sort, page, size: 20 }),
  })

  const items = query.data?.content ?? []
  const selectedSet = useMemo(() => new Set(selected), [selected])

  function toggle(id: string) {
    setSelected((current) => (current.includes(id) ? current.filter((item) => item !== id) : [...current, id]))
  }

  return (
    <div className="workspace">
      <aside className="panel">
        <h1>Dublin, on foot</h1>
        <p className="muted">
          Search the seed catalog, then take a selection into Plan a day. Nothing here calls a paid map API.
        </p>
        <div className="filters">
          <label>
            Search
            <input value={q} onChange={(e) => { setQ(e.target.value); setPage(0) }} placeholder="Trinity, Guinness…" />
          </label>
          <label>
            Category
            <select value={category} onChange={(e) => { setCategory(e.target.value as PlaceCategory | ''); setPage(0) }}>
              <option value="">Any</option>
              {CATEGORIES.map((item) => (
                <option key={item} value={item}>
                  {item}
                </option>
              ))}
            </select>
          </label>
          <label>
            Area
            <select value={area} onChange={(e) => { setArea(e.target.value as Area | ''); setPage(0) }}>
              <option value="">Any</option>
              {AREAS.map((item) => (
                <option key={item} value={item}>
                  {item.replaceAll('_', ' ')}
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
            <select value={sort} onChange={(e) => setSort(e.target.value)}>
              <option value="name">Name</option>
              <option value="stayMinutes">Stay</option>
              <option value="admissionEur">Price</option>
              <option value="priority">Priority</option>
            </select>
          </label>
        </div>
        {query.isError ? <p className="banner">Could not load the catalog.</p> : null}
        <ul className="place-list">
          {items.map((item) => (
            <li key={item.id} className={selectedSet.has(item.id) ? 'selected' : undefined}>
              <button type="button" className="row" onClick={() => toggle(item.id)}>
                <span className="chip">{item.kind}</span>
                <strong>{item.name}</strong>
                <div className="muted">
                  {item.area.replaceAll('_', ' ')} · {item.stayMinutes} min
                  {item.free ? ' · free' : item.admissionEur != null ? ` · €${item.admissionEur}` : ''}
                </div>
              </button>
            </li>
          ))}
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
      <CityMap items={items} selectedIds={selectedSet} onToggle={toggle} />
    </div>
  )
}

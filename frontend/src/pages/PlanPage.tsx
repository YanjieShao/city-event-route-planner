import { useMutation, useQuery } from '@tanstack/react-query'
import { useEffect, useMemo, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { searchCatalog } from '../api/catalog'
import { CATEGORY_LABELS, MODE_LABELS } from '../api/labels'
import { createPlan } from '../api/plans'
import { saveItinerary } from '../api/itineraries'
import type { OptimizationMode, PlaceCategory, PlanRequest } from '../api/types'
import { useAuth } from '../auth/AuthContext'
import { useCity } from '../city/CityContext'
import { ORIGIN_STORAGE, originForCity, parseOrigins, type StoredOrigin } from '../city/originStore'
import { useVisitList } from '../city/VisitListContext'
import { ApiErrorBanner } from '../components/ApiErrorBanner'
import { CityMap } from '../components/CityMap'
import { OriginPicker } from '../components/OriginPicker'
import { SkipList } from '../components/SkipList'
import { Timeline } from '../components/Timeline'

function pad(value: number): string {
  return String(value).padStart(2, '0')
}

function today(): string {
  const day = new Date()
  return `${day.getFullYear()}-${pad(day.getMonth() + 1)}-${pad(day.getDate())}`
}

const MODES: { id: OptimizationMode; label: string }[] = [
  { id: 'PRIORITY_FIRST', label: 'Keep must-sees' },
  { id: 'MAXIMUM_ATTRACTIONS', label: 'Fit more stops' },
  { id: 'SHORTEST_DISTANCE', label: 'Shorter hops' },
]

const EXTRAS: { id: 'NONE' | 'BREAKS' | 'SIGHTS'; label: string }[] = [
  { id: 'NONE', label: 'Only the visit list' },
  { id: 'BREAKS', label: 'Visit list, then nearby meals (up to 2)' },
  { id: 'SIGHTS', label: 'Visit list, then leftover sights' },
]

const LEFTOVER_CATEGORIES: PlaceCategory[] = [
  'PARK',
  'MUSEUM',
  'GALLERY',
  'EXHIBITION',
  'EVENT',
  'LANDMARK',
]

export function PlanPage() {
  const { city } = useCity()
  const visitList = useVisitList()
  const { signedIn } = useAuth()
  const navigate = useNavigate()
  const [params, setSearchParams] = useSearchParams()
  const [startDate, setStartDate] = useState(today)
  const [dayCount, setDayCount] = useState(2)
  const [windowStart, setWindowStart] = useState('09:00')
  const [windowEnd, setWindowEnd] = useState('18:00')
  const [leftover, setLeftover] = useState<PlaceCategory | 'RANKING'>('PARK')
  const [extras, setExtras] = useState<'NONE' | 'BREAKS' | 'SIGHTS'>('NONE')
  const [mode, setMode] = useState<OptimizationMode>('PRIORITY_FIRST')
  const [frontLoadFill, setFrontLoadFill] = useState(false)
  const [query, setQuery] = useState('')
  const [activeDay, setActiveDay] = useState(0)
  const [title, setTitle] = useState('')
  const [origin, setOrigin] = useState<StoredOrigin>(() =>
    originForCity(city, parseOrigins(localStorage.getItem(ORIGIN_STORAGE))))

  useEffect(() => {
    setQuery('')
    setActiveDay(0)
    setOrigin(originForCity(city, parseOrigins(localStorage.getItem(ORIGIN_STORAGE))))
  }, [city])

  function updateOrigin(next: StoredOrigin) {
    setOrigin(next)
    const all = parseOrigins(localStorage.getItem(ORIGIN_STORAGE))
    all[city.id] = next
    localStorage.setItem(ORIGIN_STORAGE, JSON.stringify(all))
  }

  const catalog = useQuery({
    queryKey: ['catalog-plan', city.id],
    queryFn: () => searchCatalog({ city: city.id, sort: 'priority', page: 0, size: 200 }),
  })
  const items = catalog.data?.content ?? []

  useEffect(() => {
    visitList.reconcileWithCatalog(items)
  }, [items, visitList.reconcileWithCatalog])

  useEffect(() => {
    const fromUrl = params.get('stops')?.split(',').map((id) => id.trim()).filter(Boolean) ?? []
    if (fromUrl.length === 0) {
      return
    }
    visitList.addFromCatalog(fromUrl, items)
    if (items.length === 0) {
      return
    }
    const next = new URLSearchParams(params)
    next.delete('stops')
    setSearchParams(next, { replace: true })
  }, [params, items, visitList.addFromCatalog, setSearchParams])

  const visit = visitList.ids
  const visitSet = useMemo(() => new Set(visit), [visit])
  const named = useMemo(() => {
    const map = new Map(visitList.items.map((item) => [item.id, item.name]))
    for (const item of items) {
      map.set(item.id, item.name)
    }
    return map
  }, [items, visitList.items])
  const categories = useMemo(
    () => new Map(items.map((item) => [item.id, item.category])),
    [items],
  )

  const onlyPicked = extras === 'NONE' && visit.length > 0
  const includeBreaks = extras === 'BREAKS' || extras === 'SIGHTS'
  const preferred = extras !== 'SIGHTS' || leftover === 'RANKING' ? [] : [leftover]
  const originName = origin.name || city.originName
  const request: PlanRequest = {
    city: city.id,
    origin: { lat: origin.lat, lng: origin.lng },
    originName,
    startDate,
    dayCount,
    windowStart: windowStart.length === 5 ? `${windowStart}:00` : windowStart,
    windowEnd: windowEnd.length === 5 ? `${windowEnd}:00` : windowEnd,
    mustSeeIds: visit,
    candidateIds: onlyPicked ? visit : [],
    preferredCategories: preferred,
    includeBreaks,
    rankingSpareHours: extras === 'SIGHTS' && leftover === 'RANKING',
    mode,
    frontLoadFill,
  }

  const plan = useMutation({
    mutationFn: () => createPlan(request),
    onSuccess: () => setActiveDay(0),
  })
  const save = useMutation({
    mutationFn: () => saveItinerary(title || `${city.name} ${dayCount}-day trip`, request),
    onSuccess: (saved) => navigate(`/saved/${saved.id}`),
  })

  function toggle(id: string) {
    const item = items.find((row) => row.id === id) ?? visitList.items.find((row) => row.id === id)
    if (item) {
      visitList.toggle(item)
      return
    }
    visitList.remove(id)
  }

  const result = plan.data?.city === city.id ? plan.data : undefined
  const days = result?.days ?? []
  const day = days[activeDay] ?? days[0]
  const matches = query.trim().length === 0
    ? []
    : items.filter((item) => item.name.toLowerCase().includes(query.trim().toLowerCase())).slice(0, 6)
  const shownOriginName = result?.originName || originName

  return (
    <div className="trip-workspace">
      <div className="trip-chrome">
        <form
          className="trip-toolbar"
          onSubmit={(event) => {
            event.preventDefault()
            plan.mutate()
          }}
        >
          <label>
            First morning
            <input type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)} />
          </label>
          <label>
            Days
            <select value={dayCount} onChange={(e) => setDayCount(Number(e.target.value))}>
              {[1, 2, 3, 4, 5].map((count) => (
                <option key={count} value={count}>
                  {count}
                </option>
              ))}
            </select>
          </label>
          <label>
            Leave at
            <input type="time" value={windowStart} onChange={(e) => setWindowStart(e.target.value)} />
          </label>
          <OriginPicker city={city} catalog={items} origin={origin} onChange={updateOrigin} />
          <label>
            Back by
            <input type="time" value={windowEnd} onChange={(e) => setWindowEnd(e.target.value)} />
          </label>
          <label>
            Rank leftover by
            <select value={mode} onChange={(e) => setMode(e.target.value as OptimizationMode)}>
              {MODES.map((option) => (
                <option key={option.id} value={option.id}>
                  {option.label}
                </option>
              ))}
            </select>
          </label>
          <label>
            Day pace
            <select value={frontLoadFill ? 'front' : 'even'} onChange={(e) => setFrontLoadFill(e.target.value === 'front')}>
              <option value="even">Even by area</option>
              <option value="front">Front-load extras</option>
            </select>
          </label>
          <label>
            After the list
            <select value={extras} onChange={(e) => setExtras(e.target.value as typeof extras)}>
              {EXTRAS.map((option) => (
                <option key={option.id} value={option.id}>
                  {option.label}
                </option>
              ))}
            </select>
          </label>
          {extras === 'SIGHTS' ? (
            <label>
              Leftover sights
              <select
                value={leftover}
                onChange={(e) => setLeftover(e.target.value as typeof leftover)}
              >
                {LEFTOVER_CATEGORIES.map((item) => (
                  <option key={item} value={item}>
                    {CATEGORY_LABELS[item]}
                  </option>
                ))}
                <option value="RANKING">Whatever else ranks highest</option>
              </select>
            </label>
          ) : null}
          <button type="submit" disabled={plan.isPending}>
            {plan.isPending ? 'Planning…' : 'Build trip'}
          </button>
        </form>
        <div className="must-row">
          <label className="must-search">
            Places to visit
            <input
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Search the catalogue"
            />
          </label>
          <div className="chips">
            {visit.map((id) => (
              <button key={id} type="button" className="chip-btn" onClick={() => toggle(id)}>
                {named.get(id) ?? id} ×
              </button>
            ))}
            {visit.length > 1 ? (
              <button type="button" className="chip-btn" onClick={() => visitList.clear()}>
                Clear all
              </button>
            ) : null}
            {visit.length === 0 ? (
              <span className="muted">Empty list — split {city.name} by area.</span>
            ) : null}
          </div>
          {matches.length > 0 ? (
            <ul className="suggest">
              {matches.map((item) => (
                <li key={item.id}>
                  <button type="button" onClick={() => { toggle(item.id); setQuery('') }}>
                    {item.name}
                  </button>
                </li>
              ))}
            </ul>
          ) : null}
        </div>
        <ApiErrorBanner error={plan.error ?? save.error} />
      </div>
      <div className="trip-stage">
        <CityMap
          items={items}
          selectedIds={visitSet}
          stops={day?.stops}
          onToggle={toggle}
          center={[city.originLat, city.originLng]}
          timeZone={city.timezone}
          transitName={city.transitName ?? 'transit'}
          currency={city.currency}
          origin={{ name: shownOriginName, lat: origin.lat, lng: origin.lng }}
        />
        <aside className="trip-legend">
          {result ? (
            <>
              <p className="eyebrow">{city.name} · {city.country}</p>
              <h1>{days.length} {days.length === 1 ? 'day' : 'days'}</h1>
              <p>
                {result.stops.length} stops · {result.totalWalkMinutes} min on the way · {MODE_LABELS[result.mode]}
                {' · from '}{shownOriginName}
              </p>
              {(result.hints ?? []).length > 0 ? (
                <ul className="plan-hints">
                  {result.hints?.map((hint) => (
                    <li key={hint}>{hint}</li>
                  ))}
                </ul>
              ) : null}
              <div className="day-tabs">
                {days.map((item, index) => (
                  <button
                    key={item.dayIndex}
                    type="button"
                    className={index === activeDay ? 'tab on' : 'tab'}
                    onClick={() => setActiveDay(index)}
                  >
                    Day {index + 1}
                    <span>{item.stops.length} stops</span>
                  </button>
                ))}
              </div>
              <Timeline
                stops={day?.stops ?? []}
                timeZone={city.timezone}
                transitName={city.transitName ?? 'transit'}
                visitIds={visitSet}
                categories={categories}
                originName={shownOriginName}
              />
              <SkipList skipped={result.skipped} keptCount={result.stops.length} visitIds={visitSet} />
              {signedIn ? (
                <div className="stack" style={{ marginTop: '1rem' }}>
                  <label>
                    Save as
                    <input
                      value={title}
                      onChange={(e) => setTitle(e.target.value)}
                      placeholder={`${city.name} trip`}
                    />
                  </label>
                  <button type="button" onClick={() => save.mutate()} disabled={save.isPending}>
                    Save this trip
                  </button>
                </div>
              ) : (
                <p className="muted">Sign in to keep this trip on your account.</p>
              )}
            </>
          ) : (
            <>
              <h1>Plan {city.name}</h1>
              <p>
                Leave at {windowStart} from {originName}. Hop 1 is the time from that stay — a hotel
                farther out changes wait at the first door.
              </p>
              <p className="muted">
                Days stay grouped by area so one day is not a round-trip across town. Front-load extras
                only dumps leftover cafés onto earlier days; must-sees still split geographically.
              </p>
            </>
          )}
        </aside>
      </div>
    </div>
  )
}

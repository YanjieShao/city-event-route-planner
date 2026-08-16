import { useMutation, useQuery } from '@tanstack/react-query'
import { useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { searchCatalog } from '../api/catalog'
import { fromDublinInput } from '../api/dublinTime'
import { saveItinerary } from '../api/itineraries'
import { createPlan } from '../api/plans'
import type { OptimizationMode, PlaceCategory, PlanRequest } from '../api/types'
import { useAuth } from '../auth/AuthContext'
import { ApiErrorBanner } from '../components/ApiErrorBanner'
import { CityMap } from '../components/CityMap'
import { SkipList } from '../components/SkipList'
import { Timeline } from '../components/Timeline'

function pad(value: number): string {
  return String(value).padStart(2, '0')
}

function defaultStart(): string {
  const day = new Date()
  return `${day.getFullYear()}-${pad(day.getMonth() + 1)}-${pad(day.getDate())}T09:00`
}

function defaultEnd(): string {
  const day = new Date()
  return `${day.getFullYear()}-${pad(day.getMonth() + 1)}-${pad(day.getDate())}T18:00`
}

const MODES: { id: OptimizationMode; title: string; hint: string }[] = [
  {
    id: 'PRIORITY_FIRST',
    title: 'Priority first',
    hint: 'Keep must-see stops even if that means fewer of them.',
  },
  {
    id: 'SHORTEST_DISTANCE',
    title: 'Shortest distance',
    hint: 'Pack the day, then keep the tightest walking loop.',
  },
  {
    id: 'MAXIMUM_ATTRACTIONS',
    title: 'Maximum attractions',
    hint: 'Fit as many stops as opening hours allow.',
  },
]

export function PlanPage() {
  const { signedIn } = useAuth()
  const navigate = useNavigate()
  const [start, setStart] = useState(defaultStart)
  const [end, setEnd] = useState(defaultEnd)
  const [preferred, setPreferred] = useState<PlaceCategory | ''>('')
  const [mode, setMode] = useState<OptimizationMode>('PRIORITY_FIRST')
  const [selected, setSelected] = useState<string[]>([])
  const [title, setTitle] = useState('Dublin walking day')

  const catalog = useQuery({
    queryKey: ['catalog-plan'],
    queryFn: () => searchCatalog({ sort: 'priority', page: 0, size: 100 }),
  })
  const items = catalog.data?.content ?? []
  const selectedSet = useMemo(() => new Set(selected), [selected])

  const request: PlanRequest = {
    origin: { lat: 53.342, lng: -6.2597 },
    startAt: fromDublinInput(start),
    latestReturnAt: fromDublinInput(end),
    candidateIds: selected,
    preferredCategories: preferred ? [preferred] : [],
    mode,
  }

  const plan = useMutation({
    mutationFn: () => createPlan(request),
  })
  const save = useMutation({
    mutationFn: () => saveItinerary(title, request),
    onSuccess: (saved) => navigate(`/saved/${saved.id}`),
  })

  function toggle(id: string) {
    setSelected((current) => (current.includes(id) ? current.filter((item) => item !== id) : [...current, id]))
  }

  return (
    <div className="workspace">
      <aside className="panel">
        <h1>Plan a day</h1>
        <p className="muted">
          Leave the list empty to auto-pick from a preferred category. Switch the
          optimisation mode to see the same solver pick a different feasible day.
          You can generate a plan without signing in.
        </p>
        <ApiErrorBanner error={plan.error ?? save.error} />
        <div className="filters">
          <label>
            Start
            <input type="datetime-local" value={start} onChange={(e) => setStart(e.target.value)} />
          </label>
          <label>
            Latest return
            <input type="datetime-local" value={end} onChange={(e) => setEnd(e.target.value)} />
          </label>
          <label>
            Prefer
            <select value={preferred} onChange={(e) => setPreferred(e.target.value as PlaceCategory | '')}>
              <option value="">No preference</option>
              <option value="MUSEUM">Museums</option>
              <option value="GALLERY">Galleries</option>
              <option value="PARK">Parks</option>
              <option value="PUB">Pubs</option>
              <option value="EVENT">Events</option>
            </select>
          </label>
          <fieldset className="mode-picker">
            <legend>Optimisation mode</legend>
            {MODES.map((option) => (
              <label key={option.id}>
                <input
                  type="radio"
                  name="optimization-mode"
                  checked={mode === option.id}
                  onChange={() => setMode(option.id)}
                />
                <span>
                  {option.title}
                  <span className="hint">{option.hint}</span>
                </span>
              </label>
            ))}
          </fieldset>
        </div>
        <button type="button" onClick={() => plan.mutate()} disabled={plan.isPending}>
          Generate itinerary
        </button>
        <p className="muted">{selected.length} selected. Click a row or a map marker to toggle.</p>
        <ul className="place-list">
          {items.map((item) => (
            <li key={item.id} className={selectedSet.has(item.id) ? 'selected' : undefined}>
              <button type="button" className="row" onClick={() => toggle(item.id)}>
                <strong>{item.name}</strong>
                <div className="muted">
                  {item.kind} · priority {item.priority}
                </div>
              </button>
            </li>
          ))}
        </ul>
        {plan.data ? (
          <section>
            <h2>Result</h2>
            <p>
              Score {plan.data.score} · {plan.data.totalWalkMinutes} min walking · {plan.data.mode.replaceAll('_', ' ').toLowerCase()}
            </p>
            <p className="muted">{plan.data.explanation}</p>
            <Timeline stops={plan.data.stops} />
            <h2>Why things were skipped</h2>
            <SkipList skipped={plan.data.skipped} />
            {signedIn ? (
              <div className="stack" style={{ marginTop: '1rem' }}>
                <label>
                  Save as
                  <input value={title} onChange={(e) => setTitle(e.target.value)} />
                </label>
                <button type="button" onClick={() => save.mutate()} disabled={save.isPending}>
                  Save itinerary
                </button>
              </div>
            ) : (
              <p className="muted">Sign in to save this day.</p>
            )}
          </section>
        ) : null}
      </aside>
      <CityMap items={items} selectedIds={selectedSet} stops={plan.data?.stops} onToggle={toggle} />
    </div>
  )
}

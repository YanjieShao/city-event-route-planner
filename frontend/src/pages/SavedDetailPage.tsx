import { useMutation, useQuery } from '@tanstack/react-query'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { deleteItinerary, getItinerary } from '../api/itineraries'
import { CityMap } from '../components/CityMap'
import { SkipList } from '../components/SkipList'
import { Timeline } from '../components/Timeline'

export function SavedDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const itineraryId = Number(id)
  const query = useQuery({
    queryKey: ['itinerary', itineraryId],
    queryFn: () => getItinerary(itineraryId),
    enabled: Number.isFinite(itineraryId),
  })
  const remove = useMutation({
    mutationFn: () => deleteItinerary(itineraryId),
    onSuccess: () => navigate('/saved'),
  })

  const saved = query.data
  if (!saved) {
    return (
      <div className="narrow">
        <p className="muted">Loading…</p>
      </div>
    )
  }

  return (
    <div className="workspace">
      <aside className="panel">
        <p>
          <Link to="/saved">Back to saved</Link>
        </p>
        <h1>{saved.title}</h1>
        <p>
          Score {saved.score} · {saved.walkMinutes} min walking · {saved.mode.replaceAll('_', ' ').toLowerCase()}
        </p>
        <p className="muted">{saved.explanation}</p>
        <Timeline stops={saved.stops} />
        <h2>Skipped</h2>
        <SkipList skipped={saved.skipped} />
        <button type="button" className="secondary" onClick={() => remove.mutate()}>
          Delete
        </button>
      </aside>
      <CityMap
        items={saved.stops.map((stop) => ({
          id: stop.candidateId,
          kind: 'PLACE',
          name: stop.name,
          category: 'LANDMARK',
          area: 'GRAFTON',
          lat: stop.lat,
          lng: stop.lng,
          description: '',
          free: true,
          admissionEur: null,
          stayMinutes: stop.stayMinutes,
          priority: 3,
          locationKey: stop.candidateId,
          hours: [],
          startsAt: null,
          endsAt: null,
        }))}
        selectedIds={new Set(saved.stops.map((stop) => stop.candidateId))}
        stops={saved.stops}
      />
    </div>
  )
}

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { deleteItinerary, getItinerary } from '../api/itineraries'
import { MODE_LABELS } from '../api/labels'
import type { CatalogItem } from '../api/types'
import { useCity } from '../city/CityContext'
import { CityMap } from '../components/CityMap'
import { SkipList } from '../components/SkipList'
import { Timeline } from '../components/Timeline'

export function SavedDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const location = useLocation()
  const { cities } = useCity()
  const fromAlerts = (location.state as { from?: string } | null)?.from === 'alerts'
  const queryClient = useQueryClient()
  const itineraryId = Number(id)
  const [activeDay, setActiveDay] = useState(0)
  const query = useQuery({
    queryKey: ['itinerary', itineraryId],
    queryFn: () => getItinerary(itineraryId),
    enabled: Number.isFinite(itineraryId),
  })
  const remove = useMutation({
    mutationFn: () => deleteItinerary(itineraryId),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['notifications'] })
      void queryClient.invalidateQueries({ queryKey: ['notifications-unread'] })
      void queryClient.invalidateQueries({ queryKey: ['itineraries'] })
      navigate(fromAlerts ? '/alerts' : '/saved')
    },
  })

  const saved = query.data
  if (!saved) {
    return (
      <div className="trips-page">
        <p className="muted">Loading…</p>
      </div>
    )
  }

  const profile = cities.find((item) => item.id === saved.city)
  const zone = profile?.timezone ?? 'Europe/Dublin'
  const days = saved.days ?? []
  const day = days[activeDay] ?? days[0]
  const center: [number, number] = profile
    ? [profile.originLat, profile.originLng]
    : [saved.origin.lat, saved.origin.lng]

  return (
    <div className="trip-workspace">
      <div className="trip-toolbar">
        <p>
          <Link to={fromAlerts ? '/alerts' : '/saved'}>
            {fromAlerts ? 'Back to alerts' : 'Back to trips'}
          </Link>
        </p>
      </div>
      <div className="trip-stage">
        <CityMap
          items={saved.stops.map((stop) => ({
            id: stop.candidateId,
            kind: 'PLACE' as const,
            city: saved.city,
            name: stop.name,
            category: (stop.category as CatalogItem['category']) || 'LANDMARK',
            area: 'GRAFTON',
            lat: stop.lat,
            lng: stop.lng,
            description: stop.description ?? '',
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
          stops={day?.stops ?? saved.stops}
          center={center}
          timeZone={zone}
          transitName={profile?.transitName}
          currency={profile?.currency}
          origin={{
            name: saved.originName ?? profile?.originName ?? 'Origin',
            lat: saved.origin.lat,
            lng: saved.origin.lng,
          }}
        />
        <aside className="trip-legend">
          <p className="eyebrow">{profile?.name ?? saved.city}{profile ? ` · ${profile.country}` : ''}</p>
          <h1>{saved.title}</h1>
          <p>
            {saved.dayCount} {saved.dayCount === 1 ? 'day' : 'days'} · {saved.stops.length} stops ·{' '}
            {saved.walkMinutes} min on the way · {MODE_LABELS[saved.mode]}
            {saved.originName ? ` · from ${saved.originName}` : ''}
          </p>
          {days.length > 1 ? (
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
          ) : null}
          <Timeline
            stops={day?.stops ?? saved.stops}
            timeZone={zone}
            transitName={profile?.transitName}
            originName={saved.originName ?? profile?.originName}
          />
          <SkipList skipped={saved.skipped} keptCount={saved.stops.length} />
          <button type="button" className="secondary" onClick={() => remove.mutate()}>
            Delete this trip
          </button>
        </aside>
      </div>
    </div>
  )
}

import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { formatDay, formatTime } from '../api/dublinTime'
import { listItineraries } from '../api/itineraries'
import { MODE_LABELS } from '../api/labels'
import { useCity } from '../city/CityContext'
import type { SavedItinerary } from '../api/types'

export function SavedPage() {
  const { cities } = useCity()
  const query = useQuery({
    queryKey: ['itineraries'],
    queryFn: listItineraries,
  })
  const trips = query.data ?? []

  function profile(id: string | undefined) {
    return cities.find((item) => item.id === id)
  }

  function zone(id: string | undefined) {
    return profile(id)?.timezone ?? 'Europe/Dublin'
  }

  function columns(item: SavedItinerary) {
    if (item.days && item.days.length > 0) {
      return item.days
    }
    return [{ dayIndex: 0, stops: item.stops }]
  }

  return (
    <div className="trips-page">
      <header className="page-head">
        <h1>Your trips</h1>
        <p className="muted">
          Each card is a whole stay — one or more days in one city. Open it for the map, the times, and why each stop is there.
        </p>
      </header>
      {query.isError ? <p className="banner">Could not load trips.</p> : null}
      {query.isSuccess && trips.length === 0 ? (
        <p className="muted">Nothing saved yet. Open Plan, build a stay, then save it while signed in.</p>
      ) : null}
      <ul className="trip-stack">
        {trips.map((item) => {
          const cityName = profile(item.city)?.name ?? item.city
          return (
            <li key={item.id}>
              <Link className="trip-card" to={`/saved/${item.id}`}>
                <div className={`city-stripe stripe-${item.city ?? 'DUBLIN'}`} />
                <div className="trip-card-body">
                  <p className="eyebrow">
                    {cityName} · {formatDay(item.startAt, zone(item.city))}
                    {item.dayCount > 1 ? ` · ${item.dayCount} days` : ' · 1 day'}
                  </p>
                  <h2>{item.title}</h2>
                  <p className="muted">
                    {formatTime(item.startAt, zone(item.city))}–{formatTime(item.latestReturnAt, zone(item.city))} each day ·{' '}
                    {item.stops.length} stops · {item.walkMinutes} min on the way · {MODE_LABELS[item.mode]}
                  </p>
                  <div className="trip-days">
                    {columns(item).map((day, index) => (
                      <div key={day.dayIndex} className="trip-day">
                        <strong>Day {index + 1}</strong>
                        <ol>
                          {day.stops.slice(0, 4).map((stop) => (
                            <li key={stop.candidateId}>{stop.name}</li>
                          ))}
                          {day.stops.length > 4 ? <li>+{day.stops.length - 4} more</li> : null}
                        </ol>
                      </div>
                    ))}
                  </div>
                </div>
              </Link>
            </li>
          )
        })}
      </ul>
    </div>
  )
}

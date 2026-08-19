import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { formatDay, formatTime } from '../api/dublinTime'
import { disruptionTypeLabel, listDisruptions, listNotifications, markNotificationRead } from '../api/notifications'
import { useAuth } from '../auth/AuthContext'
import { useCity } from '../city/CityContext'
import { ApiErrorBanner } from '../components/ApiErrorBanner'

export function NotificationsPage() {
  const { city, cities } = useCity()
  const { signedIn } = useAuth()
  const queryClient = useQueryClient()
  const notices = useQuery({
    queryKey: ['disruptions', city.id],
    queryFn: () => listDisruptions(city.id),
  })
  const inbox = useQuery({
    queryKey: ['notifications'],
    queryFn: listNotifications,
    enabled: signedIn,
  })
  const read = useMutation({
    mutationFn: markNotificationRead,
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['notifications'] })
      void queryClient.invalidateQueries({ queryKey: ['notifications-unread'] })
    },
  })

  function cityName(id: string | null | undefined) {
    return cities.find((item) => item.id === id)?.name ?? id ?? ''
  }

  return (
    <div className="page">
      <header className="page-head">
        <h1>Alerts</h1>
        <p className="muted">
          Notices follow the city in the header — the same three kinds in every city
          (street works, transit, rain). If a notice hits a trip you already saved,
          the trip link is on that card. Saving a trip also sends a mock SMS and keeps
          a copy below; deleting the trip does not take that copy back.
        </p>
      </header>
      <ApiErrorBanner error={notices.error ?? inbox.error} />
      <h2 className="alert-section">{city.name} notices</h2>
      <ul className="inbox">
        {(notices.data ?? []).map((item) => (
          <li key={item.publicKey} className="inbox-card">
            <div className="inbox-meta">
              <span className="chip">{disruptionTypeLabel(item.type)}</span>
              <span className="muted">+{item.extraWalkMinutes} min</span>
            </div>
            <h2>{item.title}</h2>
            <p>{item.detail}</p>
            {(item.affectedTrips ?? []).length > 0 ? (
              <div className="inbox-actions">
                {(item.affectedTrips ?? []).map((trip) => (
                  <Link
                    key={trip.id}
                    className="text-link"
                    to={`/saved/${trip.id}`}
                    state={{ from: 'alerts' }}
                  >
                    Hits saved trip: {trip.title}
                  </Link>
                ))}
              </div>
            ) : null}
          </li>
        ))}
      </ul>
      {notices.data && notices.data.length === 0 ? (
        <p className="muted">No seeded notices for {city.name}.</p>
      ) : null}
      {signedIn ? (
        <details className="sent-mail">
          <summary>Sent messages</summary>
          <p className="muted">
            Copies of the mock SMS written when you saved a trip. They stay after you
            delete the trip; only the live link goes away.
          </p>
          <ul className="inbox">
            {(inbox.data ?? []).map((item) => (
              <li key={item.id} className={item.readAt ? 'inbox-card' : 'inbox-card unread'}>
                <div className="inbox-meta">
                  <span className="chip">{disruptionTypeLabel(item.type)}</span>
                  {item.city ? <span className="chip">{cityName(item.city)}</span> : null}
                  <span className="muted">{formatDay(item.createdAt)} {formatTime(item.createdAt)}</span>
                </div>
                <h2>{item.title}</h2>
                <p>{item.body}</p>
                <div className="inbox-actions">
                  {item.itineraryId ? (
                    <Link
                      className="text-link"
                      to={`/saved/${item.itineraryId}`}
                      state={{ from: 'alerts' }}
                    >
                      Open {item.itineraryTitle ?? 'this trip'}
                    </Link>
                  ) : (
                    <span className="muted">Saved trip was deleted.</span>
                  )}
                  {item.readAt ? null : (
                    <button type="button" className="secondary" onClick={() => read.mutate(item.id)}>
                      Mark read
                    </button>
                  )}
                </div>
              </li>
            ))}
          </ul>
          {inbox.data && inbox.data.length === 0 ? (
            <p className="muted">
              Nothing sent yet. Save a trip and matching notices for that city are
              copied here with a mock SMS.
            </p>
          ) : null}
        </details>
      ) : (
        <p className="muted">Sign in to see messages sent when you save a trip.</p>
      )}
    </div>
  )
}

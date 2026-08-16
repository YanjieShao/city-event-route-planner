import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { formatDublinTime } from '../api/dublinTime'
import { disruptionTypeLabel, listNotifications, markNotificationRead } from '../api/notifications'
import { ApiErrorBanner } from '../components/ApiErrorBanner'

export function NotificationsPage() {
  const queryClient = useQueryClient()
  const inbox = useQuery({
    queryKey: ['notifications'],
    queryFn: listNotifications,
  })
  const read = useMutation({
    mutationFn: markNotificationRead,
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['notifications'] })
      void queryClient.invalidateQueries({ queryKey: ['notifications-unread'] })
    },
  })

  return (
    <div className="narrow wide">
      <h1>Alerts</h1>
      <p className="muted">
        When rain, street works, or a Luas stoppage hits a saved walking day, the
        matcher writes an SMS-shaped alert. The send is mocked; the copy is
        built from extra walk minutes, not invented streets.
      </p>
      <ApiErrorBanner error={inbox.error} />
      <ul className="saved-list">
        {(inbox.data ?? []).map((item) => (
          <li key={item.id} className={item.readAt ? undefined : 'unread'}>
            <div>
              <span className="chip">{disruptionTypeLabel(item.type)}</span>
              <span className="chip">{item.channel}</span>
              <span className="chip">{item.generatedBy}</span>
              <h2>{item.title}</h2>
              <p>{item.body}</p>
              <p className="muted">{formatDublinTime(item.createdAt)}</p>
              {item.itineraryId ? <Link to={`/saved/${item.itineraryId}`}>Open itinerary</Link> : null}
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
        <p className="muted">Nothing yet. Save a Temple Bar or Grafton day to trigger a seeded incident.</p>
      ) : null}
    </div>
  )
}

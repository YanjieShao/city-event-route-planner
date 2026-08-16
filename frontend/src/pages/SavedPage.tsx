import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { listItineraries } from '../api/itineraries'
import { formatDublinTime } from '../api/dublinTime'

export function SavedPage() {
  const query = useQuery({
    queryKey: ['itineraries'],
    queryFn: listItineraries,
  })

  return (
    <div className="narrow">
      <h1>Saved days</h1>
      {query.isError ? <p className="banner">Could not load itineraries.</p> : null}
      <ul className="saved-list">
        {(query.data ?? []).map((item) => (
          <li key={item.id}>
            <Link to={`/saved/${item.id}`}>
              <strong>{item.title}</strong>
              <div className="muted">
                {formatDublinTime(item.startAt)} · {item.mode.replaceAll('_', ' ').toLowerCase()} · score {item.score}
              </div>
            </Link>
          </li>
        ))}
      </ul>
    </div>
  )
}

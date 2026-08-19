import { useQuery } from '@tanstack/react-query'
import { Link, NavLink, Outlet } from 'react-router-dom'
import { unreadNotificationCount } from '../api/notifications'
import type { CityId } from '../api/types'
import { useAuth } from '../auth/AuthContext'
import { useCity } from '../city/CityContext'

export function Shell() {
  const { signedIn, logout } = useAuth()
  const { city, cities, setCityId } = useCity()
  const unread = useQuery({
    queryKey: ['notifications-unread'],
    queryFn: unreadNotificationCount,
    enabled: signedIn,
  })
  const unreadCount = unread.data?.unread ?? 0

  return (
    <div className="app">
      <header className="masthead">
        <div className="brand">
          <Link to="/" className="wordmark">
            City Event Route Planner
          </Link>
          <label className="city-picker-wrap">
            <span className="sr-only">City you are exploring</span>
            <select
              className="city-picker"
              value={city.id}
              onChange={(event) => setCityId(event.target.value as CityId)}
              aria-label="City you are exploring"
            >
              {cities.map((item) => (
                <option key={item.id} value={item.id}>
                  {item.name}, {item.country}
                </option>
              ))}
            </select>
          </label>
          <span className="city-chip">walk + {city.transitName || 'transit'}</span>
        </div>
        <nav>
          <NavLink to="/">Explore</NavLink>
          <NavLink to="/plan">Plan</NavLink>
          {signedIn ? (
            <>
              <NavLink to="/saved">Trips</NavLink>
              <NavLink to="/alerts">
                Alerts{unreadCount > 0 ? ` (${unreadCount})` : ''}
              </NavLink>
              <button type="button" className="linkish" onClick={logout}>
                Sign out
              </button>
            </>
          ) : (
            <>
              <NavLink to="/login">Sign in</NavLink>
              <NavLink to="/register">Create account</NavLink>
            </>
          )}
        </nav>
      </header>
      <Outlet />
    </div>
  )
}

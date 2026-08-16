import { useQuery } from '@tanstack/react-query'
import { Link, NavLink, Outlet } from 'react-router-dom'
import { unreadNotificationCount } from '../api/notifications'
import { useAuth } from '../auth/AuthContext'

export function Shell() {
  const { signedIn, logout } = useAuth()
  const unread = useQuery({
    queryKey: ['notifications-unread'],
    queryFn: unreadNotificationCount,
    enabled: signedIn,
  })
  const unreadCount = unread.data?.unread ?? 0

  return (
    <div className="app">
      <header className="masthead">
        <Link to="/" className="wordmark">
          City Event Route Planner
        </Link>
        <nav>
          <NavLink to="/">Explore</NavLink>
          <NavLink to="/plan">Plan a day</NavLink>
          {signedIn ? (
            <>
              <NavLink to="/saved">Saved</NavLink>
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

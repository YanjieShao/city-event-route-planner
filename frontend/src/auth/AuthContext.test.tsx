import { afterEach, describe, expect, it, vi } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { AuthProvider, useAuth } from './AuthContext'
import { RequireAuth } from './RequireAuth'
import { setToken } from '../api/client'

function Probe() {
  const auth = useAuth()
  return (
    <div>
      <span>{auth.signedIn ? 'in' : 'out'}</span>
      <button type="button" onClick={() => void auth.login('a@b.ie', 'x')}>
        login
      </button>
      <button type="button" onClick={() => void auth.register('a@b.ie', 'x', 'A')}>
        register
      </button>
      <button type="button" onClick={auth.logout}>
        logout
      </button>
    </div>
  )
}

describe('auth context', () => {
  afterEach(() => {
    vi.unstubAllGlobals()
    localStorage.clear()
  })

  it('throws when useAuth is used outside the provider', () => {
    expect(() => render(<Probe />)).toThrow('useAuth must be used inside AuthProvider')
  })

  it('logs in, registers, and logs out', async () => {
    localStorage.clear()
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        status: 200,
        ok: true,
        text: async () => JSON.stringify({ accessToken: 'tok', expiresAt: '2030-01-01T00:00:00Z' }),
      }),
    )
    render(
      <AuthProvider>
        <Probe />
      </AuthProvider>,
    )
    expect(screen.getByText('out')).toBeInTheDocument()
    screen.getByText('login').click()
    expect(await screen.findByText('in')).toBeInTheDocument()
    screen.getByText('logout').click()
    await waitFor(() => expect(screen.getByText('out')).toBeInTheDocument())
    screen.getByText('register').click()
    expect(await screen.findByText('in')).toBeInTheDocument()
  })

  it('sends anonymous users to login', () => {
    setToken(null)
    render(
      <MemoryRouter initialEntries={['/saved']}>
        <AuthProvider>
          <Routes>
            <Route path="/login" element={<p>login page</p>} />
            <Route
              path="/saved"
              element={
                <RequireAuth>
                  <p>secret</p>
                </RequireAuth>
              }
            />
          </Routes>
        </AuthProvider>
      </MemoryRouter>,
    )
    expect(screen.getByText('login page')).toBeInTheDocument()
  })

  it('renders a signed-in route', () => {
    setToken('tok')
    render(
      <MemoryRouter initialEntries={['/saved']}>
        <AuthProvider>
          <Routes>
            <Route path="/login" element={<p>login page</p>} />
            <Route
              path="/saved"
              element={
                <RequireAuth>
                  <p>secret</p>
                </RequireAuth>
              }
            />
          </Routes>
        </AuthProvider>
      </MemoryRouter>,
    )
    expect(screen.getByText('secret')).toBeInTheDocument()
  })
})

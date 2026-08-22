import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { api, getToken, setToken } from './client'

describe('api client', () => {
  beforeEach(() => {
    localStorage.clear()
    vi.restoreAllMocks()
  })

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('attaches the stored bearer token', async () => {
    setToken('abc.def')
    const fetchMock = vi.fn().mockResolvedValue({
      status: 200,
      ok: true,
      text: async () => JSON.stringify({ id: 1 }),
    })
    vi.stubGlobal('fetch', fetchMock)

    await api('/api/catalog')

    const headers = fetchMock.mock.calls[0][1].headers as Headers
    expect(headers.get('Authorization')).toBe('Bearer abc.def')
  })

  it('turns a structured failure into an ApiError', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        status: 409,
        ok: false,
        statusText: 'Conflict',
        text: async () => JSON.stringify({ code: 'ITINERARY_INFEASIBLE', message: 'Start must be before return' }),
      }),
    )

    await expect(api('/api/plans', { method: 'POST', body: '{}' })).rejects.toMatchObject({
      name: 'ApiError',
      code: 'ITINERARY_INFEASIBLE',
      status: 409,
    })
  })

  it('returns undefined for 204', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        status: 204,
        ok: true,
        text: async () => '',
      }),
    )
    await expect(api('/api/itineraries/1', { method: 'DELETE' })).resolves.toBeUndefined()
  })

  it('treats an empty success body as null', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        status: 200,
        ok: true,
        text: async () => '',
      }),
    )
    await expect(api('/api/me')).resolves.toBeNull()
  })

  it('uses a generic code when the error body is empty', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        status: 500,
        ok: false,
        statusText: 'Server Error',
        text: async () => '',
      }),
    )
    await expect(api('/api/me')).rejects.toMatchObject({
      name: 'ApiError',
      code: 'INTERNAL_ERROR',
      message: 'Server Error',
      status: 500,
    })
  })

  it('drops a rejected token', async () => {
    setToken('stale')
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        status: 401,
        ok: false,
        statusText: 'Unauthorized',
        text: async () => JSON.stringify({ code: 'UNAUTHORIZED', message: 'Please sign in' }),
      }),
    )

    await expect(api('/api/itineraries')).rejects.toBeInstanceOf(Error)
    expect(getToken()).toBeNull()
  })
})

import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { searchCatalog } from './catalog'
import { listCities } from './cities'
import { deleteItinerary, getItinerary, listItineraries, saveItinerary } from './itineraries'
import { listDisruptions, listNotifications, markNotificationRead, unreadNotificationCount } from './notifications'
import { createPlan } from './plans'
import { searchStays } from './stays'

function jsonResponse(body: unknown, status = 200) {
  return {
    status,
    ok: status >= 200 && status < 300,
    statusText: 'OK',
    text: async () => (status === 204 || body === undefined ? '' : JSON.stringify(body)),
  }
}

describe('http wrappers', () => {
  beforeEach(() => {
    localStorage.clear()
    vi.restoreAllMocks()
  })

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('searches the catalog with defaults and optional filters', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(jsonResponse({ content: [] }))
      .mockResolvedValueOnce(jsonResponse({ content: [] }))
    vi.stubGlobal('fetch', fetchMock)

    await searchCatalog({})
    await searchCatalog({
      city: 'DUBLIN',
      q: 'park',
      category: 'PARK',
      area: 'GRAFTON',
      free: 'true',
      openOn: '2026-08-18',
      sort: 'name',
      page: 1,
      size: 10,
    })

    expect(String(fetchMock.mock.calls[0][0])).toContain('page=0')
    expect(String(fetchMock.mock.calls[0][0])).toContain('size=20')
    expect(String(fetchMock.mock.calls[1][0])).toContain('city=DUBLIN')
    expect(String(fetchMock.mock.calls[1][0])).toContain('q=park')
    expect(String(fetchMock.mock.calls[1][0])).toContain('category=PARK')
  })

  it('loads cities, stays, plans, trips, and alerts', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(jsonResponse([]))
      .mockResolvedValueOnce(jsonResponse([]))
      .mockResolvedValueOnce(jsonResponse({ days: [] }))
      .mockResolvedValueOnce(jsonResponse([]))
      .mockResolvedValueOnce(jsonResponse({ id: 3 }))
      .mockResolvedValueOnce(jsonResponse({ id: 3 }))
      .mockResolvedValueOnce(jsonResponse(undefined, 204))
      .mockResolvedValueOnce(jsonResponse([]))
      .mockResolvedValueOnce(jsonResponse([]))
      .mockResolvedValueOnce(jsonResponse({ unread: 2 }))
      .mockResolvedValueOnce(jsonResponse({ id: 9 }))
    vi.stubGlobal('fetch', fetchMock)

    await listCities()
    await searchStays('PRAGUE', '  Hotel Paris  ')
    await createPlan({ city: 'PRAGUE' } as never)
    await listItineraries()
    await getItinerary(3)
    await saveItinerary('Prague stay', { city: 'PRAGUE' } as never)
    await deleteItinerary(3)
    await listNotifications()
    await listDisruptions('KYOTO')
    await unreadNotificationCount()
    await markNotificationRead(9)

    expect(String(fetchMock.mock.calls[1][0])).toContain('city=PRAGUE')
    expect(String(fetchMock.mock.calls[1][0])).toContain('q=Hotel%20Paris')
    expect(String(fetchMock.mock.calls[8][0])).toContain('city=KYOTO')
    expect(fetchMock.mock.calls[6][1]).toMatchObject({ method: 'DELETE' })
    expect(fetchMock.mock.calls[10][1]).toMatchObject({ method: 'POST' })
  })
})

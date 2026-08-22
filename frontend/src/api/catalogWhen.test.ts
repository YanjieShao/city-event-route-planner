import { describe, expect, it } from 'vitest'
import { catalogKindLine, catalogStayAndPrice, catalogWhen } from './catalogWhen'
import type { CatalogItem } from './types'

const base: CatalogItem = {
  id: 'place:1',
  kind: 'PLACE',
  city: 'DUBLIN',
  name: 'Trinity College',
  category: 'LANDMARK',
  area: 'GRAFTON',
  lat: 53.34,
  lng: -6.26,
  description: 'Books.',
  free: true,
  admissionEur: 0,
  stayMinutes: 45,
  priority: 4,
  locationKey: 'place:1',
  hours: [{ dayOfWeek: 1, opensAt: '09:30:00', closesAt: '17:00:00' }],
  startsAt: null,
  endsAt: null,
}

describe('catalogWhen', () => {
  it('summarises daily opening hours', () => {
    expect(catalogWhen({
      ...base,
      hours: [
        { dayOfWeek: 1, opensAt: '09:30:00', closesAt: '17:00:00' },
        { dayOfWeek: 2, opensAt: '09:30:00', closesAt: '17:00:00' },
      ],
    })).toBe('Open 09:30–17:00 daily')
  })

  it('names a one-off event window', () => {
    expect(catalogWhen({
      ...base,
      kind: 'EVENT',
      hours: [],
      startsAt: '2026-08-18T10:00:00Z',
      endsAt: '2026-08-18T15:00:00Z',
    }, 'Europe/Dublin')).toMatch(/18 Aug/)
  })

  it('marks a repeating market as a date range', () => {
    expect(catalogWhen({
      ...base,
      kind: 'EVENT',
      hours: [],
      repeatsDaily: true,
      startsAt: '2026-08-18T10:00:00Z',
      endsAt: '2026-08-18T15:00:00Z',
      seriesEndsAt: '2026-08-27T15:00:00Z',
    }, 'Europe/Dublin')).toMatch(/18 Aug–27 Aug, daily/)
  })

  it('covers remaining catalogue copy', () => {
    expect(catalogWhen({
      ...base,
      hours: [],
      repeatsDaily: true,
      startsAt: '2026-08-18T10:00:00Z',
      endsAt: '2026-08-18T15:00:00Z',
    })).toMatch(/^Daily /)
    expect(catalogWhen({ ...base, hours: [] })).toBe('')
    expect(catalogWhen({
      ...base,
      hours: [
        { dayOfWeek: 1, opensAt: '09:00', closesAt: '17:00' },
        { dayOfWeek: 2, opensAt: '10:00:00', closesAt: '16:00:00' },
      ],
    })).toBe('Open 2 days a week')
    expect(catalogWhen({
      ...base,
      hours: [{ dayOfWeek: 1, opensAt: '9:00', closesAt: '5pm' }],
    })).toBe('Open 9:00–5pm daily')
    expect(catalogStayAndPrice(base, 'EUR')).toBe('45 min stay · free')
    expect(catalogStayAndPrice({ ...base, free: false, admissionEur: null }, 'EUR')).toBe('45 min stay')
    expect(catalogKindLine(base)).toContain('Place · Landmark')
    expect(catalogKindLine({ ...base, kind: 'EVENT', category: 'EVENT' })).toContain('Timed event')
  })
})

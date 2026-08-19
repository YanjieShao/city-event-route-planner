import { describe, expect, it } from 'vitest'
import { parseVisitLists, reconcileVisitPlaces, type VisitPlace } from '../city/VisitListContext'
import type { CatalogItem } from '../api/types'

describe('visit list storage', () => {
  it('keeps per-city lists and ignores junk', () => {
    const lists = parseVisitLists(JSON.stringify({
      DUBLIN: [{ id: 'place:1', name: 'Trinity College', description: 'Books.', category: 'LANDMARK', lat: 53.34, lng: -6.25 }],
      AMSTERDAM: [{ id: 7, name: 'bad' }],
      PRAGUE: [{ id: 'place:2', name: 'Charles Bridge' }],
    }))
    expect(lists.DUBLIN).toEqual([
      { id: 'place:1', name: 'Trinity College', description: 'Books.', category: 'LANDMARK', lat: 53.34, lng: -6.25 },
    ])
    expect(lists.AMSTERDAM).toEqual([])
    expect(lists.PRAGUE?.[0]).toMatchObject({ id: 'place:2', name: 'Charles Bridge', description: '', lat: 0, lng: 0 })
    expect(parseVisitLists('not-json')).toEqual({})
  })
})

describe('reconcileVisitPlaces', () => {
  const clock: CatalogItem = {
    id: 'event:20',
    kind: 'EVENT',
    city: 'PRAGUE',
    name: 'Astronomical Clock chime tour',
    category: 'EVENT',
    area: 'OLD_TOWN',
    lat: 50.087,
    lng: 14.421,
    description: 'Chimes.',
    free: true,
    admissionEur: null,
    stayMinutes: 20,
    priority: 4,
    locationKey: 'clock',
    hours: [],
    startsAt: '2026-08-19T10:00:00Z',
    endsAt: '2026-08-19T10:20:00Z',
    repeatsDaily: true,
    seriesEndsAt: '2026-08-27T10:20:00Z',
  }

  it('rewrites a collapsed event id to the surviving catalogue row', () => {
    const stored: VisitPlace[] = [
      { id: 'event:24', name: 'Astronomical Clock chime tour', description: '', category: 'EVENT', lat: 50.087, lng: 14.421 },
      { id: 'place:8', name: 'Charles Bridge', description: '', category: 'LANDMARK', lat: 50.086, lng: 14.411 },
    ]
    const catalog: CatalogItem[] = [
      clock,
      { ...clock, id: 'place:8', kind: 'PLACE', name: 'Charles Bridge', category: 'LANDMARK', locationKey: 'bridge', repeatsDaily: false },
    ]
    expect(reconcileVisitPlaces(stored, catalog).map((row) => row.id)).toEqual(['event:20', 'place:8'])
  })

  it('drops ids that are gone and unmatched', () => {
    expect(reconcileVisitPlaces(
      [{ id: 'event:99', name: 'Missing show', description: '', category: 'EVENT', lat: 0, lng: 0 }],
      [clock],
    )).toEqual([])
  })
})

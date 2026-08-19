import { describe, expect, it } from 'vitest'
import type { CatalogItem, CityInfo } from '../api/types'
import { localStaySuggestions, mergeStaySuggestions, remoteStaySuggestions, suggestionToOrigin } from './staySuggestions'

const PRAGUE: CityInfo = {
  id: 'PRAGUE',
  name: 'Prague',
  country: 'Czechia',
  timezone: 'Europe/Prague',
  currency: 'CZK',
  originName: 'Old Town Square',
  originLat: 50.087,
  originLng: 14.4208,
  transitName: 'tram',
}

const bridge: CatalogItem = {
  id: 'place:8',
  kind: 'PLACE',
  city: 'PRAGUE',
  name: 'Charles Bridge',
  category: 'LANDMARK',
  area: 'OLD_TOWN',
  lat: 50.086,
  lng: 14.411,
  description: '',
  free: true,
  admissionEur: null,
  stayMinutes: 45,
  priority: 5,
  locationKey: 'bridge',
  hours: [],
  startsAt: null,
  endsAt: null,
}

describe('stay suggestions', () => {
  it('always lists the meeting point and filters the catalogue by name', () => {
    const rows = localStaySuggestions('charles', PRAGUE, [bridge])
    expect(rows[0]).toMatchObject({ name: 'Old Town Square', kind: 'city' })
    expect(rows.map((row) => row.name)).toContain('Charles Bridge')
    expect(localStaySuggestions('zzz', PRAGUE, [bridge]).map((row) => row.name)).toEqual(['Old Town Square'])
  })

  it('appends geocoded hotels without duplicating a catalogue coordinate', () => {
    const local = localStaySuggestions('charles', PRAGUE, [bridge])
    const remote = remoteStaySuggestions([
      { name: 'Hotel Paris', lat: 50.0875, lng: 14.426 },
      { name: 'On the bridge', lat: 50.086, lng: 14.411 },
    ])
    expect(mergeStaySuggestions(local, remote).map((row) => row.name)).toEqual([
      'Old Town Square',
      'Charles Bridge',
      'Hotel Paris',
    ])
  })

  it('maps a suggestion to a stored origin', () => {
    expect(suggestionToOrigin({
      id: 'search:1',
      name: 'Hotel Paris',
      detail: 'Hotel / address',
      lat: 50.0875,
      lng: 14.426,
      kind: 'search',
    })).toEqual({
      name: 'Hotel Paris',
      lat: 50.0875,
      lng: 14.426,
      kind: 'search',
    })
  })
})

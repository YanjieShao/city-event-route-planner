import { describe, expect, it } from 'vitest'
import type { CityInfo } from '../api/types'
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

describe('stay suggestions', () => {
  it('lists only the meeting point locally, never catalogue sights', () => {
    const rows = localStaySuggestions('', PRAGUE)
    expect(rows).toHaveLength(1)
    expect(rows[0]).toMatchObject({ name: 'Old Town Square', kind: 'city' })
    expect(localStaySuggestions('paris', PRAGUE)).toEqual([])
    expect(localStaySuggestions('old', PRAGUE).map((row) => row.name)).toEqual(['Old Town Square'])
  })

  it('appends named hotels without duplicating the meeting-point coordinate', () => {
    const local = localStaySuggestions('', PRAGUE)
    const remote = remoteStaySuggestions([
      { name: 'Hotel Paris Prague', lat: 50.0876, lng: 14.4272 },
      { name: 'Square hotel', lat: 50.087, lng: 14.4208 },
    ])
    expect(mergeStaySuggestions(local, remote).map((row) => row.name)).toEqual([
      'Old Town Square',
      'Hotel Paris Prague',
    ])
  })

  it('maps a hotel suggestion to a stored origin', () => {
    expect(suggestionToOrigin({
      id: 'search:1',
      name: 'Hotel Paris Prague',
      detail: 'Hotel',
      lat: 50.0876,
      lng: 14.4272,
      kind: 'search',
    })).toEqual({
      name: 'Hotel Paris Prague',
      lat: 50.0876,
      lng: 14.4272,
      kind: 'search',
    })
  })
})

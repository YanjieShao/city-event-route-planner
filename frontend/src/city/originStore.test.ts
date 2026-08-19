import { describe, expect, it } from 'vitest'
import { cityMeetingPoint, parseOrigins } from './originStore'
import type { CityInfo } from '../api/types'

const DUBLIN: CityInfo = {
  id: 'DUBLIN',
  name: 'Dublin',
  country: 'Ireland',
  timezone: 'Europe/Dublin',
  currency: 'EUR',
  originName: 'Grafton Street',
  originLat: 53.342,
  originLng: -6.2597,
  transitName: 'Luas',
}

describe('origin storage', () => {
  it('keeps a typed hotel per city', () => {
    const stored = parseOrigins(JSON.stringify({
      DUBLIN: { name: 'Hotel near Heuston', lat: 53.346, lng: -6.294, kind: 'search' },
      AMSTERDAM: { name: 7 },
    }))
    expect(stored.DUBLIN).toEqual({
      name: 'Hotel near Heuston',
      lat: 53.346,
      lng: -6.294,
      kind: 'search',
    })
    expect(stored.AMSTERDAM).toBeUndefined()
    expect(cityMeetingPoint(DUBLIN).name).toBe('Grafton Street')
    expect(parseOrigins('not-json')).toEqual({})
  })

  it('treats an old map-click stay as a typed search stay', () => {
    const stored = parseOrigins(JSON.stringify({
      DUBLIN: { name: 'Custom pin', lat: 53.35, lng: -6.26, kind: 'map' },
    }))
    expect(stored.DUBLIN?.kind).toBe('search')
  })
})

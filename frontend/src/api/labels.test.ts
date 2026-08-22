import { describe, expect, it } from 'vitest'
import { areaLabel, hopLabel, includeTag, priceLabel, travelLabel, waitLabel } from './labels'

describe('hop and wait copy', () => {
  it('names the previous point for a hop', () => {
    expect(hopLabel('Hotel near Heuston', 90, 'WALK', 'Luas')).toBe('from Hotel near Heuston: walk 90 min')
    expect(hopLabel('EPIC', 12, 'TRANSIT', 'Luas')).toBe('from EPIC: Luas ~12 min')
    expect(hopLabel(undefined, 8)).toBe('walk 8 min')
    expect(travelLabel(20, 'TRANSIT', 'tram')).toBe('tram ~20 min')
  })

  it('treats wait as leftover after the commute', () => {
    expect(waitLabel(0)).toBe('')
    expect(waitLabel(18)).toBe(' · wait 18 min at the door (leave 18 min later)')
  })

  it('labels areas, prices, and include reasons', () => {
    expect(areaLabel('GRAFTON')).toBe('Grafton Street')
    expect(areaLabel('UNKNOWN_QUARTER')).toBe('UNKNOWN QUARTER')
    expect(priceLabel({ free: true, admissionEur: 12 }, 'EUR')).toBe('free')
    expect(priceLabel({ free: false, admissionEur: null }, 'EUR')).toBe('')
    expect(priceLabel({ free: false, admissionEur: 12 }, 'EUR')).toContain('12')
    expect(priceLabel({ free: false, admissionEur: 500 }, 'JPY')).not.toContain('.')
    expect(includeTag(null)).toBeNull()
    expect(includeTag('USER_PICKED')).toBe('On your list')
    expect(includeTag('SOMETHING_ELSE')).toBeNull()
  })
})

import { describe, expect, it } from 'vitest'
import { disruptionTypeLabel } from './notifications'

describe('disruptionTypeLabel', () => {
  it('names the three incident kinds', () => {
    expect(disruptionTypeLabel('WEATHER')).toBe('Weather')
    expect(disruptionTypeLabel('ROAD_CLOSURE')).toBe('Road closure')
    expect(disruptionTypeLabel('TRANSIT')).toBe('Transit')
    expect(disruptionTypeLabel('OTHER')).toBe('OTHER')
  })
})

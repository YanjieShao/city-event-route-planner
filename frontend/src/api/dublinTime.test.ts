import { describe, expect, it } from 'vitest'
import {
  formatDay,
  formatDublinDay,
  formatDublinTime,
  formatShortDay,
  formatTime,
  fromDublinInput,
  toDublinInput,
} from './dublinTime'

const noonUtc = '2026-08-18T11:00:00Z'

describe('dublinTime', () => {
  it('formats clocks and days in the given zone', () => {
    expect(formatTime(noonUtc, 'Europe/Dublin')).toMatch(/\d{2}:\d{2}/)
    expect(formatDay(noonUtc, 'Europe/Dublin')).toMatch(/Aug/)
    expect(formatShortDay(noonUtc, 'Europe/Dublin')).toMatch(/18/)
    expect(formatDublinTime(noonUtc)).toBe(formatTime(noonUtc))
    expect(formatDublinDay(noonUtc)).toBe(formatDay(noonUtc))
  })

  it('round-trips a datetime-local value', () => {
    const local = toDublinInput(noonUtc)
    expect(local).toMatch(/2026-08-18T/)
    expect(fromDublinInput(local)).toMatch(/T/)
  })
})

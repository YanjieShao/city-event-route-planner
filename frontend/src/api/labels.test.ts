import { describe, expect, it } from 'vitest'
import { hopLabel, waitLabel } from './labels'

describe('hop and wait copy', () => {
  it('names the previous point for a hop', () => {
    expect(hopLabel('Hotel near Heuston', 90, 'WALK', 'Luas')).toBe('from Hotel near Heuston: walk 90 min')
    expect(hopLabel('EPIC', 12, 'TRANSIT', 'Luas')).toBe('from EPIC: Luas ~12 min')
  })

  it('treats wait as leftover after the commute', () => {
    expect(waitLabel(0)).toBe('')
    expect(waitLabel(18)).toBe(' · wait 18 min at the door (leave 18 min later)')
  })
})

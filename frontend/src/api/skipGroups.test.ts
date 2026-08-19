import { describe, expect, it } from 'vitest'
import { groupSkips } from './skipGroups'

describe('groupSkips', () => {
  it('writes one museum sentence instead of repeating the same reason', () => {
    const groups = groupSkips([
      {
        candidateId: 'a',
        name: 'Dublinia',
        reason: 'LOWER_PRIORITY',
        detail: 'x',
        category: 'MUSEUM',
      },
      {
        candidateId: 'b',
        name: 'EPIC',
        reason: 'LOWER_PRIORITY',
        detail: 'x',
        category: 'MUSEUM',
      },
    ])
    expect(groups).toHaveLength(1)
    expect(groups[0].heading).toContain('Dublinia, EPIC')
    expect(groups[0].heading).toContain('must-see rank is lower')
  })
})

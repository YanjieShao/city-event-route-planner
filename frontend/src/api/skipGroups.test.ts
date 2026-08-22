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

  it('groups other skip reasons into one sentence each', () => {
    const groups = groupSkips([
      { candidateId: 'a', name: 'Guinness', reason: 'TOO_FAR', detail: 'x', category: 'LANDMARK' },
      { candidateId: 'b', name: 'Kilmainham', reason: 'CLOSED', detail: 'x', category: 'MUSEUM' },
      { candidateId: 'c', name: 'Howth', reason: 'STAY_PAST_CLOSE', detail: 'x', category: 'PARK' },
      { candidateId: 'd', name: 'Dalkey', reason: 'CANNOT_RETURN', detail: 'x', category: 'LANDMARK' },
      { candidateId: 'e', name: 'Market', reason: 'TIME_CONFLICT', detail: 'x', category: 'EVENT' },
      { candidateId: 'f', name: 'Castle tour', reason: 'DUPLICATE_LOCATION', detail: 'x', category: 'LANDMARK' },
      { candidateId: 'g', name: 'Extra', reason: 'OTHER', detail: 'x', category: 'FOOD' },
      { candidateId: 'h', name: 'Hugh Lane', reason: 'LOWER_PRIORITY', detail: 'x', category: 'GALLERY' },
      { candidateId: 'i', name: 'Unknown café', reason: 'LOWER_PRIORITY', detail: 'x', category: null },
    ])
    expect(groups.map((row) => row.heading).join('\n')).toContain('galleries were left out')
    expect(groups.map((row) => row.heading).join('\n')).toContain('places were left out')
    expect(groups.some((row) => row.heading.startsWith('Too far'))).toBe(true)
    expect(groups.some((row) => row.heading.startsWith('Closed'))).toBe(true)
    expect(groups.some((row) => row.heading.includes('past closing'))).toBe(true)
    expect(groups.some((row) => row.heading.includes('latest return'))).toBe(true)
    expect(groups.some((row) => row.heading.includes('Clashes'))).toBe(true)
    expect(groups.some((row) => row.heading.includes('Same place'))).toBe(true)
    expect(groups.some((row) => row.heading.includes('were left out.'))).toBe(true)
  })
})

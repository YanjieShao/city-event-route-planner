import { describe, expect, it } from 'vitest'
import { skipReasonLabel } from './skipReasons'

describe('skipReasonLabel', () => {
  it('maps solver codes to a sentence the map UI can show', () => {
    expect(skipReasonLabel('TOO_FAR')).toBe('Too far to walk')
    expect(skipReasonLabel('TIME_CONFLICT')).toBe('Clashes with a selected stop')
    expect(skipReasonLabel('LOWER_PRIORITY')).toBe('Left out for higher-priority stops')
  })
})

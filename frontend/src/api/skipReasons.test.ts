import { describe, expect, it } from 'vitest'
import { skipReasonLabel } from './skipReasons'

describe('skipReasonLabel', () => {
  it('maps solver codes to a sentence the map UI can show', () => {
    expect(skipReasonLabel('TOO_FAR')).toBe('Too far to walk')
    expect(skipReasonLabel('TIME_CONFLICT')).toBe('Clashes with a selected stop')
    expect(skipReasonLabel('LOWER_PRIORITY')).toBe('Left out for higher-priority stops')
    expect(skipReasonLabel('CLOSED')).toBe('Closed that day')
    expect(skipReasonLabel('STAY_PAST_CLOSE')).toBe('Stay would run past closing')
    expect(skipReasonLabel('CANNOT_RETURN')).toBe('Would miss the return time')
    expect(skipReasonLabel('DUPLICATE_LOCATION')).toBe('Same place as another stop')
    expect(skipReasonLabel('CUSTOM')).toBe('CUSTOM')
  })
})

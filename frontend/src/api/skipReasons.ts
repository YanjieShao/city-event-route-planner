const LABELS: Record<string, string> = {
  CLOSED: 'Closed that day',
  STAY_PAST_CLOSE: 'Stay would run past closing',
  TOO_FAR: 'Too far to walk',
  CANNOT_RETURN: 'Would miss the return time',
  TIME_CONFLICT: 'Clashes with a selected stop',
  LOWER_PRIORITY: 'Left out for higher-priority stops',
  DUPLICATE_LOCATION: 'Same place as another stop',
}

export function skipReasonLabel(reason: string): string {
  return LABELS[reason] ?? reason
}

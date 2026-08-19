export function formatTime(iso: string, timeZone = 'Europe/Dublin'): string {
  return new Intl.DateTimeFormat('en-IE', {
    timeZone,
    hour: '2-digit',
    minute: '2-digit',
    hour12: false,
  }).format(new Date(iso))
}

export function formatDay(iso: string, timeZone = 'Europe/Dublin'): string {
  return new Intl.DateTimeFormat('en-IE', {
    timeZone,
    weekday: 'short',
    day: 'numeric',
    month: 'short',
  }).format(new Date(iso))
}

export function formatShortDay(iso: string, timeZone = 'Europe/Dublin'): string {
  return new Intl.DateTimeFormat('en-IE', {
    timeZone,
    day: 'numeric',
    month: 'short',
  }).format(new Date(iso))
}

export function formatDublinTime(iso: string): string {
  return formatTime(iso)
}

export function formatDublinDay(iso: string): string {
  return formatDay(iso)
}

export function toDublinInput(iso: string): string {
  const parts = new Intl.DateTimeFormat('en-GB', {
    timeZone: 'Europe/Dublin',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false,
  }).formatToParts(new Date(iso))
  const grab = (type: string) => parts.find((part) => part.type === type)?.value ?? ''
  return `${grab('year')}-${grab('month')}-${grab('day')}T${grab('hour')}:${grab('minute')}`
}

export function fromDublinInput(value: string): string {
  return new Date(value).toISOString()
}

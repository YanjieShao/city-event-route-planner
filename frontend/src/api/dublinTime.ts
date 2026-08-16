const dublin = new Intl.DateTimeFormat('en-IE', {
  timeZone: 'Europe/Dublin',
  hour: '2-digit',
  minute: '2-digit',
  hour12: false,
})

export function formatDublinTime(iso: string): string {
  return dublin.format(new Date(iso))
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

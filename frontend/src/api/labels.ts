import type { CityId, OptimizationMode, PlaceCategory } from './types'

export const CITY_AREAS: Record<CityId, string[]> = {
  DUBLIN: [
    'GRAFTON',
    'TEMPLE_BAR',
    'DOCKLANDS',
    'PHOENIX_PARK',
    'SMITHFIELD',
    'ST_STEPHENS_GREEN',
    'GEORGIAN',
    'KILMAINHAM',
  ],
  AMSTERDAM: ['CENTRUM', 'JORDAAN', 'MUSEUMPLEIN', 'DE_PIJP', 'CANAL_RING'],
  PRAGUE: ['OLD_TOWN', 'JOSEFOV', 'LESSER_TOWN', 'CASTLE', 'VINOHRADY'],
  KYOTO: ['HIGASHIYAMA', 'GION', 'ARASHIYAMA', 'NAKAGYO', 'FUSHIMI', 'STATION'],
}

export const AREA_LABELS: Record<string, string> = {
  GRAFTON: 'Grafton Street',
  TEMPLE_BAR: 'Temple Bar',
  DOCKLANDS: 'Docklands',
  PHOENIX_PARK: 'Phoenix Park',
  SMITHFIELD: 'Smithfield',
  ST_STEPHENS_GREEN: "St Stephen's Green",
  GEORGIAN: 'Georgian Quarter',
  KILMAINHAM: 'Kilmainham',
  CENTRUM: 'Centrum',
  JORDAAN: 'Jordaan',
  MUSEUMPLEIN: 'Museumplein',
  DE_PIJP: 'De Pijp',
  CANAL_RING: 'Canal Ring',
  OLD_TOWN: 'Old Town',
  JOSEFOV: 'Josefov',
  LESSER_TOWN: 'Lesser Town',
  CASTLE: 'Castle',
  VINOHRADY: 'Vinohrady',
  HIGASHIYAMA: 'Higashiyama',
  GION: 'Gion',
  ARASHIYAMA: 'Arashiyama',
  NAKAGYO: 'Nakagyo',
  FUSHIMI: 'Fushimi',
  STATION: 'Station',
}

export function areaLabel(area: string): string {
  return AREA_LABELS[area] ?? area.replaceAll('_', ' ')
}

export const MODE_LABELS: Record<OptimizationMode, string> = {
  PRIORITY_FIRST: 'Priority first',
  SHORTEST_DISTANCE: 'Shortest distance',
  MAXIMUM_ATTRACTIONS: 'Maximum attractions',
}

export const CATEGORY_LABELS: Record<PlaceCategory, string> = {
  LANDMARK: 'Landmark',
  PARK: 'Park',
  MUSEUM: 'Museum',
  GALLERY: 'Gallery',
  EXHIBITION: 'Exhibition',
  CAFE: 'Café',
  FOOD: 'Food',
  PUB: 'Pub',
  EVENT: 'Event',
}

export function priceLabel(
  item: { free: boolean; admissionEur: number | null },
  currency: string,
): string {
  if (item.free) {
    return 'free'
  }
  if (item.admissionEur == null) {
    return ''
  }
  return new Intl.NumberFormat('en', {
    style: 'currency',
    currency,
    maximumFractionDigits: currency === 'JPY' ? 0 : 2,
  }).format(item.admissionEur)
}

export const SORT_OPTIONS = [
  { value: 'name', label: 'Name (A–Z)' },
  { value: 'stayMinutes', label: 'Stay duration (short → long)' },
  { value: 'admissionEur', label: 'Price (low → high)' },
  { value: 'priority', label: 'Must-see ranking (high → low)' },
]

export const INCLUDE_LABELS: Record<string, string> = {
  USER_PICKED: 'On your list',
  CITY_RANKING: 'City ranking',
  LEFTOVER_FILL: 'Leftover hours',
  BREAK: 'Break',
  LUNCH: 'Lunch',
  CLOSING_SOON: 'Closes soon',
}

export function includeTag(reason?: string | null): string | null {
  if (!reason) {
    return null
  }
  return INCLUDE_LABELS[reason] ?? null
}

export function travelLabel(
  minutes: number,
  mode?: string | null,
  transitName = 'transit',
): string {
  if (mode === 'TRANSIT') {
    return `${transitName} ~${minutes} min`
  }
  return `walk ${minutes} min`
}

export function hopLabel(
  fromName: string | undefined,
  minutes: number,
  mode?: string | null,
  transitName = 'transit',
): string {
  const travel = travelLabel(minutes, mode, transitName)
  return fromName ? `from ${fromName}: ${travel}` : travel
}

export function waitLabel(waitMinutes: number): string {
  if (waitMinutes <= 0) {
    return ''
  }
  return ` · wait ${waitMinutes} min at the door (leave ${waitMinutes} min later)`
}

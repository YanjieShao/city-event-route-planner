export type CityId = 'DUBLIN' | 'AMSTERDAM' | 'PRAGUE' | 'KYOTO'

export type PlaceCategory =
  | 'LANDMARK'
  | 'PARK'
  | 'MUSEUM'
  | 'GALLERY'
  | 'EXHIBITION'
  | 'CAFE'
  | 'FOOD'
  | 'PUB'
  | 'EVENT'

export type Area = string

export type SpringPage<T> = {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export type CityInfo = {
  id: CityId
  name: string
  country: string
  timezone: string
  currency: string
  originName: string
  originLat: number
  originLng: number
  transitName?: string
}

export type CatalogItem = {
  id: string
  kind: 'PLACE' | 'EVENT'
  city: CityId
  name: string
  category: PlaceCategory
  area: Area
  lat: number
  lng: number
  description: string
  free: boolean
  admissionEur: number | null
  stayMinutes: number
  priority: number
  locationKey: string
  hours: { dayOfWeek: number; opensAt: string; closesAt: string }[]
  startsAt: string | null
  endsAt: string | null
  repeatsDaily?: boolean
  seriesEndsAt?: string | null
}

export type TokenResponse = {
  accessToken: string
  expiresAt: string
}

export type PlanStop = {
  dayIndex?: number
  candidateId: string
  name: string
  lat: number
  lng: number
  arriveAt: string
  departAt: string
  walkMinutes: number
  waitMinutes: number
  stayMinutes: number
  category?: PlaceCategory | string | null
  travelMode?: 'WALK' | 'TRANSIT' | string | null
  description?: string | null
  includeReason?: string | null
  includeDetail?: string | null
}

export type PlanSkip = {
  candidateId: string
  name: string
  reason: string
  detail: string
  category: PlaceCategory | null
}

export type PlanDay = {
  dayIndex: number
  date: string
  startAt: string
  latestReturnAt: string
  score: number
  walkMinutes: number
  stops: PlanStop[]
}

export type OptimizationMode = 'PRIORITY_FIRST' | 'SHORTEST_DISTANCE' | 'MAXIMUM_ATTRACTIONS'

export type PlanResponse = {
  city: CityId
  origin: { lat: number; lng: number }
  originName?: string | null
  startDate: string
  dayCount: number
  startAt: string
  latestReturnAt: string
  mode: OptimizationMode
  score: number
  totalWalkMinutes: number
  days: PlanDay[]
  stops: PlanStop[]
  skipped: PlanSkip[]
  explanation: string
  generatedBy: string
  hints?: string[]
}

export type PlanRequest = {
  city?: CityId
  origin?: { lat: number; lng: number }
  startAt?: string
  latestReturnAt?: string
  startDate?: string
  dayCount?: number
  windowStart?: string
  windowEnd?: string
  candidateIds?: string[]
  mustSeeIds?: string[]
  preferredCategories?: PlaceCategory[]
  maxLegWalkMinutes?: number
  mode?: OptimizationMode
  includeBreaks?: boolean
  rankingSpareHours?: boolean
  frontLoadFill?: boolean
  originName?: string
}

export type SavedItinerary = {
  id: number
  title: string
  status: string
  city: CityId
  origin: { lat: number; lng: number }
  originName?: string | null
  startAt: string
  latestReturnAt: string
  dayCount: number
  mode: OptimizationMode
  score: number
  walkMinutes: number
  explanation: string | null
  generatedBy: string | null
  createdAt: string
  days: { dayIndex: number; stops: PlanStop[] }[]
  stops: PlanStop[]
  skipped: PlanSkip[]
}

export type DisruptionType = 'WEATHER' | 'ROAD_CLOSURE' | 'TRANSIT'

export type UserNotification = {
  id: number
  itineraryId: number | null
  itineraryTitle: string | null
  city?: CityId | string | null
  type: DisruptionType
  channel: 'SMS' | 'IN_APP'
  title: string
  body: string
  generatedBy: string
  readAt: string | null
  createdAt: string
}

export type AffectedTrip = {
  id: number
  title: string
}

export type CityDisruption = {
  publicKey: string
  city: CityId
  type: DisruptionType
  area: string | null
  title: string
  detail: string
  extraWalkMinutes: number
  startsAt: string
  endsAt: string
  affectedTrips?: AffectedTrip[]
}

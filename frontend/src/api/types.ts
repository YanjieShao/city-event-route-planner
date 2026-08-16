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

export type Area =
  | 'GRAFTON'
  | 'TEMPLE_BAR'
  | 'DOCKLANDS'
  | 'PHOENIX_PARK'
  | 'SMITHFIELD'
  | 'ST_STEPHENS_GREEN'
  | 'GEORGIAN'
  | 'KILMAINHAM'

export type SpringPage<T> = {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export type CatalogItem = {
  id: string
  kind: 'PLACE' | 'EVENT'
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
}

export type TokenResponse = {
  accessToken: string
  expiresAt: string
}

export type PlanStop = {
  candidateId: string
  name: string
  lat: number
  lng: number
  arriveAt: string
  departAt: string
  walkMinutes: number
  waitMinutes: number
  stayMinutes: number
}

export type PlanSkip = {
  candidateId: string
  name: string
  reason: string
  detail: string
}

export type OptimizationMode = 'PRIORITY_FIRST' | 'SHORTEST_DISTANCE' | 'MAXIMUM_ATTRACTIONS'

export type PlanResponse = {
  origin: { lat: number; lng: number }
  startAt: string
  latestReturnAt: string
  mode: OptimizationMode
  score: number
  totalWalkMinutes: number
  stops: PlanStop[]
  skipped: PlanSkip[]
  explanation: string
  generatedBy: string
}

export type PlanRequest = {
  origin?: { lat: number; lng: number }
  startAt: string
  latestReturnAt: string
  candidateIds?: string[]
  preferredCategories?: PlaceCategory[]
  maxLegWalkMinutes?: number
  mode?: OptimizationMode
}

export type SavedItinerary = {
  id: number
  title: string
  status: string
  origin: { lat: number; lng: number }
  startAt: string
  latestReturnAt: string
  mode: OptimizationMode
  score: number
  walkMinutes: number
  explanation: string | null
  generatedBy: string | null
  createdAt: string
  stops: PlanStop[]
  skipped: PlanSkip[]
}

export type DisruptionType = 'WEATHER' | 'ROAD_CLOSURE' | 'TRANSIT'

export type UserNotification = {
  id: number
  itineraryId: number | null
  type: DisruptionType
  channel: 'SMS' | 'IN_APP'
  title: string
  body: string
  generatedBy: string
  readAt: string | null
  createdAt: string
}

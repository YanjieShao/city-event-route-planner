import { api } from './client'
import type { CityId, CityDisruption, UserNotification } from './types'

export function listNotifications(): Promise<UserNotification[]> {
  return api('/api/notifications')
}

export function listDisruptions(city: CityId): Promise<CityDisruption[]> {
  return api(`/api/disruptions?city=${encodeURIComponent(city)}`)
}

export function unreadNotificationCount(): Promise<{ unread: number }> {
  return api('/api/notifications/unread-count')
}

export function markNotificationRead(id: number): Promise<UserNotification> {
  return api(`/api/notifications/${id}/read`, { method: 'POST' })
}

const TYPE_LABELS: Record<string, string> = {
  WEATHER: 'Weather',
  ROAD_CLOSURE: 'Road closure',
  TRANSIT: 'Transit',
}

export function disruptionTypeLabel(type: string): string {
  return TYPE_LABELS[type] ?? type
}

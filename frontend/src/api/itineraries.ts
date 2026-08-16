import { api } from './client'
import type { PlanRequest, SavedItinerary } from './types'

export function listItineraries(): Promise<SavedItinerary[]> {
  return api('/api/itineraries')
}

export function getItinerary(id: number): Promise<SavedItinerary> {
  return api(`/api/itineraries/${id}`)
}

export function saveItinerary(title: string, plan: PlanRequest): Promise<SavedItinerary> {
  return api('/api/itineraries', {
    method: 'POST',
    body: JSON.stringify({ title, plan }),
  })
}

export function deleteItinerary(id: number): Promise<void> {
  return api(`/api/itineraries/${id}`, { method: 'DELETE' })
}

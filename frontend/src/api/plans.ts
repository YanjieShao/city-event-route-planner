import { api } from './client'
import type { PlanRequest, PlanResponse } from './types'

export function createPlan(body: PlanRequest): Promise<PlanResponse> {
  return api('/api/plans', { method: 'POST', body: JSON.stringify(body) })
}

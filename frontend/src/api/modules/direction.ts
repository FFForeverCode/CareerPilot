import { API } from '@/mock/api.js'
import { request, useMock } from '../client'
import { fromMock } from '../mockAdapter'
import type { ApiResult } from '../types'

interface Direction {
  id: number
  name: string
  category: string
  tags: string[]
  summary: string
  actions: string[]
  offline?: boolean
}

interface DirectionsPage {
  recommendation: { needAssessment: boolean; list: (Direction & { score: number; reason: string })[] }
  favorites: Direction[]
  favoriteIds: number[]
}

export async function getDirectionsPage(userId: number): Promise<ApiResult<DirectionsPage>> {
  if (useMock) return fromMock(API.getDirectionsPage(userId))
  return request('GET', '/directions')
}

export async function toggleFavorite(userId: number, directionId: number): Promise<ApiResult> {
  if (useMock) return fromMock(API.toggleFavorite(userId, directionId))
  return request('POST', `/directions/${directionId}/favorite`)
}

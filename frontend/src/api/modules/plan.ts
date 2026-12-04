import { API } from '@/mock/api.js'
import { request, useMock } from '../client'
import { fromMock } from '../mockAdapter'
import type { ApiResult, PlanDetail, PlanSummary, Role } from '../types'

export async function listPlans(userId: number): Promise<ApiResult<{ plans: PlanSummary[]; limit: number }>> {
  if (useMock) return fromMock(API.listPlans(userId))
  return request('GET', '/plans')
}

export async function getPlanDetail(userId: number, role: Role, planId: number): Promise<ApiResult<PlanDetail>> {
  if (useMock) return fromMock(API.getPlanDetail(userId, role, planId))
  const response = await request<PlanDetail['plan'] & { comment: PlanDetail['comment']; ownerName?: string }>('GET', `/plans/${planId}`)
  if (!response.success || !response.data) return { ...response, data: null }
  const { comment, ownerName, ...plan } = response.data
  return { ...response, data: { plan, comment, ownerName, teacherName: comment?.teacherName } }
}

export async function deletePlan(userId: number, planId: number): Promise<ApiResult<null>> {
  if (useMock) return fromMock(API.deletePlan(userId, planId))
  return request('DELETE', `/plans/${planId}`)
}

export async function saveComment(planId: number, content: string, confirm: boolean): Promise<ApiResult> {
  if (useMock) return fromMock(API.saveComment(planId, content))
  return request('PUT', `/plans/${planId}/comment`, { content, confirm })
}

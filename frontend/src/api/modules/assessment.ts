import { API } from '@/mock/api.js'
import { request, useMock } from '../client'
import { fromMock } from '../mockAdapter'
import type { ApiResult, AssessmentResult } from '../types'

interface AssessmentPage {
  questions: { id: number; stem: string; optionA: string; optionB: string }[]
  available: boolean
  text?: string | null
}

export async function getAssessmentPage(): Promise<ApiResult<AssessmentPage>> {
  if (useMock) return fromMock(API.getAssessmentPage())
  return request('GET', '/assessment/questions')
}

export async function submitAssessment(userId: number, answers: Record<number, string>): Promise<ApiResult<AssessmentResult>> {
  if (useMock) return fromMock(API.submitAssessment(userId, answers))
  return request('POST', '/assessment/submit', { answers })
}

export async function getResults(userId: number): Promise<ApiResult<{ latest: AssessmentResult | null; list: AssessmentResult[] }>> {
  if (useMock) return fromMock(API.getResultPage(userId))
  return request('GET', '/assessment/results')
}

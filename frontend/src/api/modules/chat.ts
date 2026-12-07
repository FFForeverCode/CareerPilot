import { API } from '@/mock/api.js'
import { request, useMock } from '../client'
import { fromMock } from '../mockAdapter'
import type { ApiResult, ChatMessage, ChatSession } from '../types'

interface ChatPage {
  sessions: ChatSession[]
  needAssessment: boolean
  assistantOn: boolean
  mockOn: boolean
}

export async function getChatPage(userId: number): Promise<ApiResult<ChatPage>> {
  if (useMock) return fromMock(API.getChatPage(userId))
  return request('GET', '/chat/page')
}

export async function createSession(userId: number, title: string): Promise<ApiResult<ChatSession>> {
  if (useMock) return fromMock(API.createSession(userId, title))
  return request('POST', '/chat/sessions', { title })
}

export async function deleteSession(userId: number, sessionId: number): Promise<ApiResult<null>> {
  if (useMock) return fromMock(API.deleteSession(userId, sessionId))
  return request('DELETE', `/chat/sessions/${sessionId}`)
}

export async function listMessages(sessionId: number): Promise<ApiResult<ChatMessage[]>> {
  if (useMock) return { success: true, message: '', data: API.messagesOf(sessionId) }
  return request('GET', `/chat/sessions/${sessionId}/messages`)
}

export async function sendMessage(userId: number, sessionId: number, content: string): Promise<ApiResult> {
  if (useMock) return fromMock(API.sendMessage(userId, sessionId, content))
  return request('POST', `/chat/sessions/${sessionId}/messages`, { content })
}

export async function planPreconditions(userId: number): Promise<ApiResult<{ missing: string[] }>> {
  if (useMock) return { success: true, message: '', data: API.planPreconditions(userId) }
  return request('GET', '/plans/readiness')
}

export async function generatePlan(userId: number, sessionId?: number): Promise<ApiResult<{ id: number }>> {
  if (useMock) return fromMock(API.generatePlan(userId, sessionId))
  return request('POST', '/plans', { sessionId })
}

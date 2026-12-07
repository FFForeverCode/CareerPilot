import { API } from '@/mock/api.js'
import { request, useMock } from '../client'
import { fromMock } from '../mockAdapter'
import type { Announcement, ApiResult } from '../types'

interface Config {
  apiUrl: string
  modelName: string
  timeout: number
  assistantOn: boolean
  mockOn: boolean
  disclaimer: string
}

interface StudentOption { id: number; name: string; studentNo: string }
type QuestionDraft = {
  stem: string
  optionA: string
  typeA: string
  optionB: string
  typeB: string
}

export interface AdminQuestion extends QuestionDraft {
  id: number
  enabled: number | boolean
  answered: boolean
}

interface DirectionDraft {
  name: string
  category: string
  tags: string[]
  summary: string
  actions: string[]
}

export interface AdminDirection extends DirectionDraft {
  id: number
  status: number
}

interface LogRow {
  id: number
  action: string
  targetType: string
  targetId: string | null
  realName?: string
  studentNo?: string
  clientIp: string
  createdAt: string
}

export type AdminLog = Pick<LogRow, 'id' | 'action' | 'targetType' | 'targetId'> & {
  at: string
  ip: string
  operator: string
}

export async function listQuestions(): Promise<ApiResult<{ enabledCount: number; questions: AdminQuestion[] }>> {
  if (useMock) return fromMock(API.adminQuestions())
  return request('GET', '/admin/questions')
}

export async function addQuestion(payload: QuestionDraft): Promise<ApiResult> {
  if (useMock) return fromMock(API.addQuestion(payload))
  return request('POST', '/admin/questions', payload)
}

export async function updateQuestion(id: number, payload: QuestionDraft): Promise<ApiResult> {
  if (useMock) return fromMock(API.updateQuestion(id, payload))
  return request('PUT', `/admin/questions/${id}`, payload)
}

export async function setQuestionEnabled(id: number, enabled: boolean): Promise<ApiResult> {
  if (useMock) return fromMock(API.setQuestionEnabled(id, enabled))
  return request('PATCH', `/admin/questions/${id}/enabled`, { enabled: Number(enabled) })
}

export async function listDirections(): Promise<ApiResult<{ directions: AdminDirection[] }>> {
  if (useMock) return fromMock(API.adminDirections())
  const result = await request<AdminDirection[]>('GET', '/admin/directions')
  return { ...result, data: result.data && { directions: result.data } }
}

export async function saveDirection(id: number | null, payload: DirectionDraft): Promise<ApiResult> {
  if (useMock) return fromMock(API.saveDirection(id, payload))
  const { tags, ...fields } = payload
  const body = { ...fields, hollandTags: tags.join(',') }
  return id === null
    ? request('POST', '/admin/directions', body)
    : request('PUT', `/admin/directions/${id}`, body)
}

export async function setDirectionStatus(id: number, status: boolean): Promise<ApiResult> {
  if (useMock) return fromMock(API.setDirectionStatus(id, status))
  return request('PATCH', `/admin/directions/${id}/status`, { status: Number(status) })
}

export async function listAnnouncements(): Promise<ApiResult<{ announcements: Announcement[] }>> {
  if (useMock) return fromMock(API.adminAnnouncements())
  const result = await request<Announcement[]>('GET', '/admin/announcements')
  return { ...result, data: result.data && { announcements: result.data } }
}

export async function addAnnouncement(payload: { title: string; content: string; pinned: boolean }): Promise<ApiResult> {
  if (useMock) return fromMock(API.addAnnouncement(payload))
  return request('POST', '/admin/announcements', { ...payload, pinned: Number(payload.pinned) })
}

export async function setAnnouncementOffline(id: number, offline: boolean): Promise<ApiResult> {
  if (useMock) return fromMock(API.setAnnouncementOffline(id, offline))
  return request('PATCH', `/admin/announcements/${id}`, { offline: Number(offline) })
}

export async function setAnnouncementPinned(id: number, pinned: boolean): Promise<ApiResult> {
  if (useMock) return fromMock(API.toggleAnnouncementPin(id))
  return request('PATCH', `/admin/announcements/${id}`, { pinned: Number(pinned) })
}

export async function getConfig(): Promise<ApiResult<{ config: Config }>> {
  if (useMock) return fromMock(API.getConfig())
  const result = await request<Omit<Config, 'timeout'> & { timeoutSeconds: number }>('GET', '/admin/config')
  if (!result.data) return { ...result, data: null }
  const { timeoutSeconds, ...fields } = result.data
  return { ...result, data: { config: { ...fields, timeout: timeoutSeconds } } }
}

export async function saveConfig(payload: Config): Promise<ApiResult> {
  if (useMock) return fromMock(API.saveConfig(payload))
  const { timeout, ...fields } = payload
  return request('PUT', '/admin/config', { ...fields, timeoutSeconds: timeout })
}

export async function getStats(): Promise<ApiResult> {
  if (useMock) return fromMock(API.stats())
  const result = await request<{ profileCompleteCount: number }>('GET', '/admin/stats')
  return { ...result, data: result.data && { ...result.data, completeCount: result.data.profileCompleteCount } }
}

export async function listLogs(filter: { userId?: string | number | null; action?: string }): Promise<ApiResult<{ students: StudentOption[]; logs: AdminLog[] }>> {
  if (useMock) return fromMock(API.listLogs(filter))
  const [logs, students] = await Promise.all([
    request<LogRow[]>('GET', '/admin/logs', undefined, filter),
    request<StudentOption[]>('GET', '/admin/students'),
  ])
  if (!logs.success || !logs.data) return { ...logs, data: null }
  if (!students.success || !students.data) return { ...students, data: null }
  return {
    ...logs,
    data: {
      students: students.data,
      logs: logs.data.map((row) => ({
        ...row,
        at: row.createdAt,
        ip: row.clientIp,
        operator: row.realName ? `${row.realName}（${row.studentNo}）` : '匿名',
      })),
    },
  }
}

export async function resetPassword(userId: number): Promise<ApiResult<{ newPassword?: string }>> {
  if (useMock) return fromMock(API.resetPassword(userId))
  return request('POST', `/admin/users/${userId}/reset-password`)
}

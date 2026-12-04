import { API } from '@/mock/api.js'
import { request, useMock } from '../client'
import type { Announcement, ApiResult } from '../types'

export function typeName(code: string): string {
  return API.typeName(code)
}

export async function announcementsForStudent(): Promise<ApiResult<Announcement[]>> {
  if (useMock) return { success: true, message: '', data: API.announcementsForStudent() }
  return request('GET', '/announcements')
}

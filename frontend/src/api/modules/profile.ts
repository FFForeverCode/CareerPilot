import { API } from '@/mock/api.js'
import { request, useMock } from '../client'
import { fromMock } from '../mockAdapter'
import type { ApiResult, ProfileData, ProfileForm } from '../types'

export async function getProfile(userId: number): Promise<ApiResult<ProfileData>> {
  if (useMock) return fromMock(API.getProfile(userId))
  return request('GET', '/profile')
}

export async function saveProfile(userId: number, form: Omit<ProfileForm, 'phone'> & { phone?: string }): Promise<ApiResult<ProfileData>> {
  if (useMock) return fromMock(API.saveProfile(userId, form))
  return request('PUT', '/profile', form)
}

export function maskPhone(phone: string): string {
  return API.maskPhone(phone)
}

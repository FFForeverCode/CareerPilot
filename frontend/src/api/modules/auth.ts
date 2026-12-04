import { API } from '@/mock/api.js'
import { request, useMock } from '../client'
import { fromMock } from '../mockAdapter'
import type { ApiResult, LoginData, UserInfo } from '../types'

export async function register(studentNo: string, password: string): Promise<ApiResult<{ id: number }>> {
  if (useMock) return fromMock(API.register({ studentNo, password }))
  return request('POST', '/auth/register', { studentNo, password })
}

export async function login(studentNo: string, password: string): Promise<ApiResult<LoginData>> {
  if (!useMock) return request('POST', '/auth/login', { studentNo, password })
  const result = API.login({ studentNo, password })
  if (!result.ok) return fromMock(result)
  return {
    success: true,
    message: result.msg || '登录成功。',
    data: {
      token: `mock-token-${result.data.id}`,
      user: { ...result.data, studentNo },
    },
  }
}

export async function logout(): Promise<ApiResult<null>> {
  if (useMock) return fromMock(API.logout())
  return request('POST', '/auth/logout')
}

export async function currentUser(): Promise<ApiResult<UserInfo>> {
  if (!useMock) return request('GET', '/auth/me')
  const user = API.currentUser()
  return { success: !!user, message: '', data: user || null }
}

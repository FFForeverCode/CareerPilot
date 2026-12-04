import axios, { type Method } from 'axios'
import type { ApiResult } from './types'

export const useMock = import.meta.env.VITE_API_MODE === 'mock'
export const tokenKey = 'careerpilot-token'

const http = axios.create({
  baseURL: '/api',
  timeout: 65000,
})

export async function request<T>(
  method: Method,
  url: string,
  data?: unknown,
  params?: object,
): Promise<ApiResult<T>> {
  const token = localStorage.getItem(tokenKey)
  try {
    const response = await http.request<ApiResult<T>>({
      method,
      url,
      data,
      params,
      headers: token ? { Authorization: `Bearer ${token}` } : undefined,
    })
    if (typeof response.data?.success !== 'boolean') {
      return { success: false, message: '后端响应格式不正确。', data: null }
    }
    return response.data
  } catch (error) {
    if (axios.isAxiosError<{ message?: string }>(error)) {
      const code = error.response?.status
      if (code === 401 && token && localStorage.getItem(tokenKey) === token) {
        localStorage.removeItem(tokenKey)
      }
      const fallback = error.code === 'ECONNABORTED'
        ? '请求超时，请稍后重试。'
        : '请求失败，请确认后端已启动后重试。'
      return { success: false, message: error.response?.data?.message || fallback, data: null, code }
    }
    return { success: false, message: '请求失败，请稍后重试。', data: null }
  }
}

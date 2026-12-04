import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { authApi } from '@/api'
import { tokenKey, useMock } from '@/api/client'
import { Store } from '@/mock/store.js'
import { HOME_BY_ROLE } from '@/constants/texts'
import type { UserInfo } from '@/api'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserInfo | null>(null)
  let restoredToken: string | null = null
  const role = computed(() => user.value?.role ?? null)
  const homePath = computed(() => user.value ? HOME_BY_ROLE[user.value.role] : '/login')

  async function restoreSession(force = false) {
    if (useMock) {
      user.value = (await authApi.currentUser()).data
      return
    }
    const token = localStorage.getItem(tokenKey)
    if (!token) {
      user.value = null
      restoredToken = null
      return
    }
    if (!force && restoredToken === token && user.value) return
    const result = await authApi.currentUser()
    if (token !== localStorage.getItem(tokenKey)) {
      if (!localStorage.getItem(tokenKey)) user.value = null
      return
    }
    user.value = result.data
    restoredToken = result.success ? token : null
  }

  async function login(studentNo: string, password: string) {
    const result = await authApi.login(studentNo, password)
    if (result.success && result.data) {
      user.value = result.data.user
      if (!useMock) {
        localStorage.setItem(tokenKey, result.data.token)
        restoredToken = result.data.token
      }
    }
    return result
  }

  async function logout() {
    const result = await authApi.logout()
    if (result.success || result.code === 401) {
      if (!useMock) localStorage.removeItem(tokenKey)
      user.value = null
      restoredToken = null
    }
    return result
  }

  function resetDemoData() {
    if (!useMock) return
    Store.reset()
    user.value = null
  }

  return {
    user,
    role,
    homePath,
    login,
    register: authApi.register,
    logout,
    resetDemoData,
    restoreSession,
  }
})

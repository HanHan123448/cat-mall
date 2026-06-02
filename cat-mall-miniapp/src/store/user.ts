import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserVO } from '../api/types'
import * as authApi from '../api/auth'
import * as userApi from '../api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref('')
  const userId = ref<number>(0)
  const profile = ref<UserVO | null>(null)

  const isLogin = computed(() => !!token.value)

  function initFromCache() {
    try {
      const cached = uni.getStorageSync('token')
      if (cached) {
        token.value = cached
      }
    } catch {}
  }

  function setToken(t: string) {
    token.value = t
    uni.setStorageSync('token', t)
  }

  function clearToken() {
    token.value = ''
    uni.removeStorageSync('token')
    profile.value = null
  }

  async function fetchProfile() {
    const p = await userApi.getProfile()
    profile.value = p
    userId.value = p.id
  }

  async function loginByCode(code: string) {
    const res = await authApi.login(code)
    setToken(res.token)
    await fetchProfile()
  }

  async function loginByDev(uid: number) {
    const res = await authApi.devLogin(uid)
    setToken(res.token)
    await fetchProfile()
  }

  function logout() {
    clearToken()
  }

  return {
    token,
    userId,
    profile,
    isLogin,
    initFromCache,
    setToken,
    clearToken,
    fetchProfile,
    loginByCode,
    loginByDev,
    logout
  }
})

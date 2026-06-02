import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as apiLogin } from '@/api/admin'
import { ElMessage } from 'element-plus'

export const useAdminStore = defineStore('admin', () => {
  const token = ref<string>(localStorage.getItem('admin_token') || '')
  const adminInfo = ref<any>(null)

  const isLoggedIn = computed(() => !!token.value)

  async function login(username: string, password: string) {
    try {
      const res = await apiLogin(username, password)
      if (res.data && res.data.token) {
        token.value = res.data.token
        adminInfo.value = res.data.adminInfo || { username }
        localStorage.setItem('admin_token', res.data.token)
        return true
      }
      return false
    } catch (error) {
      return false
    }
  }

  function logout() {
    token.value = ''
    adminInfo.value = null
    localStorage.removeItem('admin_token')
    ElMessage.success('已退出登录')
  }

  function checkAuth() {
    const savedToken = localStorage.getItem('admin_token')
    if (savedToken) {
      token.value = savedToken
      return true
    }
    return false
  }

  return { token, adminInfo, isLoggedIn, login, logout, checkAuth }
})

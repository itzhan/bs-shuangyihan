import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi, userApi } from '../api'

interface UserInfo {
  id: number
  username: string
  nickname?: string
  email?: string
  phone?: string
  avatar?: string
  role?: string
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const userInfo = ref<UserInfo | null>(null)

  const isLoggedIn = computed(() => !!token.value)

  const login = async (username: string, password: string) => {
    const data = await authApi.login(username, password)
    if (data.token) {
      token.value = data.token
      localStorage.setItem('token', data.token)
      await fetchProfile()
      return data
    }
    throw new Error('登录失败：未返回token')
  }

  const logout = () => {
    token.value = null
    userInfo.value = null
    localStorage.removeItem('token')
  }

  const fetchProfile = async () => {
    try {
      const data = await userApi.getProfile()
      userInfo.value = data
    } catch (error) {
      console.error('获取用户信息失败:', error)
      logout()
    }
  }

  // Initialize user info if token exists
  if (token.value) {
    fetchProfile()
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    login,
    logout,
    fetchProfile,
  }
})

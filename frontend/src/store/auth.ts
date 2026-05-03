import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { getCurrentUser, login as loginApi } from '../api/auth'
import type { UserProfile } from '../types/models'

export const useAuthStore = defineStore('auth', () => {
  const token = ref('')
  const user = ref<UserProfile | null>(null)
  const isLoggedIn = computed(() => Boolean(token.value))

  function loadFromStorage() {
    token.value = uni.getStorageSync('token') || ''
    const rawUser = uni.getStorageSync('user')
    user.value = rawUser ? JSON.parse(rawUser) : null
  }

  async function login(username: string, password: string) {
    const result = await loginApi({ username, password })
    token.value = result.token
    user.value = result.user
    uni.setStorageSync('token', result.token)
    uni.setStorageSync('user', JSON.stringify(result.user))
  }

  async function refreshUser() {
    user.value = await getCurrentUser()
    uni.setStorageSync('user', JSON.stringify(user.value))
  }

  function logout() {
    token.value = ''
    user.value = null
    uni.removeStorageSync('token')
    uni.removeStorageSync('user')
    uni.reLaunch({ url: '/pages/login/index' })
  }

  return { token, user, isLoggedIn, loadFromStorage, login, refreshUser, logout }
})

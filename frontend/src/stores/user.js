import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  const token = ref(localStorage.getItem('token') || '')

  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const setToken = (t) => {
    token.value = t
    localStorage.setItem('token', t)
  }

  const logout = () => {
    userInfo.value = {}
    token.value = ''
    localStorage.removeItem('userInfo')
    localStorage.removeItem('token')
  }

  const isLoggedIn = () => {
    if (!token.value) {
      return false
    }
    try {
      const parts = token.value.split('.')
      if (parts.length !== 3) {
        return false
      }
      const payload = JSON.parse(atob(parts[1]))
      if (!payload) {
        return false
      }
      return true
    } catch (e) {
      return false
    }
  }

  const clearUserData = () => {
    userInfo.value = {}
    token.value = ''
    localStorage.removeItem('userInfo')
    localStorage.removeItem('token')
  }

  return {
    userInfo,
    token,
    setUserInfo,
    setToken,
    logout,
    isLoggedIn,
    clearUserData
  }
})

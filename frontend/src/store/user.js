import { defineStore } from 'pinia'
import api from '../utils/api'

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    loading: false,
    error: null
  }),
  getters: {
    isLoggedIn: (state) => !!state.userInfo,
    userRole: (state) => state.userInfo?.role
  },
  actions: {
    async login(username, password, role) {
      this.loading = true
      this.error = null
      try {
        const response = await api.post('/auth/login', { username, password, role }, { withCredentials: true })
        const { user } = response.data
        this.userInfo = user
        localStorage.setItem('userInfo', JSON.stringify(user))
        window.dispatchEvent(new Event('storage'))
        return user
      } catch (error) {
        this.error = error.response?.data?.error || '登录失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async register(userData) {
      this.loading = true
      this.error = null
      try {
        await api.post('/auth/register', userData)
        return true
      } catch (error) {
        this.error = error.response?.data?.error || '注册失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async refreshUserInfo() {
      try {
        const response = await api.get('/auth/profile', { withCredentials: true })
        this.userInfo = response.data
        localStorage.setItem('userInfo', JSON.stringify(response.data))
        return response.data
      } catch (error) {
        console.error('Failed to refresh user info:', error)
        throw error
      }
    },
    logout() {
      this.userInfo = null
      localStorage.removeItem('userInfo')
      window.dispatchEvent(new Event('storage'))
      api.post('/auth/logout', {}, { withCredentials: true }).catch(() => {})
    },
    initFromStorage() {
      const stored = localStorage.getItem('userInfo')
      if (stored) {
        try {
          this.userInfo = JSON.parse(stored)
        } catch (e) {
          localStorage.removeItem('userInfo')
          this.userInfo = null
        }
      }
    }
  }
})
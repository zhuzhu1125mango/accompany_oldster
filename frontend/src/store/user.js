import { defineStore } from 'pinia'
import api from '../utils/api'

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    token: localStorage.getItem('token') || null,
    loading: false,
    error: null
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    userRole: (state) => state.userInfo?.role
  },
  actions: {
    async login(username, password, role) {
      this.loading = true
      this.error = null
      try {
        const response = await api.post('/auth/login', { username, password, role })
        const { token, user } = response.data
        this.token = token
        this.userInfo = user
        localStorage.setItem('token', token)
        localStorage.setItem('userRole', user.role)
        localStorage.setItem('userInfo', JSON.stringify(user))
        return token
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
        const response = await api.get('/auth/profile')
        this.userInfo = response.data
        localStorage.setItem('userInfo', JSON.stringify(response.data))
        return response.data
      } catch (error) {
        console.error('Failed to refresh user info:', error)
        throw error
      }
    },
    logout() {
      this.token = null
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userRole')
      localStorage.removeItem('userInfo')
    }
  }
})
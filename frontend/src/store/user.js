import { defineStore } from 'pinia'
import axios from 'axios'
import { useMessageStore } from './message'

// 创建API实例
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  },
  responseType: 'json',
  responseEncoding: 'utf8'
})

// 请求拦截器，添加token
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器，处理错误
api.interceptors.response.use(
  response => response,
  error => {
    const messageStore = useMessageStore()
    
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
      messageStore.error('登录已过期，请重新登录')
    } else if (error.response?.data?.error) {
      messageStore.error(error.response.data.error)
    } else if (error.message) {
      messageStore.error(error.message)
    } else {
      messageStore.error('请求失败，请稍后重试')
    }
    
    return Promise.reject(error)
  }
)

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null,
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
    logout() {
      this.token = null
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userRole')
      localStorage.removeItem('userInfo')
    }
  }
})

export { api }
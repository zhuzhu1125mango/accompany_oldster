import axios from 'axios'
import { useMessageStore } from '../store/message'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

const publicPaths = [
  '/auth/login',
  '/auth/register',
  '/auth/companions',
  '/services',
  '/service-types',
  '/hospitals'
]

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  const isPublicPath = publicPaths.some(path => {
    if (path === config.url) {
      return true
    }
    if (path.endsWith('/') && config.url.startsWith(path)) {
      return true
    }
    if (!path.endsWith('/') && config.url === path) {
      return true
    }
    return false
  })
  
  if (token && !isPublicPath) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  response => response,
  error => {
    const messageStore = useMessageStore()

    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userRole')
      localStorage.removeItem('userInfo')
      window.location.href = '/login'
      messageStore.error('登录已过期，请重新登录')
    } else if (error.response?.data) {
      const responseData = error.response.data
      if (responseData.code || responseData.details || responseData.requestId) {
        messageStore.errorWithDetails(responseData)
      } else if (responseData.error) {
        messageStore.error(responseData.error)
      } else if (responseData.message) {
        messageStore.error(responseData.message)
      }
    } else if (error.message) {
      if (error.message.includes('timeout')) {
        messageStore.error('请求超时，请检查网络连接')
      } else if (error.message.includes('Network Error')) {
        messageStore.error('网络连接失败，请检查网络')
      } else {
        messageStore.error(error.message)
      }
    } else {
      messageStore.error('请求失败，请稍后重试')
    }

    return Promise.reject(error)
  }
)

class DataSyncManager {
  constructor() {
    this.subscribers = new Map()
    this.refreshIntervals = new Map()
  }

  subscribe(key, callback, interval = 30000) {
    if (this.subscribers.has(key)) {
      this.unsubscribe(key)
    }

    this.subscribers.set(key, callback)

    const intervalId = setInterval(callback, interval)
    this.refreshIntervals.set(key, intervalId)
  }

  unsubscribe(key) {
    if (this.refreshIntervals.has(key)) {
      clearInterval(this.refreshIntervals.get(key))
      this.refreshIntervals.delete(key)
    }
    this.subscribers.delete(key)
  }

  trigger(key) {
    const callback = this.subscribers.get(key)
    if (callback) {
      callback()
    }
  }

  destroy() {
    this.refreshIntervals.forEach(clearInterval)
    this.refreshIntervals.clear()
    this.subscribers.clear()
  }

  cleanup() {
    this.destroy()
  }
}

export const dataSyncManager = new DataSyncManager()

export default api
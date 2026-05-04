import axios from 'axios'
import { useMessageStore } from '../store/message'

// 创建API实例
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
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

// 自动刷新数据的工具类
class DataSyncManager {
  constructor() {
    this.subscribers = new Map()
    this.refreshIntervals = new Map()
  }

  // 订阅数据刷新
  subscribe(key, callback, interval = 30000) {
    if (this.subscribers.has(key)) {
      this.unsubscribe(key)
    }
    
    this.subscribers.set(key, callback)
    
    // 设置自动刷新
    const intervalId = setInterval(callback, interval)
    this.refreshIntervals.set(key, intervalId)
  }

  // 取消订阅
  unsubscribe(key) {
    if (this.refreshIntervals.has(key)) {
      clearInterval(this.refreshIntervals.get(key))
      this.refreshIntervals.delete(key)
    }
    this.subscribers.delete(key)
  }

  // 手动触发刷新
  trigger(key) {
    const callback = this.subscribers.get(key)
    if (callback) {
      callback()
    }
  }

  // 清理所有订阅
  cleanup() {
    this.refreshIntervals.forEach(clearInterval)
    this.refreshIntervals.clear()
    this.subscribers.clear()
  }
}

export const dataSyncManager = new DataSyncManager()

export default api

const CACHE_PREFIX = 'accompany_'
const DEFAULT_TTL = 5 * 60 * 1000

class CacheManager {
  constructor() {
    this.cache = new Map()
    this.timers = new Map()
  }

  getKey(key) {
    return CACHE_PREFIX + key
  }

  get(key) {
    const fullKey = this.getKey(key)
    const item = this.cache.get(fullKey)
    
    if (!item) return null
    
    if (Date.now() > item.expireAt) {
      this.delete(key)
      return null
    }
    
    return item.data
  }

  set(key, data, ttl = DEFAULT_TTL) {
    const fullKey = this.getKey(key)
    const expireAt = Date.now() + ttl
    
    this.cache.set(fullKey, { data, expireAt })
    
    if (this.timers.has(fullKey)) {
      clearTimeout(this.timers.get(fullKey))
    }
    
    this.timers.set(fullKey, setTimeout(() => {
      this.cache.delete(fullKey)
      this.timers.delete(fullKey)
    }, ttl))
  }

  delete(key) {
    const fullKey = this.getKey(key)
    if (this.timers.has(fullKey)) {
      clearTimeout(this.timers.get(fullKey))
      this.timers.delete(fullKey)
    }
    this.cache.delete(fullKey)
  }

  has(key) {
    const fullKey = this.getKey(key)
    const item = this.cache.get(fullKey)
    if (!item) return false
    if (Date.now() > item.expireAt) {
      this.delete(key)
      return false
    }
    return true
  }

  clear() {
    this.timers.forEach(timer => clearTimeout(timer))
    this.timers.clear()
    this.cache.clear()
  }

  keys() {
    return Array.from(this.cache.keys()).filter(k => k.startsWith(CACHE_PREFIX))
  }

  size() {
    return this.cache.size
  }
}

export const cacheManager = new CacheManager()

export const useCache = () => {
  const get = (key) => cacheManager.get(key)
  const set = (key, data, ttl) => cacheManager.set(key, data, ttl)
  const deleteCache = (key) => cacheManager.delete(key)
  const has = (key) => cacheManager.has(key)
  const clear = () => cacheManager.clear()

  return {
    get,
    set,
    delete: deleteCache,
    has,
    clear
  }
}

export const CacheKeys = {
  SERVICES: 'services',
  SERVICE_TYPES: 'service_types',
  HOSPITALS: 'hospitals',
  COMPANIONS: 'companions',
  USER_INFO: 'user_info_',
  ORDERS: 'orders_',
  NOTIFICATIONS: 'notifications_'
}
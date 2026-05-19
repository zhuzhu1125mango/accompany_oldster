import { defineStore } from 'pinia'
import api from '../utils/api'
import { cacheManager, CacheKeys } from '../utils/cache'

export const useServiceStore = defineStore('service', {
  state: () => ({
    services: [],
    serviceTypes: [],
    currentService: null,
    loading: false
  }),
  
  getters: {
    findServiceById: (state) => (id) => {
      return state.services.find(s => s.id === id)
    },
    
    getServicesByType: (state) => (typeId) => {
      return state.services.filter(s => s.serviceTypeId === typeId)
    }
  },
  
  actions: {
    async loadServices(forceRefresh = false) {
      if (!forceRefresh && cacheManager.has(CacheKeys.SERVICES)) {
        this.services = cacheManager.get(CacheKeys.SERVICES)
        return
      }
      
      this.loading = true
      try {
        const response = await api.get('/services')
        this.services = response.data
        cacheManager.set(CacheKeys.SERVICES, response.data, 10 * 60 * 1000)
      } catch (error) {
        console.error('加载服务列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    async loadServiceTypes(forceRefresh = false) {
      if (!forceRefresh && cacheManager.has(CacheKeys.SERVICE_TYPES)) {
        this.serviceTypes = cacheManager.get(CacheKeys.SERVICE_TYPES)
        return
      }
      
      try {
        const response = await api.get('/service-types')
        this.serviceTypes = response.data
        cacheManager.set(CacheKeys.SERVICE_TYPES, response.data, 30 * 60 * 1000)
      } catch (error) {
        console.error('加载服务类型失败:', error)
      }
    },
    
    async createService(serviceData) {
      this.loading = true
      try {
        const response = await api.post('/services', serviceData)
        cacheManager.delete(CacheKeys.SERVICES)
        return response.data
      } catch (error) {
        throw error
      } finally {
        this.loading = false
      }
    },
    
    async updateService(id, serviceData) {
      this.loading = true
      try {
        const response = await api.put(`/services/${id}`, serviceData)
        cacheManager.delete(CacheKeys.SERVICES)
        return response.data
      } catch (error) {
        throw error
      } finally {
        this.loading = false
      }
    },
    
    async deleteService(id) {
      this.loading = true
      try {
        await api.delete(`/services/${id}`)
        cacheManager.delete(CacheKeys.SERVICES)
      } catch (error) {
        throw error
      } finally {
        this.loading = false
      }
    },
    
    async getServiceById(id) {
      const cached = cacheManager.get(`${CacheKeys.SERVICES}_${id}`)
      if (cached) return cached
      
      try {
        const response = await api.get(`/services/${id}`)
        cacheManager.set(`${CacheKeys.SERVICES}_${id}`, response.data, 5 * 60 * 1000)
        return response.data
      } catch (error) {
        throw error
      }
    }
  }
})
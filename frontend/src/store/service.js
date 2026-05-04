import { defineStore } from 'pinia'
import { api } from './user'

export const useServiceStore = defineStore('service', {
  state: () => ({
    services: [],
    serviceTypes: [],
    currentService: null,
    loading: false,
    error: null
  }),
  getters: {
    availableServices: (state) => state.services.filter(service => service.status === 1)
  },
  actions: {
    async fetchServices() {
      this.loading = true
      this.error = null
      try {
        const response = await api.get('/services')
        this.services = response.data
      } catch (error) {
        this.error = error.response?.data?.error || '获取服务列表失败'
      } finally {
        this.loading = false
      }
    },
    async fetchServiceTypes() {
      this.loading = true
      this.error = null
      try {
        const response = await api.get('/service-types')
        this.serviceTypes = response.data
      } catch (error) {
        this.error = error.response?.data?.error || '获取服务类型失败'
      } finally {
        this.loading = false
      }
    },
    async fetchServiceById(id) {
      this.loading = true
      this.error = null
      try {
        const response = await api.get(`/services/${id}`)
        this.currentService = response.data
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '获取服务详情失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async createService(serviceData) {
      this.loading = true
      this.error = null
      try {
        const response = await api.post('/services', serviceData)
        this.services.push(response.data)
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '创建服务失败'
        throw error
      } finally {
        this.loading = false
      }
    }
  }
})
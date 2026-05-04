import { defineStore } from 'pinia'
import { api } from './user'

export const useHealthRecordStore = defineStore('healthRecord', {
  state: () => ({
    healthRecord: null,
    healthCheckRecords: [],
    loading: false,
    error: null
  }),
  actions: {
    async fetchHealthRecord(userId) {
      this.loading = true
      this.error = null
      try {
        const response = await api.get(`/health-records/user/${userId}`)
        this.healthRecord = response.data
        this.healthCheckRecords = response.data.healthCheckRecords || []
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '获取健康档案失败'
      } finally {
        this.loading = false
      }
    },
    async createHealthRecord(healthRecordData) {
      this.loading = true
      this.error = null
      try {
        const response = await api.post('/health-records', healthRecordData)
        this.healthRecord = response.data
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '创建健康档案失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async updateHealthRecord(id, healthRecordData) {
      this.loading = true
      this.error = null
      try {
        const response = await api.put(`/health-records/${id}`, healthRecordData)
        this.healthRecord = response.data
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '更新健康档案失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async addHealthCheckRecord(healthCheckRecordData) {
      this.loading = true
      this.error = null
      try {
        const response = await api.post('/health-records/health-check-records', healthCheckRecordData)
        this.healthCheckRecords.push(response.data)
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '添加健康检查记录失败'
        throw error
      } finally {
        this.loading = false
      }
    }
  }
})
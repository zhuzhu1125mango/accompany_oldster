import { defineStore } from 'pinia'
import api from '../utils/api'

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
    },
    async updateHealthCheckRecord(id, healthCheckRecordData) {
      this.loading = true
      this.error = null
      try {
        const response = await api.put(`/health-records/health-check-records/${id}`, healthCheckRecordData)
        const index = this.healthCheckRecords.findIndex(r => r.id === id)
        if (index !== -1) {
          this.healthCheckRecords[index] = response.data
        }
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '更新健康检查记录失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async deleteHealthCheckRecord(id) {
      this.loading = true
      this.error = null
      try {
        await api.delete(`/health-records/health-check-records/${id}`)
        this.healthCheckRecords = this.healthCheckRecords.filter(r => r.id !== id)
      } catch (error) {
        this.error = error.response?.data?.error || '删除健康检查记录失败'
        throw error
      } finally {
        this.loading = false
      }
    }
  }
})
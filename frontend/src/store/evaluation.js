import { defineStore } from 'pinia'
import api from '../utils/api'

export const useEvaluationStore = defineStore('evaluation', {
  state: () => ({
    evaluations: [],
    currentEvaluation: null,
    loading: false,
    error: null
  }),
  actions: {
    async fetchEvaluations() {
      this.loading = true
      this.error = null
      try {
        const response = await api.get('/evaluations')
        this.evaluations = response.data
      } catch (error) {
        this.error = error.response?.data?.error || '获取评价列表失败'
      } finally {
        this.loading = false
      }
    },
    async fetchEvaluationByOrderId(orderId) {
      this.loading = true
      this.error = null
      try {
        const response = await api.get(`/evaluations/order/${orderId}`)
        this.currentEvaluation = response.data
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '获取评价详情失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async createEvaluation(evaluationData) {
      this.loading = true
      this.error = null
      try {
        const response = await api.post('/evaluations', evaluationData)
        this.evaluations.push(response.data)
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '创建评价失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async createEvaluationWithImages(formData) {
      this.loading = true
      this.error = null
      try {
        const response = await api.post('/evaluations', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })
        this.evaluations.unshift(response.data)
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '创建评价失败'
        throw error
      } finally {
        this.loading = false
      }
    }
  }
})
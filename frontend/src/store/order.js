import { defineStore } from 'pinia'
import api from '../utils/api'

export const useOrderStore = defineStore('order', {
  state: () => ({
    orders: [],
    currentOrder: null,
    loading: false,
    error: null
  }),
  actions: {
    async fetchOrders(status = null) {
      this.loading = true
      this.error = null
      try {
        const params = status !== null ? { status } : {}
        const response = await api.get('/orders', { params })
        this.orders = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        this.error = error.response?.data?.error || '获取订单列表失败'
        this.orders = []
      } finally {
        this.loading = false
      }
    },
    async fetchOrderById(id) {
      this.loading = true
      this.error = null
      try {
        const response = await api.get(`/orders/${id}`)
        this.currentOrder = response.data
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '获取订单详情失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async createOrder(orderData) {
      this.loading = true
      this.error = null
      try {
        const response = await api.post('/orders', {
          serviceId: orderData.serviceId,
          quantity: orderData.quantity,
          totalAmount: orderData.totalAmount,
          appointmentTime: orderData.appointmentTime,
          notes: orderData.notes,
          hospitalId: orderData.hospitalId,
          patientName: orderData.patientName,
          patientPhone: orderData.patientPhone,
          patientIdCard: orderData.patientIdCard,
          companionId: orderData.companionId
        })
        this.orders.push(response.data)
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '创建订单失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async confirmOrder(id) {
      this.loading = true
      this.error = null
      try {
        const response = await api.put(`/orders/${id}/confirm`)
        const index = this.orders.findIndex(order => order.id === id)
        if (index !== -1) {
          this.orders[index] = response.data
        }
        if (this.currentOrder?.id === id) {
          this.currentOrder = response.data
        }
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '确认订单失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async rejectOrder(id) {
      this.loading = true
      this.error = null
      try {
        const response = await api.put(`/orders/${id}/reject`)
        const index = this.orders.findIndex(order => order.id === id)
        if (index !== -1) {
          this.orders[index] = response.data
        }
        if (this.currentOrder?.id === id) {
          this.currentOrder = response.data
        }
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '拒单失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async startService(id) {
      this.loading = true
      this.error = null
      try {
        const response = await api.put(`/orders/${id}/start`)
        const index = this.orders.findIndex(order => order.id === id)
        if (index !== -1) {
          this.orders[index] = response.data
        }
        if (this.currentOrder?.id === id) {
          this.currentOrder = response.data
        }
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '开始服务失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async completeOrder(id) {
      this.loading = true
      this.error = null
      try {
        const response = await api.put(`/orders/${id}/complete`)
        const index = this.orders.findIndex(order => order.id === id)
        if (index !== -1) {
          this.orders[index] = response.data
        }
        if (this.currentOrder?.id === id) {
          this.currentOrder = response.data
        }
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '完成订单失败'
        throw error
      } finally {
        this.loading = false
      }
    },
    async cancelOrder(id) {
      this.loading = true
      this.error = null
      try {
        const response = await api.put(`/orders/${id}/cancel`, {
          cancelReason: '用户取消'
        })
        const index = this.orders.findIndex(order => order.id === id)
        if (index !== -1) {
          this.orders[index] = response.data
        }
        if (this.currentOrder?.id === id) {
          this.currentOrder = response.data
        }
        return response.data
      } catch (error) {
        this.error = error.response?.data?.error || '取消订单失败'
        throw error
      } finally {
        this.loading = false
      }
    }
  }
})
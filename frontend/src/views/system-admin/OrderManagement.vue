<script setup>
import { ref, onMounted } from 'vue'
import api from '../../utils/api'
import { useMessageStore } from '../../store/message'

const emit = defineEmits(['refresh'])

const messageStore = useMessageStore()

const orders = ref([])
const loading = ref(false)

const showOrderStatusModal = ref(false)
const selectedOrder = ref(null)
const newOrderStatus = ref('')

const orderStatusOptions = [
  { value: '1', label: '待确认' },
  { value: '2', label: '待服务' },
  { value: '3', label: '服务中' },
  { value: '4', label: '已完成' },
  { value: '5', label: '已取消' }
]

const fetchOrders = async () => {
  try {
    const response = await api.get('/system-admin/orders')
    orders.value = response.data
  } catch (error) {
    messageStore.error('获取订单列表失败')
  }
}

const loadData = async () => {
  loading.value = true
  try {
    await fetchOrders()
  } finally {
    loading.value = false
  }
}

const openOrderStatusModal = (order) => {
  selectedOrder.value = order
  newOrderStatus.value = String(order.orderStatus?.id || '1')
  showOrderStatusModal.value = true
}

const closeOrderStatusModal = () => {
  showOrderStatusModal.value = false
  selectedOrder.value = null
  newOrderStatus.value = ''
}

const updateOrderStatus = async () => {
  try {
    await api.put(`/system-admin/orders/${selectedOrder.value.id}/status`, { statusId: parseInt(newOrderStatus.value) })
    messageStore.success('订单状态更新成功')
    closeOrderStatusModal()
    await fetchOrders()
    emit('refresh')
  } catch (error) {
    messageStore.error('更新订单状态失败')
  }
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  return dateString
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="order-management">
    <div class="section-header">
      <h2>📋 订单管理</h2>
      <button class="btn btn-primary" @click="loadData">刷新</button>
    </div>
    
    <div v-if="loading" class="loading-container">
      <div class="loading"></div>
      <p>加载中...</p>
    </div>
    
    <div v-else class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>订单号</th>
            <th>用户</th>
            <th>陪诊员</th>
            <th>服务</th>
            <th>金额</th>
            <th>状态</th>
            <th>预约时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="order in orders" :key="order.id">
            <td>{{ order.orderNo }}</td>
            <td>{{ order.user?.name || '-' }}</td>
            <td>{{ order.companion?.name || '待分配' }}</td>
            <td>{{ order.service?.name || '-' }}</td>
            <td>¥{{ order.amount }}</td>
            <td>
              <span :class="['status-badge', 'status-' + order.orderStatus?.name]">
                {{ order.orderStatus?.name || '-' }}
              </span>
            </td>
            <td>{{ formatDate(order.appointmentTime) }}</td>
            <td class="action-cell">
              <button @click="openOrderStatusModal(order)" class="btn btn-sm btn-primary">改状态</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showOrderStatusModal" class="modal-overlay" @click.self="closeOrderStatusModal">
      <div class="modal">
        <div class="modal-header">
          <h3>修改订单状态</h3>
          <button @click="closeOrderStatusModal" class="modal-close">×</button>
        </div>
        <div class="modal-body">
          <p>订单号：{{ selectedOrder?.orderNo }}</p>
          <div class="form-group">
            <label>选择状态</label>
            <select v-model="newOrderStatus" class="form-control">
              <option v-for="option in orderStatusOptions" :key="option.value" :value="option.value">
                {{ option.label }}
              </option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeOrderStatusModal" class="btn btn-secondary">取消</button>
          <button @click="updateOrderStatus" class="btn btn-primary">确认修改</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.order-management {
  width: 100%;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.section-header h2 {
  margin: 0;
  font-size: 1.25rem;
  color: #1f2937;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 8px;
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.btn-secondary {
  background: #e5e7eb;
  color: #374151;
}

.btn-secondary:hover {
  background: #d1d5db;
}

.btn-sm {
  padding: 0.35rem 0.75rem;
  font-size: 0.85rem;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 0;
  gap: 1rem;
}

.loading {
  width: 40px;
  height: 40px;
  border: 3px solid #e2e8f0;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.table-container {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.data-table th,
.data-table td {
  padding: 0.75rem 1rem;
  text-align: left;
  border-bottom: 1px solid #e5e7eb;
}

.data-table th {
  background: #f8fafc;
  font-weight: 600;
  color: #374151;
  font-size: 0.85rem;
}

.data-table tbody tr:hover {
  background: #f9fafb;
}

.status-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.status-active { background: #dcfce7; color: #16a34a; }
.status-disabled { background: #fef2f2; color: #dc2626; }

.action-cell {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 500px;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.25rem;
  border-bottom: 1px solid #e5e7eb;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.125rem;
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #6b7280;
}

.modal-body {
  padding: 1.25rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #374151;
}

.form-control {
  width: 100%;
  padding: 0.5rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 0.9rem;
}

.form-control:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.2);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  padding: 1rem 1.25rem;
  border-top: 1px solid #e5e7eb;
}
</style>
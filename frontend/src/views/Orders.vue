<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useOrderStore } from '../store/order'
import { useUserStore } from '../store/user'
import { useMessageStore } from '../store/message'

const router = useRouter()
const orderStore = useOrderStore()
const userStore = useUserStore()
const messageStore = useMessageStore()

const currentRole = computed(() => userStore.userInfo?.role)
const currentStatus = ref(1) // 默认待接单
const selectedOrder = ref(null)
const showDetailModal = ref(false)

let pollInterval = null

// 订单状态配置
const statusTabs = [
  { id: 1, label: '待接单' },
  { id: 2, label: '待服务' },
  { id: 3, label: '服务中' },
  { id: 4, label: '已完成' },
  { id: 5, label: '已取消' }
]

onMounted(async () => {
  await fetchOrdersByStatus(currentStatus.value)
  pollInterval = setInterval(() => fetchOrdersByStatus(currentStatus.value), 5000)
})

onUnmounted(() => {
  if (pollInterval) {
    clearInterval(pollInterval)
  }
})

const fetchOrdersByStatus = async (statusId) => {
  try {
    await orderStore.fetchOrders(statusId)
  } catch (err) {
    messageStore.error('获取订单列表失败')
  }
}

const handleStatusChange = async (statusId) => {
  currentStatus.value = statusId
  await fetchOrdersByStatus(statusId)
}

const confirmOrder = async (id) => {
  try {
    await orderStore.confirmOrder(id)
    messageStore.success('订单已确认')
    await fetchOrdersByStatus(currentStatus.value)
  } catch (error) {
    messageStore.error(orderStore.error || '操作失败，请稍后重试')
  }
}

const startService = async (id) => {
  try {
    await orderStore.startService(id)
    messageStore.success('服务已开始')
    await fetchOrdersByStatus(currentStatus.value)
  } catch (error) {
    messageStore.error(orderStore.error || '操作失败，请稍后重试')
  }
}

const completeOrder = async (id) => {
  try {
    await orderStore.completeOrder(id)
    messageStore.success('服务已完成，陪诊员积分已增加')
    await fetchOrdersByStatus(currentStatus.value)
  } catch (error) {
    messageStore.error(orderStore.error || '操作失败，请稍后重试')
  }
}

const cancelOrder = async (id) => {
  if (confirm('确定要取消这个订单吗？')) {
    try {
      await orderStore.cancelOrder(id)
      messageStore.success('订单已取消')
      await fetchOrdersByStatus(currentStatus.value)
    } catch (error) {
      messageStore.error(orderStore.error || '操作失败，请稍后重试')
    }
  }
}

const rejectOrder = async (id) => {
  if (confirm('确定要拒绝这个订单吗？')) {
    try {
      await orderStore.rejectOrder(id)
      messageStore.success('拒单成功')
      await fetchOrdersByStatus(currentStatus.value)
    } catch (error) {
      messageStore.error(orderStore.error || '拒单失败，请稍后重试')
    }
  }
}

const getOrderStatusText = (status) => {
  const statusMap = {
    1: '待确认',
    6: '待接单',
    2: '待服务',
    3: '服务中',
    4: '已完成',
    5: '已取消'
  }
  return statusMap[status] || '未知状态'
}

const getOrderStatusClass = (status) => {
  const classMap = {
    1: 'status-pending',
    6: 'status-waiting-companion',
    2: 'status-paid',
    3: 'status-processing',
    4: 'status-completed',
    5: 'status-cancelled'
  }
  return classMap[status] || 'status-unknown'
}

const getOrderStatusByRole = (order) => {
  if (order.status) {
    return order.status
  }
  if (order.orderStatus && order.orderStatus.id) {
    return order.orderStatus.id
  }
  return 1
}

const openOrderDetail = (order) => {
  selectedOrder.value = order
  showDetailModal.value = true
}

const closeDetailModal = () => {
  showDetailModal.value = false
  selectedOrder.value = null
}

const orders = computed(() => Array.isArray(orderStore.orders) ? orderStore.orders : [])
</script>

<template>
  <div class="orders">
    <div class="container">
      <div class="page-header">
        <h1>我的订单</h1>
        <button @click="fetchOrdersByStatus(currentStatus)" class="btn btn-secondary btn-sm refresh-btn" :disabled="orderStore.loading">
          {{ orderStore.loading ? '刷新中...' : '刷新' }}
        </button>
      </div>
      
      <!-- 分类标签 -->
      <div class="status-tabs">
        <div 
          v-for="tab in statusTabs" 
          :key="tab.id" 
          class="status-tab"
          :class="{ active: currentStatus === tab.id }"
          @click="handleStatusChange(tab.id)"
        >
          {{ tab.label }}
        </div>
      </div>
      
      <div class="orders-list" v-if="!orderStore.loading">
        <div v-for="order in orders" :key="order.id" class="order-card" @click="openOrderDetail(order)">
          <div class="order-header">
            <div class="order-title">
              <h3>订单号：{{ order.orderNo }}</h3>
              <span class="order-date">{{ new Date(order.createdAt).toLocaleDateString('zh-CN') }} {{ new Date(order.createdAt).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }) }}</span>
            </div>
            <span :class="['order-status', getOrderStatusClass(getOrderStatusByRole(order))]">
              {{ getOrderStatusText(getOrderStatusByRole(order)) }}
            </span>
          </div>
          
          <div class="order-info">
            <div class="info-row">
              <div class="info-item">
                <span class="info-icon">🏥</span>
                <span>{{ order.service?.name }}</span>
              </div>
              <div class="info-item">
                <span class="info-icon">📅</span>
                <span>{{ order.appointmentTime ? new Date(order.appointmentTime).toLocaleString('zh-CN') : '-' }}</span>
              </div>
            </div>
            <div class="info-row">
              <div class="info-item" v-if="order.hospital">
                <span class="info-icon">📍</span>
                <span>{{ order.hospital.name }}</span>
              </div>
              <div class="info-item price-item">
                <span class="price">¥{{ order.totalAmount || order.amount }}</span>
              </div>
            </div>
          </div>
          
          <div class="order-actions">
            <button 
              v-if="getOrderStatusByRole(order) === 6 || getOrderStatusByRole(order) === 1" 
              @click.stop="confirmOrder(order.id)" 
              class="btn btn-primary"
            >
              {{ getOrderStatusByRole(order) === 6 ? '接单' : '确认订单' }}
            </button>
            <button 
              v-if="getOrderStatusByRole(order) === 1" 
              @click.stop="cancelOrder(order.id)" 
              class="btn btn-error"
            >
              取消订单
            </button>
            <button 
              v-else-if="getOrderStatusByRole(order) === 2" 
              @click.stop="startService(order.id)" 
              class="btn btn-primary"
            >
              开始服务
            </button>
            <button 
              v-else-if="getOrderStatusByRole(order) === 2" 
              @click.stop="rejectOrder(order.id)" 
              class="btn btn-warning"
            >
              拒单
            </button>
            <button 
              v-else-if="getOrderStatusByRole(order) === 3" 
              @click.stop="completeOrder(order.id)" 
              class="btn btn-success"
            >
              完成服务
            </button>
            <button 
              @click.stop="openOrderDetail(order)" 
              class="btn btn-outline"
            >
              查看详情
            </button>
          </div>
        </div>
        <div v-if="orders.length === 0" class="no-orders">
          <div class="no-orders-icon">📋</div>
          <p>暂无{{ statusTabs.find(t => t.id === currentStatus)?.label }}订单</p>
        </div>
      </div>
      <div v-else class="loading">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>
    </div>
    
    <div v-if="showDetailModal" class="modal-overlay" @click="closeDetailModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h2>订单详情</h2>
          <button class="close-btn" @click="closeDetailModal">×</button>
        </div>
        <div class="modal-body" v-if="selectedOrder">
          <div class="detail-section">
            <h3>基本信息</h3>
            <div class="detail-grid">
              <div class="detail-item">
                <label>订单号</label>
                <span>{{ selectedOrder.orderNo }}</span>
              </div>
              <div class="detail-item">
                <label>服务名称</label>
                <span>{{ selectedOrder.service?.name || '-' }}</span>
              </div>
              <div class="detail-item">
                <label>服务类型</label>
                <span>{{ selectedOrder.service?.serviceType?.name || '-' }}</span>
              </div>
              <div class="detail-item">
                <label>订单状态</label>
                <span :class="['status-badge', getOrderStatusClass(getOrderStatusByRole(selectedOrder))]">
                  {{ getOrderStatusText(getOrderStatusByRole(selectedOrder)) }}
                </span>
              </div>
              <div class="detail-item">
                <label>订单金额</label>
                <span class="price-value">¥{{ selectedOrder.totalAmount }}</span>
              </div>
              <div class="detail-item">
                <label>创建时间</label>
                <span>{{ selectedOrder.createdAt ? new Date(selectedOrder.createdAt).toLocaleString('zh-CN') : '-' }}</span>
              </div>
            </div>
          </div>
          
          <div class="detail-section">
            <h3>用户信息</h3>
            <div class="detail-grid">
              <div class="detail-item">
                <label>用户姓名</label>
                <span>{{ selectedOrder.elderlyUser?.name || selectedOrder.elderlyUser?.username || '-' }}</span>
              </div>
              <div class="detail-item">
                <label>联系电话</label>
                <span>{{ selectedOrder.elderlyUser?.phone || '-' }}</span>
              </div>
            </div>
          </div>
          
          <div v-if="selectedOrder.companion" class="detail-section">
            <h3>陪诊员信息</h3>
            <div class="detail-grid">
              <div class="detail-item">
                <label>陪诊员姓名</label>
                <span>{{ selectedOrder.companion?.name || selectedOrder.companion?.username || '-' }}</span>
              </div>
              <div class="detail-item">
                <label>联系电话</label>
                <span>{{ selectedOrder.companion?.phone || '-' }}</span>
              </div>
            </div>
          </div>
          
          <div v-if="selectedOrder.hospital" class="detail-section">
            <h3>医院信息</h3>
            <div class="detail-grid">
              <div class="detail-item">
                <label>医院名称</label>
                <span>{{ selectedOrder.hospital?.name || '-' }}</span>
              </div>
              <div class="detail-item">
                <label>医院地址</label>
                <span>{{ selectedOrder.hospital?.address || '-' }}</span>
              </div>
            </div>
          </div>
          
          <div class="detail-section">
            <h3>预约信息</h3>
            <div class="detail-grid">
              <div class="detail-item">
                <label>预约日期</label>
                <span>{{ selectedOrder.appointmentDate ? new Date(selectedOrder.appointmentDate).toLocaleDateString('zh-CN') : '-' }}</span>
              </div>
              <div class="detail-item">
                <label>预约时段</label>
                <span>{{ selectedOrder.appointmentTime || '-' }}</span>
              </div>
            </div>
          </div>
          
          <div v-if="selectedOrder.notes" class="detail-section">
            <h3>备注信息</h3>
            <p>{{ selectedOrder.notes }}</p>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeDetailModal" class="btn btn-secondary">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.orders {
  min-height: 100vh;
  padding: 2rem 0;
  background-color: #f5f7fa;
}

.container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 1rem;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.page-header h1 {
  color: #2c3e50;
  font-size: 1.75rem;
  margin: 0;
}

.refresh-btn {
  padding: 0.5rem 1rem;
  font-size: 0.9rem;
}

/* 状态标签样式 */
.status-tabs {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
  background-color: white;
  padding: 0.5rem;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.status-tab {
  flex: 1;
  padding: 0.75rem 1rem;
  text-align: center;
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 500;
  color: #64748b;
  transition: all 0.3s ease;
  user-select: none;
}

.status-tab:hover {
  background-color: #f1f5f9;
}

.status-tab.active {
  background-color: #667eea;
  color: white;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.order-card {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 1.5rem;
  transition: all 0.3s ease;
  cursor: pointer;
}

.order-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #f0f2f5;
}

.order-title h3 {
  margin: 0 0 0.25rem 0;
  color: #2c3e50;
  font-size: 1.1rem;
}

.order-date {
  color: #8898aa;
  font-size: 0.85rem;
}

.order-status {
  padding: 0.375rem 1rem;
  border-radius: 15px;
  font-size: 0.85rem;
  font-weight: 500;
}

.status-pending {
  background-color: #fff3cd;
  color: #856404;
}

.status-waiting-companion {
  background-color: #f3e8ff;
  color: #7c3aed;
}

.status-paid {
  background-color: #d1ecf1;
  color: #0c5460;
}

.status-processing {
  background-color: #d4edda;
  color: #155724;
}

.status-completed {
  background-color: #e7e9ff;
  color: #667eea;
}

.status-cancelled {
  background-color: #f8d7da;
  color: #721c24;
}

.order-info {
  margin-bottom: 1.5rem;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.info-icon {
  font-size: 1.25rem;
}

.info-item span {
  color: #2c3e50;
}

.price-item {
  margin-left: auto;
}

.price {
  font-weight: bold;
  font-size: 1.25rem;
  color: #667eea;
}

.order-actions {
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
}

.btn {
  padding: 0.5rem 1.25rem;
  border: none;
  border-radius: 8px;
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-primary {
  background-color: #667eea;
  color: white;
}

.btn-primary:hover {
  background-color: #5a6fd8;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.btn-success {
  background-color: #28a745;
  color: white;
}

.btn-success:hover {
  background-color: #218838;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(40, 167, 69, 0.3);
}

.btn-error {
  background-color: #dc3545;
  color: white;
}

.btn-error:hover {
  background-color: #c82333;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(220, 53, 69, 0.3);
}

.btn-warning {
  background-color: #ffc107;
  color: #212529;
}

.btn-warning:hover {
  background-color: #e6b000;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 193, 7, 0.3);
}

.btn-outline {
  background-color: transparent;
  border: 2px solid #667eea;
  color: #667eea;
}

.btn-outline:hover {
  background-color: #667eea;
  color: white;
}

.btn-secondary {
  background-color: #6c757d;
  color: white;
}

.btn-secondary:hover {
  background-color: #5a6268;
}

.btn-sm {
  padding: 0.375rem 0.75rem;
  font-size: 0.8rem;
}

.no-orders {
  text-align: center;
  padding: 4rem;
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  color: #8898aa;
}

.no-orders-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.no-orders p {
  margin: 0;
  font-size: 1.1rem;
}

.loading {
  text-align: center;
  padding: 4rem;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #e2e8f0;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 1rem;
}

.modal-content {
  background-color: white;
  border-radius: 12px;
  width: 100%;
  max-width: 600px;
  max-height: 80vh;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 2px solid #f0f2f5;
}

.modal-header h2 {
  margin: 0;
  color: #2c3e50;
  font-size: 1.35rem;
}

.close-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f0f2f5;
  border: none;
  border-radius: 8px;
  font-size: 1.2rem;
  cursor: pointer;
  color: #525f7f;
}

.close-btn:hover {
  background-color: #e2e8f0;
}

.modal-body {
  padding: 1.5rem;
  max-height: 50vh;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 1.5rem;
}

.detail-section:last-child {
  margin-bottom: 0;
}

.detail-section h3 {
  margin: 0 0 1rem 0;
  color: #525f7f;
  font-size: 1rem;
  font-weight: 600;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.detail-item label {
  color: #8898aa;
  font-size: 0.85rem;
}

.detail-item span {
  color: #2c3e50;
  font-weight: 500;
}

.status-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 10px;
  font-size: 0.8rem;
}

.price-value {
  font-weight: bold;
  color: #667eea;
  font-size: 1.1rem;
}

.detail-section p {
  margin: 0;
  color: #2c3e50;
  line-height: 1.5;
}

.modal-footer {
  padding: 1rem 1.5rem;
  border-top: 2px solid #f0f2f5;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: stretch;
    gap: 1rem;
  }
  
  .page-header h1 {
    font-size: 1.5rem;
    text-align: center;
  }
  
  .filter-section {
    flex-direction: column;
    gap: 0.75rem;
  }
  
  .filter-select {
    width: 100%;
  }
  
  .order-card {
    padding: 1.25rem;
  }
  
  .order-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .info-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .order-actions {
    flex-direction: column;
  }
  
  .btn {
    width: 100%;
  }
  
  .modal-content {
    max-height: 90vh;
  }
  
  .modal-body {
    max-height: 60vh;
  }
  
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
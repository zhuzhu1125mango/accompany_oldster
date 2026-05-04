<script setup>
import { onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useOrderStore } from '../store/order'
import { useUserStore } from '../store/user'
import { useMessageStore } from '../store/message'

const router = useRouter()
const orderStore = useOrderStore()
const userStore = useUserStore()
const messageStore = useMessageStore()

const currentRole = computed(() => userStore.userInfo?.role)

onMounted(async () => {
  await fetchOrders()
})

const fetchOrders = async () => {
  try {
    await orderStore.fetchOrders()
  } catch (err) {
    messageStore.error('获取订单列表失败')
  }
}

const confirmOrder = async (id) => {
  try {
    await orderStore.confirmOrder(id)
    messageStore.success('订单已确认')
  } catch (error) {
    messageStore.error(orderStore.error || '操作失败，请稍后重试')
  }
}

const startService = async (id) => {
  try {
    await orderStore.startService(id)
    messageStore.success('服务已开始')
  } catch (error) {
    messageStore.error(orderStore.error || '操作失败，请稍后重试')
  }
}

const completeOrder = async (id) => {
  try {
    await orderStore.completeOrder(id)
    messageStore.success('服务已完成，陪诊员积分已增加')
  } catch (error) {
    messageStore.error(orderStore.error || '操作失败，请稍后重试')
  }
}

const cancelOrder = async (id) => {
  if (confirm('确定要取消这个订单吗？')) {
    try {
      await orderStore.cancelOrder(id)
      messageStore.success('订单已取消')
    } catch (error) {
      messageStore.error(orderStore.error || '操作失败，请稍后重试')
    }
  }
}

const getOrderStatusText = (status) => {
  const statusMap = {
    1: '待确认',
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
</script>

<template>
  <div class="orders">
    <div class="container">
      <div class="page-header">
        <h1>我的订单</h1>
        <button @click="fetchOrders" class="btn btn-secondary btn-sm refresh-btn" :disabled="orderStore.loading">
          {{ orderStore.loading ? '刷新中...' : '刷新' }}
        </button>
      </div>
      
      <div class="orders-list" v-if="!orderStore.loading">
        <div v-for="order in orderStore.orders" :key="order.id" class="order-card">
          <div class="order-header">
            <h3>订单号：{{ order.orderNo }}</h3>
            <span :class="['order-status', getOrderStatusClass(getOrderStatusByRole(order))]">
              {{ getOrderStatusText(getOrderStatusByRole(order)) }}
            </span>
          </div>
          
          <div class="order-info">
            <div class="info-item">
              <label>服务名称：</label>
              <span>{{ order.service?.name }}</span>
            </div>
            
            <div class="info-item">
              <label>总价：</label>
              <span class="price">¥{{ order.totalAmount }}</span>
            </div>
            <div class="info-item">
              <label>创建时间：</label>
              <span>{{ new Date(order.createdAt).toLocaleString() }}</span>
            </div>
          </div>
          
          <div class="order-actions">
            <button 
              v-if="getOrderStatusByRole(order) === 1" 
              @click="confirmOrder(order.id)" 
              class="btn btn-primary"
            >
              确认订单
            </button>
            <button 
              v-if="getOrderStatusByRole(order) === 1" 
              @click="cancelOrder(order.id)" 
              class="btn btn-error"
            >
              取消订单
            </button>
            <button 
              v-else-if="getOrderStatusByRole(order) === 2" 
              @click="startService(order.id)" 
              class="btn btn-primary"
            >
              开始服务
            </button>
            <button 
              v-else-if="getOrderStatusByRole(order) === 3" 
              @click="completeOrder(order.id)" 
              class="btn btn-success"
            >
              完成服务
            </button>
          </div>
        </div>
        <div v-if="orderStore.orders.length === 0" class="no-orders">
          暂无订单
        </div>
      </div>
      <div v-else class="loading">
        加载中...
      </div>
    </div>
  </div>
</template>

<style scoped>
.orders {
  min-height: 100vh;
  padding: 2rem 0;
  background-color: #f8f9fa;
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
  margin-bottom: 2rem;
}

.page-header h1 {
  text-align: center;
  color: #333;
  font-size: 2rem;
  margin: 0;
}

.refresh-btn {
  padding: 0.5rem 1rem;
  font-size: 0.9rem;
}

.success-message {
  background-color: rgba(40, 167, 69, 0.1);
  color: #28a745;
  padding: 0.75rem;
  border-radius: 4px;
  margin-bottom: 1rem;
  font-size: 0.9rem;
  border-left: 4px solid #28a745;
}

.error-message {
  background-color: rgba(220, 53, 69, 0.1);
  color: #dc3545;
  padding: 0.75rem;
  border-radius: 4px;
  margin-bottom: 1rem;
  font-size: 0.9rem;
  border-left: 4px solid #dc3545;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.order-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  padding: 1.5rem;
  transition: all 0.3s ease;
}

.order-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid #eee;
}

.order-header h3 {
  margin: 0;
  color: #333;
  font-size: 1.1rem;
}

.order-status {
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: 500;
}

.status-pending {
  background-color: #fff3cd;
  color: #856404;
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

.info-item {
  display: flex;
  margin-bottom: 0.75rem;
  align-items: center;
}

.info-item label {
  width: 120px;
  color: #666;
  font-weight: 500;
}

.info-item span {
  color: #333;
}

.price {
  font-weight: bold;
  color: #667eea;
}

.order-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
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

.no-orders {
  text-align: center;
  padding: 4rem;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  color: #666;
  font-size: 1.1rem;
}

.loading {
  text-align: center;
  padding: 4rem;
  color: #666;
  font-size: 1.1rem;
}

@media (max-width: 768px) {
  .orders h1 {
    font-size: 1.5rem;
  }
  
  .order-card {
    padding: 1.25rem;
  }
  
  .order-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .info-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.25rem;
  }
  
  .info-item label {
    width: 100%;
  }
  
  .order-actions {
    flex-direction: column;
  }
  
  .btn {
    width: 100%;
  }
}
</style>
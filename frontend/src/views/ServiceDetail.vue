<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useServiceStore } from '../store/service'
import { useOrderStore } from '../store/order'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const serviceStore = useServiceStore()
const orderStore = useOrderStore()
const userStore = useUserStore()

const serviceId = route.params.id
const quantity = ref(1)
const loading = ref(false)
const error = ref('')
const success = ref('')

const selectedDate = ref('')
const selectedTime = ref('')
const remark = ref('')

const today = new Date()
const minDate = today.toISOString().split('T')[0]

const timeSlots = [
  '08:00', '08:30', '09:00', '09:30', '10:00', '10:30', '11:00', '11:30',
  '14:00', '14:30', '15:00', '15:30', '16:00', '16:30', '17:00', '17:30'
]

const totalAmount = computed(() => {
  if (!serviceStore.currentService) return 0
  return serviceStore.currentService.price * quantity.value
})

const canSubmit = computed(() => {
  return selectedDate.value && selectedTime.value
})

onMounted(async () => {
  loading.value = true
  try {
    await serviceStore.fetchServiceById(serviceId)
  } catch (err) {
    error.value = '获取服务详情失败'
  } finally {
    loading.value = false
  }
})

const createOrder = async () => {
  if (!serviceStore.currentService || !canSubmit.value) return
  
  loading.value = true
  error.value = ''
  success.value = ''
  
  try {
    await orderStore.createOrder({
      serviceId: serviceStore.currentService.id,
      quantity: quantity.value,
      totalAmount: totalAmount.value,
      serviceDate: selectedDate.value + ' ' + selectedTime.value + ':00',
      remark: remark.value
    })
    success.value = '订单创建成功！正在跳转到订单列表...'
    setTimeout(() => {
      router.push('/orders')
    }, 1500)
  } catch (err) {
    error.value = orderStore.error || '创建订单失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

const increaseQuantity = () => {
  quantity.value++
}

const decreaseQuantity = () => {
  if (quantity.value > 1) {
    quantity.value--
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}
</script>

<template>
  <div class="service-detail">
    <div class="container">
      <button @click="router.back()" class="back-btn">返回</button>
      
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="error" class="error">
        {{ error }}
        <button @click="router.push('/services')" class="btn btn-primary">返回服务列表</button>
      </div>
      <div v-else-if="serviceStore.currentService" class="service-content">
        <div class="service-header">
          <h1>{{ serviceStore.currentService.name }}</h1>
          <span class="service-type">{{ serviceStore.currentService.serviceType?.name }}</span>
        </div>
        
        <div class="service-info">
          <div class="service-description">
            <h2>服务描述</h2>
            <p>{{ serviceStore.currentService.description }}</p>
          </div>
          
          <div class="service-details">
            <div class="detail-item">
              <label>服务价格：</label>
              <span class="price">¥{{ serviceStore.currentService.price }}</span>
            </div>
            <div class="detail-item">
              <label>服务状态：</label>
              <span :class="['status', serviceStore.currentService.status === 1 ? 'available' : 'unavailable']">
                {{ serviceStore.currentService.status === 1 ? '可用' : '不可用' }}
              </span>
            </div>
            <div class="detail-item">
              <label>创建时间：</label>
              <span>{{ new Date(serviceStore.currentService.createdAt).toLocaleString() }}</span>
            </div>
          </div>
        </div>
        
        <div class="order-section" v-if="serviceStore.currentService.status === 1">
          <h2>预约服务</h2>
          <div class="order-form">
            <div class="form-group">
              <label>服务日期：</label>
              <input 
                type="date" 
                v-model="selectedDate" 
                :min="minDate"
                class="form-control"
                placeholder="请选择服务日期"
              />
            </div>
            
            <div class="form-group">
              <label>服务时间：</label>
              <div class="time-slots">
                <button 
                  v-for="time in timeSlots" 
                  :key="time"
                  :class="['time-slot', { active: selectedTime === time }]"
                  @click="selectedTime = time"
                >
                  {{ time }}
                </button>
              </div>
            </div>
            
            <div class="form-group">
              <label>数量：</label>
              <div class="quantity-buttons">
                <button @click="decreaseQuantity" class="quantity-btn">-</button>
                <span class="quantity">{{ quantity }}</span>
                <button @click="increaseQuantity" class="quantity-btn">+</button>
              </div>
            </div>
            
            <div class="form-group">
              <label>备注（选填）：</label>
              <textarea 
                v-model="remark" 
                class="form-control"
                rows="3"
                placeholder="请输入特殊需求或备注信息"
              ></textarea>
            </div>
            
            <div class="total-amount">
              <label>总价：</label>
              <span class="total">¥{{ totalAmount }}</span>
            </div>
            
            <button 
              @click="createOrder" 
              class="btn btn-primary" 
              :disabled="loading || !canSubmit"
            >
              {{ loading ? '创建订单中...' : '立即预约' }}
            </button>
            
            <p v-if="!canSubmit && !loading" class="warning-text">
              请选择服务日期和时间
            </p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.service-detail {
  min-height: 100vh;
  padding: 2rem 0;
  background-color: #f8f9fa;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 1rem;
}

.back-btn {
  background: none;
  border: none;
  color: #667eea;
  font-size: 1rem;
  cursor: pointer;
  margin-bottom: 2rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  transition: color 0.3s ease;
}

.back-btn:hover {
  color: #5a6fd8;
  text-decoration: underline;
}

.service-content {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  padding: 2rem;
}

.service-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 2rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid #eee;
}

.service-header h1 {
  margin: 0;
  color: #333;
  font-size: 1.8rem;
}

.service-type {
  background-color: #e7e9ff;
  color: #667eea;
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: 500;
}

.service-info {
  margin-bottom: 2rem;
}

.service-description h2,
.order-section h2 {
  color: #333;
  margin-bottom: 1rem;
  font-size: 1.2rem;
  border-bottom: 1px solid #eee;
  padding-bottom: 0.5rem;
}

.service-description p {
  color: #666;
  line-height: 1.6;
  font-size: 1rem;
}

.service-details {
  margin-top: 2rem;
}

.detail-item {
  display: flex;
  margin-bottom: 1rem;
  align-items: center;
}

.detail-item label {
  width: 120px;
  color: #666;
  font-weight: 500;
}

.detail-item span {
  color: #333;
}

.price {
  font-size: 1.2rem;
  font-weight: bold;
  color: #667eea;
}

.status {
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: 500;
}

.status.available {
  background-color: #d4edda;
  color: #155724;
}

.status.unavailable {
  background-color: #f8d7da;
  color: #721c24;
}

.order-section {
  margin-top: 2rem;
  padding-top: 2rem;
  border-top: 1px solid #eee;
}

.order-form {
  background-color: #f8f9fa;
  padding: 1.5rem;
  border-radius: 8px;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  color: #666;
  font-weight: 500;
  margin-bottom: 0.5rem;
}

.form-control {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  transition: border-color 0.3s ease;
  box-sizing: border-box;
}

.form-control:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

.form-control[type="date"] {
  min-width: 200px;
}

.time-slots {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.time-slot {
  padding: 0.5rem 1rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: white;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s ease;
}

.time-slot:hover {
  border-color: #667eea;
  color: #667eea;
}

.time-slot.active {
  background-color: #667eea;
  color: white;
  border-color: #667eea;
}

.quantity-buttons {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.quantity-btn {
  width: 30px;
  height: 30px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: white;
  cursor: pointer;
  font-size: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.quantity-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

.quantity {
  min-width: 40px;
  text-align: center;
  font-size: 1rem;
  font-weight: 500;
}

.total-amount {
  display: flex;
  align-items: center;
  margin-bottom: 1rem;
}

.total-amount label {
  width: 120px;
  color: #666;
  font-weight: 500;
}

.total {
  font-size: 1.2rem;
  font-weight: bold;
  color: #667eea;
}

.warning-text {
  color: #856404;
  font-size: 0.875rem;
  text-align: center;
  margin-top: 1rem;
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-primary {
  background-color: #667eea;
  color: white;
  width: 100%;
}

.btn-primary:hover:not(:disabled) {
  background-color: #5a6fd8;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.btn-primary:disabled {
  background-color: #a3aed0;
  cursor: not-allowed;
}

.loading,
.error {
  text-align: center;
  padding: 4rem;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  color: #666;
  font-size: 1.1rem;
}

.error {
  color: #721c24;
  background-color: #f8d7da;
}

@media (max-width: 768px) {
  .service-content {
    padding: 1.5rem;
  }
  
  .service-header h1 {
    font-size: 1.5rem;
  }
  
  .detail-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .detail-item label {
    width: 100%;
  }
  
  .quantity-control {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .quantity-control label {
    width: 100%;
  }
  
  .total-amount {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .total-amount label {
    width: 100%;
  }
}
</style>
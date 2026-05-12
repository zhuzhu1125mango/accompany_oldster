<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useServiceStore } from '../store/service'

const route = useRoute()
const router = useRouter()
const serviceStore = useServiceStore()

const serviceId = parseInt(route.params.id)
const loading = ref(false)
const error = ref('')

onMounted(async () => {
  loading.value = true
  try {
    const service = await serviceStore.getServiceById(serviceId)
    serviceStore.currentService = service
  } catch (err) {
    error.value = '获取服务详情失败'
  } finally {
    loading.value = false
  }
})

const goToAppointment = () => {
  router.push(`/appointment/${serviceId}`)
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
              <label>服务时长：</label>
              <span>{{ serviceStore.currentService.duration }}分钟</span>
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
          <button 
            @click="goToAppointment" 
            class="btn btn-primary btn-lg"
          >
            立即预约
          </button>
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
  text-align: center;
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
  max-width: 300px;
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

.btn-lg {
  padding: 1rem 2rem;
  font-size: 1.1rem;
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
}
</style>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useOrderStore } from '../store/order'
import { useServiceStore } from '../store/service'
import { useUserStore } from '../store/user'
import api from '../utils/api'

const router = useRouter()
const route = useRoute()
const orderStore = useOrderStore()
const serviceStore = useServiceStore()
const userStore = useUserStore()

const formData = ref({
  serviceId: null,
  hospitalId: null,
  appointmentTime: '',
  patientName: '',
  patientPhone: '',
  patientIdCard: '',
  companionId: null,
  companionSelectionMode: 'auto',
  notes: ''
})

const hospitals = ref([])
const companions = ref([])
const serviceTypes = ref([])
const availableServices = ref([])

const isSubmitting = ref(false)
const errors = ref({})

const currentUser = computed(() => userStore.userInfo)

const selectedService = computed(() => {
  if (!formData.value.serviceId) return null
  return availableServices.value.find(s => s.id === formData.value.serviceId)
})

const selectedHospital = computed(() => {
  if (!formData.value.hospitalId) return null
  return hospitals.value.find(h => h.id === formData.value.hospitalId)
})

const selectedCompanion = computed(() => {
  if (!formData.value.companionId) return null
  return companions.value.find(c => c.id === formData.value.companionId)
})

const serviceTotalAmount = computed(() => {
  if (!selectedService.value) return 0
  return selectedService.value.price
})

const canSubmit = computed(() => {
  if (!formData.value.serviceId) return false
  if (!formData.value.hospitalId) return false
  if (!formData.value.appointmentTime) return false
  if (!formData.value.patientName) return false
  if (!formData.value.patientPhone) return false

  for (const key in errors.value) {
    if (errors.value[key]) return false
  }
  return true
})

const validateForm = () => {
  errors.value = {}
  
  if (!formData.value.serviceId) {
    errors.value.serviceId = '请选择服务类型'
  }
  
  if (!formData.value.hospitalId) {
    errors.value.hospitalId = '请选择就诊医院'
  }
  
  if (!formData.value.appointmentTime) {
    errors.value.appointmentTime = '请选择就诊时间'
  } else {
    const selectedTime = new Date(formData.value.appointmentTime)
    const now = new Date()
    if (selectedTime <= now) {
      errors.value.appointmentTime = '预约时间必须大于当前时间'
    }
  }
  
  if (!formData.value.patientName) {
    errors.value.patientName = '请输入就诊人姓名'
  }
  
  if (!formData.value.patientPhone) {
    errors.value.patientPhone = '请输入就诊人电话'
  } else if (!/^1[3-9]\d{9}$/.test(formData.value.patientPhone)) {
    errors.value.patientPhone = '请输入正确的手机号码'
  }
  
  if (formData.value.patientIdCard && !/^\d{17}[\dXx]$/.test(formData.value.patientIdCard)) {
    errors.value.patientIdCard = '请输入正确的身份证号码'
  }
  
  return Object.keys(errors.value).length === 0
}

const handleSubmit = async () => {
  if (!validateForm()) return
  
  isSubmitting.value = true
  
  try {
    const orderData = {
      serviceId: formData.value.serviceId,
      hospitalId: formData.value.hospitalId,
      appointmentTime: new Date(formData.value.appointmentTime).toISOString(),
      patientName: formData.value.patientName,
      patientPhone: formData.value.patientPhone,
      patientIdCard: formData.value.patientIdCard || undefined,
      companionId: formData.value.companionSelectionMode === 'manual' ? formData.value.companionId : undefined,
      notes: formData.value.notes || undefined,
      quantity: 1,
      totalAmount: serviceTotalAmount.value
    }
    
    await orderStore.createOrder(orderData)
    
    alert('预约成功！')
    router.push('/orders')
  } catch (error) {
    console.error('创建订单失败:', error)
    alert('预约失败，请稍后重试')
  } finally {
    isSubmitting.value = false
  }
}

const fetchHospitals = async () => {
  try {
    const response = await api.get('/hospitals')
    hospitals.value = response.data
  } catch (error) {
    console.error('获取医院列表失败:', error)
  }
}

const fetchCompanions = async () => {
  try {
    const response = await api.get('/auth/companions')
    companions.value = response.data
  } catch (error) {
    console.error('获取陪诊员列表失败:', error)
  }
}

const fetchServices = async () => {
  try {
    await serviceStore.loadServices()
    availableServices.value = serviceStore.services
  } catch (error) {
    console.error('获取服务列表失败:', error)
  }
}

const fillPatientInfo = () => {
  if (currentUser.value) {
    formData.value.patientName = currentUser.value.name || ''
    formData.value.patientPhone = currentUser.value.phone || ''
  }
}

onMounted(async () => {
  if (route.params.serviceId) {
    formData.value.serviceId = parseInt(route.params.serviceId)
  }
  
  await fetchHospitals()
  await fetchCompanions()
  await fetchServices()
  
  fillPatientInfo()
})
</script>

<template>
  <div class="appointment-page">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">预约陪诊服务</h1>
        <p class="page-subtitle">请填写以下信息完成预约</p>
      </div>

      <div class="appointment-form">
        <div class="form-section">
          <h2 class="section-title">
            <span class="section-icon">🏥</span>
            服务选择
          </h2>
          
          <div class="form-group">
            <label class="form-label">服务类型 <span class="required">*</span></label>
            <select 
              v-model="formData.serviceId" 
              @change="errors.serviceId = ''"
              :class="['form-select', { 'error': errors.serviceId }]"
            >
              <option value="">请选择服务类型</option>
              <option 
                v-for="service in availableServices" 
                :key="service.id" 
                :value="service.id"
              >
                {{ service.name }} - ¥{{ service.price }}/{{ service.duration }}分钟
              </option>
            </select>
            <span v-if="errors.serviceId" class="error-text">{{ errors.serviceId }}</span>
          </div>

          <div v-if="selectedService" class="service-detail-card">
            <h3>{{ selectedService.name }}</h3>
            <p>{{ selectedService.description }}</p>
            <div class="service-info">
              <span class="info-item">价格: ¥{{ selectedService.price }}</span>
              <span class="info-item">时长: {{ selectedService.duration }}分钟</span>
            </div>
          </div>
        </div>

        <div class="form-section">
          <h2 class="section-title">
            <span class="section-icon">🏢</span>
            就诊信息
          </h2>
          
          <div class="form-group">
            <label class="form-label">就诊医院 <span class="required">*</span></label>
            <select 
              v-model="formData.hospitalId" 
              @change="errors.hospitalId = ''"
              :class="['form-select', { 'error': errors.hospitalId }]"
            >
              <option value="">请选择就诊医院</option>
              <option 
                v-for="hospital in hospitals" 
                :key="hospital.id" 
                :value="hospital.id"
              >
                {{ hospital.name }} ({{ hospital.level }})
              </option>
            </select>
            <span v-if="errors.hospitalId" class="error-text">{{ errors.hospitalId }}</span>
          </div>

          <div v-if="selectedHospital" class="hospital-detail">
            <p><strong>地址：</strong>{{ selectedHospital.address }}</p>
            <p><strong>电话：</strong>{{ selectedHospital.phone }}</p>
          </div>

          <div class="form-group">
            <label class="form-label">预约时间 <span class="required">*</span></label>
            <input 
              type="datetime-local" 
              v-model="formData.appointmentTime" 
              @change="errors.appointmentTime = ''"
              :class="['form-input', { 'error': errors.appointmentTime }]"
            />
            <span v-if="errors.appointmentTime" class="error-text">{{ errors.appointmentTime }}</span>
          </div>
        </div>

        <div class="form-section">
          <h2 class="section-title">
            <span class="section-icon">👤</span>
            就诊人信息
          </h2>
          
          <div class="form-group">
            <label class="form-label">就诊人姓名 <span class="required">*</span></label>
            <input 
              type="text" 
              v-model="formData.patientName" 
              placeholder="请输入就诊人姓名"
              @blur="errors.patientName = ''"
              :class="['form-input', { 'error': errors.patientName }]"
            />
            <span v-if="errors.patientName" class="error-text">{{ errors.patientName }}</span>
          </div>

          <div class="form-group">
            <label class="form-label">就诊人电话 <span class="required">*</span></label>
            <input 
              type="tel" 
              v-model="formData.patientPhone" 
              placeholder="请输入就诊人手机号码"
              @blur="errors.patientPhone = ''"
              :class="['form-input', { 'error': errors.patientPhone }]"
            />
            <span v-if="errors.patientPhone" class="error-text">{{ errors.patientPhone }}</span>
          </div>

          <div class="form-group">
            <label class="form-label">身份证号码</label>
            <input 
              type="text" 
              v-model="formData.patientIdCard" 
              placeholder="请输入身份证号码（选填）"
              @blur="errors.patientIdCard = ''"
              :class="['form-input', { 'error': errors.patientIdCard }]"
            />
            <span v-if="errors.patientIdCard" class="error-text">{{ errors.patientIdCard }}</span>
          </div>

          <button 
            v-if="currentUser && !formData.patientName" 
            @click="fillPatientInfo" 
            class="btn btn-secondary btn-sm fill-btn"
          >
            使用我的信息填充
          </button>
        </div>

        <div class="form-section">
          <h2 class="section-title">
            <span class="section-icon">👩‍⚕️</span>
            陪诊员选择
          </h2>
          
          <div class="radio-group">
            <label class="radio-item">
              <input 
                type="radio" 
                v-model="formData.companionSelectionMode" 
                value="auto"
              />
              <span class="radio-label">系统自动匹配</span>
              <span class="radio-desc">系统将为您自动分配最合适的陪诊员</span>
            </label>
            <label class="radio-item">
              <input 
                type="radio" 
                v-model="formData.companionSelectionMode" 
                value="manual"
              />
              <span class="radio-label">手动选择陪诊员</span>
              <span class="radio-desc">从陪诊员列表中选择您信任的陪诊员</span>
            </label>
          </div>

          <div v-if="formData.companionSelectionMode === 'manual'" class="companion-list">
            <select 
              v-model="formData.companionId" 
              class="form-select"
            >
              <option value="">请选择陪诊员</option>
              <option 
                v-for="companion in companions" 
                :key="companion.id" 
                :value="companion.id"
              >
                {{ companion.name }} - {{ companion.phone }}
              </option>
            </select>
            
            <div v-if="selectedCompanion" class="companion-detail">
              <p><strong>姓名：</strong>{{ selectedCompanion.name }}</p>
              <p><strong>电话：</strong>{{ selectedCompanion.phone }}</p>
              <p v-if="selectedCompanion.email"><strong>邮箱：</strong>{{ selectedCompanion.email }}</p>
            </div>
          </div>
        </div>

        <div class="form-section">
          <h2 class="section-title">
            <span class="section-icon">📝</span>
            备注信息
          </h2>
          
          <textarea 
            v-model="formData.notes" 
            placeholder="请输入备注信息（如特殊需求、病史等）"
            class="form-textarea"
          ></textarea>
        </div>

        <div class="order-summary">
          <h3 class="summary-title">订单摘要</h3>
          <div class="summary-row">
            <span class="summary-label">服务名称</span>
            <span class="summary-value">{{ selectedService?.name || '-' }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">就诊医院</span>
            <span class="summary-value">{{ selectedHospital?.name || '-' }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">预约时间</span>
            <span class="summary-value">{{ formData.appointmentTime || '-' }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">就诊人</span>
            <span class="summary-value">{{ formData.patientName || '-' }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">陪诊员</span>
            <span class="summary-value">
              {{ formData.companionSelectionMode === 'auto' ? '系统自动匹配' : (selectedCompanion?.name || '未选择') }}
            </span>
          </div>
          <div class="summary-total">
            <span class="summary-label">订单金额</span>
            <span class="summary-value price">¥{{ serviceTotalAmount.toFixed(2) }}</span>
          </div>
        </div>

        <div class="form-actions">
          <button 
            type="button" 
            @click="router.go(-1)" 
            class="btn btn-secondary"
          >
            返回
          </button>
          <button 
            type="button" 
            @click="handleSubmit" 
            :disabled="!canSubmit || isSubmitting"
            class="btn btn-primary submit-btn"
          >
            <span v-if="isSubmitting" class="loading loading-sm"></span>
            <span>{{ isSubmitting ? '提交中...' : '确认预约' }}</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.appointment-page {
  min-height: 100vh;
  padding: 2rem 0;
}

.page-header {
  text-align: center;
  margin-bottom: 2.5rem;
}

.page-title {
  font-size: 2.25rem;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 0.5rem;
}

.page-subtitle {
  font-size: 1.1rem;
  color: var(--text-secondary);
}

.appointment-form {
  max-width: 600px;
  margin: 0 auto;
  background: var(--card-background);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-md);
  padding: 2rem;
}

.form-section {
  margin-bottom: 2rem;
  padding-bottom: 2rem;
  border-bottom: 1px solid var(--border-color);
}

.form-section:last-of-type {
  border-bottom: none;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  font-size: 1.35rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 1.5rem;
}

.section-icon {
  font-size: 1.5rem;
}

.form-group {
  margin-bottom: 1.25rem;
}

.form-label {
  display: block;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 0.5rem;
}

.required {
  color: var(--error-color);
}

.form-input,
.form-select,
.form-textarea {
  width: 100%;
  padding: 0.875rem 1rem;
  border: 2px solid var(--border-color);
  border-radius: var(--border-radius-md);
  font-size: 1rem;
  font-family: inherit;
  transition: all var(--transition-fast);
  background: var(--card-background);
}

.form-input:focus,
.form-select:focus,
.form-textarea:focus {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(245, 166, 35, 0.15);
}

.form-input.error,
.form-select.error {
  border-color: var(--error-color);
}

.form-textarea {
  min-height: 100px;
  resize: vertical;
}

.error-text {
  display: block;
  color: var(--error-color);
  font-size: 0.875rem;
  margin-top: 0.375rem;
}

.service-detail-card {
  background: var(--background-warm);
  padding: 1.25rem;
  border-radius: var(--border-radius-md);
  margin-top: 1rem;
}

.service-detail-card h3 {
  font-size: 1.15rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 0.5rem;
}

.service-detail-card p {
  font-size: 0.95rem;
  color: var(--text-secondary);
  margin-bottom: 0.75rem;
}

.service-info {
  display: flex;
  gap: 1.5rem;
}

.info-item {
  font-size: 0.9rem;
  color: var(--text-secondary);
}

.hospital-detail {
  background: var(--sky-blue-light);
  padding: 0.875rem;
  border-radius: var(--border-radius-sm);
  margin-top: 0.75rem;
}

.hospital-detail p {
  font-size: 0.9rem;
  color: var(--text-primary);
  margin: 0.25rem 0;
}

.radio-group {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.radio-item {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
  padding: 1rem;
  background: var(--background-warm);
  border-radius: var(--border-radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: 2px solid transparent;
}

.radio-item:hover {
  border-color: var(--primary-light);
}

.radio-item input[type="radio"] {
  margin-top: 0.25rem;
  width: 1.1rem;
  height: 1.1rem;
  accent-color: var(--primary-color);
}

.radio-label {
  font-weight: 500;
  color: var(--text-primary);
}

.radio-desc {
  display: block;
  font-size: 0.875rem;
  color: var(--text-secondary);
  margin-top: 0.25rem;
}

.companion-list {
  margin-top: 1rem;
}

.companion-detail {
  background: var(--soft-purple-light);
  padding: 0.875rem;
  border-radius: var(--border-radius-sm);
  margin-top: 0.75rem;
}

.companion-detail p {
  font-size: 0.9rem;
  color: var(--text-primary);
  margin: 0.25rem 0;
}

.fill-btn {
  margin-top: 0.5rem;
}

.order-summary {
  background: linear-gradient(135deg, var(--primary-light) 0%, var(--warm-pink-light) 100%);
  padding: 1.5rem;
  border-radius: var(--border-radius-md);
  margin-bottom: 1.75rem;
}

.summary-title {
  font-size: 1.15rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 1rem;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  padding: 0.5rem 0;
  border-bottom: 1px dashed var(--border-color);
}

.summary-row:last-of-type {
  border-bottom: none;
}

.summary-label {
  color: var(--text-secondary);
}

.summary-value {
  font-weight: 500;
  color: var(--text-primary);
}

.summary-value.price {
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--primary-dark);
}

.summary-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.75rem 0;
  margin-top: 0.5rem;
  border-top: 2px solid var(--primary-color);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
}

.submit-btn {
  min-width: 140px;
}

@media (max-width: 768px) {
  .appointment-form {
    padding: 1.5rem;
  }
  
  .page-title {
    font-size: 1.8rem;
  }
  
  .service-info {
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .submit-btn {
    width: 100%;
  }
}
</style>
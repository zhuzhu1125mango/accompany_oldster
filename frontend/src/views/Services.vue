<script setup>
import { onMounted, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useServiceStore } from '../store/service'
import { useUserStore } from '../store/user'

const router = useRouter()
const serviceStore = useServiceStore()
const userStore = useUserStore()
const selectedType = ref(null)
const searchQuery = ref('')
const showCreateForm = ref(false)
const newService = ref({
  name: '',
  description: '',
  price: '',
  duration: 60,
  serviceTypeId: null,
  companionId: null,
  status: 1
})

const isCompanion = computed(() => {
  return userStore.userInfo?.role === 'companion' || userStore.userInfo?.role === '陪诊员'
})

onMounted(async () => {
  await Promise.all([
    serviceStore.loadServices(),
    serviceStore.loadServiceTypes()
  ])
})

const filteredServices = computed(() => {
  let result = Array.isArray(serviceStore.services) ? serviceStore.services : []
  
  if (searchQuery.value.trim()) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(service => 
      service.name.toLowerCase().includes(query) ||
      service.description.toLowerCase().includes(query) ||
      service.serviceType?.name.toLowerCase().includes(query)
    )
  }
  
  if (selectedType.value) {
    result = result.filter(service => service.serviceType?.id === selectedType.value)
  }
  
  return result
})

const clearFilters = () => {
  searchQuery.value = ''
  selectedType.value = null
}

const goToServiceDetail = (id) => {
  router.push(`/service/${id}`)
}

const toggleCreateForm = () => {
  showCreateForm.value = !showCreateForm.value
  if (!showCreateForm.value) {
    newService.value = {
      name: '',
      description: '',
      price: '',
      duration: 60,
      serviceTypeId: null,
      companionId: null,
      status: 1
    }
  }
}

const createService = async () => {
  if (!newService.value.name.trim()) {
    alert('请输入服务名称')
    return
  }
  if (!newService.value.description.trim()) {
    alert('请输入服务描述')
    return
  }
  if (!newService.value.price) {
    alert('请输入服务价格')
    return
  }
  if (!newService.value.duration || newService.value.duration <= 0) {
    alert('请输入服务时长')
    return
  }
  if (!newService.value.serviceTypeId) {
    alert('请选择服务类型')
    return
  }
  
  newService.value.companionId = userStore.userInfo?.id
  
  try {
    await serviceStore.createService(newService.value)
    alert('服务创建成功')
    toggleCreateForm()
  } catch (error) {
    alert('服务创建失败，请稍后重试')
  }
}
</script>

<template>
  <div class="services">
    <div class="container">
      <h1>陪诊服务</h1>
      
      <div v-if="isCompanion" class="create-service-section">
        <button @click="toggleCreateForm" class="btn btn-primary">
          {{ showCreateForm ? '取消' : '+ 发布服务' }}
        </button>
      </div>
      
      <div v-if="showCreateForm" class="create-form card">
        <h3>发布新服务</h3>
        <div class="form-group">
          <label>服务名称：</label>
          <input v-model="newService.name" placeholder="请输入服务名称" />
        </div>
        <div class="form-group">
          <label>服务类型：</label>
          <select v-model="newService.serviceTypeId">
            <option value="">请选择服务类型</option>
            <option v-for="type in serviceStore.serviceTypes" :key="type.id" :value="type.id">
              {{ type.name }}
            </option>
          </select>
        </div>
        <div class="form-group">
          <label>服务价格：</label>
          <input type="number" v-model="newService.price" placeholder="请输入服务价格" />
        </div>
        <div class="form-group">
          <label>服务时长（分钟）：</label>
          <input type="number" v-model="newService.duration" placeholder="请输入服务时长" />
        </div>
        <div class="form-group">
          <label>服务描述：</label>
          <textarea v-model="newService.description" placeholder="请描述您的服务内容" rows="4"></textarea>
        </div>
        <div class="form-actions">
          <button @click="createService" class="btn btn-success">发布服务</button>
          <button @click="toggleCreateForm" class="btn btn-secondary">取消</button>
        </div>
      </div>
      
      <div class="search-bar">
        <div class="search-input-wrapper">
          <input 
            v-model="searchQuery" 
            type="text" 
            placeholder="搜索服务名称、描述或类型..." 
            class="search-input"
          />
          <button v-if="searchQuery" @click="searchQuery = ''" class="clear-btn">×</button>
        </div>
        <button 
          v-if="searchQuery || selectedType" 
          @click="clearFilters" 
          class="btn btn-secondary btn-sm"
        >
          清除筛选
        </button>
      </div>
      
      <div class="filters">
        <h3>服务类型</h3>
        <div class="filter-buttons">
          <button 
            class="filter-btn" 
            :class="{ active: !selectedType }"
            @click="selectedType = null"
          >
            全部
          </button>
          <button 
            v-for="type in serviceStore.serviceTypes" 
            :key="type.id"
            class="filter-btn"
            :class="{ active: selectedType === type.id }"
            @click="selectedType = type.id"
          >
            {{ type.name }}
          </button>
        </div>
      </div>

      <div class="services-grid" v-if="!serviceStore.loading">
        <div v-for="service in filteredServices" :key="service.id" class="service-card">
          <div class="service-header">
            <h3>{{ service.name }}</h3>
            <span class="service-type">{{ service.serviceType?.name }}</span>
          </div>
          <p class="service-description">{{ service.description }}</p>
          <div class="service-footer">
            <div class="price">¥{{ service.price }}</div>
            <button @click="goToServiceDetail(service.id)" class="btn btn-primary">
              查看详情
            </button>
          </div>
        </div>
        <div v-if="filteredServices.length === 0" class="no-services">
          暂无服务
        </div>
      </div>
      <div v-else class="loading">
        加载中...
      </div>
    </div>
  </div>
</template>

<style scoped>
.services {
  min-height: 100vh;
  padding: 2rem 0;
  background-color: #f8f9fa;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem;
}

.services h1 {
  text-align: center;
  margin-bottom: 2rem;
  color: #333;
  font-size: 2rem;
}

.create-service-section {
  text-align: center;
  margin-bottom: 2rem;
}

.card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.05);
  padding: 1.5rem;
  margin-bottom: 2rem;
}

.create-form h3 {
  margin-top: 0;
  color: #333;
  margin-bottom: 1.5rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #666;
  font-weight: 500;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  font-family: inherit;
  box-sizing: border-box;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-group textarea {
  resize: vertical;
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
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

.btn-secondary {
  background-color: #6c757d;
  color: white;
}

.btn-secondary:hover {
  background-color: #5a6268;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(108, 117, 125, 0.3);
}

.search-bar {
  display: flex;
  gap: 1rem;
  margin-bottom: 2rem;
}

.search-input-wrapper {
  flex: 1;
  position: relative;
  max-width: 500px;
}

.search-input {
  width: 100%;
  padding: 0.75rem 2.5rem 0.75rem 1rem;
  border: 1px solid #ddd;
  border-radius: 25px;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.search-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.clear-btn {
  position: absolute;
  right: 1rem;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  font-size: 1.2rem;
  cursor: pointer;
  color: #999;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.clear-btn:hover {
  color: #666;
}

.filters {
  background-color: white;
  padding: 1.5rem;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  margin-bottom: 2rem;
}

.filters h3 {
  margin-bottom: 1rem;
  color: #333;
  font-size: 1.1rem;
}

.filter-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.filter-btn {
  padding: 0.5rem 1rem;
  border: 1px solid #ddd;
  border-radius: 20px;
  background-color: white;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.9rem;
}

.filter-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

.filter-btn.active {
  background-color: #667eea;
  color: white;
  border-color: #667eea;
}

.services-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 1.5rem;
}

.service-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  padding: 1.5rem;
  transition: all 0.3s ease;
}

.service-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
}

.service-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.service-header h3 {
  margin: 0;
  color: #333;
  font-size: 1.2rem;
}

.service-type {
  background-color: #e7e9ff;
  color: #667eea;
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: 500;
}

.service-description {
  margin-bottom: 1.5rem;
  color: #666;
  line-height: 1.5;
  font-size: 0.95rem;
}

.service-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price {
  font-size: 1.2rem;
  font-weight: bold;
  color: #667eea;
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

.no-services {
  grid-column: 1 / -1;
  text-align: center;
  padding: 4rem;
  color: #666;
  font-size: 1.1rem;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.loading {
  text-align: center;
  padding: 4rem;
  color: #666;
  font-size: 1.1rem;
}

@media (max-width: 768px) {
  .services h1 {
    font-size: 1.5rem;
  }
  
  .services-grid {
    grid-template-columns: 1fr;
  }
  
  .service-card {
    padding: 1.25rem;
  }
  
  .filter-buttons {
    justify-content: center;
  }
}
</style>
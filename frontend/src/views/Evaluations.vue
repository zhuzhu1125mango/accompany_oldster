<script setup>
import { onMounted, ref, computed } from 'vue'
import { useEvaluationStore } from '../store/evaluation'
import { useUserStore } from '../store/user'
import { useOrderStore } from '../store/order'
import { useMessageStore } from '../store/message'

const evaluationStore = useEvaluationStore()
const userStore = useUserStore()
const orderStore = useOrderStore()
const messageStore = useMessageStore()

const showForm = ref(false)
const newEvaluation = ref({
  orderId: null,
  rating: 5,
  comment: ''
})
const selectedOrder = ref(null)
const uploadedImages = ref([])

const filterRating = ref('all')
const sortBy = ref('newest')

const eligibleOrders = computed(() => {
  const orders = Array.isArray(orderStore.orders) ? orderStore.orders : []
  return orders.filter(order => {
    return order.status === 4 && !order.hasEvaluation
  })
})

const filteredEvaluations = computed(() => {
  let evaluations = [...evaluationStore.evaluations]
  
  if (filterRating.value !== 'all') {
    evaluations = evaluations.filter(e => e.rating === parseInt(filterRating.value))
  }
  
  if (sortBy.value === 'newest') {
    evaluations.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
  } else if (sortBy.value === 'highest') {
    evaluations.sort((a, b) => b.rating - a.rating)
  } else if (sortBy.value === 'lowest') {
    evaluations.sort((a, b) => a.rating - b.rating)
  }
  
  return evaluations
})

const averageRating = computed(() => {
  if (evaluationStore.evaluations.length === 0) return 0
  const total = evaluationStore.evaluations.reduce((sum, e) => sum + e.rating, 0)
  return (total / evaluationStore.evaluations.length).toFixed(1)
})

onMounted(async () => {
  await evaluationStore.fetchEvaluations()
  await orderStore.fetchOrders()
})

const getRatingStars = (rating) => {
  return Array(5).fill(0).map((_, index) => index < rating)
}

const toggleForm = () => {
  showForm.value = !showForm.value
  if (!showForm.value) {
    newEvaluation.value = {
      orderId: null,
      rating: 5,
      comment: ''
    }
    selectedOrder.value = null
    uploadedImages.value = []
  }
}

const setRating = (rating) => {
  newEvaluation.value.rating = rating
}

const selectOrder = (order) => {
  selectedOrder.value = order
  newEvaluation.value.orderId = order.id
}

const handleImageUpload = (event) => {
  const files = Array.from(event.target.files)
  files.forEach(file => {
    if (file.size > 5 * 1024 * 1024) {
      messageStore.error('图片大小不能超过5MB')
      return
    }
    const reader = new FileReader()
    reader.onload = (e) => {
      uploadedImages.value.push(e.target.result)
    }
    reader.readAsDataURL(file)
  })
}

const removeImage = (index) => {
  uploadedImages.value.splice(index, 1)
}

const submitEvaluation = async () => {
  if (!newEvaluation.value.orderId) {
    messageStore.error('请选择要评价的订单')
    return
  }
  if (!newEvaluation.value.comment.trim()) {
    messageStore.error('请输入评价内容')
    return
  }
  
  try {
    const formData = new FormData()
    formData.append('orderId', newEvaluation.value.orderId)
    formData.append('rating', newEvaluation.value.rating)
    formData.append('comment', newEvaluation.value.comment)
    
    uploadedImages.value.forEach((image, index) => {
      const blob = dataURLtoBlob(image)
      formData.append('images', blob, `image_${index}.jpg`)
    })
    
    await evaluationStore.createEvaluationWithImages(formData)
    messageStore.success('评价成功')
    toggleForm()
  } catch (error) {
    messageStore.error('评价失败，请稍后重试')
  }
}

const dataURLtoBlob = (dataURL) => {
  const arr = dataURL.split(',')
  const mime = arr[0].match(/:(.*?);/)[1]
  const bstr = atob(arr[1])
  let n = bstr.length
  const u8arr = new Uint8Array(n)
  while (n--) {
    u8arr[n] = bstr.charCodeAt(n)
  }
  return new Blob([u8arr], { type: mime })
}

const ratingOptions = [
  { value: 'all', label: '全部' },
  { value: '5', label: '★★★★★' },
  { value: '4', label: '★★★★☆' },
  { value: '3', label: '★★★☆☆' },
  { value: '2', label: '★★☆☆☆' },
  { value: '1', label: '★☆☆☆☆' }
]

const sortOptions = [
  { value: 'newest', label: '最新' },
  { value: 'highest', label: '最高评分' },
  { value: 'lowest', label: '最低评分' }
]
</script>

<template>
  <div class="evaluations">
    <div class="container">
      <h1>服务评价</h1>
      
      <div class="stats-section">
        <div class="stat-item">
          <div class="stat-value">{{ evaluationStore.evaluations.length }}</div>
          <div class="stat-label">总评价数</div>
        </div>
        <div class="stat-item stat-item-highlight">
          <div class="stat-value">
            <span class="rating-value">{{ averageRating }}</span>
            <span class="rating-stars">
              <span 
                v-for="(isFilled, index) in getRatingStars(Math.round(parseFloat(averageRating)))" 
                :key="index"
                class="star"
                :class="{ filled: isFilled }"
              >★</span>
            </span>
          </div>
          <div class="stat-label">平均评分</div>
        </div>
      </div>
      
      <div v-if="userStore.isLoggedIn && eligibleOrders.length > 0" class="create-evaluation-section">
        <button @click="toggleForm" class="btn btn-primary">
          {{ showForm ? '取消' : '+ 撰写评价' }}
        </button>
      </div>
      
      <div v-if="showForm" class="evaluation-form card">
        <h3>撰写评价</h3>
        
        <div class="form-group">
          <label>选择订单：</label>
          <div class="order-selector">
            <div 
              v-for="order in eligibleOrders" 
              :key="order.id"
              :class="['order-option', { selected: selectedOrder?.id === order.id }]"
              @click="selectOrder(order)"
            >
              <span>{{ order.service?.name }}</span>
              <span class="order-no">{{ order.orderNo }}</span>
            </div>
          </div>
        </div>
        
        <div class="form-group">
          <label>评分：</label>
          <div class="rating-selector">
            <span 
              v-for="i in 5" 
              :key="i"
              :class="['star', { filled: i <= newEvaluation.rating }]"
              @click="setRating(i)"
            >★</span>
          </div>
        </div>
        
        <div class="form-group">
          <label>评价内容：</label>
          <textarea 
            v-model="newEvaluation.comment" 
            placeholder="请分享您的服务体验..."
            rows="4"
          ></textarea>
        </div>
        
        <div class="form-group">
          <label>上传图片：</label>
          <div class="image-upload-section">
            <label class="image-upload-btn" for="imageUpload">
              <span class="upload-icon">📷</span>
              <span>选择图片</span>
            </label>
            <input type="file" id="imageUpload" multiple accept="image/*" @change="handleImageUpload" hidden>
            <span class="upload-hint">支持JPG、PNG格式，最多5张，每张不超过5MB</span>
          </div>
          
          <div v-if="uploadedImages.length > 0" class="uploaded-images">
            <div 
              v-for="(image, index) in uploadedImages" 
              :key="index"
              class="uploaded-image-item"
            >
              <img :src="image" :alt="`上传图片 ${index + 1}`" />
              <button class="remove-image-btn" @click="removeImage(index)">×</button>
            </div>
          </div>
        </div>
        
        <div class="form-actions">
          <button @click="submitEvaluation" class="btn btn-success">提交评价</button>
          <button @click="toggleForm" class="btn btn-secondary">取消</button>
        </div>
      </div>
      
      <div class="filter-section">
        <div class="filter-group">
          <label>筛选：</label>
          <select v-model="filterRating" class="filter-select">
            <option v-for="option in ratingOptions" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </div>
        <div class="filter-group">
          <label>排序：</label>
          <select v-model="sortBy" class="filter-select">
            <option v-for="option in sortOptions" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </div>
      </div>
      
      <div class="evaluations-list" v-if="!evaluationStore.loading">
        <div v-for="evaluation in filteredEvaluations" :key="evaluation.id" class="evaluation-card">
          <div class="evaluation-header">
            <div class="user-info">
              <h3>{{ evaluation.user?.username || '匿名用户' }}</h3>
              <span class="evaluation-date">{{ new Date(evaluation.createdAt).toLocaleDateString('zh-CN') }}</span>
            </div>
            <div class="rating">
              <span 
                v-for="(isFilled, index) in getRatingStars(evaluation.rating)" 
                :key="index"
                class="star"
                :class="{ filled: isFilled }"
              >★</span>
            </div>
          </div>
          
          <div class="evaluation-content">
            <h4>{{ evaluation.order?.service?.name || '未知服务' }}</h4>
            <p class="comment">{{ evaluation.comment }}</p>
            <div v-if="evaluation.images && evaluation.images.length > 0" class="evaluation-images">
              <img 
                v-for="(image, index) in evaluation.images" 
                :key="index"
                :src="image"
                :alt="`评价图片 ${index + 1}`"
                class="evaluation-image"
              >
            </div>
          </div>
        </div>
        <div v-if="filteredEvaluations.length === 0" class="no-evaluations">
          <div class="no-evaluations-icon">⭐</div>
          <p>暂无评价</p>
        </div>
      </div>
      <div v-else class="loading">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.evaluations {
  min-height: 100vh;
  padding: 2rem 0;
  background-color: #f5f7fa;
}

.container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 1rem;
}

.evaluations h1 {
  text-align: center;
  margin-bottom: 2rem;
  color: #2c3e50;
  font-size: 2rem;
}

.stats-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 1rem;
  margin-bottom: 2rem;
}

.stat-item {
  background-color: white;
  border-radius: 12px;
  padding: 1.5rem;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.stat-item-highlight {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-value {
  font-size: 2.25rem;
  font-weight: bold;
  margin-bottom: 0.5rem;
}

.stat-value.rating-value {
  font-size: 1.75rem;
}

.rating-stars {
  display: inline-flex;
  margin-left: 0.5rem;
}

.rating-stars .star {
  font-size: 1.2rem;
  color: rgba(255, 255, 255, 0.5);
}

.rating-stars .star.filled {
  color: #ffc107;
}

.stat-label {
  font-size: 0.9rem;
  opacity: 0.8;
}

.stat-item-highlight .stat-label {
  color: rgba(255, 255, 255, 0.8);
}

.create-evaluation-section {
  text-align: center;
  margin-bottom: 2rem;
}

.card {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 1.75rem;
  margin-bottom: 2rem;
}

.evaluation-form h3 {
  margin-top: 0;
  color: #2c3e50;
  font-size: 1.35rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #525f7f;
  font-weight: 500;
}

.order-selector {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.order-option {
  padding: 1rem;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.order-option:hover {
  border-color: #667eea;
  background-color: rgba(102, 126, 234, 0.05);
}

.order-option.selected {
  border-color: #667eea;
  background-color: rgba(102, 126, 234, 0.1);
}

.order-no {
  color: #8898aa;
  font-size: 0.85rem;
}

.rating-selector {
  display: flex;
  gap: 0.5rem;
}

.rating-selector .star {
  font-size: 2.25rem;
  color: #e2e8f0;
  cursor: pointer;
  transition: color 0.3s ease;
}

.rating-selector .star:hover,
.rating-selector .star.filled {
  color: #ffc107;
}

.form-group textarea {
  width: 100%;
  padding: 0.875rem;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  font-size: 1rem;
  font-family: inherit;
  resize: vertical;
  box-sizing: border-box;
  transition: all 0.3s ease;
}

.form-group textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.image-upload-section {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.image-upload-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.25rem;
  background-color: #f8f9fa;
  border: 2px dashed #cbd5e0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #525f7f;
  font-weight: 500;
}

.image-upload-btn:hover {
  border-color: #667eea;
  background-color: rgba(102, 126, 234, 0.05);
}

.upload-icon {
  font-size: 1.25rem;
}

.upload-hint {
  color: #a0aec0;
  font-size: 0.875rem;
}

.uploaded-images {
  display: flex;
  gap: 0.75rem;
  margin-top: 1rem;
  flex-wrap: wrap;
}

.uploaded-image-item {
  position: relative;
  width: 100px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
}

.uploaded-image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-image-btn {
  position: absolute;
  top: 5px;
  right: 5px;
  width: 24px;
  height: 24px;
  background-color: rgba(0, 0, 0, 0.6);
  border: none;
  border-radius: 50%;
  color: white;
  font-size: 1rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.remove-image-btn:hover {
  background-color: #c62828;
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 8px;
  font-size: 0.95rem;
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
}

.filter-section {
  display: flex;
  gap: 1.5rem;
  margin-bottom: 1.5rem;
  padding: 1rem 1.5rem;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.filter-group label {
  color: #525f7f;
  font-weight: 500;
}

.filter-select {
  padding: 0.5rem 1rem;
  border: 2px solid #e2e8f0;
  border-radius: 6px;
  font-size: 0.9rem;
  color: #2c3e50;
  cursor: pointer;
  transition: all 0.3s ease;
}

.filter-select:focus {
  outline: none;
  border-color: #667eea;
}

.evaluations-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.evaluation-card {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 1.5rem;
  transition: all 0.3s ease;
}

.evaluation-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
}

.evaluation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #f0f2f5;
}

.user-info h3 {
  margin: 0 0 0.25rem 0;
  color: #2c3e50;
  font-size: 1.1rem;
}

.evaluation-date {
  color: #8898aa;
  font-size: 0.85rem;
}

.rating {
  display: flex;
  gap: 0.25rem;
}

.star {
  font-size: 1.25rem;
  color: #e2e8f0;
  transition: color 0.3s ease;
}

.star.filled {
  color: #ffc107;
}

.evaluation-content h4 {
  margin: 0 0 1rem 0;
  color: #667eea;
  font-size: 1rem;
}

.comment {
  margin: 0 0 1.5rem 0;
  color: #2c3e50;
  line-height: 1.6;
}

.evaluation-images {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.evaluation-image {
  width: 110px;
  height: 110px;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: transform 0.3s ease;
}

.evaluation-image:hover {
  transform: scale(1.05);
}

.no-evaluations {
  text-align: center;
  padding: 4rem;
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  color: #8898aa;
}

.no-evaluations-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.no-evaluations p {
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

@media (max-width: 768px) {
  .evaluations h1 {
    font-size: 1.5rem;
  }
  
  .stats-section {
    grid-template-columns: 1fr;
  }
  
  .card {
    padding: 1.25rem;
  }
  
  .evaluation-card {
    padding: 1.25rem;
  }
  
  .evaluation-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .filter-section {
    flex-direction: column;
    gap: 1rem;
  }
  
  .filter-group {
    width: 100%;
  }
  
  .filter-select {
    flex: 1;
  }
  
  .image-upload-section {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .evaluation-images {
    justify-content: center;
  }
  
  .evaluation-image {
    width: 80px;
    height: 80px;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .btn {
    width: 100%;
  }
}
</style>
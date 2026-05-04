<script setup>
import { onMounted, ref, computed } from 'vue'
import { useEvaluationStore } from '../store/evaluation'
import { useUserStore } from '../store/user'
import { useOrderStore } from '../store/order'

const evaluationStore = useEvaluationStore()
const userStore = useUserStore()
const orderStore = useOrderStore()

const showForm = ref(false)
const newEvaluation = ref({
  orderId: null,
  rating: 5,
  comment: ''
})
const selectedOrder = ref(null)

const eligibleOrders = computed(() => {
  return orderStore.orders.filter(order => {
    return order.status === 4 && !order.hasEvaluation
  })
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
  }
}

const setRating = (rating) => {
  newEvaluation.value.rating = rating
}

const selectOrder = (order) => {
  selectedOrder.value = order
  newEvaluation.value.orderId = order.id
}

const submitEvaluation = async () => {
  if (!newEvaluation.value.orderId) {
    alert('请选择要评价的订单')
    return
  }
  if (!newEvaluation.value.comment.trim()) {
    alert('请输入评价内容')
    return
  }
  
  try {
    await evaluationStore.createEvaluation(newEvaluation.value)
    alert('评价成功')
    toggleForm()
  } catch (error) {
    alert('评价失败，请稍后重试')
  }
}
</script>

<template>
  <div class="evaluations">
    <div class="container">
      <h1>服务评价</h1>
      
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
            >
              ★
            </span>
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
        
        <div class="form-actions">
          <button @click="submitEvaluation" class="btn btn-success">提交评价</button>
          <button @click="toggleForm" class="btn btn-secondary">取消</button>
        </div>
      </div>
      
      <div class="evaluations-list" v-if="!evaluationStore.loading">
        <div v-for="evaluation in evaluationStore.evaluations" :key="evaluation.id" class="evaluation-card">
          <div class="evaluation-header">
            <div class="user-info">
              <h3>{{ evaluation.user?.username }}</h3>
              <span class="evaluation-date">{{ new Date(evaluation.createdAt).toLocaleString() }}</span>
            </div>
            <div class="rating">
              <span 
                v-for="(isFilled, index) in getRatingStars(evaluation.rating)" 
                :key="index"
                class="star"
                :class="{ filled: isFilled }"
              >
                ★
              </span>
            </div>
          </div>
          
          <div class="evaluation-content">
            <h4>{{ evaluation.order?.service?.name }}</h4>
            <p class="comment">{{ evaluation.comment }}</p>
            <div v-if="evaluation.images" class="evaluation-images">
              <img 
                v-for="(image, index) in evaluation.images" 
                :key="index"
                :src="image"
                :alt="`Evaluation image ${index + 1}`"
                class="evaluation-image"
              >
            </div>
          </div>
        </div>
        <div v-if="evaluationStore.evaluations.length === 0" class="no-evaluations">
          暂无评价
        </div>
      </div>
      <div v-else class="loading">
        加载中...
      </div>
    </div>
  </div>
</template>

<style scoped>
.evaluations {
  min-height: 100vh;
  padding: 2rem 0;
  background-color: #f8f9fa;
}

.container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 1rem;
}

.evaluations h1 {
  text-align: center;
  margin-bottom: 2rem;
  color: #333;
  font-size: 2rem;
}

.create-evaluation-section {
  text-align: center;
  margin-bottom: 2rem;
}

.card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  padding: 1.5rem;
  margin-bottom: 2rem;
}

.evaluation-form h3 {
  margin-top: 0;
  color: #333;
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

.order-selector {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.order-option {
  padding: 1rem;
  border: 2px solid #eee;
  border-radius: 4px;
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
  color: #999;
  font-size: 0.85rem;
}

.rating-selector {
  display: flex;
  gap: 0.5rem;
}

.rating-selector .star {
  font-size: 2rem;
  color: #ddd;
  cursor: pointer;
  transition: color 0.3s ease;
}

.rating-selector .star:hover,
.rating-selector .star.filled {
  color: #ffc107;
}

.form-group textarea {
  width: 100%;
  padding: 1rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  font-family: inherit;
  resize: vertical;
  box-sizing: border-box;
}

.form-group textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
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

.evaluations-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.evaluation-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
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
  border-bottom: 1px solid #eee;
}

.user-info h3 {
  margin: 0 0 0.25rem 0;
  color: #333;
  font-size: 1.1rem;
}

.evaluation-date {
  color: #999;
  font-size: 0.8rem;
}

.rating {
  display: flex;
  gap: 0.25rem;
}

.star {
  font-size: 1.2rem;
  color: #ddd;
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
  color: #333;
  line-height: 1.6;
}

.evaluation-images {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.evaluation-image {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 4px;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

.no-evaluations {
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
  .evaluations h1 {
    font-size: 1.5rem;
  }
  
  .evaluation-card {
    padding: 1.25rem;
  }
  
  .evaluation-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .evaluation-images {
    justify-content: center;
  }
  
  .evaluation-image {
    width: 80px;
    height: 80px;
  }
}
</style>
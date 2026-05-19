<template>
  <div class="feedback">
    <div class="container">
      <div class="feedback-header">
        <h1>我的反馈</h1>
        <button class="btn btn-primary" @click="showCreateForm = true">
          提交反馈
        </button>
      </div>

      <!-- 创建反馈表单 -->
      <div v-if="showCreateForm" class="create-feedback-form card">
        <h2>提交新反馈</h2>
        <form @submit.prevent="createFeedback">
          <div class="form-group">
            <label for="feedbackType">反馈类型</label>
            <select id="feedbackType" v-model="newFeedback.type" required>
              <option value="">请选择类型</option>
              <option value="功能建议">功能建议</option>
              <option value="Bug反馈">Bug反馈</option>
              <option value="服务投诉">服务投诉</option>
              <option value="其他">其他</option>
            </select>
          </div>
          <div class="form-group">
            <label for="feedbackContent">反馈内容</label>
            <textarea
              id="feedbackContent"
              v-model="newFeedback.content"
              rows="5"
              required
              placeholder="请详细描述您的反馈"
            ></textarea>
          </div>
          <div class="form-actions">
            <button type="button" class="btn btn-secondary" @click="showCreateForm = false">
              取消
            </button>
            <button type="submit" class="btn btn-primary" :disabled="loading">
              {{ loading ? '提交中...' : '提交反馈' }}
            </button>
          </div>
        </form>
      </div>

      <!-- 反馈列表 -->
      <div class="feedback-list">
        <div v-if="isLoading" class="loading-state">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>
        <div v-else-if="feedbacks.length === 0" class="empty-state">
          <p>暂无反馈记录</p>
        </div>
        <div v-else>
          <div v-for="feedback in feedbacks" :key="feedback.id" class="feedback-item card">
            <div class="feedback-header">
              <div class="feedback-type">{{ feedback.type }}</div>
              <div class="feedback-status" :class="'status-' + feedback.status">
                {{ getStatusText(feedback.status) }}
              </div>
            </div>
            <div class="feedback-content">
              <p>{{ feedback.content }}</p>
            </div>
            <div v-if="feedback.reply" class="feedback-reply">
              <div class="reply-title">管理员回复:</div>
              <p>{{ feedback.reply }}</p>
            </div>
            <div class="feedback-footer">
              <span class="feedback-time">
                {{ formatDate(feedback.createdAt) }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../store/user'
import { useMessageStore } from '../store/message'
import api from '../utils/api'

const userStore = useUserStore()
const messageStore = useMessageStore()

const feedbacks = ref([])
const showCreateForm = ref(false)
const loading = ref(false)
const isLoading = ref(false)
const newFeedback = ref({
  type: '',
  content: ''
})

const fetchFeedbacks = async () => {
  isLoading.value = true
  try {
    const response = await api.get('/feedbacks/my')
    const result = response.data
    if (Array.isArray(result)) {
      feedbacks.value = result
    } else if (result && Array.isArray(result.data)) {
      feedbacks.value = result.data
    } else {
      feedbacks.value = []
    }
  } catch (error) {
    messageStore.error('获取反馈列表失败')
    feedbacks.value = []
  } finally {
    isLoading.value = false
  }
}

const createFeedback = async () => {
  if (!newFeedback.value.type || !newFeedback.value.content) {
    messageStore.warning('请填写完整的反馈信息')
    return
  }

  loading.value = true
  try {
    await api.post('/feedbacks', newFeedback.value)
    messageStore.success('反馈提交成功')
    showCreateForm.value = false
    newFeedback.value = { type: '', content: '' }
    await fetchFeedbacks()
  } catch (error) {
    messageStore.error('提交反馈失败')
  } finally {
    loading.value = false
  }
}

const getStatusText = (status) => {
  const statusMap = {
    0: '待处理',
    1: '处理中',
    2: '已处理'
  }
  return statusMap[status] || '未知'
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  fetchFeedbacks()
})
</script>

<style scoped>
.feedback {
  padding: 2rem 0;
  min-height: 100vh;
  background-color: var(--background-color);
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 1rem;
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.feedback-header h1 {
  color: var(--text-primary);
  font-size: 1.75rem;
}

.create-feedback-form {
  margin-bottom: 2rem;
}

.create-feedback-form h2 {
  color: var(--text-primary);
  margin-bottom: 1.5rem;
  font-size: 1.25rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: var(--text-secondary);
  font-weight: 500;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius-md);
  font-size: 1rem;
  transition: all var(--transition-fast);
  background-color: var(--card-background);
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(124, 131, 253, 0.1);
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: var(--border-radius-md);
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.btn-primary {
  background-color: var(--primary-color);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background-color: var(--primary-dark);
  transform: translateY(-1px);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background-color: var(--border-color);
  color: var(--text-primary);
}

.btn-secondary:hover {
  background-color: #d1d5db;
}

.feedback-list {
  margin-top: 2rem;
}

.loading-state {
  text-align: center;
  padding: 3rem;
  color: var(--text-secondary);
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid var(--border-color);
  border-top-color: var(--primary-color);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.empty-state {
  text-align: center;
  padding: 3rem;
  color: var(--text-secondary);
}

.feedback-item {
  margin-bottom: 1rem;
}

.feedback-item .feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.feedback-type {
  font-weight: 600;
  color: var(--primary-color);
}

.feedback-status {
  padding: 0.25rem 0.75rem;
  border-radius: 9999px;
  font-size: 0.875rem;
  font-weight: 500;
}

.feedback-status.status-0 {
  background-color: #fef3c7;
  color: #92400e;
}

.feedback-status.status-1 {
  background-color: #dbeafe;
  color: #1e40af;
}

.feedback-status.status-2 {
  background-color: #d1fae5;
  color: #065f46;
}

.feedback-content {
  margin-bottom: 1rem;
  color: var(--text-primary);
  line-height: 1.6;
}

.feedback-reply {
  background-color: rgba(124, 131, 253, 0.05);
  padding: 1rem;
  border-radius: var(--border-radius-md);
  margin-bottom: 1rem;
  border-left: 3px solid var(--primary-color);
}

.reply-title {
  font-weight: 600;
  color: var(--primary-color);
  margin-bottom: 0.5rem;
}

.feedback-footer {
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.feedback-time {
  color: var(--text-secondary);
  font-size: 0.875rem;
}
</style>

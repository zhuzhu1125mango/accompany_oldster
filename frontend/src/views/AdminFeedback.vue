<template>
  <div class="admin-feedback">
    <div class="container">
      <div class="admin-feedback-header">
        <h1>反馈管理</h1>
        <div class="filter-buttons">
          <button
            class="btn"
            :class="{ 'btn-primary': currentFilter === null, 'btn-secondary': currentFilter !== null }"
            @click="currentFilter = null"
          >
            全部
          </button>
          <button
            class="btn"
            :class="{ 'btn-primary': currentFilter === 0, 'btn-secondary': currentFilter !== 0 }"
            @click="currentFilter = 0"
          >
            待处理
          </button>
          <button
            class="btn"
            :class="{ 'btn-primary': currentFilter === 1, 'btn-secondary': currentFilter !== 1 }"
            @click="currentFilter = 1"
          >
            处理中
          </button>
          <button
            class="btn"
            :class="{ 'btn-primary': currentFilter === 2, 'btn-secondary': currentFilter !== 2 }"
            @click="currentFilter = 2"
          >
            已处理
          </button>
        </div>
      </div>

      <!-- 反馈列表 -->
      <div class="feedback-list">
        <div v-if="isLoading" class="loading-state">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>
        <div v-else-if="filteredFeedbacks.length === 0" class="empty-state">
          <p>暂无反馈记录</p>
        </div>
        <div v-else>
          <div v-for="feedback in filteredFeedbacks" :key="feedback.id" class="feedback-item card">
            <div class="feedback-header">
              <div class="feedback-user">
                <span class="user-name">{{ feedback.user?.username || '未知用户' }}</span>
                <span class="feedback-type">{{ feedback.type }}</span>
              </div>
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
            <div class="feedback-actions" v-if="feedback.status !== 2">
              <div class="reply-form">
                <textarea
                  v-model="feedbackReply[feedback.id]"
                  rows="3"
                  placeholder="输入回复内容..."
                ></textarea>
                <button
                  class="btn btn-primary"
                  @click="replyFeedback(feedback.id)"
                  :disabled="!feedbackReply[feedback.id]?.trim()"
                >
                  回复
                </button>
              </div>
              <div class="status-actions">
                <button
                  class="btn btn-secondary"
                  @click="updateFeedbackStatus(feedback.id, 1)"
                  v-if="feedback.status === 0"
                >
                  标记处理中
                </button>
                <button
                  class="btn btn-danger"
                  @click="deleteFeedback(feedback.id)"
                >
                  删除
                </button>
              </div>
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
import { ref, computed, onMounted } from 'vue'
import { useMessageStore } from '../store/message'
import api from '../utils/api'

const messageStore = useMessageStore()

const feedbacks = ref([])
const currentFilter = ref(null)
const feedbackReply = ref({})
const isLoading = ref(false)

const filteredFeedbacks = computed(() => {
  if (currentFilter.value === null) {
    return feedbacks.value
  }
  return feedbacks.value.filter(f => f.status === currentFilter.value)
})

const fetchFeedbacks = async () => {
  isLoading.value = true
  try {
    const response = await api.get('/feedbacks')
    feedbacks.value = Array.isArray(response.data) ? response.data : []
  } catch (error) {
    messageStore.error('获取反馈列表失败')
    feedbacks.value = []
  } finally {
    isLoading.value = false
  }
}

const replyFeedback = async (id) => {
  const reply = feedbackReply.value[id]?.trim()
  if (!reply) {
    messageStore.warning('请输入回复内容')
    return
  }

  try {
    await api.put(`/feedbacks/${id}/reply`, { reply })
    messageStore.success('回复成功')
    feedbackReply.value[id] = ''
    await fetchFeedbacks()
  } catch (error) {
    messageStore.error('回复失败')
  }
}

const updateFeedbackStatus = async (id, status) => {
  try {
    await api.put(`/feedbacks/${id}`, { status })
    messageStore.success('状态更新成功')
    await fetchFeedbacks()
  } catch (error) {
    messageStore.error('状态更新失败')
  }
}

const deleteFeedback = async (id) => {
  if (!confirm('确定要删除这条反馈吗？')) {
    return
  }

  try {
    await api.delete(`/feedbacks/${id}`)
    messageStore.success('删除成功')
    await fetchFeedbacks()
  } catch (error) {
    messageStore.error('删除失败')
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
.admin-feedback {
  padding: 2rem 0;
  min-height: 100vh;
  background-color: var(--background-color);
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 1rem;
}

.admin-feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.admin-feedback-header h1 {
  color: var(--text-primary);
  font-size: 1.75rem;
}

.filter-buttons {
  display: flex;
  gap: 0.5rem;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: var(--border-radius-md);
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.btn-primary {
  background-color: var(--primary-color);
  color: white;
}

.btn-primary:hover {
  background-color: var(--primary-dark);
}

.btn-secondary {
  background-color: var(--border-color);
  color: var(--text-primary);
}

.btn-secondary:hover {
  background-color: #d1d5db;
}

.btn-danger {
  background-color: #ef4444;
  color: white;
}

.btn-danger:hover {
  background-color: #dc2626;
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
  margin-bottom: 1.5rem;
}

.feedback-item .feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.feedback-user {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.user-name {
  font-weight: 600;
  color: var(--text-primary);
}

.feedback-type {
  color: var(--primary-color);
  font-size: 0.875rem;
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

.feedback-actions {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.reply-form {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
}

.reply-form textarea {
  flex: 1;
  padding: 0.75rem;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius-md);
  font-size: 1rem;
  transition: all var(--transition-fast);
  background-color: var(--card-background);
}

.reply-form textarea:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(124, 131, 253, 0.1);
}

.status-actions {
  display: flex;
  gap: 0.5rem;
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

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../utils/api'
import { useMessageStore } from '../../store/message'

const emit = defineEmits(['refresh'])

const messageStore = useMessageStore()

const feedbacks = ref([])
const loading = ref(false)

const showFeedbackReplyModal = ref(false)
const editingFeedback = ref(null)
const feedbackReply = ref('')

const getFeedbackStatusLabel = (status) => {
  const statusMap = { 0: '待处理', 1: '处理中', 2: '已处理' }
  return statusMap[status] || '未知'
}

const getFeedbackStatusClass = (status) => {
  const classMap = { 0: 'status-pending', 1: 'status-processing', 2: 'status-completed' }
  return classMap[status] || ''
}

const fetchFeedbacks = async () => {
  try {
    const response = await api.get('/system-admin/feedbacks')
    feedbacks.value = response.data
  } catch (error) {
    messageStore.error('获取反馈列表失败')
  }
}

const loadData = async () => {
  loading.value = true
  try {
    await fetchFeedbacks()
  } finally {
    loading.value = false
  }
}

const openFeedbackReplyModal = (feedback) => {
  editingFeedback.value = feedback
  feedbackReply.value = feedback.reply || ''
  showFeedbackReplyModal.value = true
}

const closeFeedbackReplyModal = () => {
  showFeedbackReplyModal.value = false
  editingFeedback.value = null
  feedbackReply.value = ''
}

const saveFeedbackReply = async () => {
  try {
    await api.put(`/system-admin/feedbacks/${editingFeedback.value.id}/status`, { status: '2' })
    messageStore.success('反馈处理完成')
    closeFeedbackReplyModal()
    await fetchFeedbacks()
    emit('refresh')
  } catch (error) {
    messageStore.error('更新反馈状态失败')
  }
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  return dateString
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="feedback-management">
    <div class="section-header">
      <h2>💬 反馈管理</h2>
      <button class="btn btn-primary" @click="loadData">刷新</button>
    </div>
    
    <div v-if="loading" class="loading-container">
      <div class="loading"></div>
      <p>加载中...</p>
    </div>
    
    <div v-else class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>用户</th>
            <th>类型</th>
            <th>内容</th>
            <th>状态</th>
            <th>回复</th>
            <th>时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="feedback in feedbacks" :key="feedback.id">
            <td>{{ feedback.id }}</td>
            <td>{{ feedback.user?.name || '-' }}</td>
            <td>{{ feedback.type }}</td>
            <td class="content-cell">{{ feedback.content }}</td>
            <td>
              <span :class="['status-badge', getFeedbackStatusClass(feedback.status)]">
                {{ getFeedbackStatusLabel(feedback.status) }}
              </span>
            </td>
            <td class="content-cell">{{ feedback.reply || '-' }}</td>
            <td>{{ formatDate(feedback.createdAt) }}</td>
            <td class="action-cell">
              <button @click="openFeedbackReplyModal(feedback)" class="btn btn-sm btn-primary">处理</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showFeedbackReplyModal" class="modal-overlay" @click.self="closeFeedbackReplyModal">
      <div class="modal">
        <div class="modal-header">
          <h3>处理反馈</h3>
          <button @click="closeFeedbackReplyModal" class="modal-close">×</button>
        </div>
        <div class="modal-body">
          <div class="feedback-info">
            <p><strong>用户：</strong>{{ editingFeedback?.user?.name }}</p>
            <p><strong>类型：</strong>{{ editingFeedback?.type }}</p>
            <p><strong>内容：</strong></p>
            <div class="feedback-content">{{ editingFeedback?.content }}</div>
          </div>
          <div class="form-group">
            <label>回复内容</label>
            <textarea v-model="feedbackReply" class="form-control" rows="3"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeFeedbackReplyModal" class="btn btn-secondary">取消</button>
          <button @click="saveFeedbackReply" class="btn btn-primary">标记为已处理</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.feedback-management {
  width: 100%;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.section-header h2 {
  margin: 0;
  font-size: 1.25rem;
  color: #1f2937;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 8px;
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.btn-secondary {
  background: #e5e7eb;
  color: #374151;
}

.btn-secondary:hover {
  background: #d1d5db;
}

.btn-sm {
  padding: 0.35rem 0.75rem;
  font-size: 0.85rem;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 0;
  gap: 1rem;
}

.loading {
  width: 40px;
  height: 40px;
  border: 3px solid #e2e8f0;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.table-container {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.data-table th,
.data-table td {
  padding: 0.75rem 1rem;
  text-align: left;
  border-bottom: 1px solid #e5e7eb;
}

.data-table th {
  background: #f8fafc;
  font-weight: 600;
  color: #374151;
  font-size: 0.85rem;
}

.data-table tbody tr:hover {
  background: #f9fafb;
}

.content-cell {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.status-pending { background: #fef3c7; color: #d97706; }
.status-processing { background: #dbeafe; color: #2563eb; }
.status-completed { background: #dcfce7; color: #16a34a; }

.action-cell {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 500px;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.25rem;
  border-bottom: 1px solid #e5e7eb;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.125rem;
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #6b7280;
}

.modal-body {
  padding: 1.25rem;
}

.feedback-info {
  margin-bottom: 1rem;
  padding: 1rem;
  background: #f8fafc;
  border-radius: 8px;
}

.feedback-content {
  margin-top: 0.5rem;
  padding: 0.75rem;
  background: white;
  border-radius: 6px;
  border: 1px solid #e5e7eb;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #374151;
}

.form-control {
  width: 100%;
  padding: 0.5rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 0.9rem;
}

.form-control:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.2);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  padding: 1rem 1.25rem;
  border-top: 1px solid #e5e7eb;
}
</style>
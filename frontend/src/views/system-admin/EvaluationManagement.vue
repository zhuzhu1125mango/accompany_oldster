<script setup>
import { ref, onMounted } from 'vue'
import api from '../../utils/api'
import { useMessageStore } from '../../store/message'

const emit = defineEmits(['refresh'])

const messageStore = useMessageStore()

const evaluations = ref([])
const loading = ref(false)

const fetchEvaluations = async () => {
  try {
    const response = await api.get('/system-admin/evaluations')
    evaluations.value = response.data
  } catch (error) {
    messageStore.error('获取评价列表失败')
  }
}

const loadData = async () => {
  loading.value = true
  try {
    await fetchEvaluations()
  } finally {
    loading.value = false
  }
}

const getRatingStars = (rating) => {
  return '⭐'.repeat(rating || 0)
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
  <div class="evaluation-management">
    <div class="section-header">
      <h2>⭐ 评价管理</h2>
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
            <th>订单</th>
            <th>评分</th>
            <th>标签</th>
            <th>评价内容</th>
            <th>时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="evaluation in evaluations" :key="evaluation.id">
            <td>{{ evaluation.id }}</td>
            <td>{{ evaluation.user?.name || '-' }}</td>
            <td>{{ evaluation.order?.orderNo }}</td>
            <td>{{ getRatingStars(evaluation.rating) }} ({{ evaluation.rating }}分)</td>
            <td>{{ evaluation.tags || '-' }}</td>
            <td class="content-cell">{{ evaluation.comment || '-' }}</td>
            <td>{{ formatDate(evaluation.createdAt) }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<style scoped>
.evaluation-management {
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
  max-width: 250px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
<script setup>
import { ref, onMounted } from 'vue'
import api from '../../utils/api'
import { useMessageStore } from '../../store/message'

const emit = defineEmits(['refresh'])

const messageStore = useMessageStore()

const loginLogs = ref([])
const loading = ref(false)

const fetchLoginLogs = async () => {
  try {
    const response = await api.get('/system-admin/login-logs')
    loginLogs.value = response.data
  } catch (error) {
    messageStore.error('获取登录日志失败')
  }
}

const loadData = async () => {
  loading.value = true
  try {
    await fetchLoginLogs()
  } finally {
    loading.value = false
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
  <div class="login-logs">
    <div class="section-header">
      <h2>📝 登录日志</h2>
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
            <th>用户名</th>
            <th>用户</th>
            <th>IP地址</th>
            <th>登录时间</th>
            <th>状态</th>
            <th>错误信息</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="log in loginLogs" :key="log.id">
            <td>{{ log.id }}</td>
            <td>{{ log.username }}</td>
            <td>{{ log.user?.name || '-' }}</td>
            <td>{{ log.ipAddress || '-' }}</td>
            <td>{{ formatDate(log.loginTime) }}</td>
            <td>
              <span :class="['status-badge', log.success ? 'status-active' : 'status-error']">
                {{ log.success ? '成功' : '失败' }}
              </span>
            </td>
            <td class="content-cell">{{ log.errorMessage || '-' }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<style scoped>
.login-logs {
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

.status-active { background: #dcfce7; color: #16a34a; }
.status-error { background: #fee2e2; color: #dc2626; }
</style>
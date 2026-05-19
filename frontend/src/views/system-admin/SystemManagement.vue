<script setup>
import { ref, onMounted } from 'vue'
import api from '../../utils/api'
import { useMessageStore } from '../../store/message'

const emit = defineEmits(['refresh'])

const messageStore = useMessageStore()

const systemHealth = ref(null)
const systemInfo = ref(null)
const loading = ref(false)

const fetchSystemHealth = async () => {
  try {
    const response = await api.get('/system-admin/system/health')
    systemHealth.value = response.data
  } catch (error) {
    messageStore.error('获取系统健康状态失败')
  }
}

const fetchSystemInfo = async () => {
  try {
    const response = await api.get('/system-admin/system/info')
    systemInfo.value = response.data
  } catch (error) {
    messageStore.error('获取系统信息失败')
  }
}

const loadData = async () => {
  loading.value = true
  try {
    await Promise.all([fetchSystemHealth(), fetchSystemInfo()])
  } finally {
    loading.value = false
  }
}

const formatMemory = (bytes) => {
  if (!bytes) return '0 MB'
  const mb = bytes / (1024 * 1024)
  return mb.toFixed(2) + ' MB'
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="system-management">
    <div class="section-header">
      <h2>⚙️ 系统管理</h2>
    </div>
    
    <div v-if="loading" class="loading-container">
      <div class="loading"></div>
      <p>加载中...</p>
    </div>
    
    <div v-else class="system-grid">
      <div class="system-card">
        <h3>🖥️ 系统健康状态</h3>
        <div class="health-status" v-if="systemHealth">
          <div class="health-item">
            <span class="health-label">总体状态</span>
            <span :class="['health-value', systemHealth.status === 'UP' ? 'text-success' : 'text-error']">
              {{ systemHealth.status }}
            </span>
          </div>
          <div class="health-item">
            <span class="health-label">检测时间</span>
            <span class="health-value">{{ systemHealth.timestamp }}</span>
          </div>
          <div class="health-item" v-if="systemHealth.components?.database">
            <span class="health-label">数据库状态</span>
            <span :class="['health-value', systemHealth.components.database.status === 'UP' ? 'text-success' : 'text-error']">
              {{ systemHealth.components.database.status }}
            </span>
          </div>
          <div class="health-item" v-if="systemHealth.components?.memory">
            <span class="health-label">内存使用</span>
            <span class="health-value">
              {{ formatMemory(systemHealth.components.memory.usedMemory) }} /
              {{ formatMemory(systemHealth.components.memory.totalMemory) }}
            </span>
          </div>
        </div>
      </div>
      
      <div class="system-card">
        <h3>ℹ️ 系统信息</h3>
        <div class="info-list" v-if="systemInfo">
          <div class="info-item">
            <span class="info-label">系统名称</span>
            <span class="info-value">{{ systemInfo.applicationName }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">版本号</span>
            <span class="info-value">{{ systemInfo.version }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">系统描述</span>
            <span class="info-value">{{ systemInfo.description }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">Java版本</span>
            <span class="info-value">{{ systemInfo.runtime?.javaVersion }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">操作系统</span>
            <span class="info-value">{{ systemInfo.runtime?.osName }} {{ systemInfo.runtime?.osArch }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.system-management {
  width: 100%;
}

.section-header {
  margin-bottom: 1.5rem;
}

.section-header h2 {
  margin: 0;
  font-size: 1.25rem;
  color: #1f2937;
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

.system-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 1.5rem;
}

.system-card {
  background: #f8fafc;
  padding: 1.5rem;
  border-radius: 12px;
}

.system-card h3 {
  margin: 0 0 1.25rem 0;
  font-size: 1.125rem;
  color: #374151;
}

.health-status {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.health-item {
  display: flex;
  justify-content: space-between;
  padding: 0.75rem;
  background: white;
  border-radius: 8px;
}

.health-label {
  color: #6b7280;
  font-size: 0.9rem;
}

.health-value {
  font-weight: 600;
  font-size: 0.9rem;
}

.text-success { color: #10b981; }
.text-error { color: #ef4444; }

.info-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 0.75rem;
  background: white;
  border-radius: 8px;
}

.info-label {
  color: #6b7280;
  font-size: 0.9rem;
}

.info-value {
  font-weight: 500;
  font-size: 0.9rem;
  color: #374151;
}
</style>
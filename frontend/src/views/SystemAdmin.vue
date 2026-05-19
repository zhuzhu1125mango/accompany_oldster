<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useUserStore } from '../store/user'
import { useMessageStore } from '../store/message'
import { defineAsyncComponent } from 'vue'

const DashboardPanel = defineAsyncComponent(() => import('./system-admin/DashboardPanel.vue'))
const UserManagement = defineAsyncComponent(() => import('./system-admin/UserManagement.vue'))
const ServiceManagement = defineAsyncComponent(() => import('./system-admin/ServiceManagement.vue'))
const OrderManagement = defineAsyncComponent(() => import('./system-admin/OrderManagement.vue'))
const FeedbackManagement = defineAsyncComponent(() => import('./system-admin/FeedbackManagement.vue'))
const EvaluationManagement = defineAsyncComponent(() => import('./system-admin/EvaluationManagement.vue'))
const LoginLogs = defineAsyncComponent(() => import('./system-admin/LoginLogs.vue'))
const SystemManagement = defineAsyncComponent(() => import('./system-admin/SystemManagement.vue'))

const userStore = useUserStore()
const messageStore = useMessageStore()

const activeMainTab = ref('dashboard')
const activeSubTab = ref('service-types')

const mainTabs = [
  { key: 'dashboard', label: '仪表盘', icon: '📊' },
  { key: 'users', label: '用户管理', icon: '👥' },
  { key: 'service-manage', label: '服务管理', icon: '🏥' },
  { key: 'orders', label: '订单管理', icon: '📋' },
  { key: 'feedbacks', label: '反馈管理', icon: '💬' },
  { key: 'evaluations', label: '评价管理', icon: '⭐' },
  { key: 'logs', label: '登录日志', icon: '📝' },
  { key: 'system', label: '系统管理', icon: '⚙️' }
]

const subTabs = computed(() => {
  if (activeMainTab.value === 'service-manage') {
    return [
      { key: 'service-types', label: '服务类型' },
      { key: 'services', label: '服务项目' }
    ]
  }
  return []
})

let pollInterval = null

const loadData = async () => {
  messageStore.info('数据刷新中...')
}

onMounted(() => {
  loadData()
  pollInterval = setInterval(loadData, 10000)
})

onUnmounted(() => {
  if (pollInterval) {
    clearInterval(pollInterval)
  }
})

watch(activeMainTab, (newVal) => {
  if (newVal === 'service-manage') {
    activeSubTab.value = 'service-types'
  }
})
</script>

<template>
  <div class="system-admin">
    <div class="container">
      <div class="admin-header">
        <div class="header-title">
          <h1>🛡️ 系统管理中心</h1>
          <span class="admin-badge">系统管理员</span>
        </div>
        <div class="header-info">
          <span>欢迎，{{ userStore.userInfo?.name || userStore.userInfo?.username }}</span>
        </div>
      </div>

      <div class="admin-layout">
        <aside class="sidebar">
          <nav class="main-nav">
            <button
              v-for="tab in mainTabs"
              :key="tab.key"
              :class="['nav-item', { active: activeMainTab === tab.key }]"
              @click="activeMainTab = tab.key"
            >
              <span class="nav-icon">{{ tab.icon }}</span>
              <span class="nav-label">{{ tab.label }}</span>
            </button>
          </nav>
        </aside>

        <main class="content">
          <div v-if="activeMainTab === 'service-manage'" class="sub-tabs">
            <button
              v-for="tab in subTabs"
              :key="tab.key"
              :class="['sub-tab', { active: activeSubTab === tab.key }]"
              @click="activeSubTab = tab.key"
            >
              {{ tab.label }}
            </button>
          </div>

          <div class="content-area">
            <DashboardPanel v-if="activeMainTab === 'dashboard'" />
            <UserManagement v-else-if="activeMainTab === 'users'" />
            <ServiceManagement 
              v-else-if="activeMainTab === 'service-manage'" 
              :active-sub-tab="activeSubTab"
            />
            <OrderManagement v-else-if="activeMainTab === 'orders'" />
            <FeedbackManagement v-else-if="activeMainTab === 'feedbacks'" />
            <EvaluationManagement v-else-if="activeMainTab === 'evaluations'" />
            <LoginLogs v-else-if="activeMainTab === 'logs'" />
            <SystemManagement v-else-if="activeMainTab === 'system'" />
          </div>
        </main>
      </div>
    </div>
  </div>
</template>

<style scoped>
.system-admin {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 1.5rem 0;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 1rem;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 1.5rem 2rem;
  border-radius: 16px;
  margin-bottom: 1.5rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.header-title {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.header-title h1 {
  margin: 0;
  font-size: 1.75rem;
  color: #2d3748;
}

.admin-badge {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  padding: 0.35rem 1rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
}

.header-info {
  color: #718096;
  font-size: 0.95rem;
}

.admin-layout {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 1.5rem;
}

.sidebar {
  background: white;
  border-radius: 16px;
  padding: 1rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  height: fit-content;
  position: sticky;
  top: 1.5rem;
}

.main-nav {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.875rem 1rem;
  border: none;
  background: transparent;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  text-align: left;
  font-size: 0.95rem;
  color: #4a5568;
}

.nav-item:hover {
  background: #f7fafc;
  color: #667eea;
}

.nav-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-weight: 600;
}

.nav-icon {
  font-size: 1.25rem;
}

.content {
  background: white;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.sub-tabs {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #e2e8f0;
}

.sub-tab {
  padding: 0.5rem 1.25rem;
  border: none;
  background: #f7fafc;
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.9rem;
  color: #4a5568;
  transition: all 0.2s;
}

.sub-tab:hover {
  background: #edf2f7;
}

.sub-tab.active {
  background: #667eea;
  color: white;
  font-weight: 600;
}

.content-area {
  min-height: 400px;
}

@media (max-width: 768px) {
  .admin-layout {
    grid-template-columns: 1fr;
  }
  
  .sidebar {
    position: static;
  }
  
  .main-nav {
    flex-direction: row;
    flex-wrap: wrap;
  }
  
  .nav-item {
    padding: 0.5rem 0.75rem;
    font-size: 0.85rem;
  }
  
  .nav-label {
    display: none;
  }
  
  .admin-header {
    flex-direction: column;
    gap: 1rem;
  }
}
</style>
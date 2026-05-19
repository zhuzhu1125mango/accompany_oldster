<template>
  <div class="notifications">
    <div class="container">
      <div class="notifications-header">
        <h1>我的通知</h1>
        <button class="btn btn-secondary btn-sm" @click="markAllAsRead" v-if="unreadCount > 0">
          全部标为已读
        </button>
      </div>

      <div class="notifications-stats">
        <div class="stat-card">
          <div class="stat-number">{{ notifications.length }}</div>
          <div class="stat-label">总通知</div>
        </div>
        <div class="stat-card stat-card-unread">
          <div class="stat-number">{{ unreadCount }}</div>
          <div class="stat-label">未读</div>
        </div>
      </div>

      <div class="notifications-list">
        <div v-if="notifications.length === 0" class="empty-state">
          <div class="empty-icon">📭</div>
          <p>暂无通知</p>
        </div>
        <div v-else>
          <div 
            v-for="notification in notifications" 
            :key="notification.id" 
            class="notification-item card"
            :class="{ 'unread': !notification.isRead }"
          >
            <div class="notification-icon">
              <span v-if="notification.type === 'order'">📦</span>
              <span v-else-if="notification.type === 'service'">🛠️</span>
              <span v-else-if="notification.type === 'system'">⚙️</span>
              <span v-else>📢</span>
            </div>
            <div class="notification-content">
              <div class="notification-title">{{ notification.title }}</div>
              <div class="notification-message">{{ notification.message }}</div>
              <div class="notification-time">{{ formatDate(notification.createdAt) }}</div>
            </div>
            <div class="notification-actions">
              <button 
                v-if="!notification.isRead" 
                class="btn btn-primary btn-sm" 
                @click="markAsRead(notification.id)"
              >
                标为已读
              </button>
              <button class="btn btn-secondary btn-sm" @click="deleteNotification(notification.id)">
                删除
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '../store/user'
import { useMessageStore } from '../store/message'
import api from '../utils/api'

const userStore = useUserStore()
const messageStore = useMessageStore()

const notifications = ref([])
const loading = ref(false)

const unreadCount = computed(() => {
  const list = Array.isArray(notifications.value) ? notifications.value : []
  return list.filter(n => !n.isRead).length
})

const fetchNotifications = async () => {
  loading.value = true
  try {
    const response = await api.get('/notifications')
    notifications.value = Array.isArray(response.data) ? response.data : []
  } catch (error) {
    console.error('获取通知列表失败:', error)
    messageStore.error('获取通知列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const markAsRead = async (id) => {
  try {
    await api.put(`/notifications/${id}/read`)
    const notification = notifications.value.find(n => n.id === id)
    if (notification) {
      notification.isRead = true
    }
    messageStore.success('已标为已读')
  } catch (error) {
    messageStore.error('操作失败')
  }
}

const markAllAsRead = async () => {
  try {
    await api.put('/notifications/read-all')
    notifications.value.forEach(n => {
      n.isRead = true
    })
    messageStore.success('全部已标为已读')
  } catch (error) {
    messageStore.error('操作失败')
  }
}

const deleteNotification = async (id) => {
  if (!confirm('确定要删除这条通知吗？')) return
  try {
    await api.delete(`/notifications/${id}`)
    notifications.value = Array.isArray(notifications.value) ? notifications.value.filter(n => n.id !== id) : []
    messageStore.success('删除成功')
  } catch (error) {
    messageStore.error('删除失败')
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  if (diff < 60000) {
    return '刚刚'
  }
  if (diff < 3600000) {
    const minutes = Math.floor(diff / 60000)
    return `${minutes}分钟前`
  }
  if (diff < 86400000) {
    const hours = Math.floor(diff / 3600000)
    return `${hours}小时前`
  }
  return date.toLocaleString('zh-CN')
}

let pollInterval = null

onMounted(() => {
  fetchNotifications()
  pollInterval = setInterval(fetchNotifications, 30000) // 30秒刷新一次，避免频繁请求
})

onUnmounted(() => {
  if (pollInterval) {
    clearInterval(pollInterval)
  }
})
</script>

<style scoped>
.notifications {
  min-height: 100vh;
  padding: 2rem 0;
  background-color: var(--background-color);
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 1rem;
}

.notifications-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.notifications-header h1 {
  color: var(--text-primary);
  font-size: 1.75rem;
  margin: 0;
}

.notifications-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 1rem;
  margin-bottom: 2rem;
}

.stat-card {
  background: white;
  border-radius: var(--border-radius-md);
  padding: 1.5rem;
  text-align: center;
  box-shadow: var(--shadow-sm);
}

.stat-card-unread {
  border-left: 4px solid var(--primary-color);
}

.stat-number {
  font-size: 2.5rem;
  font-weight: 700;
  color: var(--primary-color);
  margin-bottom: 0.5rem;
}

.stat-label {
  color: var(--text-secondary);
  font-size: 0.875rem;
}

.notifications-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  color: var(--text-secondary);
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
}

.notification-item {
  display: flex;
  gap: 1rem;
  padding: 1.25rem;
  transition: all var(--transition-fast);
}

.notification-item.unread {
  background: linear-gradient(135deg, rgba(124, 131, 253, 0.05), white);
  border-left: 4px solid var(--primary-color);
}

.notification-icon {
  font-size: 2rem;
  flex-shrink: 0;
}

.notification-content {
  flex: 1;
}

.notification-title {
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 0.25rem;
}

.notification-message {
  color: var(--text-secondary);
  font-size: 0.9rem;
  line-height: 1.5;
  margin-bottom: 0.5rem;
}

.notification-time {
  color: var(--text-secondary);
  font-size: 0.8rem;
}

.notification-actions {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  flex-shrink: 0;
}

.btn-sm {
  padding: 0.375rem 0.75rem;
  font-size: 0.8rem;
}
</style>

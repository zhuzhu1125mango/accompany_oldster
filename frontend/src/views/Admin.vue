<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '../store/user'
import { useMessageStore } from '../store/message'
import api from '../utils/api'

const userStore = useUserStore()
const messageStore = useMessageStore()
const activeTab = ref('users')
const users = ref([])
const services = ref([])
const orders = ref([])
const loginLogs = ref([])
const roles = ref([])
const loading = ref(false)

const editingUser = ref(null)
const editingService = ref(null)
const showOrderStatusModal = ref(false)
const selectedOrder = ref(null)
const newOrderStatus = ref('')
const showRoleModal = ref(false)
const selectedUserForRole = ref(null)
const newUserRole = ref('')

const isSystemAdmin = computed(() => {
  return userStore.userInfo?.role === 'system_admin' || userStore.userInfo?.role === '系统管理员'
})

const tabs = computed(() => {
  const basicTabs = [
    { key: 'users', label: '用户管理' },
    { key: 'services', label: '服务管理' },
    { key: 'orders', label: '订单管理' }
  ]
  
  if (isSystemAdmin.value) {
    basicTabs.push({ key: 'logs', label: '登录日志' })
  }
  
  return basicTabs
})

const orderStatusOptions = [
  { value: '1', label: '待确认' },
  { value: '2', label: '待服务' },
  { value: '3', label: '服务中' },
  { value: '4', label: '已完成' },
  { value: '5', label: '已取消' }
]

const loadData = async () => {
  loading.value = true
  try {
    if (activeTab.value === 'users' || !users.value.length) {
      const usersResponse = await api.get('/admin/users')
      users.value = usersResponse.data
      if (roles.value.length === 0) {
        const rolesResponse = await api.get('/admin/roles')
        roles.value = rolesResponse.data
      }
    }
    if (activeTab.value === 'services' || !services.value.length) {
      const servicesResponse = await api.get('/admin/services')
      services.value = servicesResponse.data
    }
    if (activeTab.value === 'orders' || !orders.value.length) {
      const ordersResponse = await api.get('/admin/orders')
      orders.value = ordersResponse.data
    }
    if (activeTab.value === 'logs' && isSystemAdmin.value && !loginLogs.value.length) {
      const logsResponse = await api.get('/admin/login-logs')
      loginLogs.value = logsResponse.data
    }
  } catch (err) {
    messageStore.error('加载数据失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const reloadCurrentTab = async () => {
  try {
    switch (activeTab.value) {
      case 'users':
        const usersResponse = await api.get('/admin/users')
        users.value = usersResponse.data
        break
      case 'services':
        const servicesResponse = await api.get('/admin/services')
        services.value = servicesResponse.data
        break
      case 'orders':
        const ordersResponse = await api.get('/admin/orders')
        orders.value = ordersResponse.data
        break
      case 'logs':
        if (isSystemAdmin.value) {
          const logsResponse = await api.get('/admin/login-logs')
          loginLogs.value = logsResponse.data
        }
        break
    }
  } catch (err) {
    messageStore.error('刷新数据失败')
  }
}

onMounted(() => {
  loadData()
})

const getRoleLabel = (user) => {
  if (user.roles && user.roles.length > 0) {
    return user.roles[0].name
  }
  return '未知角色'
}

const getOrderStatusLabel = (statusId) => {
  const statusMap = {
    1: '待确认',
    2: '待服务',
    3: '服务中',
    4: '已完成',
    5: '已取消'
  }
  return statusMap[statusId] || '未知状态'
}

const getUserStatusLabel = (status) => {
  return status === 1 ? '正常' : '禁用'
}

const getServiceStatusLabel = (status) => {
  return status === 1 ? '可用' : '不可用'
}

const startEditUser = (user) => {
  editingUser.value = { ...user }
}

const saveUser = async () => {
  if (!editingUser.value) return
  try {
    await api.put(`/admin/users/${editingUser.value.id}`, editingUser.value)
    const index = users.value.findIndex(u => u.id === editingUser.value.id)
    if (index !== -1) {
      users.value[index] = { ...editingUser.value }
    }
    editingUser.value = null
    messageStore.success('用户信息更新成功')
  } catch (err) {
    messageStore.error('更新用户信息失败')
  }
}

const cancelEditUser = () => {
  editingUser.value = null
}

const deleteUser = async (userId) => {
  if (!confirm('确定要删除该用户吗？')) return
  try {
    await api.delete(`/admin/users/${userId}`)
    users.value = users.value.filter(u => u.id !== userId)
    messageStore.success('用户删除成功')
  } catch (err) {
    messageStore.error('删除用户失败')
  }
}

const updateUserStatus = async (userId, status) => {
  try {
    await api.put(`/admin/users/${userId}/status`, { status })
    const user = users.value.find(u => u.id === userId)
    if (user) {
      user.status = status
    }
    messageStore.success('用户状态更新成功')
  } catch (err) {
    messageStore.error('更新用户状态失败')
  }
}

const openRoleModal = (user) => {
  selectedUserForRole.value = user
  const userRole = user.roles && user.roles.length > 0 ? user.roles[0].id : ''
  newUserRole.value = String(userRole)
  showRoleModal.value = true
}

const closeRoleModal = () => {
  showRoleModal.value = false
  selectedUserForRole.value = null
  newUserRole.value = ''
}

const updateUserRole = async () => {
  if (!selectedUserForRole.value || !newUserRole.value) return
  try {
    await api.put(`/admin/users/${selectedUserForRole.value.id}/role`, { roleId: parseInt(newUserRole.value) })
    const user = users.value.find(u => u.id === selectedUserForRole.value.id)
    if (user && user.roles && user.roles.length > 0) {
      user.roles[0].id = parseInt(newUserRole.value)
      user.roles[0].name = roles.value.find(r => r.id === parseInt(newUserRole.value))?.name || ''
    }
    closeRoleModal()
    messageStore.success('用户角色更新成功')
  } catch (err) {
    messageStore.error('更新用户角色失败')
  }
}

const startEditService = (service) => {
  editingService.value = { ...service }
}

const saveService = async () => {
  if (!editingService.value) return
  try {
    await api.put(`/admin/services/${editingService.value.id}`, editingService.value)
    const index = services.value.findIndex(s => s.id === editingService.value.id)
    if (index !== -1) {
      services.value[index] = { ...editingService.value }
    }
    editingService.value = null
    messageStore.success('服务信息更新成功')
  } catch (err) {
    messageStore.error('更新服务信息失败')
  }
}

const cancelEditService = () => {
  editingService.value = null
}

const deleteService = async (serviceId) => {
  if (!confirm('确定要删除该服务吗？')) return
  try {
    await api.delete(`/admin/services/${serviceId}`)
    services.value = services.value.filter(s => s.id !== serviceId)
    messageStore.success('服务删除成功')
  } catch (err) {
    messageStore.error('删除服务失败')
  }
}

const updateServiceStatus = async (serviceId, status) => {
  try {
    await api.put(`/admin/services/${serviceId}/status`, { status })
    const service = services.value.find(s => s.id === serviceId)
    if (service) {
      service.status = status
    }
    messageStore.success('服务状态更新成功')
  } catch (err) {
    messageStore.error('更新服务状态失败')
  }
}

const openOrderStatusModal = (order) => {
  selectedOrder.value = order
  newOrderStatus.value = String(order.status || order.orderStatus?.id || '1')
  showOrderStatusModal.value = true
}

const closeOrderStatusModal = () => {
  showOrderStatusModal.value = false
  selectedOrder.value = null
  newOrderStatus.value = ''
}

const updateOrderStatus = async () => {
  if (!selectedOrder.value) return
  try {
    await api.put(`/admin/orders/${selectedOrder.value.id}/status`, { statusId: parseInt(newOrderStatus.value) })
    selectedOrder.value.status = parseInt(newOrderStatus.value)
    if (selectedOrder.value.orderStatus) {
      selectedOrder.value.orderStatus.id = parseInt(newOrderStatus.value)
    }
    closeOrderStatusModal()
    messageStore.success('订单状态更新成功')
  } catch (err) {
    messageStore.error('更新订单状态失败')
  }
}

const cancelOrder = async (orderId) => {
  if (!confirm('确定要取消该订单吗？')) return
  try {
    await api.put(`/orders/${orderId}/cancel`, '管理员取消')
    const order = orders.value.find(o => o.id === orderId)
    if (order) {
      order.status = 5
      if (order.orderStatus) {
        order.orderStatus.id = 5
      }
    }
    messageStore.success('订单已取消')
  } catch (err) {
    messageStore.error('取消订单失败')
  }
}
</script>

<template>
  <div class="admin">
    <div class="container">
      <h1 class="page-title">
        管理中心
        <span v-if="isSystemAdmin" class="system-admin-badge">系统管理员</span>
      </h1>
      
      <!-- 快捷操作 -->
      <div class="quick-actions">
        <a href="/admin/feedback" class="quick-action-card">
          <div class="quick-action-icon">📝</div>
          <div class="quick-action-title">反馈管理</div>
          <div class="quick-action-desc">查看和处理用户反馈</div>
        </a>
        <a href="/statistics" class="quick-action-card">
          <div class="quick-action-icon">📊</div>
          <div class="quick-action-title">数据统计</div>
          <div class="quick-action-desc">查看统计数据和报表</div>
        </a>
        <a href="/admin/service-types" class="quick-action-card">
          <div class="quick-action-icon">🛍️</div>
          <div class="quick-action-title">服务类型</div>
          <div class="quick-action-desc">管理服务类型分类</div>
        </a>
      </div>
      
      <div v-if="loading" class="loading-container">
        <div class="loading"></div>
        <p>加载中...</p>
      </div>
      
      <div v-else class="admin-dashboard">
        <div class="tabs-container">
          <div class="tabs">
            <button 
              v-for="tab in tabs" 
              :key="tab.key"
              :class="['tab', { active: activeTab === tab.key }]"
              @click="activeTab = tab.key"
            >
              {{ tab.label }}
            </button>
          </div>
          <button @click="reloadCurrentTab" class="btn btn-secondary btn-sm reload-btn">
            刷新
          </button>
        </div>
        
        <!-- 用户管理 -->
        <section v-if="activeTab === 'users'" class="admin-section">
          <h2 class="section-title">用户管理</h2>
          <div class="card">
            <table class="admin-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>用户名</th>
                  <th>邮箱</th>
                  <th>手机号</th>
                  <th>角色</th>
                  <th>状态</th>
                  <th v-if="isSystemAdmin">积分</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="user in users" :key="user.id">
                  <template v-if="editingUser?.id !== user.id">
                    <td>{{ user.id }}</td>
                    <td>{{ user.username }}</td>
                    <td>{{ user.email }}</td>
                    <td>{{ user.phone }}</td>
                    <td>{{ getRoleLabel(user) }}</td>
                    <td>
                      <span :class="['status-badge', user.status === 1 ? 'success' : 'failed']">
                        {{ getUserStatusLabel(user.status) }}
                      </span>
                    </td>
                    <td v-if="isSystemAdmin">{{ user.points || 0 }}</td>
                    <td>
                      <button @click="startEditUser(user)" class="btn btn-secondary btn-sm">编辑</button>
                      <button @click="openRoleModal(user)" class="btn btn-primary btn-sm">分配角色</button>
                      <button @click="updateUserStatus(user.id, user.status === 1 ? 0 : 1)" class="btn btn-sm" :class="user.status === 1 ? 'btn-warning' : 'btn-success'">
                        {{ user.status === 1 ? '禁用' : '启用' }}
                      </button>
                      <button @click="deleteUser(user.id)" class="btn btn-error btn-sm">删除</button>
                    </td>
                  </template>
                  <template v-else>
                    <td>{{ user.id }}</td>
                    <td><input v-model="editingUser.username" class="edit-input" /></td>
                    <td><input v-model="editingUser.email" class="edit-input" /></td>
                    <td><input v-model="editingUser.phone" class="edit-input" /></td>
                    <td>{{ getRoleLabel(user) }}</td>
                    <td>
                      <span :class="['status-badge', editingUser.status === 1 ? 'success' : 'failed']">
                        {{ getUserStatusLabel(editingUser.status) }}
                      </span>
                    </td>
                    <td v-if="isSystemAdmin">{{ editingUser.points || 0 }}</td>
                    <td>
                      <button @click="saveUser" class="btn btn-success btn-sm">保存</button>
                      <button @click="cancelEditUser" class="btn btn-secondary btn-sm">取消</button>
                    </td>
                  </template>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
        
        <!-- 服务管理 -->
        <section v-if="activeTab === 'services'" class="admin-section">
          <h2 class="section-title">服务管理</h2>
          <div class="card">
            <table class="admin-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>服务名称</th>
                  <th>服务类型</th>
                  <th>价格</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="service in services" :key="service.id">
                  <template v-if="editingService?.id !== service.id">
                    <td>{{ service.id }}</td>
                    <td>{{ service.name }}</td>
                    <td>{{ service.serviceType?.name }}</td>
                    <td>¥{{ service.price }}</td>
                    <td>
                      <span :class="['status-badge', service.status === 1 ? 'success' : 'failed']">
                        {{ getServiceStatusLabel(service.status) }}
                      </span>
                    </td>
                    <td>
                      <button @click="startEditService(service)" class="btn btn-secondary btn-sm">编辑</button>
                      <button @click="updateServiceStatus(service.id, service.status === 1 ? 0 : 1)" class="btn btn-sm" :class="service.status === 1 ? 'btn-warning' : 'btn-success'">
                        {{ service.status === 1 ? '禁用' : '启用' }}
                      </button>
                      <button @click="deleteService(service.id)" class="btn btn-error btn-sm">删除</button>
                    </td>
                  </template>
                  <template v-else>
                    <td>{{ service.id }}</td>
                    <td><input v-model="editingService.name" class="edit-input" /></td>
                    <td>{{ service.serviceType?.name }}</td>
                    <td><input v-model.number="editingService.price" type="number" class="edit-input" /></td>
                    <td>
                      <span :class="['status-badge', editingService.status === 1 ? 'success' : 'failed']">
                        {{ getServiceStatusLabel(editingService.status) }}
                      </span>
                    </td>
                    <td>
                      <button @click="saveService" class="btn btn-success btn-sm">保存</button>
                      <button @click="cancelEditService" class="btn btn-secondary btn-sm">取消</button>
                    </td>
                  </template>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
        
        <!-- 订单管理 -->
        <section v-if="activeTab === 'orders'" class="admin-section">
          <h2 class="section-title">订单管理</h2>
          <div class="card">
            <table class="admin-table">
              <thead>
                <tr>
                  <th>订单号</th>
                  <th>用户</th>
                  <th>服务</th>
                  <th>总价</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="order in orders" :key="order.id">
                  <td>{{ order.orderNo }}</td>
                  <td>{{ order.user?.username }}</td>
                  <td>{{ order.service?.name }}</td>
                  <td>¥{{ order.amount || order.totalAmount }}</td>
                  <td>{{ getOrderStatusLabel(order.status || order.orderStatus?.id) }}</td>
                  <td>
                    <button @click="openOrderStatusModal(order)" class="btn btn-secondary btn-sm">修改状态</button>
                    <button v-if="(order.status || order.orderStatus?.id) !== 4 && (order.status || order.orderStatus?.id) !== 5" @click="cancelOrder(order.id)" class="btn btn-error btn-sm">取消</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
        
        <!-- 登录日志 -->
        <section v-if="activeTab === 'logs' && isSystemAdmin" class="admin-section">
          <h2 class="section-title">登录日志</h2>
          <div class="card">
            <table class="admin-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>用户</th>
                  <th>IP地址</th>
                  <th>登录时间</th>
                  <th>状态</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="log in loginLogs" :key="log.id">
                  <td>{{ log.id }}</td>
                  <td>{{ log.user?.username }}</td>
                  <td>{{ log.ipAddress || '-' }}</td>
                  <td>{{ log.loginTime ? new Date(log.loginTime).toLocaleString() : '-' }}</td>
                  <td>
                    <span :class="['status-badge', log.success ? 'success' : 'failed']">
                      {{ log.success ? '成功' : '失败' }}
                    </span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </div>
    </div>

    <!-- 角色分配模态框 -->
    <div v-if="showRoleModal" class="modal-overlay" @click.self="closeRoleModal">
      <div class="modal">
        <div class="modal-header">
          <h3>分配角色</h3>
          <button @click="closeRoleModal" class="modal-close">×</button>
        </div>
        <div class="modal-body">
          <p>用户名：{{ selectedUserForRole?.username }}</p>
          <div class="form-group">
            <label>选择角色：</label>
            <select v-model="newUserRole" class="form-control">
              <option v-for="role in roles" :key="role.id" :value="String(role.id)">
                {{ role.name }}
              </option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeRoleModal" class="btn btn-secondary">取消</button>
          <button @click="updateUserRole" class="btn btn-primary">确认分配</button>
        </div>
      </div>
    </div>

    <!-- 订单状态更新模态框 -->
    <div v-if="showOrderStatusModal" class="modal-overlay" @click.self="closeOrderStatusModal">
      <div class="modal">
        <div class="modal-header">
          <h3>修改订单状态</h3>
          <button @click="closeOrderStatusModal" class="modal-close">×</button>
        </div>
        <div class="modal-body">
          <p>订单号：{{ selectedOrder?.orderNo }}</p>
          <div class="form-group">
            <label>选择状态：</label>
            <select v-model="newOrderStatus" class="form-control">
              <option v-for="option in orderStatusOptions" :key="option.value" :value="option.value">
                {{ option.label }}
              </option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeOrderStatusModal" class="btn btn-secondary">取消</button>
          <button @click="updateOrderStatus" class="btn btn-primary">确认修改</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.admin {
  min-height: 100vh;
  padding: var(--spacing-xl) 0;
}

.page-title {
  text-align: center;
  margin-bottom: var(--spacing-2xl);
  color: var(--text-primary);
  font-size: 2rem;
  font-weight: 600;
  position: relative;
  padding-bottom: var(--spacing-md);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-md);
}

.page-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 3px;
  background-color: var(--primary-color);
  border-radius: var(--border-radius-full);
}

.system-admin-badge {
  background: linear-gradient(135deg, #ff9800, #f57c00);
  color: white;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.875rem;
  font-weight: 600;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
  margin-bottom: 2rem;
}

.quick-action-card {
  background: white;
  border-radius: var(--border-radius-md);
  padding: 1.5rem;
  text-decoration: none;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-fast);
  border: 2px solid transparent;
}

.quick-action-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
  border-color: var(--primary-color);
}

.quick-action-icon {
  font-size: 2.5rem;
}

.quick-action-title {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 1.1rem;
}

.quick-action-desc {
  color: var(--text-secondary);
  font-size: 0.875rem;
  text-align: center;
}

.tabs-container {
  margin-bottom: var(--spacing-xl);
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}

.tabs {
  display: flex;
  gap: var(--spacing-sm);
  border-bottom: 2px solid var(--border-color);
  padding-bottom: -2px;
}

.tab {
  padding: var(--spacing-md) var(--spacing-lg);
  background: none;
  border: none;
  border-bottom: 2px solid transparent;
  color: var(--text-secondary);
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.tab:hover {
  color: var(--primary-color);
}

.tab.active {
  color: var(--primary-color);
  border-bottom-color: var(--primary-color);
  font-weight: 600;
}

.card {
  background-color: white;
  border-radius: var(--border-radius-md);
  box-shadow: var(--shadow-sm);
  padding: var(--spacing-lg);
}

.status-badge {
  padding: 0.25rem 0.75rem;
  border-radius: var(--border-radius-full);
  font-size: 0.875rem;
  font-weight: 500;
}

.status-badge.success {
  background-color: rgba(40, 167, 69, 0.1);
  color: #28a745;
}

.status-badge.failed {
  background-color: rgba(220, 53, 69, 0.1);
  color: #dc3545;
}

.admin-dashboard {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xl);
}

.admin-section {
  margin-bottom: var(--spacing-xl);
}

.section-title {
  margin-bottom: var(--spacing-lg);
  color: var(--text-primary);
  font-size: 1.5rem;
  font-weight: 600;
  position: relative;
  padding-left: var(--spacing-md);
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 24px;
  background-color: var(--primary-color);
  border-radius: var(--border-radius-full);
}

.admin-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.9rem;
}

.admin-table th,
.admin-table td {
  padding: var(--spacing-md);
  text-align: left;
  border-bottom: 1px solid var(--border-color);
}

.admin-table th {
  background-color: var(--background-color);
  font-weight: 600;
  color: var(--text-primary);
}

.admin-table tr:hover {
  background-color: rgba(124, 131, 253, 0.05);
}

.btn-sm {
  padding: 0.375rem 0.75rem;
  font-size: 0.8rem;
  margin-right: var(--spacing-sm);
}

.btn-error {
  background-color: var(--error-color);
  color: white;
}

.btn-error:hover {
  background-color: #e53e3e;
}

.loading-container {
  text-align: center;
  padding: var(--spacing-2xl);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-md);
}

.loading-container p {
  color: var(--text-secondary);
  margin: 0;
}

.success-message {
  background-color: rgba(40, 167, 69, 0.1);
  color: #28a745;
  padding: var(--spacing-md);
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-lg);
  font-size: 0.9rem;
  border-left: 4px solid #28a745;
}

.error-message {
  background-color: rgba(245, 101, 101, 0.1);
  color: var(--error-color);
  padding: var(--spacing-md);
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-lg);
  font-size: 0.9rem;
  border-left: 4px solid var(--error-color);
}

.reload-btn {
  margin-bottom: var(--spacing-sm);
}

.edit-input {
  width: 100%;
  padding: 0.375rem 0.5rem;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius-sm);
  font-size: 0.85rem;
}

.edit-input:focus {
  outline: none;
  border-color: var(--primary-color);
}

.btn-warning {
  background-color: #ffc107;
  color: #333;
}

.btn-warning:hover {
  background-color: #e0a800;
}

.btn-success {
  background-color: #28a745;
  color: white;
}

.btn-success:hover {
  background-color: #218838;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal {
  background-color: white;
  border-radius: var(--border-radius-md);
  width: 90%;
  max-width: 400px;
  box-shadow: var(--shadow-lg);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--border-color);
}

.modal-header h3 {
  margin: 0;
  color: var(--text-primary);
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: var(--text-secondary);
  line-height: 1;
}

.modal-close:hover {
  color: var(--text-primary);
}

.modal-body {
  padding: var(--spacing-lg);
}

.modal-body p {
  margin: 0 0 var(--spacing-md);
  color: var(--text-secondary);
}

.modal-body .form-group {
  margin-bottom: var(--spacing-md);
}

.modal-body .form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: var(--text-primary);
}

.modal-body .form-control {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius-sm);
  font-size: 1rem;
}

.modal-body .form-control:focus {
  outline: none;
  border-color: var(--primary-color);
}

.modal-footer {
  display: flex;
  gap: var(--spacing-md);
  padding: var(--spacing-lg);
  border-top: 1px solid var(--border-color);
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 1.75rem;
  }
  
  .section-title {
    font-size: 1.25rem;
  }
  
  .admin-table {
    font-size: 0.8rem;
  }
  
  .admin-table th,
  .admin-table td {
    padding: var(--spacing-sm);
  }
  
  .btn-sm {
    padding: 0.25rem 0.5rem;
    font-size: 0.7rem;
  }
}
</style>
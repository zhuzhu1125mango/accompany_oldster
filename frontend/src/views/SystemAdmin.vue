<script setup>
import { ref, onMounted, onUnmounted, computed, nextTick, watch } from 'vue'
import { useUserStore } from '../store/user'
import { useMessageStore } from '../store/message'
import * as echarts from 'echarts'
import api from '../utils/api'

const userStore = useUserStore()
const messageStore = useMessageStore()

const activeMainTab = ref('dashboard')
const activeSubTab = ref('users')
const loading = ref(false)

const dashboardStats = ref({
  totalUsers: 0,
  totalOrders: 0,
  totalRevenue: 0,
  avgRating: 0,
  pendingOrders: 0,
  inProgressOrders: 0,
  completedOrders: 0,
  pendingFeedbacks: 0,
  totalServices: 0,
  totalServiceTypes: 0,
  roleDistribution: {}
})

const users = ref([])
const roles = ref([])
const services = ref([])
const serviceTypes = ref([])
const orders = ref([])
const loginLogs = ref([])
const feedbacks = ref([])
const evaluations = ref([])
const systemHealth = ref(null)
const systemInfo = ref(null)

// 图表数据
const statisticsOverview = ref({})
const ordersByStatus = ref([])
const usersByRole = ref([])
const servicesByType = ref([])
const orderTrend = ref([])
const ratingsDistribution = ref([])

// 图表实例
let ordersChart = null
let usersChart = null
let servicesChart = null
let ratingsChart = null

const showUserModal = ref(false)
const editingUser = ref(null)
const showRoleModal = ref(false)
const selectedUserForRole = ref(null)
const newUserRole = ref('')
const showServiceTypeModal = ref(false)
const editingServiceType = ref(null)
const showServiceModal = ref(false)
const editingService = ref(null)
const showOrderStatusModal = ref(false)
const selectedOrder = ref(null)
const newOrderStatus = ref('')
const showFeedbackReplyModal = ref(false)
const editingFeedback = ref(null)
const feedbackReply = ref('')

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

const orderStatusOptions = [
  { value: '1', label: '待确认' },
  { value: '2', label: '待服务' },
  { value: '3', label: '服务中' },
  { value: '4', label: '已完成' },
  { value: '5', label: '已取消' }
]

const feedbackStatusOptions = [
  { value: '0', label: '待处理' },
  { value: '1', label: '处理中' },
  { value: '2', label: '已处理' }
]

const fetchDashboardStats = async () => {
  try {
    const response = await api.get('/system-admin/dashboard/stats')
    dashboardStats.value = response.data
  } catch (error) {
    messageStore.error('获取仪表盘数据失败')
  }
}

const fetchUsers = async () => {
  try {
    const response = await api.get('/system-admin/users')
    users.value = response.data
  } catch (error) {
    messageStore.error('获取用户列表失败')
  }
}

const fetchRoles = async () => {
  try {
    const response = await api.get('/system-admin/roles')
    roles.value = response.data
  } catch (error) {
    messageStore.error('获取角色列表失败')
  }
}

const fetchServiceTypes = async () => {
  try {
    const response = await api.get('/system-admin/service-types')
    serviceTypes.value = response.data
  } catch (error) {
    messageStore.error('获取服务类型列表失败')
  }
}

const fetchServices = async () => {
  try {
    const response = await api.get('/system-admin/services')
    services.value = response.data
  } catch (error) {
    messageStore.error('获取服务列表失败')
  }
}

const fetchOrders = async () => {
  try {
    const response = await api.get('/system-admin/orders')
    orders.value = response.data
  } catch (error) {
    messageStore.error('获取订单列表失败')
  }
}

const fetchLoginLogs = async () => {
  try {
    const response = await api.get('/system-admin/login-logs')
    loginLogs.value = response.data
  } catch (error) {
    messageStore.error('获取登录日志失败')
  }
}

const fetchFeedbacks = async () => {
  try {
    const response = await api.get('/system-admin/feedbacks')
    feedbacks.value = response.data
  } catch (error) {
    messageStore.error('获取反馈列表失败')
  }
}

const fetchEvaluations = async () => {
  try {
    const response = await api.get('/system-admin/evaluations')
    evaluations.value = response.data
  } catch (error) {
    messageStore.error('获取评价列表失败')
  }
}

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

// 统计数据API
const fetchStatisticsOverview = async () => {
  try {
    const response = await api.get('/statistics/overview')
    statisticsOverview.value = response.data
  } catch (error) {
    console.error('获取统计概览失败', error)
  }
}

const fetchOrdersByStatus = async () => {
  try {
    const response = await api.get('/statistics/orders/by-status')
    ordersByStatus.value = response.data
  } catch (error) {
    console.error('获取订单状态分布失败', error)
  }
}

const fetchUsersByRole = async () => {
  try {
    const response = await api.get('/statistics/users/by-role')
    usersByRole.value = response.data
  } catch (error) {
    console.error('获取用户角色分布失败', error)
  }
}

const fetchServicesByType = async () => {
  try {
    const response = await api.get('/statistics/services/types')
    servicesByType.value = response.data
  } catch (error) {
    console.error('获取服务类型分布失败', error)
  }
}

const fetchOrderTrend = async () => {
  try {
    const response = await api.get('/statistics/orders/trend')
    orderTrend.value = response.data
  } catch (error) {
    console.error('获取订单趋势失败', error)
  }
}

const fetchRatingsDistribution = async () => {
  try {
    const response = await api.get('/statistics/evaluations/ratings')
    ratingsDistribution.value = response.data
  } catch (error) {
    console.error('获取评分分布失败', error)
  }
}

// 初始化图表
const initCharts = async () => {
  await nextTick()
  
  const ordersChartDom = document.getElementById('ordersChart')
  const usersChartDom = document.getElementById('usersChart')
  const servicesChartDom = document.getElementById('servicesChart')
  const ratingsChartDom = document.getElementById('ratingsChart')
  
  if (ordersChartDom) {
    ordersChart = echarts.init(ordersChartDom)
    updateOrdersChart()
  }
  
  if (usersChartDom) {
    usersChart = echarts.init(usersChartDom)
    updateUsersChart()
  }
  
  if (servicesChartDom) {
    servicesChart = echarts.init(servicesChartDom)
    updateServicesChart()
  }
  
  if (ratingsChartDom) {
    ratingsChart = echarts.init(ratingsChartDom)
    updateRatingsChart()
  }
  
  window.addEventListener('resize', handleResize)
}

// 更新订单状态图表
const updateOrdersChart = () => {
  if (!ordersChart) return
  const data = ordersByStatus.value.map(item => ({
    name: item.name,
    value: item.count
  }))
  const option = {
    title: { text: '订单状态分布', left: 'center' },
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: data,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      color: ordersByStatus.value.map(item => item.color)
    }]
  }
  ordersChart.setOption(option)
}

// 更新用户角色图表
const updateUsersChart = () => {
  if (!usersChart) return
  const data = usersByRole.value.map(item => ({
    name: item.name,
    value: item.count
  }))
  const option = {
    title: { text: '用户角色分布', left: 'center' },
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: data,
      color: usersByRole.value.map(item => item.color)
    }]
  }
  usersChart.setOption(option)
}

// 更新服务类型图表
const updateServicesChart = () => {
  if (!servicesChart) return
  const option = {
    title: { text: '服务类型分布', left: 'center' },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: {
      type: 'category',
      data: servicesByType.value.map(item => item.name)
    },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: servicesByType.value.map(item => item.count),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#667eea' },
          { offset: 1, color: '#764ba2' }
        ])
      }
    }]
  }
  servicesChart.setOption(option)
}

// 更新评分分布图表
const updateRatingsChart = () => {
  if (!ratingsChart) return
  const ratings = ['1星', '2星', '3星', '4星', '5星']
  const counts = [0, 0, 0, 0, 0]
  ratingsDistribution.value.forEach(item => {
    if (item.rating >= 1 && item.rating <= 5) {
      counts[item.rating - 1] = item.count
    }
  })
  const option = {
    title: { text: '评分分布', left: 'center' },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ratings },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: counts,
      itemStyle: {
        color: ['#ff6b6b', '#ffa502', '#feca57', '#ff9ff3', '#1dd1a1']
      }
    }]
  }
  ratingsChart.setOption(option)
}

const handleResize = () => {
  ordersChart?.resize()
  usersChart?.resize()
  servicesChart?.resize()
  ratingsChart?.resize()
}

const loadData = async () => {
  loading.value = true
  try {
    switch (activeMainTab.value) {
      case 'dashboard':
        await Promise.all([
          fetchDashboardStats(),
          fetchOrdersByStatus(),
          fetchUsersByRole(),
          fetchServicesByType(),
          fetchRatingsDistribution()
        ])
        break
      case 'users':
        await Promise.all([fetchUsers(), fetchRoles()])
        break
      case 'service-manage':
        if (activeSubTab.value === 'service-types') {
          await fetchServiceTypes()
        } else {
          await Promise.all([fetchServiceTypes(), fetchServices()])
        }
        break
      case 'orders':
        await fetchOrders()
        break
      case 'feedbacks':
        await fetchFeedbacks()
        break
      case 'evaluations':
        await fetchEvaluations()
        break
      case 'logs':
        await fetchLoginLogs()
        break
      case 'system':
        await Promise.all([fetchSystemHealth(), fetchSystemInfo()])
        break
    }
  } finally {
    loading.value = false
  }
}

let pollInterval = null

onMounted(() => {
  loadData()
  pollInterval = setInterval(loadData, 10000)
})

onUnmounted(() => {
  if (pollInterval) {
    clearInterval(pollInterval)
  }
})

// 监听activeMainTab变化
watch(activeMainTab, async (newVal) => {
  if (newVal === 'dashboard') {
    await nextTick()
    initCharts()
  }
})

// 监听统计数据变化
watch([ordersByStatus, usersByRole, servicesByType, ratingsDistribution], () => {
  if (activeMainTab.value === 'dashboard') {
    updateOrdersChart()
    updateUsersChart()
    updateServicesChart()
    updateRatingsChart()
  }
})

const openUserModal = (user) => {
  editingUser.value = { ...user }
  showUserModal.value = true
}

const closeUserModal = () => {
  showUserModal.value = false
  editingUser.value = null
}

const saveUser = async () => {
  try {
    await api.put(`/system-admin/users/${editingUser.value.id}`, editingUser.value)
    messageStore.success('用户信息更新成功')
    closeUserModal()
    await fetchUsers()
  } catch (error) {
    messageStore.error('更新用户信息失败')
  }
}

const deleteUser = async (userId) => {
  if (!confirm('确定要删除该用户吗？此操作不可恢复！')) return
  try {
    await api.delete(`/system-admin/users/${userId}`)
    messageStore.success('用户删除成功')
    await fetchUsers()
  } catch (error) {
    messageStore.error('删除用户失败')
  }
}

const updateUserStatus = async (userId, status) => {
  try {
    await api.put(`/system-admin/users/${userId}/status`, { status })
    messageStore.success('用户状态更新成功')
    await fetchUsers()
  } catch (error) {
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

const assignRole = async () => {
  try {
    await api.put(`/system-admin/users/${selectedUserForRole.value.id}/role`, { roleId: parseInt(newUserRole.value) })
    messageStore.success('角色分配成功')
    closeRoleModal()
    await fetchUsers()
  } catch (error) {
    messageStore.error('分配角色失败')
  }
}

const openServiceTypeModal = (serviceType = null) => {
  if (serviceType) {
    editingServiceType.value = { ...serviceType }
  } else {
    editingServiceType.value = { name: '', description: '', price: 0, duration: 60 }
  }
  showServiceTypeModal.value = true
}

const closeServiceTypeModal = () => {
  showServiceTypeModal.value = false
  editingServiceType.value = null
}

const saveServiceType = async () => {
  try {
    if (editingServiceType.value.id) {
      await api.put(`/system-admin/service-types/${editingServiceType.value.id}`, editingServiceType.value)
      messageStore.success('服务类型更新成功')
    } else {
      await api.post('/system-admin/service-types', editingServiceType.value)
      messageStore.success('服务类型创建成功')
    }
    closeServiceTypeModal()
    await fetchServiceTypes()
  } catch (error) {
    messageStore.error('保存服务类型失败')
  }
}

const deleteServiceType = async (id) => {
  if (!confirm('确定要删除该服务类型吗？')) return
  try {
    await api.delete(`/system-admin/service-types/${id}`)
    messageStore.success('服务类型删除成功')
    await fetchServiceTypes()
  } catch (error) {
    messageStore.error('删除服务类型失败')
  }
}

const openServiceModal = (service = null) => {
  if (service) {
    editingService.value = { ...service }
  } else {
    editingService.value = { name: '', description: '', price: 0, status: 1, serviceTypeId: '' }
  }
  showServiceModal.value = true
}

const closeServiceModal = () => {
  showServiceModal.value = false
  editingService.value = null
}

const saveService = async () => {
  try {
    if (editingService.value.id) {
      await api.put(`/system-admin/services/${editingService.value.id}`, editingService.value)
      messageStore.success('服务更新成功')
    } else {
      await api.post('/system-admin/services', editingService.value)
      messageStore.success('服务创建成功')
    }
    closeServiceModal()
    await fetchServices()
  } catch (error) {
    messageStore.error('保存服务失败')
  }
}

const deleteService = async (id) => {
  if (!confirm('确定要删除该服务吗？')) return
  try {
    await api.delete(`/system-admin/services/${id}`)
    messageStore.success('服务删除成功')
    await fetchServices()
  } catch (error) {
    messageStore.error('删除服务失败')
  }
}

const updateServiceStatus = async (id, status) => {
  try {
    await api.put(`/system-admin/services/${id}/status`, { status })
    messageStore.success('服务状态更新成功')
    await fetchServices()
  } catch (error) {
    messageStore.error('更新服务状态失败')
  }
}

const openOrderStatusModal = (order) => {
  selectedOrder.value = order
  newOrderStatus.value = String(order.orderStatus?.id || '1')
  showOrderStatusModal.value = true
}

const closeOrderStatusModal = () => {
  showOrderStatusModal.value = false
  selectedOrder.value = null
  newOrderStatus.value = ''
}

const updateOrderStatus = async () => {
  try {
    await api.put(`/system-admin/orders/${selectedOrder.value.id}/status`, { statusId: parseInt(newOrderStatus.value) })
    messageStore.success('订单状态更新成功')
    closeOrderStatusModal()
    await fetchOrders()
  } catch (error) {
    messageStore.error('更新订单状态失败')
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
  } catch (error) {
    messageStore.error('更新反馈状态失败')
  }
}

const getRoleLabel = (roles) => {
  if (roles && roles.length > 0) {
    const roleNames = {
      'elderly_user': '老人用户',
      'companion': '陪诊员',
      'community_admin': '社区管理员',
      'system_admin': '系统管理员'
    }
    return roleNames[roles[0].name] || roles[0].name
  }
  return '未知角色'
}

const getRoleName = (roles) => {
  if (roles && roles.length > 0) {
    return roles[0].name
  }
  return ''
}

const getFeedbackStatusLabel = (status) => {
  const statusMap = { 0: '待处理', 1: '处理中', 2: '已处理' }
  return statusMap[status] || '未知'
}

const getFeedbackStatusClass = (status) => {
  const classMap = { 0: 'status-pending', 1: 'status-processing', 2: 'status-completed' }
  return classMap[status] || ''
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  return dateString
}

const formatMemory = (bytes) => {
  if (!bytes) return '0 MB'
  const mb = bytes / (1024 * 1024)
  return mb.toFixed(2) + ' MB'
}

const getRatingStars = (rating) => {
  return '⭐'.repeat(rating || 0)
}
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
              @click="activeMainTab = tab.key; activeSubTab = 'service-types'"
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

          <div v-if="loading" class="loading-container">
            <div class="loading"></div>
            <p>加载中...</p>
          </div>

          <div v-else class="content-area">
            <template v-if="activeMainTab === 'dashboard'">
              <div class="stats-overview">
                <div class="stat-card stat-primary">
                  <div class="stat-icon">👥</div>
                  <div class="stat-info">
                    <div class="stat-value">{{ dashboardStats.totalUsers }}</div>
                    <div class="stat-label">用户总数</div>
                  </div>
                </div>
                <div class="stat-card stat-success">
                  <div class="stat-icon">📋</div>
                  <div class="stat-info">
                    <div class="stat-value">{{ dashboardStats.totalOrders }}</div>
                    <div class="stat-label">订单总数</div>
                  </div>
                </div>
                <div class="stat-card stat-warning">
                  <div class="stat-icon">💰</div>
                  <div class="stat-info">
                    <div class="stat-value">¥{{ dashboardStats.totalRevenue?.toFixed(2) || '0.00' }}</div>
                    <div class="stat-label">总收入</div>
                  </div>
                </div>
                <div class="stat-card stat-info-card">
                  <div class="stat-icon">⭐</div>
                  <div class="stat-info">
                    <div class="stat-value">{{ dashboardStats.avgRating?.toFixed(1) || '0.0' }}</div>
                    <div class="stat-label">平均评分</div>
                  </div>
                </div>
              </div>

              <div class="stats-details">
                <div class="detail-card">
                  <h3>📊 订单统计</h3>
                  <div class="detail-grid">
                    <div class="detail-item">
                      <span class="detail-label">待确认</span>
                      <span class="detail-value text-muted">{{ dashboardStats.pendingOrders }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">服务中</span>
                      <span class="detail-value text-info">{{ dashboardStats.inProgressOrders }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">已完成</span>
                      <span class="detail-value text-success">{{ dashboardStats.completedOrders }}</span>
                    </div>
                  </div>
                </div>
                <div class="detail-card">
                  <h3>🏥 服务统计</h3>
                  <div class="detail-grid">
                    <div class="detail-item">
                      <span class="detail-label">服务类型</span>
                      <span class="detail-value">{{ dashboardStats.totalServiceTypes }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">服务项目</span>
                      <span class="detail-value">{{ dashboardStats.totalServices }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">待处理反馈</span>
                      <span class="detail-value text-warning">{{ dashboardStats.pendingFeedbacks }}</span>
                    </div>
                  </div>
                </div>
                <div class="detail-card">
                  <h3>👥 用户分布</h3>
                  <div class="detail-grid">
                    <div class="detail-item" v-for="(count, role) in dashboardStats.roleDistribution" :key="role">
                      <span class="detail-label">{{ getRoleLabel([{ name: role }]) }}</span>
                      <span class="detail-value">{{ count }}</span>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 图表区域 -->
              <div class="charts-section">
                <div class="chart-row">
                  <div class="chart-card">
                    <div id="ordersChart" class="chart-container"></div>
                  </div>
                  <div class="chart-card">
                    <div id="usersChart" class="chart-container"></div>
                  </div>
                </div>
                <div class="chart-row">
                  <div class="chart-card">
                    <div id="servicesChart" class="chart-container"></div>
                  </div>
                  <div class="chart-card">
                    <div id="ratingsChart" class="chart-container"></div>
                  </div>
                </div>
              </div>
            </template>

            <template v-if="activeMainTab === 'users'">
              <div class="section-header">
                <h2>👥 用户管理</h2>
                <button class="btn btn-primary" @click="loadData">刷新</button>
              </div>
              <div class="table-container">
                <table class="data-table">
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>用户名</th>
                      <th>姓名</th>
                      <th>手机号</th>
                      <th>邮箱</th>
                      <th>角色</th>
                      <th>状态</th>
                      <th>注册时间</th>
                      <th>操作</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="user in users" :key="user.id">
                      <td>{{ user.id }}</td>
                      <td>{{ user.username }}</td>
                      <td>{{ user.name }}</td>
                      <td>{{ user.phone }}</td>
                      <td>{{ user.email || '-' }}</td>
                      <td>
                        <span :class="['role-badge', 'role-' + getRoleName(user.roles)]">
                          {{ getRoleLabel(user.roles) }}
                        </span>
                      </td>
                      <td>
                        <span :class="['status-badge', user.status === 1 ? 'status-active' : 'status-disabled']">
                          {{ user.status === 1 ? '正常' : '禁用' }}
                        </span>
                      </td>
                      <td>{{ formatDate(user.createdAt) }}</td>
                      <td class="action-cell">
                        <button @click="openUserModal(user)" class="btn btn-sm btn-secondary">编辑</button>
                        <button @click="openRoleModal(user)" class="btn btn-sm btn-primary">分配角色</button>
                        <button @click="updateUserStatus(user.id, user.status === 1 ? 0 : 1)"
                          :class="['btn btn-sm', user.status === 1 ? 'btn-warning' : 'btn-success']">
                          {{ user.status === 1 ? '禁用' : '启用' }}
                        </button>
                        <button @click="deleteUser(user.id)" class="btn btn-sm btn-error">删除</button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </template>

            <template v-if="activeMainTab === 'service-manage' && activeSubTab === 'service-types'">
              <div class="section-header">
                <h2>🏷️ 服务类型管理</h2>
                <button class="btn btn-primary" @click="openServiceTypeModal()">新增类型</button>
              </div>
              <div class="table-container">
                <table class="data-table">
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>类型名称</th>
                      <th>描述</th>
                      <th>价格</th>
                      <th>时长(分钟)</th>
                      <th>操作</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="type in serviceTypes" :key="type.id">
                      <td>{{ type.id }}</td>
                      <td>{{ type.name }}</td>
                      <td>{{ type.description || '-' }}</td>
                      <td>¥{{ type.price }}</td>
                      <td>{{ type.duration }}</td>
                      <td class="action-cell">
                        <button @click="openServiceTypeModal(type)" class="btn btn-sm btn-secondary">编辑</button>
                        <button @click="deleteServiceType(type.id)" class="btn btn-sm btn-error">删除</button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </template>

            <template v-if="activeMainTab === 'service-manage' && activeSubTab === 'services'">
              <div class="section-header">
                <h2>🏥 服务项目管理</h2>
                <button class="btn btn-primary" @click="openServiceModal()">新增服务</button>
              </div>
              <div class="table-container">
                <table class="data-table">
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
                      <td>{{ service.id }}</td>
                      <td>{{ service.name }}</td>
                      <td>{{ service.serviceType?.name || '-' }}</td>
                      <td>¥{{ service.price }}</td>
                      <td>
                        <span :class="['status-badge', service.status === 1 ? 'status-active' : 'status-disabled']">
                          {{ service.status === 1 ? '可用' : '不可用' }}
                        </span>
                      </td>
                      <td class="action-cell">
                        <button @click="openServiceModal(service)" class="btn btn-sm btn-secondary">编辑</button>
                        <button @click="updateServiceStatus(service.id, service.status === 1 ? 0 : 1)"
                          :class="['btn btn-sm', service.status === 1 ? 'btn-warning' : 'btn-success']">
                          {{ service.status === 1 ? '禁用' : '启用' }}
                        </button>
                        <button @click="deleteService(service.id)" class="btn btn-sm btn-error">删除</button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </template>

            <template v-if="activeMainTab === 'orders'">
              <div class="section-header">
                <h2>📋 订单管理</h2>
                <button class="btn btn-primary" @click="loadData">刷新</button>
              </div>
              <div class="table-container">
                <table class="data-table">
                  <thead>
                    <tr>
                      <th>订单号</th>
                      <th>用户</th>
                      <th>陪诊员</th>
                      <th>服务</th>
                      <th>金额</th>
                      <th>状态</th>
                      <th>预约时间</th>
                      <th>操作</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="order in orders" :key="order.id">
                      <td>{{ order.orderNo }}</td>
                      <td>{{ order.user?.name || '-' }}</td>
                      <td>{{ order.companion?.name || '待分配' }}</td>
                      <td>{{ order.service?.name || '-' }}</td>
                      <td>¥{{ order.amount }}</td>
                      <td>
                        <span :class="['status-badge', 'status-' + order.orderStatus?.name]">
                          {{ order.orderStatus?.name || '-' }}
                        </span>
                      </td>
                      <td>{{ formatDate(order.appointmentTime) }}</td>
                      <td class="action-cell">
                        <button @click="openOrderStatusModal(order)" class="btn btn-sm btn-primary">改状态</button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </template>

            <template v-if="activeMainTab === 'feedbacks'">
              <div class="section-header">
                <h2>💬 反馈管理</h2>
                <button class="btn btn-primary" @click="loadData">刷新</button>
              </div>
              <div class="table-container">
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
            </template>

            <template v-if="activeMainTab === 'evaluations'">
              <div class="section-header">
                <h2>⭐ 评价管理</h2>
                <button class="btn btn-primary" @click="loadData">刷新</button>
              </div>
              <div class="table-container">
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
            </template>

            <template v-if="activeMainTab === 'logs'">
              <div class="section-header">
                <h2>📝 登录日志</h2>
                <button class="btn btn-primary" @click="loadData">刷新</button>
              </div>
              <div class="table-container">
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
            </template>

            <template v-if="activeMainTab === 'system'">
              <div class="section-header">
                <h2>⚙️ 系统管理</h2>
              </div>
              <div class="system-grid">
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
            </template>
          </div>
        </main>
      </div>
    </div>

    <div v-if="showUserModal" class="modal-overlay" @click.self="closeUserModal">
      <div class="modal">
        <div class="modal-header">
          <h3>编辑用户信息</h3>
          <button @click="closeUserModal" class="modal-close">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>姓名</label>
            <input v-model="editingUser.name" class="form-control" />
          </div>
          <div class="form-group">
            <label>手机号</label>
            <input v-model="editingUser.phone" class="form-control" />
          </div>
          <div class="form-group">
            <label>邮箱</label>
            <input v-model="editingUser.email" class="form-control" />
          </div>
          <div class="form-group">
            <label>地址</label>
            <input v-model="editingUser.address" class="form-control" />
          </div>
          <div class="form-group">
            <label>年龄</label>
            <input v-model.number="editingUser.age" type="number" class="form-control" />
          </div>
          <div class="form-group">
            <label>性别</label>
            <input v-model="editingUser.gender" class="form-control" />
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeUserModal" class="btn btn-secondary">取消</button>
          <button @click="saveUser" class="btn btn-primary">保存</button>
        </div>
      </div>
    </div>

    <div v-if="showRoleModal" class="modal-overlay" @click.self="closeRoleModal">
      <div class="modal">
        <div class="modal-header">
          <h3>分配角色</h3>
          <button @click="closeRoleModal" class="modal-close">×</button>
        </div>
        <div class="modal-body">
          <p>用户名：{{ selectedUserForRole?.username }}</p>
          <div class="form-group">
            <label>选择角色</label>
            <select v-model="newUserRole" class="form-control">
              <option v-for="role in roles" :key="role.id" :value="String(role.id)">
                {{ role.name === 'elderly_user' ? '老人用户' :
                   role.name === 'companion' ? '陪诊员' :
                   role.name === 'community_admin' ? '社区管理员' :
                   role.name === 'system_admin' ? '系统管理员' : role.name }}
              </option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeRoleModal" class="btn btn-secondary">取消</button>
          <button @click="assignRole" class="btn btn-primary">确认分配</button>
        </div>
      </div>
    </div>

    <div v-if="showServiceTypeModal" class="modal-overlay" @click.self="closeServiceTypeModal">
      <div class="modal">
        <div class="modal-header">
          <h3>{{ editingServiceType?.id ? '编辑' : '新增' }}服务类型</h3>
          <button @click="closeServiceTypeModal" class="modal-close">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>类型名称</label>
            <input v-model="editingServiceType.name" class="form-control" />
          </div>
          <div class="form-group">
            <label>描述</label>
            <textarea v-model="editingServiceType.description" class="form-control"></textarea>
          </div>
          <div class="form-group">
            <label>价格</label>
            <input v-model.number="editingServiceType.price" type="number" class="form-control" />
          </div>
          <div class="form-group">
            <label>时长(分钟)</label>
            <input v-model.number="editingServiceType.duration" type="number" class="form-control" />
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeServiceTypeModal" class="btn btn-secondary">取消</button>
          <button @click="saveServiceType" class="btn btn-primary">保存</button>
        </div>
      </div>
    </div>

    <div v-if="showServiceModal" class="modal-overlay" @click.self="closeServiceModal">
      <div class="modal">
        <div class="modal-header">
          <h3>{{ editingService?.id ? '编辑' : '新增' }}服务</h3>
          <button @click="closeServiceModal" class="modal-close">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>服务名称</label>
            <input v-model="editingService.name" class="form-control" />
          </div>
          <div class="form-group">
            <label>描述</label>
            <textarea v-model="editingService.description" class="form-control"></textarea>
          </div>
          <div class="form-group">
            <label>价格</label>
            <input v-model.number="editingService.price" type="number" class="form-control" />
          </div>
          <div class="form-group">
            <label>服务类型</label>
            <select v-model="editingService.serviceTypeId" class="form-control">
              <option value="">请选择</option>
              <option v-for="type in serviceTypes" :key="type.id" :value="type.id">
                {{ type.name }}
              </option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeServiceModal" class="btn btn-secondary">取消</button>
          <button @click="saveService" class="btn btn-primary">保存</button>
        </div>
      </div>
    </div>

    <div v-if="showOrderStatusModal" class="modal-overlay" @click.self="closeOrderStatusModal">
      <div class="modal">
        <div class="modal-header">
          <h3>修改订单状态</h3>
          <button @click="closeOrderStatusModal" class="modal-close">×</button>
        </div>
        <div class="modal-body">
          <p>订单号：{{ selectedOrder?.orderNo }}</p>
          <div class="form-group">
            <label>选择状态</label>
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
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-container p {
  color: #718096;
  margin: 0;
}

.content-area {
  min-height: 400px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.section-header h2 {
  margin: 0;
  font-size: 1.35rem;
  color: #2d3748;
}

.stats-overview {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.25rem;
  margin-bottom: 1.5rem;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border-left: 4px solid;
}

.stat-primary { border-left-color: #667eea; }
.stat-success { border-left-color: #48bb78; }
.stat-warning { border-left-color: #ed8936; }
.stat-info-card { border-left-color: #4299e1; }

.stat-icon {
  font-size: 2.5rem;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 1.75rem;
  font-weight: 700;
  color: #2d3748;
}

.stat-label {
  color: #718096;
  font-size: 0.9rem;
}

.stats-details {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1.25rem;
}

.detail-card {
  background: #f8fafc;
  border-radius: 12px;
  padding: 1.25rem;
}

.detail-card h3 {
  margin: 0 0 1rem 0;
  font-size: 1rem;
  color: #2d3748;
}

.detail-grid {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-label {
  color: #718096;
  font-size: 0.9rem;
}

.detail-value {
  font-weight: 600;
  color: #2d3748;
}

.text-success { color: #48bb78 !important; }
.text-warning { color: #ed8936 !important; }
.text-info { color: #4299e1 !important; }
.text-muted { color: #a0aec0 !important; }
.text-error { color: #f56565 !important; }

.table-container {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.9rem;
}

.data-table th,
.data-table td {
  padding: 0.875rem;
  text-align: left;
  border-bottom: 1px solid #e2e8f0;
}

.data-table th {
  background: #f8fafc;
  font-weight: 600;
  color: #4a5568;
  white-space: nowrap;
}

.data-table tr:hover {
  background: #f7fafc;
}

.role-badge {
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.role-elderly_user { background: #e9d5ff; color: #7c3aed; }
.role-companion { background: #dbeafe; color: #2563eb; }
.role-community_admin { background: #d1fae5; color: #059669; }
.role-system_admin { background: #fee2e2; color: #dc2626; }

.status-badge {
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.status-active { background: #d1fae5; color: #059669; }
.status-disabled { background: #fee2e2; color: #dc2626; }
.status-pending { background: #fef3c7; color: #d97706; }
.status-processing { background: #dbeafe; color: #2563eb; }
.status-completed { background: #d1fae5; color: #059669; }
.status-error { background: #fee2e2; color: #dc2626; }
.status-待确认 { background: #e2e8f0; color: #4a5568; }
.status-待服务 { background: #fef3c7; color: #d97706; }
.status-服务中 { background: #dbeafe; color: #2563eb; }
.status-已完成 { background: #d1fae5; color: #059669; }
.status-已取消 { background: #fee2e2; color: #dc2626; }

.action-cell {
  white-space: nowrap;
}

.content-cell {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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

.btn-sm {
  padding: 0.35rem 0.75rem;
  font-size: 0.8rem;
  margin-right: 0.35rem;
}

.btn-primary { background: #667eea; color: white; }
.btn-primary:hover { background: #5a67d8; }
.btn-secondary { background: #e2e8f0; color: #4a5568; }
.btn-secondary:hover { background: #cbd5e0; }
.btn-success { background: #48bb78; color: white; }
.btn-success:hover { background: #38a169; }
.btn-warning { background: #ed8936; color: white; }
.btn-warning:hover { background: #dd6b20; }
.btn-error { background: #f56565; color: white; }
.btn-error:hover { background: #e53e3e; }

.system-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 1.5rem;
}

.system-card {
  background: #f8fafc;
  border-radius: 12px;
  padding: 1.5rem;
}

.system-card h3 {
  margin: 0 0 1rem 0;
  font-size: 1.1rem;
  color: #2d3748;
}

.health-status,
.info-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.health-item,
.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.5rem 0;
  border-bottom: 1px solid #e2e8f0;
}

.health-item:last-child,
.info-item:last-child {
  border-bottom: none;
}

.health-label,
.info-label {
  color: #718096;
  font-size: 0.9rem;
}

.health-value,
.info-value {
  font-weight: 600;
  color: #2d3748;
  font-size: 0.9rem;
}

.feedback-info {
  background: #f7fafc;
  padding: 1rem;
  border-radius: 8px;
  margin-bottom: 1rem;
}

.feedback-info p {
  margin: 0.5rem 0;
  color: #4a5568;
}

.feedback-content {
  background: white;
  padding: 0.75rem;
  border-radius: 6px;
  margin-top: 0.5rem;
  color: #2d3748;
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
  border-radius: 16px;
  width: 90%;
  max-width: 480px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.25rem 1.5rem;
  border-bottom: 1px solid #e2e8f0;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.15rem;
  color: #2d3748;
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #a0aec0;
  line-height: 1;
}

.modal-close:hover {
  color: #4a5568;
}

.modal-body {
  padding: 1.5rem;
}

.modal-body p {
  margin: 0 0 1rem 0;
  color: #4a5568;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #4a5568;
  font-size: 0.9rem;
}

.form-control {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 0.95rem;
  transition: border-color 0.2s;
}

.form-control:focus {
  outline: none;
  border-color: #667eea;
}

textarea.form-control {
  resize: vertical;
  min-height: 80px;
}

.modal-footer {
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
  padding: 1.25rem 1.5rem;
  border-top: 1px solid #e2e8f0;
}

@media (max-width: 992px) {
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
    flex: 1;
    min-width: 120px;
    justify-content: center;
  }

  .nav-label {
    display: none;
  }
}

@media (max-width: 768px) {
  .admin-header {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }

  .header-title {
    flex-direction: column;
  }

  .stats-overview {
    grid-template-columns: 1fr 1fr;
  }

  .data-table {
    font-size: 0.8rem;
  }

  .data-table th,
  .data-table td {
    padding: 0.5rem;
  }

  .btn-sm {
    padding: 0.25rem 0.5rem;
    font-size: 0.7rem;
    margin-right: 0.2rem;
  }
}

/* 图表样式 */
.charts-section {
  margin-top: 1.5rem;
}

.chart-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.25rem;
  margin-bottom: 1.25rem;
}

.chart-card {
  background: white;
  border-radius: 12px;
  padding: 1.25rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.chart-container {
  width: 100%;
  height: 350px;
}

@media (max-width: 992px) {
  .chart-row {
    grid-template-columns: 1fr;
  }
  
  .chart-container {
    height: 300px;
  }
}
</style>
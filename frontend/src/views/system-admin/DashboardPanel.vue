<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import api from '../../utils/api'
import { useMessageStore } from '../../store/message'

const messageStore = useMessageStore()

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

const ordersByStatus = ref([])
const usersByRole = ref([])
const servicesByType = ref([])
const ratingsDistribution = ref([])

let ordersChart = null
let usersChart = null
let servicesChart = null
let ratingsChart = null

const fetchDashboardStats = async () => {
  try {
    const response = await api.get('/system-admin/dashboard/stats')
    dashboardStats.value = response.data
  } catch (error) {
    messageStore.error('获取仪表盘数据失败')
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

const fetchRatingsDistribution = async () => {
  try {
    const response = await api.get('/statistics/evaluations/ratings')
    ratingsDistribution.value = response.data
  } catch (error) {
    console.error('获取评分分布失败', error)
  }
}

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
}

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
  await Promise.all([
    fetchDashboardStats(),
    fetchOrdersByStatus(),
    fetchUsersByRole(),
    fetchServicesByType(),
    fetchRatingsDistribution()
  ])
  await initCharts()
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  ordersChart?.dispose()
  usersChart?.dispose()
  servicesChart?.dispose()
  ratingsChart?.dispose()
})

watch([ordersByStatus, usersByRole, servicesByType, ratingsDistribution], () => {
  updateOrdersChart()
  updateUsersChart()
  updateServicesChart()
  updateRatingsChart()
})

const getRoleLabel = (role) => {
  const roleNames = {
    'elderly_user': '老人用户',
    'companion': '陪诊员',
    'community_admin': '社区管理员',
    'system_admin': '系统管理员'
  }
  return roleNames[role] || role
}
</script>

<template>
  <div class="dashboard-panel">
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
            <span class="detail-label">{{ getRoleLabel(role) }}</span>
            <span class="detail-value">{{ count }}</span>
          </div>
        </div>
      </div>
    </div>
    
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
  </div>
</template>

<style scoped>
.dashboard-panel {
  width: 100%;
}

.stats-overview {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.stat-card {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  padding: 1.25rem;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 1rem;
  transition: transform 0.2s, box-shadow 0.2s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.stat-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
}

.stat-warning {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
}

.stat-info-card {
  background: linear-gradient(135deg, #06b6d4 0%, #0891b2 100%);
  color: white;
}

.stat-icon {
  font-size: 2.5rem;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 1.75rem;
  font-weight: 700;
  line-height: 1.2;
}

.stat-label {
  font-size: 0.85rem;
  opacity: 0.85;
  margin-top: 0.25rem;
}

.stats-details {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.detail-card {
  background: #f8fafc;
  padding: 1.25rem;
  border-radius: 12px;
}

.detail-card h3 {
  margin: 0 0 1rem 0;
  font-size: 1rem;
  color: #374151;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.75rem;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.detail-label {
  font-size: 0.8rem;
  color: #6b7280;
}

.detail-value {
  font-size: 1.125rem;
  font-weight: 600;
  color: #1f2937;
}

.text-muted { color: #6b7280; }
.text-info { color: #06b6d4; }
.text-success { color: #10b981; }
.text-warning { color: #f59e0b; }

.charts-section {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.chart-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 1rem;
}

.chart-card {
  background: #f8fafc;
  padding: 1rem;
  border-radius: 12px;
}

.chart-container {
  height: 280px;
}
</style>
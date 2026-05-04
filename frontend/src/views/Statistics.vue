<template>
  <div class="statistics">
    <div class="container">
      <h1>数据统计</h1>
      
      <div class="date-filter">
        <label for="startDate">开始日期：</label>
        <input type="date" id="startDate" v-model="dateRange.start">
        <label for="endDate">结束日期：</label>
        <input type="date" id="endDate" v-model="dateRange.end">
        <button class="btn btn-primary" @click="refreshData">查询</button>
      </div>
      
      <div class="stats-cards">
        <div class="stat-card">
          <div class="stat-icon">📊</div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalOrders }}</div>
            <div class="stat-label">总订单数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">💰</div>
          <div class="stat-content">
            <div class="stat-value">¥{{ statistics.totalRevenue }}</div>
            <div class="stat-label">总收入</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">👥</div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalUsers }}</div>
            <div class="stat-label">用户总数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">⭐</div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.avgRating.toFixed(1) }}</div>
            <div class="stat-label">平均评分</div>
          </div>
        </div>
      </div>
      
      <div class="charts-grid">
        <div class="chart-card">
          <h2>订单状态分布</h2>
          <div class="chart-container">
            <div class="pie-chart">
              <div class="chart-segments">
                <div 
                  v-for="(item, index) in orderStatusData" 
                  :key="index"
                  class="chart-segment"
                  :style="{
                    '--color': item.color,
                    '--percentage': item.percentage + '%'
                  }"
                ></div>
              </div>
            </div>
            <div class="chart-legend">
              <div v-for="(item, index) in orderStatusData" :key="index" class="legend-item">
                <span class="legend-color" :style="{ backgroundColor: item.color }"></span>
                <span class="legend-label">{{ item.name }}</span>
                <span class="legend-value">{{ item.count }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="chart-card">
          <h2>订单趋势</h2>
          <div class="chart-container">
            <div class="bar-chart">
              <div 
                v-for="(item, index) in orderTrendData" 
                :key="index"
                class="bar-item"
              >
                <div class="bar" :style="{ height: item.count * 10 + 'px' }">
                  <span class="bar-value">{{ item.count }}</span>
                </div>
                <span class="bar-label">{{ item.date }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="chart-card">
          <h2>服务类型分布</h2>
          <div class="chart-container">
            <div class="bar-chart horizontal">
              <div 
                v-for="(item, index) in serviceTypeData" 
                :key="index"
                class="bar-item horizontal"
              >
                <span class="bar-label">{{ item.name }}</span>
                <div class="bar horizontal" :style="{ width: item.count * 30 + 'px' }">
                  <span class="bar-value">{{ item.count }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="chart-card">
          <h2>用户角色分布</h2>
          <div class="chart-container">
            <div class="pie-chart">
              <div class="chart-segments">
                <div 
                  v-for="(item, index) in userRoleData" 
                  :key="index"
                  class="chart-segment"
                  :style="{
                    '--color': item.color,
                    '--percentage': item.percentage + '%'
                  }"
                ></div>
              </div>
            </div>
            <div class="chart-legend">
              <div v-for="(item, index) in userRoleData" :key="index" class="legend-item">
                <span class="legend-color" :style="{ backgroundColor: item.color }"></span>
                <span class="legend-label">{{ item.name }}</span>
                <span class="legend-value">{{ item.count }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="export-section">
        <button class="btn btn-success" @click="exportReport">
          导出报表
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useMessageStore } from '../store/message'
import { api } from '../store/user'

const messageStore = useMessageStore()

const dateRange = ref({
  start: '',
  end: ''
})

const statistics = ref({
  totalOrders: 0,
  totalRevenue: 0,
  totalUsers: 0,
  avgRating: 0
})

const orderStatusData = ref([])
const orderTrendData = ref([])
const serviceTypeData = ref([])
const userRoleData = ref([])

const fetchStatistics = async () => {
  try {
    const overviewRes = await api.get('/statistics/overview')
    statistics.value = overviewRes.data

    const statusRes = await api.get('/statistics/orders/by-status')
    orderStatusData.value = statusRes.data

    const trendRes = await api.get('/statistics/orders/trend', {
      params: {
        startDate: dateRange.value.start,
        endDate: dateRange.value.end
      }
    })
    orderTrendData.value = trendRes.data

    const userRoleRes = await api.get('/statistics/users/by-role')
    userRoleData.value = userRoleRes.data

    const serviceTypeRes = await api.get('/statistics/services/types')
    serviceTypeData.value = serviceTypeRes.data

  } catch (error) {
    messageStore.error('获取统计数据失败')
  }
}

const refreshData = () => {
  fetchStatistics()
  messageStore.info('数据已刷新')
}

const exportReport = () => {
  messageStore.success('报表导出功能开发中...')
}

onMounted(() => {
  const now = new Date()
  const firstDay = new Date(now.getFullYear(), now.getMonth(), 1)
  dateRange.value.start = firstDay.toISOString().split('T')[0]
  dateRange.value.end = now.toISOString().split('T')[0]

  fetchStatistics()
})
</script>

<style scoped>
.statistics {
  min-height: 100vh;
  padding: 2rem 0;
  background-color: var(--background-color);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem;
}

.statistics h1 {
  text-align: center;
  margin-bottom: 2rem;
  color: var(--text-primary);
  font-size: 2rem;
}

.date-filter {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 2rem;
  padding: 1.5rem;
  background-color: white;
  border-radius: var(--border-radius-md);
  box-shadow: var(--shadow-sm);
}

.date-filter label {
  color: var(--text-secondary);
  font-weight: 500;
}

.date-filter input {
  padding: 0.5rem 0.75rem;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius-sm);
  font-size: 1rem;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.stat-card {
  background-color: white;
  border-radius: var(--border-radius-md);
  padding: 1.5rem;
  box-shadow: var(--shadow-sm);
  display: flex;
  align-items: center;
  gap: 1.5rem;
  transition: all var(--transition-fast);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.stat-icon {
  font-size: 3rem;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 2rem;
  font-weight: 700;
  color: var(--primary-color);
  margin-bottom: 0.25rem;
}

.stat-label {
  color: var(--text-secondary);
  font-size: 0.9rem;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 2rem;
  margin-bottom: 2rem;
}

.chart-card {
  background-color: white;
  border-radius: var(--border-radius-md);
  padding: 1.5rem;
  box-shadow: var(--shadow-sm);
}

.chart-card h2 {
  color: var(--text-primary);
  font-size: 1.25rem;
  margin-bottom: 1.5rem;
  padding-bottom: 0.75rem;
  border-bottom: 1px solid var(--border-color);
}

.chart-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1.5rem;
}

.pie-chart {
  width: 200px;
  height: 200px;
  position: relative;
}

.chart-segments {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  position: relative;
  overflow: hidden;
}

.chart-segment {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: conic-gradient(var(--color) var(--percentage), transparent 0);
}

.chart-legend {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  width: 100%;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  flex-shrink: 0;
}

.legend-label {
  flex: 1;
  color: var(--text-primary);
  font-size: 0.9rem;
}

.legend-value {
  color: var(--text-secondary);
  font-weight: 600;
  font-size: 0.9rem;
}

.bar-chart {
  display: flex;
  align-items: flex-end;
  gap: 1rem;
  padding: 1rem 0;
  height: 200px;
  width: 100%;
}

.bar-chart.horizontal {
  flex-direction: column;
  align-items: flex-start;
  height: auto;
}

.bar-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.bar-item.horizontal {
  flex-direction: row;
  width: 100%;
}

.bar {
  background-color: var(--primary-color);
  border-radius: var(--border-radius-sm) var(--border-radius-sm) 0 0;
  width: 40px;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding-bottom: 0.5rem;
  transition: all var(--transition-fast);
}

.bar.horizontal {
  height: 30px;
  width: auto;
  border-radius: 0 var(--border-radius-sm) var(--border-radius-sm) 0;
  align-items: center;
  justify-content: flex-end;
  padding-right: 0.5rem;
  padding-bottom: 0;
}

.bar:hover {
  opacity: 0.8;
}

.bar-value {
  color: white;
  font-weight: 600;
  font-size: 0.8rem;
}

.bar-label {
  color: var(--text-secondary);
  font-size: 0.85rem;
}

.export-section {
  text-align: center;
  padding: 1.5rem;
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: var(--border-radius-md);
  font-size: 1rem;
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

.btn-success {
  background-color: #28a745;
  color: white;
}

.btn-success:hover {
  background-color: #218838;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(40, 167, 69, 0.3);
}

@media (max-width: 768px) {
  .statistics h1 {
    font-size: 1.5rem;
  }
  
  .date-filter {
    flex-direction: column;
    align-items: stretch;
  }
  
  .charts-grid {
    grid-template-columns: 1fr;
  }
  
  .bar-chart {
    height: 150px;
  }
  
  .bar {
    width: 30px;
  }
}
</style>

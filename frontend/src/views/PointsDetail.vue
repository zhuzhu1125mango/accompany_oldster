<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '../store/user'
import { useMessageStore } from '../store/message'
import api from '../utils/api'

const userStore = useUserStore()
const messageStore = useMessageStore()

const loading = ref(false)
const pointsRecords = ref([])
const currentPage = ref(1)
const pageSize = ref(10)

const totalPoints = computed(() => {
  return userStore.userInfo?.points || 0
})

const paginatedRecords = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return pointsRecords.value.slice(start, end)
})

const totalPages = computed(() => {
  return Math.ceil(pointsRecords.value.length / pageSize.value)
})

const fetchPointsRecords = async () => {
  loading.value = true
  try {
    const response = await api.get('/points/records')
    pointsRecords.value = response.data
  } catch (error) {
    messageStore.error('获取积分记录失败')
    console.error('Failed to fetch points records:', error)
  } finally {
    loading.value = false
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

const goToPage = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
  }
}

onMounted(() => {
  userStore.refreshUserInfo()
  fetchPointsRecords()
})

const pointsRules = [
  { icon: '🎁', title: '新用户注册', description: '首次注册即可获得100积分', points: '+100' },
  { icon: '💉', title: '完成预约服务', description: '每次成功完成陪诊服务可获得50积分', points: '+50' },
  { icon: '⭐', title: '服务评价', description: '对服务进行评价可获得20积分', points: '+20' },
  { icon: '📝', title: '提交反馈', description: '提交有效反馈建议可获得10积分', points: '+10' },
  { icon: '🎯', title: '邀请好友', description: '每邀请一位好友注册可获得30积分', points: '+30' },
  { icon: '🔥', title: '连续签到', description: '连续签到7天可额外获得50积分', points: '+50' }
]

const pointsLevel = computed(() => {
  const points = totalPoints.value
  if (points >= 5000) return { level: '钻石会员', color: '#b9f2ff', benefits: ['专属客服', '优先预约', '生日礼包', '积分翻倍'] }
  if (points >= 2000) return { level: '黄金会员', color: '#ffd700', benefits: ['优先预约', '生日礼包'] }
  if (points >= 1000) return { level: '白银会员', color: '#c0c0c0', benefits: ['生日礼包'] }
  return { level: '普通会员', color: '#f0f0f0', benefits: [] }
})
</script>

<template>
  <div class="points-detail">
    <div class="container">
      <div class="page-header">
        <h1>我的积分</h1>
        <div class="points-summary">
          <span class="label">当前积分</span>
          <span class="value">{{ totalPoints }}</span>
          <span class="level" :style="{ backgroundColor: pointsLevel.color }">
            {{ pointsLevel.level }}
          </span>
        </div>
      </div>

      <div class="benefits-section" v-if="pointsLevel.benefits.length > 0">
        <h3>会员权益</h3>
        <div class="benefits-list">
          <span v-for="benefit in pointsLevel.benefits" :key="benefit" class="benefit-tag">
            ✅ {{ benefit }}
          </span>
        </div>
      </div>

      <div class="rules-section">
        <h2>积分规则</h2>
        <p class="rules-desc">了解如何获取积分，享受更多会员权益</p>
        <div class="rules-grid">
          <div v-for="rule in pointsRules" :key="rule.title" class="rule-card">
            <div class="rule-icon">{{ rule.icon }}</div>
            <div class="rule-content">
              <div class="rule-title">{{ rule.title }}</div>
              <div class="rule-desc">{{ rule.description }}</div>
            </div>
            <div class="rule-points">{{ rule.points }}</div>
          </div>
        </div>
      </div>

      <div class="records-section">
        <h2>积分记录</h2>
        
        <div v-if="loading" class="loading-container">
          <div class="loading"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="pointsRecords.length === 0" class="empty-state">
          <div class="empty-icon">🎁</div>
          <p>暂无积分记录</p>
          <p class="empty-hint">完成首次预约服务即可获得积分</p>
        </div>

        <div v-else class="records-container">
          <table class="records-table">
            <thead>
              <tr>
                <th>时间</th>
                <th>变更积分</th>
                <th>变更后余额</th>
                <th>原因</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="record in paginatedRecords" :key="record.id">
                <td>{{ formatDate(record.createdAt) }}</td>
                <td :class="record.pointsChange > 0 ? 'positive' : 'negative'">
                  {{ record.pointsChange > 0 ? '+' : '' }}{{ record.pointsChange }}
                </td>
                <td>{{ record.balanceAfter }}</td>
                <td>{{ record.reason }}</td>
              </tr>
            </tbody>
          </table>

          <div v-if="totalPages > 1" class="pagination">
            <button 
              @click="goToPage(currentPage - 1)" 
              :disabled="currentPage === 1"
              class="btn btn-secondary"
            >
              上一页
            </button>
            <span class="page-info">
              第 {{ currentPage }} / {{ totalPages }} 页
            </span>
            <button 
              @click="goToPage(currentPage + 1)" 
              :disabled="currentPage === totalPages"
              class="btn btn-secondary"
            >
              下一页
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.points-detail {
  min-height: 100vh;
  padding: 2rem 0;
  background-color: #f5f7fa;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 1rem;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 2rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.page-header h1 {
  margin: 0;
  color: #2c3e50;
  font-size: 1.75rem;
}

.points-summary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 1.25rem 1.5rem;
  border-radius: 12px;
  color: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.25rem;
  position: relative;
}

.points-summary .label {
  font-size: 0.875rem;
  opacity: 0.9;
}

.points-summary .value {
  font-size: 2.25rem;
  font-weight: bold;
}

.points-summary .level {
  position: absolute;
  top: -10px;
  right: -10px;
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: 600;
  color: #2c3e50;
}

.benefits-section {
  background-color: white;
  border-radius: 12px;
  padding: 1.5rem;
  margin-bottom: 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.benefits-section h3 {
  margin: 0 0 1rem 0;
  color: #2c3e50;
  font-size: 1.1rem;
}

.benefits-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.benefit-tag {
  background-color: #e8f5e9;
  color: #2e7d32;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.875rem;
  font-weight: 500;
}

.rules-section {
  background-color: white;
  border-radius: 12px;
  padding: 1.75rem;
  margin-bottom: 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.rules-section h2 {
  margin: 0 0 0.5rem 0;
  color: #2c3e50;
  font-size: 1.35rem;
}

.rules-desc {
  color: #8898aa;
  font-size: 0.95rem;
  margin: 0 0 1.5rem 0;
}

.rules-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1rem;
}

.rule-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background-color: #f8f9fa;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.rule-card:hover {
  background-color: #f0f2f5;
  transform: translateY(-2px);
}

.rule-icon {
  font-size: 1.75rem;
  flex-shrink: 0;
}

.rule-content {
  flex: 1;
}

.rule-title {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 0.25rem;
}

.rule-desc {
  color: #8898aa;
  font-size: 0.875rem;
}

.rule-points {
  background-color: #e7e9ff;
  color: #667eea;
  padding: 0.375rem 0.75rem;
  border-radius: 10px;
  font-weight: 600;
  font-size: 0.9rem;
}

.records-section {
  background-color: white;
  border-radius: 12px;
  padding: 1.75rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.records-section h2 {
  margin: 0 0 1.5rem 0;
  color: #2c3e50;
  font-size: 1.35rem;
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

.empty-state {
  text-align: center;
  padding: 4rem 2rem;
}

.empty-icon {
  font-size: 3.5rem;
  margin-bottom: 1rem;
}

.empty-state p {
  margin: 0 0 0.5rem 0;
  color: #8898aa;
}

.empty-hint {
  font-size: 0.9rem !important;
  color: #a0aec0 !important;
}

.records-container {
  overflow: hidden;
}

.records-table {
  width: 100%;
  border-collapse: collapse;
}

.records-table th,
.records-table td {
  padding: 1rem;
  text-align: left;
  border-bottom: 1px solid #e2e8f0;
}

.records-table th {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #525f7f;
}

.records-table tbody tr:hover {
  background-color: #f8f9fa;
}

.positive {
  color: #48bb78;
  font-weight: 600;
}

.negative {
  color: #f56565;
  font-weight: 600;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1rem;
  padding: 1.5rem;
}

.page-info {
  color: #8898aa;
}

.btn {
  padding: 0.5rem 1.25rem;
  border: none;
  border-radius: 8px;
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-secondary {
  background-color: #e2e8f0;
  color: #525f7f;
}

.btn-secondary:hover:not(:disabled) {
  background-color: #cbd5e0;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .points-summary {
    align-items: flex-start;
  }
  
  .benefits-list {
    flex-direction: column;
  }
  
  .benefit-tag {
    width: fit-content;
  }
  
  .rules-grid {
    grid-template-columns: 1fr;
  }
  
  .records-table {
    overflow-x: auto;
  }
  
  .records-table th,
  .records-table td {
    padding: 0.75rem 0.5rem;
    font-size: 0.875rem;
  }
  
  .pagination {
    flex-direction: column;
    gap: 0.75rem;
  }
  
  .btn {
    width: 100%;
  }
}
</style>
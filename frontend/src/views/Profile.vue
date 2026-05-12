<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import api from '../utils/api'

const userStore = useUserStore()
const router = useRouter()

const loading = ref(false)
const error = ref('')
const success = ref('')

const editingUser = ref(null)
const showChangePassword = ref(false)
const oldPassword = ref('')
const newPassword = ref('')
const confirmPassword = ref('')

const isSystemAdmin = computed(() => userStore.userInfo?.role === 'system_admin' || userStore.userInfo?.role === '系统管理员')
const isCompanion = computed(() => userStore.userInfo?.role === 'companion' || userStore.userInfo?.role === '陪诊员')

const canEditProfile = computed(() => !isSystemAdmin.value)

const startEdit = () => {
  editingUser.value = { ...userStore.userInfo }
}

const saveProfile = async () => {
  if (!editingUser.value) return
  loading.value = true
  error.value = ''
  try {
    const response = await api.put('/auth/profile', {
      username: editingUser.value.username,
      email: editingUser.value.email,
      phone: editingUser.value.phone
    })
    userStore.userInfo = response.data
    editingUser.value = null
    success.value = '个人信息更新成功'
    setTimeout(() => success.value = '', 3000)
  } catch (err) {
    error.value = '更新个人信息失败'
    setTimeout(() => error.value = '', 3000)
  } finally {
    loading.value = false
  }
}

const cancelEdit = () => {
  editingUser.value = null
}

const validatePassword = () => {
  if (!oldPassword.value) return '请输入原密码'
  if (!newPassword.value) return '请输入新密码'
  if (newPassword.value.length < 6) return '新密码长度至少6位'
  if (newPassword.value !== confirmPassword.value) return '两次输入的密码不一致'
  return null
}

const changePassword = async () => {
  const validation = validatePassword()
  if (validation) {
    error.value = validation
    setTimeout(() => error.value = '', 3000)
    return
  }
  
  loading.value = true
  error.value = ''
  try {
    await api.put('/auth/change-password', {
      oldPassword: oldPassword.value,
      newPassword: newPassword.value
    })
    showChangePassword.value = false
    oldPassword.value = ''
    newPassword.value = ''
    confirmPassword.value = ''
    success.value = '密码修改成功'
    setTimeout(() => success.value = '', 3000)
  } catch (err) {
    error.value = err.response?.data?.error || '密码修改失败'
    setTimeout(() => error.value = '', 3000)
  } finally {
    loading.value = false
  }
}

const getRoleLabel = (role) => {
  const roleMap = {
    'elderly': '老年用户',
    'companion': '陪诊员',
    'admin': '社区管理员',
    'system_admin': '系统管理员'
  }
  return roleMap[role?.toLowerCase()] || role || '未知角色'
}

const goToPointsDetail = () => {
  router.push('/points')
}

onMounted(() => {
  if (!userStore.userInfo) {
    userStore.userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
  }
})
</script>

<template>
  <div class="profile">
    <div class="container">
      <h1 class="page-title">个人中心</h1>
      
      <div v-if="success" class="success-message">{{ success }}</div>
      <div v-if="error" class="error-message">{{ error }}</div>
      
      <div v-if="loading" class="loading">加载中...</div>
      
      <div v-else-if="userStore.userInfo" class="profile-content">
        <div class="profile-card">
          <div class="profile-header">
            <div class="avatar">
              <span>{{ userStore.userInfo.username?.charAt(0).toUpperCase() }}</span>
            </div>
            <div class="user-info">
              <h2>{{ userStore.userInfo.username }}</h2>
              <span :class="['role-badge', userStore.userInfo.role?.toLowerCase().replace(' ', '-')]">
                {{ getRoleLabel(userStore.userInfo.role) }}
              </span>
            </div>
          </div>
          
          <div class="profile-section">
            <h3>基本信息</h3>
            
            <div v-if="!editingUser" class="info-grid">
              <div class="info-item">
                <label>用户名</label>
                <span>{{ userStore.userInfo.username }}</span>
              </div>
              <div class="info-item">
                <label>邮箱</label>
                <span>{{ userStore.userInfo.email }}</span>
              </div>
              <div class="info-item">
                <label>手机号</label>
                <span>{{ userStore.userInfo.phone || '未设置' }}</span>
              </div>
              <div v-if="isCompanion" class="info-item points-item" @click="goToPointsDetail">
                <label>积分</label>
                <span class="points">{{ userStore.userInfo?.points || 0 }}</span>
                <span class="arrow">→</span>
              </div>
              <div class="info-item">
                <label>角色</label>
                <span>{{ getRoleLabel(userStore.userInfo.role) }}</span>
              </div>
              <div class="info-item">
                <label>注册时间</label>
                <span>{{ userStore.userInfo.createdAt ? new Date(userStore.userInfo.createdAt).toLocaleString() : '-' }}</span>
              </div>
            </div>
            
            <div v-else class="edit-form">
              <div class="form-group">
                <label>用户名</label>
                <input v-model="editingUser.username" class="form-control" />
              </div>
              <div class="form-group">
                <label>邮箱</label>
                <input v-model="editingUser.email" type="email" class="form-control" />
              </div>
              <div class="form-group">
                <label>手机号</label>
                <input v-model="editingUser.phone" class="form-control" />
              </div>
            </div>
            
            <div class="actions">
              <template v-if="!editingUser">
                <button v-if="canEditProfile" @click="startEdit" class="btn btn-primary">编辑资料</button>
                <button @click="showChangePassword = true" class="btn btn-secondary">修改密码</button>
              </template>
              <template v-else>
                <button @click="saveProfile" class="btn btn-success">保存</button>
                <button @click="cancelEdit" class="btn btn-secondary">取消</button>
              </template>
            </div>
          </div>
          
          <div v-if="isCompanion" class="profile-section">
            <h3>积分说明</h3>
            <div class="points-info">
              <p>积分可通过完成陪诊服务获得，订单金额的10%将转换为积分。</p>
              <p>例如：完成一笔100元的订单，可获得10积分。</p>
            </div>
          </div>
        </div>
      </div>
      
      <div v-else class="empty-state">
        <p>请先登录</p>
      </div>
    </div>
    
    <div v-if="showChangePassword" class="modal-overlay" @click.self="showChangePassword = false">
      <div class="modal">
        <div class="modal-header">
          <h3>修改密码</h3>
          <button @click="showChangePassword = false" class="modal-close">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>原密码：</label>
            <input v-model="oldPassword" type="password" class="form-control" placeholder="请输入原密码" />
          </div>
          <div class="form-group">
            <label>新密码：</label>
            <input v-model="newPassword" type="password" class="form-control" placeholder="请输入新密码" />
          </div>
          <div class="form-group">
            <label>确认密码：</label>
            <input v-model="confirmPassword" type="password" class="form-control" placeholder="请再次输入新密码" />
          </div>
        </div>
        <div class="modal-footer">
          <button @click="showChangePassword = false" class="btn btn-secondary">取消</button>
          <button @click="changePassword" class="btn btn-primary" :disabled="loading">
            {{ loading ? '修改中...' : '确认修改' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.profile {
  min-height: 100vh;
  padding: 2rem 0;
  background-color: #f8f9fa;
}

.container {
  max-width: 600px;
  margin: 0 auto;
  padding: 0 1rem;
}

.page-title {
  text-align: center;
  margin-bottom: 2rem;
  color: #333;
  font-size: 2rem;
}

.success-message {
  background-color: rgba(40, 167, 69, 0.1);
  color: #28a745;
  padding: 0.75rem;
  border-radius: 4px;
  margin-bottom: 1rem;
  font-size: 0.9rem;
  border-left: 4px solid #28a745;
}

.error-message {
  background-color: rgba(220, 53, 69, 0.1);
  color: #dc3545;
  padding: 0.75rem;
  border-radius: 4px;
  margin-bottom: 1rem;
  font-size: 0.9rem;
  border-left: 4px solid #dc3545;
}

.profile-content {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.profile-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  padding: 1.5rem;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid #eee;
  margin-bottom: 1.5rem;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 1.5rem;
  font-weight: bold;
}

.user-info h2 {
  margin: 0 0 0.5rem 0;
  color: #333;
}

.role-badge {
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: 500;
}

.role-badge.elderly {
  background-color: #e7e9ff;
  color: #667eea;
}

.role-badge.companion {
  background-color: #d4edda;
  color: #155724;
}

.role-badge.admin {
  background-color: #fff3cd;
  color: #856404;
}

.role-badge.system-admin {
  background: linear-gradient(135deg, #ff9800, #f57c00);
  color: white;
}

.profile-section {
  margin-bottom: 1.5rem;
}

.profile-section:last-child {
  margin-bottom: 0;
}

.profile-section h3 {
  margin: 0 0 1rem 0;
  color: #333;
  font-size: 1.1rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid #eee;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.info-item {
  background-color: #f8f9fa;
  padding: 0.75rem;
  border-radius: 4px;
}

.info-item label {
  display: block;
  color: #666;
  font-size: 0.85rem;
  margin-bottom: 0.25rem;
}

.info-item span {
  color: #333;
  font-weight: 500;
}

.info-item.points-item {
  cursor: pointer;
  transition: background-color 0.2s;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.info-item.points-item:hover {
  background-color: #e2e8f0;
}

.info-item.points-item .arrow {
  color: #667eea;
  font-weight: bold;
}

.info-item span.points {
  color: #667eea;
  font-size: 1.2rem;
  font-weight: bold;
}

.edit-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-group label {
  color: #666;
  font-weight: 500;
}

.form-control {
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.form-control:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

.actions {
  display: flex;
  gap: 1rem;
  margin-top: 1rem;
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-primary {
  background-color: #667eea;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background-color: #5a6fd8;
}

.btn-secondary {
  background-color: #6c757d;
  color: white;
}

.btn-secondary:hover {
  background-color: #5a6268;
}

.btn-success {
  background-color: #28a745;
  color: white;
}

.btn-success:hover {
  background-color: #218838;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.points-info {
  background-color: #f8f9fa;
  padding: 1rem;
  border-radius: 4px;
}

.points-info p {
  margin: 0 0 0.5rem 0;
  color: #666;
  font-size: 0.9rem;
}

.points-info p:last-child {
  margin-bottom: 0;
}

.empty-state {
  text-align: center;
  padding: 4rem;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  color: #666;
}

.loading {
  text-align: center;
  padding: 4rem;
  color: #666;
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
  border-radius: 8px;
  width: 90%;
  max-width: 400px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid #eee;
}

.modal-header h3 {
  margin: 0;
  color: #333;
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #999;
  line-height: 1;
}

.modal-close:hover {
  color: #333;
}

.modal-body {
  padding: 1.5rem;
}

.modal-footer {
  display: flex;
  gap: 1rem;
  padding: 1rem 1.5rem;
  border-top: 1px solid #eee;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 1.5rem;
  }
  
  .profile-header {
    flex-direction: column;
    text-align: center;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .actions {
    flex-direction: column;
  }
  
  .btn {
    width: 100%;
  }
}
</style>
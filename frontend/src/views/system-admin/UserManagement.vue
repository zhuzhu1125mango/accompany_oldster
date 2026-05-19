<script setup>
import { ref, onMounted } from 'vue'
import api from '../../utils/api'
import { useMessageStore } from '../../store/message'

const emit = defineEmits(['refresh'])

const messageStore = useMessageStore()

const users = ref([])
const roles = ref([])
const loading = ref(false)

const showUserModal = ref(false)
const editingUser = ref(null)
const showRoleModal = ref(false)
const selectedUserForRole = ref(null)
const newUserRole = ref('')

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

const loadData = async () => {
  loading.value = true
  try {
    await Promise.all([fetchUsers(), fetchRoles()])
  } finally {
    loading.value = false
  }
}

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
    emit('refresh')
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
    emit('refresh')
  } catch (error) {
    messageStore.error('删除用户失败')
  }
}

const updateUserStatus = async (userId, status) => {
  try {
    await api.put(`/system-admin/users/${userId}/status`, { status })
    messageStore.success('用户状态更新成功')
    await fetchUsers()
    emit('refresh')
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
    emit('refresh')
  } catch (error) {
    messageStore.error('分配角色失败')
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

const formatDate = (dateString) => {
  if (!dateString) return '-'
  return dateString
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="user-management">
    <div class="section-header">
      <h2>👥 用户管理</h2>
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
  </div>
</template>

<style scoped>
.user-management {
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

.btn-secondary {
  background: #e5e7eb;
  color: #374151;
}

.btn-secondary:hover {
  background: #d1d5db;
}

.btn-warning {
  background: #f59e0b;
  color: white;
}

.btn-success {
  background: #10b981;
  color: white;
}

.btn-error {
  background: #ef4444;
  color: white;
}

.btn-sm {
  padding: 0.35rem 0.75rem;
  font-size: 0.85rem;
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

.role-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.role-elderly_user { background: #dbeafe; color: #1d4ed8; }
.role-companion { background: #dcfce7; color: #16a34a; }
.role-community_admin { background: #fef3c7; color: #d97706; }
.role-system_admin { background: #fce7f3; color: #be185d; }

.status-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.status-active { background: #dcfce7; color: #16a34a; }
.status-disabled { background: #fef2f2; color: #dc2626; }
.status-error { background: #fee2e2; color: #dc2626; }

.action-cell {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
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
  border-radius: 12px;
  width: 90%;
  max-width: 500px;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.25rem;
  border-bottom: 1px solid #e5e7eb;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.125rem;
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #6b7280;
}

.modal-body {
  padding: 1.25rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #374151;
}

.form-control {
  width: 100%;
  padding: 0.5rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 0.9rem;
}

.form-control:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.2);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  padding: 1rem 1.25rem;
  border-top: 1px solid #e5e7eb;
}
</style>
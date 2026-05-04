<script setup>
import { ref, onMounted } from 'vue'
import { useMessageStore } from '../store/message'
import { api } from '../store/user'

const messageStore = useMessageStore()

const serviceTypes = ref([])
const loading = ref(false)
const showModal = ref(false)
const editingServiceType = ref(null)
const formData = ref({
  name: '',
  description: ''
})

onMounted(() => {
  fetchServiceTypes()
})

const fetchServiceTypes = async () => {
  loading.value = true
  try {
    const response = await api.get('/service-types')
    serviceTypes.value = response.data
  } catch (error) {
    messageStore.error('获取服务类型列表失败')
  } finally {
    loading.value = false
  }
}

const openCreateModal = () => {
  editingServiceType.value = null
  formData.value = { name: '', description: '' }
  showModal.value = true
}

const openEditModal = (serviceType) => {
  editingServiceType.value = serviceType
  formData.value = {
    name: serviceType.name,
    description: serviceType.description || ''
  }
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  editingServiceType.value = null
  formData.value = { name: '', description: '' }
}

const saveServiceType = async () => {
  if (!formData.value.name) {
    messageStore.error('请输入服务类型名称')
    return
  }

  loading.value = true
  try {
    if (editingServiceType.value) {
      await api.put(`/service-types/${editingServiceType.value.id}`, formData.value)
      messageStore.success('服务类型更新成功')
    } else {
      await api.post('/service-types', formData.value)
      messageStore.success('服务类型创建成功')
    }
    closeModal()
    fetchServiceTypes()
  } catch (error) {
    messageStore.error(editingServiceType.value ? '更新失败' : '创建失败')
  } finally {
    loading.value = false
  }
}

const deleteServiceType = async (id) => {
  if (!confirm('确定要删除该服务类型吗？')) return

  loading.value = true
  try {
    await api.delete(`/service-types/${id}`)
    messageStore.success('删除成功')
    fetchServiceTypes()
  } catch (error) {
    messageStore.error('删除失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="service-types">
    <div class="container">
      <div class="page-header">
        <h1>服务类型管理</h1>
        <button @click="openCreateModal" class="btn btn-primary">
          添加服务类型
        </button>
      </div>

      <div v-if="loading" class="loading">加载中...</div>

      <div v-else class="card">
        <table class="admin-table" v-if="serviceTypes.length > 0">
          <thead>
            <tr>
              <th>ID</th>
              <th>名称</th>
              <th>描述</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="serviceType in serviceTypes" :key="serviceType.id">
              <td>{{ serviceType.id }}</td>
              <td>{{ serviceType.name }}</td>
              <td>{{ serviceType.description || '-' }}</td>
              <td>
                <button @click="openEditModal(serviceType)" class="btn btn-secondary btn-sm">编辑</button>
                <button @click="deleteServiceType(serviceType.id)" class="btn btn-error btn-sm">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-else class="empty-state">
          暂无服务类型
        </div>
      </div>
    </div>

    <div v-if="showModal" class="modal-overlay" @click.self="closeModal">
      <div class="modal">
        <div class="modal-header">
          <h3>{{ editingServiceType ? '编辑服务类型' : '添加服务类型' }}</h3>
          <button @click="closeModal" class="modal-close">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>名称：</label>
            <input v-model="formData.name" type="text" class="form-control" placeholder="请输入服务类型名称" />
          </div>
          <div class="form-group">
            <label>描述：</label>
            <textarea v-model="formData.description" class="form-control" rows="3" placeholder="请输入服务类型描述"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeModal" class="btn btn-secondary">取消</button>
          <button @click="saveServiceType" class="btn btn-primary" :disabled="loading">
            {{ loading ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.service-types {
  min-height: 100vh;
  padding: 2rem 0;
  background-color: var(--background-color);
}

.container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 1rem;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.page-header h1 {
  color: var(--text-primary);
  font-size: 1.75rem;
  margin: 0;
}

.card {
  background: white;
  border-radius: var(--border-radius-md);
  padding: 1.5rem;
  box-shadow: var(--shadow-sm);
}

.admin-table {
  width: 100%;
  border-collapse: collapse;
}

.admin-table th,
.admin-table td {
  padding: 1rem;
  text-align: left;
  border-bottom: 1px solid var(--border-color);
}

.admin-table th {
  background-color: var(--background-color);
  font-weight: 600;
  color: var(--text-primary);
}

.btn-sm {
  padding: 0.375rem 0.75rem;
  font-size: 0.8rem;
  margin-right: 0.5rem;
}

.loading,
.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  color: var(--text-secondary);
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
  max-width: 500px;
  box-shadow: var(--shadow-lg);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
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
}

.modal-body {
  padding: 1.5rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: var(--text-primary);
  font-weight: 500;
}

.form-control {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius-sm);
  font-size: 1rem;
}

.form-control:focus {
  outline: none;
  border-color: var(--primary-color);
}

.modal-footer {
  display: flex;
  gap: 1rem;
  padding: 1.5rem;
  border-top: 1px solid var(--border-color);
  justify-content: flex-end;
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: var(--border-radius-md);
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
}

.btn-primary {
  background-color: var(--primary-color);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background-color: var(--primary-dark);
}

.btn-secondary {
  background-color: #6c757d;
  color: white;
}

.btn-error {
  background-color: var(--error-color);
  color: white;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
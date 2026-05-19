<script setup>
import { ref, onMounted, watch } from 'vue'
import api from '../../utils/api'
import { useMessageStore } from '../../store/message'

const props = defineProps({
  activeSubTab: {
    type: String,
    default: 'service-types'
  }
})

const emit = defineEmits(['refresh', 'update:activeSubTab'])

const messageStore = useMessageStore()

const services = ref([])
const serviceTypes = ref([])
const loading = ref(false)

const showServiceTypeModal = ref(false)
const editingServiceType = ref(null)
const showServiceModal = ref(false)
const editingService = ref(null)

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

const loadData = async () => {
  loading.value = true
  try {
    if (props.activeSubTab === 'service-types') {
      await fetchServiceTypes()
    } else {
      await Promise.all([fetchServiceTypes(), fetchServices()])
    }
  } finally {
    loading.value = false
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
    emit('refresh')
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
    emit('refresh')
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
    emit('refresh')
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
    emit('refresh')
  } catch (error) {
    messageStore.error('删除服务失败')
  }
}

const updateServiceStatus = async (id, status) => {
  try {
    await api.put(`/system-admin/services/${id}/status`, { status })
    messageStore.success('服务状态更新成功')
    await fetchServices()
    emit('refresh')
  } catch (error) {
    messageStore.error('更新服务状态失败')
  }
}

watch(() => props.activeSubTab, () => {
  loadData()
})

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="service-management">
    <div v-if="activeSubTab === 'service-types'">
      <div class="section-header">
        <h2>🏷️ 服务类型管理</h2>
        <button class="btn btn-primary" @click="openServiceTypeModal()">新增类型</button>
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
    </div>

    <div v-if="activeSubTab === 'services'">
      <div class="section-header">
        <h2>🏥 服务项目管理</h2>
        <button class="btn btn-primary" @click="openServiceModal()">新增服务</button>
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
  </div>
</template>

<style scoped>
.service-management {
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

.status-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.status-active { background: #dcfce7; color: #16a34a; }
.status-disabled { background: #fef2f2; color: #dc2626; }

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
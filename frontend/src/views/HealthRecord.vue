<script setup>
import { ref, onMounted, computed } from 'vue'
import { useHealthRecordStore } from '../store/healthRecord'
import { useUserStore } from '../store/user'
import { useMessageStore } from '../store/message'

const healthRecordStore = useHealthRecordStore()
const userStore = useUserStore()
const messageStore = useMessageStore()
const showAddRecordForm = ref(false)
const showCreateRecordForm = ref(false)
const showEditRecordForm = ref(false)
const currentUserId = computed(() => userStore.userInfo?.id)

// 当前编辑的记录
const editingRecord = ref(null)

// 健康档案创建表单
const healthRecordForm = ref({
  bloodType: '',
  allergies: '',
  chronicDiseases: '',
  emergencyContact: '',
  emergencyPhone: ''
})

// 健康检查记录表单
const healthCheckRecord = ref({
  checkDate: '',
  checkType: '',
  result: '',
  doctorAdvice: ''
})

onMounted(async () => {
  if (currentUserId.value) {
    try {
      await healthRecordStore.fetchHealthRecord(currentUserId.value)
    } catch (error) {
      console.error('获取健康档案失败:', error)
      messageStore.error('获取健康档案失败，请稍后重试')
    }
  } else {
    messageStore.error('无法获取用户信息，请重新登录')
  }
})

const toggleAddRecordForm = () => {
  showAddRecordForm.value = !showAddRecordForm.value
  if (!showAddRecordForm.value) {
    healthCheckRecord.value = {
      checkDate: '',
      checkType: '',
      result: '',
      doctorAdvice: ''
    }
  }
}

const toggleCreateRecordForm = () => {
  showCreateRecordForm.value = !showCreateRecordForm.value
  if (!showCreateRecordForm.value) {
    healthRecordForm.value = {
      bloodType: '',
      allergies: '',
      chronicDiseases: '',
      emergencyContact: '',
      emergencyPhone: ''
    }
  }
}

const toggleEditRecordForm = (record) => {
  showEditRecordForm.value = !showEditRecordForm.value
  if (showEditRecordForm.value && record) {
    editingRecord.value = record
    healthCheckRecord.value = {
      checkDate: formatDate(record.checkDate),
      checkType: record.checkType,
      result: record.result,
      doctorAdvice: record.doctorAdvice || ''
    }
  } else {
    editingRecord.value = null
    healthCheckRecord.value = {
      checkDate: '',
      checkType: '',
      result: '',
      doctorAdvice: ''
    }
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toISOString().split('T')[0]
}

const createHealthRecord = async () => {
  if (!healthRecordForm.value.bloodType) {
    messageStore.error('请填写血型')
    return
  }

  try {
    await healthRecordStore.createHealthRecord({
      ...healthRecordForm.value,
      userId: currentUserId.value
    })
    messageStore.success('创建健康档案成功')
    toggleCreateRecordForm()
  } catch (error) {
    messageStore.error('创建健康档案失败，请稍后重试')
  }
}

const addHealthCheckRecord = async () => {
  if (!healthCheckRecord.value.checkDate || !healthCheckRecord.value.checkType || !healthCheckRecord.value.result) {
    messageStore.error('请填写必填字段')
    return
  }
  
  try {
    await healthRecordStore.addHealthCheckRecord({
      ...healthCheckRecord.value,
      healthRecordId: healthRecordStore.healthRecord?.id
    })
    messageStore.success('添加健康检查记录成功')
    toggleAddRecordForm()
  } catch (error) {
    messageStore.error('添加健康检查记录失败，请稍后重试')
  }
}

const updateHealthCheckRecord = async () => {
  if (!editingRecord.value) return
  
  if (!healthCheckRecord.value.checkDate || !healthCheckRecord.value.checkType || !healthCheckRecord.value.result) {
    messageStore.error('请填写必填字段')
    return
  }
  
  try {
    await healthRecordStore.updateHealthCheckRecord(editingRecord.value.id, {
      ...healthCheckRecord.value,
      healthRecordId: healthRecordStore.healthRecord?.id
    })
    messageStore.success('更新健康检查记录成功')
    toggleEditRecordForm(null)
  } catch (error) {
    messageStore.error('更新健康检查记录失败，请稍后重试')
  }
}

const deleteHealthCheckRecord = async (recordId) => {
  if (!confirm('确定要删除这条健康检查记录吗？')) return
  
  try {
    await healthRecordStore.deleteHealthCheckRecord(recordId)
    messageStore.success('删除健康检查记录成功')
  } catch (error) {
    messageStore.error('删除健康检查记录失败，请稍后重试')
  }
}
</script>

<template>
  <div class="health-record">
    <div class="container">
      <h1>健康档案</h1>
      
      <div v-if="!currentUserId" class="no-record">
        <div class="no-record-icon">🔒</div>
        <p>无法获取用户信息，请先登录</p>
      </div>
      
      <div v-else-if="healthRecordStore.loading" class="loading">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>
      
      <div v-else-if="!healthRecordStore.healthRecord" class="no-record">
        <div class="no-record-icon">📋</div>
        <p>暂无健康档案</p>
        <button @click="toggleCreateRecordForm" class="btn btn-primary">创建健康档案</button>
      </div>
      
      <div v-if="showCreateRecordForm" class="card">
        <div class="card-header">
          <h2>创建健康档案</h2>
          <button @click="toggleCreateRecordForm" class="close-btn">×</button>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label for="bloodType">血型 <span class="required">*</span></label>
            <input type="text" id="bloodType" v-model="healthRecordForm.bloodType" placeholder="例如：A型、B型、O型、AB型">
          </div>
          <div class="form-group">
            <label for="allergies">过敏史</label>
            <input type="text" id="allergies" v-model="healthRecordForm.allergies" placeholder="请输入过敏史（如有）">
          </div>
        </div>
        <div class="form-group">
          <label for="chronicDiseases">慢性病史</label>
          <textarea id="chronicDiseases" v-model="healthRecordForm.chronicDiseases" placeholder="请输入慢性病史（如有）"></textarea>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label for="emergencyContact">紧急联系人 <span class="required">*</span></label>
            <input type="text" id="emergencyContact" v-model="healthRecordForm.emergencyContact" placeholder="请输入紧急联系人">
          </div>
          <div class="form-group">
            <label for="emergencyPhone">紧急联系电话 <span class="required">*</span></label>
            <input type="tel" id="emergencyPhone" v-model="healthRecordForm.emergencyPhone" placeholder="请输入紧急联系电话">
          </div>
        </div>
        <div class="form-actions">
          <button @click="createHealthRecord" class="btn btn-primary">保存档案</button>
          <button @click="toggleCreateRecordForm" class="btn btn-secondary">取消</button>
        </div>
      </div>
      
      <div v-else class="health-record-content">
        <div class="record-section">
          <div class="section-header">
            <h2>基本信息</h2>
          </div>
          
          <div class="basic-info">
            <div class="info-card">
              <div class="info-icon">👤</div>
              <div class="info-content">
                <label>姓名</label>
                <span>{{ healthRecordStore.healthRecord?.user?.name || healthRecordStore.healthRecord?.user?.username || '-' }}</span>
              </div>
            </div>
            <div class="info-card">
              <div class="info-icon">🎂</div>
              <div class="info-content">
                <label>年龄</label>
                <span>{{ healthRecordStore.healthRecord?.user?.age || '-' }} 岁</span>
              </div>
            </div>
            <div class="info-card">
              <div class="info-icon">⚥</div>
              <div class="info-content">
                <label>性别</label>
                <span>{{ healthRecordStore.healthRecord?.user?.gender === 1 ? '男' : (healthRecordStore.healthRecord?.user?.gender === 2 ? '女' : '-') }}</span>
              </div>
            </div>
            <div class="info-card">
              <div class="info-icon">🩸</div>
              <div class="info-content">
                <label>血型</label>
                <span>{{ healthRecordStore.healthRecord?.bloodType || '-' }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="record-section">
          <div class="section-header">
            <h2>健康状况</h2>
          </div>
          
          <div class="health-status">
            <div class="status-item">
              <label>过敏史</label>
              <span :class="{ 'no-data': !healthRecordStore.healthRecord?.allergies }">
                {{ healthRecordStore.healthRecord?.allergies || '无' }}
              </span>
            </div>
            <div class="status-item">
              <label>慢性病史</label>
              <span :class="{ 'no-data': !healthRecordStore.healthRecord?.chronicDiseases }">
                {{ healthRecordStore.healthRecord?.chronicDiseases || '无' }}
              </span>
            </div>
          </div>
        </div>
        
        <div class="record-section">
          <div class="section-header">
            <h2>紧急联系人</h2>
          </div>
          
          <div class="emergency-contact">
            <div class="contact-info">
              <div class="contact-icon">👨‍👩‍👧</div>
              <div class="contact-details">
                <div class="contact-name">{{ healthRecordStore.healthRecord?.emergencyContact || '-' }}</div>
                <div class="contact-phone">{{ healthRecordStore.healthRecord?.emergencyPhone || '-' }}</div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="record-section">
          <div class="section-header">
            <h2>健康检查记录</h2>
            <button @click="toggleAddRecordForm" class="btn btn-primary">
              {{ showAddRecordForm ? '取消' : '+ 添加记录' }}
            </button>
          </div>
          
          <div v-if="showAddRecordForm && !showEditRecordForm" class="add-record-form">
            <div class="form-row">
              <div class="form-group">
                <label for="checkDate">检查日期 <span class="required">*</span></label>
                <input type="date" id="checkDate" v-model="healthCheckRecord.checkDate" required>
              </div>
              <div class="form-group">
                <label for="checkType">检查类型 <span class="required">*</span></label>
                <input type="text" id="checkType" v-model="healthCheckRecord.checkType" placeholder="例如：血常规、心电图等" required>
              </div>
            </div>
            <div class="form-group">
              <label for="result">检查结果 <span class="required">*</span></label>
              <textarea id="result" v-model="healthCheckRecord.result" rows="3" placeholder="请输入检查结果" required></textarea>
            </div>
            <div class="form-group">
              <label for="doctorAdvice">医生建议</label>
              <textarea id="doctorAdvice" v-model="healthCheckRecord.doctorAdvice" rows="2" placeholder="请输入医生建议"></textarea>
            </div>
            <div class="form-actions">
              <button @click="addHealthCheckRecord" class="btn btn-success">保存记录</button>
              <button @click="toggleAddRecordForm" class="btn btn-secondary">取消</button>
            </div>
          </div>
          
          <div v-if="showEditRecordForm" class="add-record-form">
            <div class="form-row">
              <div class="form-group">
                <label for="editCheckDate">检查日期 <span class="required">*</span></label>
                <input type="date" id="editCheckDate" v-model="healthCheckRecord.checkDate" required>
              </div>
              <div class="form-group">
                <label for="editCheckType">检查类型 <span class="required">*</span></label>
                <input type="text" id="editCheckType" v-model="healthCheckRecord.checkType" placeholder="例如：血常规、心电图等" required>
              </div>
            </div>
            <div class="form-group">
              <label for="editResult">检查结果 <span class="required">*</span></label>
              <textarea id="editResult" v-model="healthCheckRecord.result" rows="3" placeholder="请输入检查结果" required></textarea>
            </div>
            <div class="form-group">
              <label for="editDoctorAdvice">医生建议</label>
              <textarea id="editDoctorAdvice" v-model="healthCheckRecord.doctorAdvice" rows="2" placeholder="请输入医生建议"></textarea>
            </div>
            <div class="form-actions">
              <button @click="updateHealthCheckRecord" class="btn btn-success">更新记录</button>
              <button @click="toggleEditRecordForm(null)" class="btn btn-secondary">取消</button>
            </div>
          </div>
          
          <div class="health-check-records">
            <div v-for="record in healthRecordStore.healthCheckRecords" :key="record.id" class="check-record-card">
              <div class="record-header">
                <div class="record-title">
                  <h3>{{ record.checkType }}</h3>
                  <span class="check-date">{{ new Date(record.checkDate).toLocaleDateString('zh-CN') }}</span>
                </div>
                <div class="record-actions">
                  <button @click="toggleEditRecordForm(record)" class="action-btn edit-btn">
                    <span>✏️</span>
                  </button>
                  <button @click="deleteHealthCheckRecord(record.id)" class="action-btn delete-btn">
                    <span>🗑️</span>
                  </button>
                </div>
              </div>
              <div class="record-content">
                <div class="content-item">
                  <label>检查结果</label>
                  <p>{{ record.result }}</p>
                </div>
                <div class="content-item">
                  <label>医生建议</label>
                  <p>{{ record.doctorAdvice || '无' }}</p>
                </div>
              </div>
            </div>
            <div v-if="healthRecordStore.healthCheckRecords.length === 0 && !showAddRecordForm && !showEditRecordForm" class="no-records">
              <div class="no-records-icon">📊</div>
              <p>暂无健康检查记录</p>
              <button @click="toggleAddRecordForm" class="btn btn-outline">添加第一条记录</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.health-record {
  min-height: 100vh;
  padding: 2rem 0;
  background-color: #f5f7fa;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 1rem;
}

.health-record h1 {
  text-align: center;
  margin-bottom: 2rem;
  color: #2c3e50;
  font-size: 2rem;
  font-weight: 600;
}

.health-record-content {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.record-section {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 1.5rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #f0f2f5;
}

.section-header h2 {
  margin: 0;
  color: #2c3e50;
  font-size: 1.25rem;
  font-weight: 600;
}

.basic-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 1rem;
}

.info-card {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem;
  background-color: #f8f9fa;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.info-card:hover {
  background-color: #f0f2f5;
  transform: translateY(-2px);
}

.info-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  font-size: 1.2rem;
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.info-content label {
  color: #8898aa;
  font-size: 0.85rem;
  font-weight: 500;
}

.info-content span {
  color: #2c3e50;
  font-size: 1rem;
  font-weight: 500;
}

.health-status {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.25rem;
  background-color: #f8f9fa;
  border-radius: 10px;
}

.status-item label {
  color: #8898aa;
  font-weight: 500;
}

.status-item span {
  color: #2c3e50;
  font-weight: 500;
}

.status-item span.no-data {
  color: #a0aec0;
  font-style: italic;
}

.emergency-contact {
  background: linear-gradient(135deg, rgba(245, 166, 35, 0.1) 0%, rgba(230, 126, 34, 0.05) 100%);
  border-radius: 12px;
  padding: 1.5rem;
}

.contact-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.contact-icon {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5a623;
  border-radius: 12px;
  font-size: 1.5rem;
}

.contact-details {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.contact-name {
  color: #2c3e50;
  font-size: 1.1rem;
  font-weight: 600;
}

.contact-phone {
  color: #8898aa;
  font-size: 0.95rem;
}

.add-record-form {
  background-color: #f8f9fa;
  border-radius: 10px;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #525f7f;
  font-weight: 500;
  font-size: 0.9rem;
}

.required {
  color: #e53e3e;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  font-size: 1rem;
  transition: all 0.3s ease;
  box-sizing: border-box;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-group textarea {
  resize: vertical;
  min-height: 80px;
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  margin-top: 1.5rem;
}

.health-check-records {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.check-record-card {
  background-color: #f8f9fa;
  border-radius: 12px;
  padding: 1.25rem;
  transition: all 0.3s ease;
}

.check-record-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.check-record-card .record-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
  padding-bottom: 0.75rem;
  border-bottom: 1px solid #e2e8f0;
}

.record-title {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.record-title h3 {
  margin: 0;
  color: #2c3e50;
  font-size: 1.1rem;
  font-weight: 600;
}

.check-date {
  background-color: #e7e9ff;
  color: #667eea;
  padding: 0.25rem 0.75rem;
  border-radius: 15px;
  font-size: 0.8rem;
  font-weight: 500;
  display: inline-block;
  align-self: flex-start;
}

.record-actions {
  display: flex;
  gap: 0.5rem;
}

.action-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.9rem;
}

.edit-btn {
  background-color: #e8f5e9;
  color: #2e7d32;
}

.edit-btn:hover {
  background-color: #c8e6c9;
  transform: translateY(-2px);
}

.delete-btn {
  background-color: #ffebee;
  color: #c62828;
}

.delete-btn:hover {
  background-color: #ffcdd2;
  transform: translateY(-2px);
}

.record-content {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.content-item {
  display: flex;
  flex-direction: column;
  gap: 0.375rem;
}

.content-item label {
  color: #8898aa;
  font-weight: 500;
  font-size: 0.9rem;
}

.content-item p {
  margin: 0;
  color: #2c3e50;
  line-height: 1.5;
}

.card {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  padding: 1.75rem;
  margin-bottom: 1.5rem;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.card-header h2 {
  margin: 0;
  color: #2c3e50;
  font-size: 1.35rem;
}

.close-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f0f2f5;
  border: none;
  border-radius: 8px;
  font-size: 1.2rem;
  cursor: pointer;
  color: #525f7f;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background-color: #e2e8f0;
}

.btn {
  padding: 0.625rem 1.25rem;
  border: none;
  border-radius: 8px;
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-primary {
  background-color: #667eea;
  color: white;
}

.btn-primary:hover {
  background-color: #5a6fd8;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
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

.btn-secondary {
  background-color: #6c757d;
  color: white;
}

.btn-secondary:hover {
  background-color: #5a6268;
  transform: translateY(-2px);
}

.btn-outline {
  background-color: transparent;
  border: 2px solid #667eea;
  color: #667eea;
}

.btn-outline:hover {
  background-color: #667eea;
  color: white;
}

.loading,
.no-record,
.no-records {
  text-align: center;
  padding: 4rem;
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  color: #8898aa;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f0f2f5;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.no-record-icon,
.no-records-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.no-record p,
.no-records p {
  margin-bottom: 1.5rem;
  font-size: 1.1rem;
}

.no-records {
  padding: 3rem;
}

@media (max-width: 768px) {
  .health-record h1 {
    font-size: 1.6rem;
  }
  
  .record-section {
    padding: 1.25rem;
  }
  
  .basic-info {
    grid-template-columns: 1fr;
  }
  
  .info-card {
    padding: 0.875rem;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
  
  .form-row {
    grid-template-columns: 1fr;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .btn {
    width: 100%;
  }
  
  .check-record-card .record-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.75rem;
  }
  
  .record-actions {
    margin-top: 0.5rem;
  }
}
</style>
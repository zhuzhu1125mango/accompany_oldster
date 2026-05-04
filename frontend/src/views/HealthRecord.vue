<script setup>
import { ref, onMounted, computed } from 'vue'
import { useHealthRecordStore } from '../store/healthRecord'
import { useUserStore } from '../store/user'
import { useMessageStore } from '../store/message'
import FileUpload from '../components/FileUpload.vue'

const healthRecordStore = useHealthRecordStore()
const userStore = useUserStore()
const messageStore = useMessageStore()
const showAddRecordForm = ref(false)
const showCreateRecordForm = ref(false)
const currentUserId = computed(() => userStore.userInfo?.id)

// 上传的文件
const uploadedFiles = ref([])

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
    await healthRecordStore.fetchHealthRecord(currentUserId.value)
  }
})

const toggleAddRecordForm = () => {
  showAddRecordForm.value = !showAddRecordForm.value
  if (!showAddRecordForm.value) {
    // 重置表单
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

const handleUploadSuccess = (files) => {
  uploadedFiles.value = [...uploadedFiles.value, ...files]
}

const handleUploadError = (error) => {
  console.error('Upload error:', error)
}
</script>

<template>
  <div class="health-record">
    <div class="container">
      <h1>健康档案</h1>
      
      <div v-if="healthRecordStore.loading" class="loading">加载中...</div>
      <div v-else-if="!healthRecordStore.healthRecord" class="no-record">
        <p>暂无健康档案</p>
        <button @click="toggleCreateRecordForm" class="btn btn-primary">创建健康档案</button>
      </div>
      
      <!-- 创建健康档案表单 -->
      <div v-if="showCreateRecordForm" class="card">
        <div class="record-header">
          <h2>创建健康档案</h2>
        </div>
        <div class="form-group">
          <label for="bloodType">血型：</label>
          <input type="text" id="bloodType" v-model="healthRecordForm.bloodType" placeholder="例如：A型、B型、O型、AB型">
        </div>
        <div class="form-group">
          <label for="allergies">过敏史：</label>
          <input type="text" id="allergies" v-model="healthRecordForm.allergies" placeholder="请输入过敏史（如有）">
        </div>
        <div class="form-group">
          <label for="chronicDiseases">慢性病史：</label>
          <textarea id="chronicDiseases" v-model="healthRecordForm.chronicDiseases" placeholder="请输入慢性病史（如有）"></textarea>
        </div>
        <div class="form-group">
          <label for="emergencyContact">紧急联系人：</label>
          <input type="text" id="emergencyContact" v-model="healthRecordForm.emergencyContact" placeholder="请输入紧急联系人">
        </div>
        <div class="form-group">
          <label for="emergencyPhone">紧急联系电话：</label>
          <input type="text" id="emergencyPhone" v-model="healthRecordForm.emergencyPhone" placeholder="请输入紧急联系电话">
        </div>
        <div style="display: flex; gap: 1rem;">
          <button @click="createHealthRecord" class="btn btn-primary">保存档案</button>
          <button @click="toggleCreateRecordForm" class="btn btn-secondary">取消</button>
        </div>
      </div>
      
      <div v-else class="health-record-content">
        <div class="record-header">
          <h2>基本信息</h2>
        </div>
        
        <div class="basic-info">
          <div class="info-item">
            <label>姓名：</label>
            <span>{{ healthRecordStore.healthRecord.user?.name || healthRecordStore.healthRecord.user?.username }}</span>
          </div>
          <div class="info-item">
            <label>年龄：</label>
            <span>{{ healthRecordStore.healthRecord.user?.age || '-' }}</span>
          </div>
          <div class="info-item">
            <label>性别：</label>
            <span>{{ healthRecordStore.healthRecord.user?.gender === 1 ? '男' : (healthRecordStore.healthRecord.user?.gender === 2 ? '女' : '-') }}</span>
          </div>
          <div class="info-item">
            <label>血型：</label>
            <span>{{ healthRecordStore.healthRecord.bloodType }}</span>
          </div>
          <div class="info-item">
            <label>过敏史：</label>
            <span>{{ healthRecordStore.healthRecord.allergies || '无' }}</span>
          </div>
          <div class="info-item">
            <label>慢性病史：</label>
            <span>{{ healthRecordStore.healthRecord.chronicDiseases || '无' }}</span>
          </div>
        </div>
        
        <div class="record-section">
          <div class="section-header">
            <h2>健康检查记录</h2>
            <button @click="toggleAddRecordForm" class="btn btn-primary">
              {{ showAddRecordForm ? '取消' : '添加记录' }}
            </button>
          </div>
          
          <!-- 添加健康检查记录表单 -->
          <div v-if="showAddRecordForm" class="add-record-form">
            <div class="form-group">
              <label for="checkDate">检查日期：</label>
              <input type="date" id="checkDate" v-model="healthCheckRecord.checkDate" required>
            </div>
            <div class="form-group">
              <label for="checkType">检查类型：</label>
              <input type="text" id="checkType" v-model="healthCheckRecord.checkType" placeholder="例如：血常规、心电图等" required>
            </div>
            <div class="form-group">
              <label for="result">检查结果：</label>
              <textarea id="result" v-model="healthCheckRecord.result" rows="3" placeholder="请输入检查结果" required></textarea>
            </div>
            <div class="form-group">
              <label for="doctorAdvice">医生建议：</label>
              <textarea id="doctorAdvice" v-model="healthCheckRecord.doctorAdvice" rows="3" placeholder="请输入医生建议"></textarea>
            </div>
            
            <div class="form-group">
              <label>上传检查报告：</label>
              <FileUpload 
                :multiple accept="image/*,.pdf" @upload-success="handleUploadSuccess" @upload-error="handleUploadError" />
            </div>
            
            <button @click="addHealthCheckRecord" class="btn btn-success">保存记录</button>
          </div>
          
          <!-- 健康检查记录列表 -->
          <div class="health-check-records">
            <div v-for="record in healthRecordStore.healthCheckRecords" :key="record.id" class="check-record-card">
              <div class="record-header">
                <h3>{{ record.checkType }}</h3>
                <span class="check-date">{{ new Date(record.checkDate).toLocaleDateString() }}</span>
              </div>
              <div class="record-content">
                <div class="content-item">
                  <label>检查结果：</label>
                  <p>{{ record.result }}</p>
                </div>
                <div class="content-item">
                  <label>医生建议：</label>
                  <p>{{ record.doctorAdvice || '无' }}</p>
                </div>
              </div>
            </div>
            <div v-if="healthRecordStore.healthCheckRecords.length === 0" class="no-records">
              暂无健康检查记录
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
  background-color: #f8f9fa;
}

.container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 1rem;
}

.health-record h1 {
  text-align: center;
  margin-bottom: 2rem;
  color: #333;
  font-size: 2rem;
}

.health-record-content {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  padding: 2rem;
}

.record-header,
.section-header {
  margin-bottom: 1.5rem;
  padding-bottom: 0.75rem;
  border-bottom: 1px solid #eee;
}

.record-header h2,
.section-header h2 {
  margin: 0;
  color: #333;
  font-size: 1.2rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.basic-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
  margin-bottom: 2rem;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.info-item label {
  color: #666;
  font-weight: 500;
  font-size: 0.9rem;
}

.info-item span {
  color: #333;
  font-size: 1rem;
}

.add-record-form {
  background-color: #f8f9fa;
  padding: 1.5rem;
  border-radius: 8px;
  margin-bottom: 2rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #666;
  font-weight: 500;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.health-check-records {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.check-record-card {
  background-color: #f8f9fa;
  border-radius: 8px;
  padding: 1.5rem;
  transition: all 0.3s ease;
}

.check-record-card:hover {
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.check-record-card .record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid #eee;
}

.check-record-card .record-header h3 {
  margin: 0;
  color: #333;
  font-size: 1.1rem;
}

.check-date {
  background-color: #e7e9ff;
  color: #667eea;
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: 500;
}

.record-content {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.content-item {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.content-item label {
  color: #666;
  font-weight: 500;
  font-size: 0.9rem;
}

.content-item p {
  margin: 0;
  color: #333;
  line-height: 1.5;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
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
  margin-top: 1rem;
}

.btn-success:hover {
  background-color: #218838;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(40, 167, 69, 0.3);
}

.loading,
.no-record,
.no-records {
  text-align: center;
  padding: 4rem;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  color: #666;
  font-size: 1.1rem;
}

.no-record p {
  margin-bottom: 1.5rem;
}

.card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  padding: 2rem;
  margin-bottom: 2rem;
}

.btn-secondary {
  background-color: #6c757d;
  color: white;
}

.btn-secondary:hover {
  background-color: #5a6268;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(108, 117, 125, 0.3);
}

@media (max-width: 768px) {
  .health-record h1 {
    font-size: 1.5rem;
  }
  
  .health-record-content {
    padding: 1.5rem;
  }
  
  .basic-info {
    grid-template-columns: 1fr;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
}
</style>
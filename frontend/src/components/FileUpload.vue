<template>
  <div class="file-upload">
    <div 
      class="upload-area" 
      :class="{ 'dragover': isDragOver, 'has-files': files.length > 0 }"
      @dragover.prevent="handleDragOver"
      @dragleave.prevent="handleDragLeave"
      @drop.prevent="handleDrop"
      @click="triggerFileInput"
    >
      <input 
        ref="fileInput"
        type="file" 
        :multiple="multiple"
        :accept="accept"
        @change="handleFileChange"
        class="file-input"
      />
      
      <div v-if="files.length === 0" class="upload-placeholder">
        <div class="upload-icon">📁</div>
        <div class="upload-text">
          <p class="upload-title">点击或拖拽文件到这里</p>
          <p class="upload-hint">{{ getAcceptHint() }}</p>
        </div>
      </div>
      
      <div v-else class="file-list">
        <div v-for="(file, index) in files" :key="index" class="file-item">
          <div class="file-icon">{{ getFileIcon(file.type) }}</div>
          <div class="file-info">
            <div class="file-name">{{ file.name }}</div>
            <div class="file-size">{{ formatFileSize(file.size) }}</div>
          </div>
          <button 
            type="button" 
            class="file-remove" 
            @click.stop="removeFile(index)"
          >
            ×
          </button>
        </div>
      </div>
    </div>
    
    <div v-if="files.length > 0 && !disabled" class="upload-actions">
      <button type="button" class="btn btn-secondary" @click="clearFiles">
        清空
      </button>
      <button type="button" class="btn btn-primary" @click="uploadFiles" :disabled="uploading">
        {{ uploading ? '上传中...' : '上传' }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useMessageStore } from '../store/message'

const props = defineProps({
  multiple: {
    type: Boolean,
    default: false
  },
  accept: {
    type: String,
    default: 'image/*,.pdf,.doc,.docx'
  },
  maxSize: {
    type: Number,
    default: 10 * 1024 * 1024 // 10MB
  },
  disabled: {
    type: Boolean,
    default: false
  },
  uploadUrl: {
    type: String,
    default: '/api/upload'
  }
})

const emit = defineEmits(['upload-success', 'upload-error', 'files-selected'])

const messageStore = useMessageStore()
const fileInput = ref(null)
const isDragOver = ref(false)
const files = ref([])
const uploading = ref(false)

const triggerFileInput = () => {
  if (!props.disabled) {
    fileInput.value.click()
  }
}

const handleDragOver = () => {
  if (!props.disabled) {
    isDragOver.value = true
  }
}

const handleDragLeave = () => {
  isDragOver.value = false
}

const handleDrop = (event) => {
  if (!props.disabled) {
    isDragOver.value = false
    const droppedFiles = Array.from(event.dataTransfer.files)
    addFiles(droppedFiles)
  }
}

const handleFileChange = (event) => {
  const selectedFiles = Array.from(event.target.files)
  addFiles(selectedFiles)
  // 清空input以便再次选择相同文件
  event.target.value = ''
}

const addFiles = (newFiles) => {
  if (!props.multiple) {
    files.value = []
  }

  for (const file of newFiles) {
    // 验证文件大小
    if (file.size > props.maxSize) {
      messageStore.error(`文件 ${file.name} 超过大小限制`)
      continue
    }
    files.value.push(file)
  }

  emit('files-selected', files.value)
}

const removeFile = (index) => {
  files.value.splice(index, 1)
}

const clearFiles = () => {
  files.value = []
}

const uploadFiles = async () => {
  if (files.value.length === 0) return

  uploading.value = true
  try {
    // 模拟上传，实际项目中应该调用真实的API
    await new Promise(resolve => setTimeout(resolve, 1500))
    
    const uploadedFiles = files.value.map(file => ({
      name: file.name,
      size: file.size,
      type: file.type,
      url: URL.createObjectURL(file)
    }))
    
    emit('upload-success', uploadedFiles)
    messageStore.success('上传成功')
    files.value = []
  } catch (error) {
    emit('upload-error', error)
    messageStore.error('上传失败')
  } finally {
    uploading.value = false
  }
}

const getAcceptHint = () => {
  const hints = []
  if (props.accept.includes('image')) {
    hints.push('图片')
  }
  if (props.accept.includes('pdf')) {
    hints.push('PDF')
  }
  if (props.accept.includes('doc')) {
    hints.push('Word文档')
  }
  const maxSizeMB = (props.maxSize / (1024 * 1024)).toFixed(0)
  return `${hints.join('、')}，单个文件不超过${maxSizeMB}MB`
}

const getFileIcon = (mimeType) => {
  if (mimeType.startsWith('image/')) return '🖼️'
  if (mimeType.includes('pdf')) return '📄'
  if (mimeType.includes('word') || mimeType.includes('document')) return '📝'
  return '📁'
}

const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}
</script>

<style scoped>
.file-upload {
  width: 100%;
}

.upload-area {
  border: 2px dashed var(--border-color);
  border-radius: var(--border-radius-md);
  padding: 2rem;
  text-align: center;
  cursor: pointer;
  transition: all var(--transition-fast);
  background-color: white;
}

.upload-area:hover {
  border-color: var(--primary-color);
  background-color: rgba(124, 131, 253, 0.05);
}

.upload-area.dragover {
  border-color: var(--primary-color);
  background-color: rgba(124, 131, 253, 0.1);
}

.upload-area.has-files {
  cursor: default;
}

.file-input {
  display: none;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
}

.upload-icon {
  font-size: 3rem;
}

.upload-text {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.upload-title {
  color: var(--text-primary);
  font-weight: 500;
  margin: 0;
}

.upload-hint {
  color: var(--text-secondary);
  font-size: 0.875rem;
  margin: 0;
}

.file-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.file-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem;
  background-color: var(--background-color);
  border-radius: var(--border-radius-sm);
}

.file-icon {
  font-size: 1.5rem;
}

.file-info {
  flex: 1;
  text-align: left;
}

.file-name {
  color: var(--text-primary);
  font-weight: 500;
  font-size: 0.9rem;
}

.file-size {
  color: var(--text-secondary);
  font-size: 0.8rem;
}

.file-remove {
  background: none;
  border: none;
  font-size: 1.25rem;
  color: var(--text-secondary);
  cursor: pointer;
  padding: 0.25rem 0.5rem;
  transition: color var(--transition-fast);
}

.file-remove:hover {
  color: var(--error-color);
}

.upload-actions {
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
  margin-top: 1rem;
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

.btn-primary:hover:not(:disabled) {
  background-color: var(--primary-dark);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background-color: var(--border-color);
  color: var(--text-primary);
}

.btn-secondary:hover {
  background-color: #d1d5db;
}
</style>

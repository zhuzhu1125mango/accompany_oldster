<script setup>
import { ref, watch, computed } from 'vue'

const props = defineProps({
  message: {
    type: String,
    default: ''
  },
  type: {
    type: String,
    default: 'info',
    validator: (value) => ['success', 'error', 'warning', 'info'].includes(value)
  },
  duration: {
    type: Number,
    default: 3000
  },
  visible: {
    type: Boolean,
    default: false
  },
  code: {
    type: Number,
    default: null
  },
  details: {
    type: Array,
    default: () => []
  },
  requestId: {
    type: String,
    default: null
  },
  showDetails: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['close'])

const isVisible = ref(false)
const showMore = ref(false)

watch(() => props.visible, (newVal) => {
  isVisible.value = newVal
  showMore.value = false
  if (newVal && props.duration > 0) {
    setTimeout(() => {
      close()
    }, props.duration)
  }
})

const close = () => {
  isVisible.value = false
  emit('close')
}

const getIcon = () => {
  switch (props.type) {
    case 'success': return '✓'
    case 'error': return '✕'
    case 'warning': return '⚠'
    case 'info': return 'ℹ'
    default: return 'ℹ'
  }
}

const getTypeClass = () => {
  return `toast-${props.type}`
}

const hasDetails = computed(() => {
  return props.details && props.details.length > 0
})
</script>

<template>
  <Transition name="toast">
    <div v-if="isVisible" class="toast-overlay" @click="close">
      <div class="toast-container" @click.stop>
        <div :class="['toast', getTypeClass()]">
          <div class="toast-icon">
            {{ getIcon() }}
          </div>
          <div class="toast-content">
            <div class="toast-message">
              {{ message }}
            </div>
            <div v-if="code" class="toast-code">
              错误码: {{ code }}
            </div>
            <div v-if="hasDetails && showMore" class="toast-details">
              <div class="details-header">详细信息:</div>
              <ul class="details-list">
                <li v-for="(detail, index) in details" :key="index">
                  <span class="detail-field">{{ detail.field }}:</span>
                  <span class="detail-message">{{ detail.message }}</span>
                </li>
              </ul>
            </div>
            <div v-if="requestId" class="toast-request-id">
              请求ID: {{ requestId }}
            </div>
            <button 
              v-if="hasDetails && !showMore" 
              class="show-details-btn"
              @click="showMore = true"
            >
              查看详情
            </button>
          </div>
          <button class="toast-close" @click="close">×</button>
        </div>
      </div>
    </div>
  </Transition>
</template>

<style scoped>
.toast-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  z-index: 9999;
  pointer-events: none;
  padding-top: 80px;
}

.toast-container {
  pointer-events: auto;
}

.toast {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px 20px;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.18);
  min-width: 320px;
  max-width: 500px;
  position: relative;
}

.toast-success {
  background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
  color: white;
}

.toast-error {
  background: linear-gradient(135deg, #dc3545 0%, #fd7e14 100%);
  color: white;
}

.toast-warning {
  background: linear-gradient(135deg, #ffc107 0%, #fd7e14 100%);
  color: #212529;
}

.toast-info {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.toast-icon {
  font-size: 24px;
  font-weight: bold;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  flex-shrink: 0;
}

.toast-content {
  flex: 1;
  font-size: 14px;
  line-height: 1.6;
}

.toast-message {
  font-weight: 500;
  font-size: 15px;
  margin-bottom: 4px;
}

.toast-code {
  font-size: 12px;
  opacity: 0.85;
  margin-bottom: 4px;
}

.toast-request-id {
  font-size: 11px;
  opacity: 0.7;
  margin-top: 8px;
  font-family: monospace;
}

.toast-details {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}

.details-header {
  font-size: 12px;
  font-weight: 600;
  margin-bottom: 4px;
}

.details-list {
  margin: 0;
  padding-left: 16px;
  font-size: 12px;
}

.details-list li {
  margin-bottom: 2px;
}

.detail-field {
  font-weight: 600;
}

.detail-message {
  margin-left: 4px;
}

.show-details-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: inherit;
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
  cursor: pointer;
  margin-top: 8px;
  transition: background 0.2s;
}

.show-details-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.toast-close {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: inherit;
  opacity: 0.7;
  transition: opacity 0.2s;
  padding: 0;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.toast-close:hover {
  opacity: 1;
}

.toast-enter-active,
.toast-leave-active {
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}

.toast-enter-from {
  opacity: 0;
  transform: translateY(-30px) scale(0.95);
}

.toast-leave-to {
  opacity: 0;
  transform: translateY(-30px) scale(0.95);
}

@media (max-width: 768px) {
  .toast {
    min-width: auto;
    max-width: calc(100% - 32px);
    margin: 0 16px;
    padding: 14px 16px;
  }
  
  .toast-icon {
    width: 36px;
    height: 36px;
    font-size: 20px;
  }
  
  .toast-message {
    font-size: 14px;
  }
}
</style>
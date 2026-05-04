<script setup>import { ref, watch } from 'vue';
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
 }
});
const emit = defineEmits(['close']);
const isVisible = ref(false);
watch(() => props.visible, (newVal) => {
 isVisible.value = newVal;
 if (newVal && props.duration > 0) {
 setTimeout(() => {
 close();
 }, props.duration);
 }
});
const close = () => {
 isVisible.value = false;
 emit('close');
};
const getIcon = () => {
 switch (props.type) {
 case 'success': return '✓';
 case 'error': return '✕';
 case 'warning': return '⚠';
 case 'info': return 'ℹ';
 default: return 'ℹ';
 }
};
const getTypeClass = () => {
 return `toast-${props.type}`;
};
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
            {{ message }}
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
  align-items: center;
  gap: 12px;
  padding: 12px 20px;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  min-width: 300px;
  max-width: 450px;
  position: relative;
}

.toast-success {
  background-color: rgba(40, 167, 69, 0.95);
  color: white;
}

.toast-error {
  background-color: rgba(220, 53, 69, 0.95);
  color: white;
}

.toast-warning {
  background-color: rgba(255, 193, 7, 0.95);
  color: #333;
}

.toast-info {
  background-color: rgba(102, 126, 234, 0.95);
  color: white;
}

.toast-icon {
  font-size: 20px;
  font-weight: bold;
  width: 32px;
  height: 32px;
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
  line-height: 1.5;
}

.toast-close {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: inherit;
  opacity: 0.8;
  transition: opacity 0.2s;
  padding: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.toast-close:hover {
  opacity: 1;
}

.toast-enter-active,
.toast-leave-active {
  transition: all 0.3s ease;
}

.toast-enter-from {
  opacity: 0;
  transform: translateY(-20px);
}

.toast-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

@media (max-width: 768px) {
  .toast {
    min-width: auto;
    max-width: calc(100% - 32px);
    margin: 0 16px;
  }
}
</style>
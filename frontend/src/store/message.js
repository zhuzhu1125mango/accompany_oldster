import { defineStore } from 'pinia'

export const useMessageStore = defineStore('message', {
  state: () => ({
    message: '',
    type: 'info',
    visible: false,
    duration: 3000,
    code: null,
    details: [],
    requestId: null
  }),
  actions: {
    show(message, type = 'info', duration = 3000) {
      this.message = message
      this.type = type
      this.duration = duration
      this.code = null
      this.details = []
      this.requestId = null
      this.visible = true
      
      if (duration > 0) {
        setTimeout(() => {
          this.hide()
        }, duration)
      }
    },
    success(message, duration = 3000) {
      this.show(message, 'success', duration)
    },
    error(message, duration = 5000) {
      this.show(message, 'error', duration)
    },
    errorWithDetails(errorResponse) {
      this.message = errorResponse.message || '操作失败'
      this.type = 'error'
      this.duration = 8000
      this.code = errorResponse.code || null
      this.details = errorResponse.details || []
      this.requestId = errorResponse.requestId || null
      this.visible = true
      
      setTimeout(() => {
        this.hide()
      }, this.duration)
    },
    warning(message, duration = 4000) {
      this.show(message, 'warning', duration)
    },
    info(message, duration = 3000) {
      this.show(message, 'info', duration)
    },
    hide() {
      this.visible = false
    }
  }
})
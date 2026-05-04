import { defineStore } from 'pinia'

export const useMessageStore = defineStore('message', {
  state: () => ({
    message: '',
    type: 'info',
    visible: false
  }),
  actions: {
    show(message, type = 'info', duration = 3000) {
      this.message = message
      this.type = type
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
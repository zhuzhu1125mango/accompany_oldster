import { defineStore } from 'pinia'
import api from '../utils/api'

// 默认轮播图作为后备方案 - 使用本地路径
// 用户需要将图片放入 frontend/public/carousels/ 文件夹中
const defaultCarousels = [
  {
    id: 1,
    imageUrl: '/carousels/carousel1.jpg',
    title: '专业陪诊服务',
    description: '为老年人提供专业、贴心的陪诊服务，让就医更加安心、便捷',
    linkUrl: '/services'
  },
  {
    id: 2,
    imageUrl: '/carousels/carousel2.jpg',
    title: '关爱老人健康',
    description: '关注老年人健康，让生活更美好',
    linkUrl: '/services'
  },
  {
    id: 3,
    imageUrl: '/carousels/carousel3.jpg',
    title: '优质医疗资源',
    description: '连接优质医疗资源，守护老人健康',
    linkUrl: '/hospitals'
  },
  {
    id: 4,
    imageUrl: '/carousels/carousel4.jpg',
    title: '全程贴心陪伴',
    description: '从挂号到取药，全程专业陪伴',
    linkUrl: '/services'
  }
]

export const useCarouselStore = defineStore('carousel', {
  state: () => ({
    carousels: [],
    loading: false,
    error: null
  }),
  actions: {
    async fetchCarousels() {
      this.loading = true
      this.error = null
      try {
        const response = await api.get('/carousels')
        const data = Array.isArray(response.data) ? response.data : []
        // 如果后端没有返回轮播图数据，使用默认轮播图
        this.carousels = data.length > 0 ? data : defaultCarousels
      } catch (error) {
        this.error = error.response?.data?.error || '获取轮播图失败'
        // 出错时也使用默认轮播图
        this.carousels = defaultCarousels
      } finally {
        this.loading = false
      }
    }
  }
})
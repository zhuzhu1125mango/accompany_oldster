<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'

const props = defineProps({
  carousels: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['navigate'])

const currentIndex = ref(0)
const isAnimating = ref(false)
let autoplayInterval = null

const gradientColors = [
  'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
  'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
  'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
  'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
]

const defaultCarousels = [
  { id: 1, imageUrl: '/carousels/carousel1.jpg', title: '专业陪诊服务', description: '为老年人提供专业、贴心的陪诊服务，让就医更加安心、便捷', linkUrl: '/services' },
  { id: 2, imageUrl: '/carousels/carousel2.jpg', title: '关爱老人健康', description: '关注老年人健康，让生活更美好', linkUrl: '/services' },
  { id: 3, imageUrl: '/carousels/carousel3.jpg', title: '优质医疗资源', description: '连接优质医疗资源，守护老人健康', linkUrl: '/services' },
  { id: 4, imageUrl: '/carousels/carousel4.jpg', title: '全程贴心陪伴', description: '从挂号到取药，全程专业陪伴', linkUrl: '/services' }
]

const displayCarousels = computed(() => {
  if (!props.carousels || props.carousels.length === 0) {
    return defaultCarousels
  }
  return props.carousels
})

const nextSlide = () => {
  if (isAnimating.value || displayCarousels.value.length <= 1) return
  isAnimating.value = true
  currentIndex.value = (currentIndex.value + 1) % displayCarousels.value.length
  setTimeout(() => { isAnimating.value = false }, 500)
}

const prevSlide = () => {
  if (isAnimating.value || displayCarousels.value.length <= 1) return
  isAnimating.value = true
  currentIndex.value = currentIndex.value === 0 ? displayCarousels.value.length - 1 : currentIndex.value - 1
  setTimeout(() => { isAnimating.value = false }, 500)
}

const goToSlide = (index) => {
  if (isAnimating.value || index === currentIndex.value) return
  isAnimating.value = true
  currentIndex.value = index
  setTimeout(() => { isAnimating.value = false }, 500)
}

const startAutoplay = () => {
  if (autoplayInterval) clearInterval(autoplayInterval)
  autoplayInterval = setInterval(nextSlide, 4000)
}

const stopAutoplay = () => {
  if (autoplayInterval) {
    clearInterval(autoplayInterval)
    autoplayInterval = null
  }
}

onMounted(() => {
  if (displayCarousels.value.length > 1) startAutoplay()
})

onUnmounted(() => {
  stopAutoplay()
})

const handleLinkClick = (linkUrl) => {
  if (linkUrl) emit('navigate', linkUrl)
}

const getGradient = (index) => gradientColors[index % gradientColors.length]
</script>

<template>
  <div class="carousel-container" @mouseenter="stopAutoplay" @mouseleave="startAutoplay">
    <div v-if="loading" class="carousel-wrapper carousel-loading">
      <div class="loading-spinner"></div>
      <p>加载中...</p>
    </div>
    <div v-else class="carousel-wrapper">
      <div class="carousel-track" :style="{ transform: `translateX(-${currentIndex * 100}%)` }" :class="{ animating: isAnimating }">
        <div 
          v-for="(item, index) in displayCarousels" 
          :key="item.id" 
          class="carousel-slide"
          :style="{ background: getGradient(index) }"
          @click="handleLinkClick(item.linkUrl)"
        >
          <img 
            :src="item.imageUrl" 
            :alt="item.title" 
            class="carousel-image"
            @error="(e) => e.target.style.display = 'none'"
          />
          <div class="carousel-overlay">
            <div class="carousel-content">
              <h3 class="carousel-title">{{ item.title }}</h3>
              <p class="carousel-description">{{ item.description }}</p>
            </div>
          </div>
        </div>
      </div>
      
      <button v-if="displayCarousels.length > 1" class="carousel-btn carousel-btn-prev" @click.stop="prevSlide">
        <span class="btn-icon">‹</span>
      </button>
      <button v-if="displayCarousels.length > 1" class="carousel-btn carousel-btn-next" @click.stop="nextSlide">
        <span class="btn-icon">›</span>
      </button>
      
      <div v-if="displayCarousels.length > 1" class="carousel-indicators">
        <button 
          v-for="(_, index) in displayCarousels" 
          :key="index" 
          class="indicator-btn"
          :class="{ active: index === currentIndex }"
          @click.stop="goToSlide(index)"
        ></button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.carousel-container {
  position: relative;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  overflow: hidden;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.carousel-wrapper {
  position: relative;
  width: 100%;
  height: 400px;
}

.carousel-track {
  display: flex;
  height: 100%;
  transition: transform 0.5s ease-in-out;
}

.carousel-track.animating {
  transition: transform 0.5s ease-in-out;
}

.carousel-slide {
  flex: 0 0 100%;
  position: relative;
  height: 100%;
  cursor: pointer;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.carousel-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(0, 0, 0, 0.6) 0%, rgba(0, 0, 0, 0.3) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.carousel-content {
  text-align: center;
  color: white;
  padding: 2rem;
}

.carousel-title {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 1rem;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
}

.carousel-description {
  font-size: 1.2rem;
  opacity: 0.9;
  max-width: 600px;
  margin: 0 auto;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.3);
}

.carousel-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 48px;
  height: 48px;
  background: rgba(255, 255, 255, 0.2);
  border: none;
  border-radius: 50%;
  color: white;
  font-size: 1.5rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  backdrop-filter: blur(4px);
}

.carousel-btn:hover {
  background: rgba(255, 255, 255, 0.4);
  transform: translateY(-50%) scale(1.1);
}

.carousel-btn-prev {
  left: 1rem;
}

.carousel-btn-next {
  right: 1rem;
}

.btn-icon {
  font-weight: bold;
}

.carousel-indicators {
  position: absolute;
  bottom: 1.5rem;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 0.75rem;
}

.indicator-btn {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.5);
  background: transparent;
  cursor: pointer;
  transition: all 0.3s ease;
}

.indicator-btn:hover {
  background: rgba(255, 255, 255, 0.5);
}

.indicator-btn.active {
  background: white;
  border-color: white;
}

.carousel-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 4px solid rgba(136, 152, 170, 0.2);
  border-top-color: #8898aa;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .carousel-wrapper { height: 280px; }
  .carousel-title { font-size: 1.75rem; }
  .carousel-description { font-size: 1rem; }
  .carousel-btn { width: 40px; height: 40px; font-size: 1.25rem; }
  .carousel-btn-prev { left: 0.5rem; }
  .carousel-btn-next { right: 0.5rem; }
}

@media (max-width: 480px) {
  .carousel-wrapper { height: 220px; }
  .carousel-title { font-size: 1.5rem; }
  .carousel-description { font-size: 0.9rem; padding: 0 1rem; }
  .indicator-btn { width: 10px; height: 10px; }
}
</style>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { useServiceStore } from '../store/service'
import { useCarouselStore } from '../store/carousel'
import Carousel from '../components/Carousel.vue'

const router = useRouter()
const userStore = useUserStore()
const serviceStore = useServiceStore()
const carouselStore = useCarouselStore()

const featuredServices = ref([])

onMounted(async () => {
  await Promise.all([
    serviceStore.loadServices(),
    carouselStore.fetchCarousels()
  ])
  featuredServices.value = serviceStore.services.slice(0, 6)
})

const goToLogin = () => {
  router.push('/login')
}

const goToServices = () => {
  router.push('/services')
}

const goToServiceDetail = (serviceId) => {
  router.push(`/service/${serviceId}`)
}

// 服务特色模块跳转函数
const goToProfessionalService = () => {
  router.push('/services')
}

const goToHealthRecord = () => {
  router.push('/health-record')
}

const goToAppointment = () => {
  router.push('/appointment')
}

const goToEvaluations = () => {
  router.push('/evaluations')
}
</script>

<template>
  <div class="home-page">
    <section class="hero-section">
      <div class="hero-bg">
        <div class="bg-circle bg-circle-1"></div>
        <div class="bg-circle bg-circle-2"></div>
        <div class="bg-circle bg-circle-3"></div>
        <div class="bg-circle bg-circle-4"></div>
      </div>
      
      <div class="container hero-container">
        <Carousel 
          :carousels="carouselStore.carousels" 
          :loading="carouselStore.loading"
          @navigate="(url) => router.push(url)" 
        />
        
        <div class="hero-content">
          <div class="hero-icon">💝</div>
          <h1 class="hero-title">社区老人陪诊系统</h1>
          <p class="hero-subtitle">为老年人提供专业、贴心的陪诊服务，让就医更加安心、便捷</p>
          <div class="hero-actions">
            <button v-if="!userStore.isLoggedIn" @click="goToLogin" class="btn btn-primary btn-lg">
              <span class="btn-icon">🔐</span>
              <span>立即登录</span>
            </button>
            <button v-else @click="goToServices" class="btn btn-primary btn-lg">
              <span class="btn-icon">🏥</span>
              <span>浏览服务</span>
            </button>
            <button @click="goToServices" class="btn btn-secondary btn-lg">
              <span class="btn-icon">📋</span>
              <span>了解更多</span>
            </button>
          </div>
        </div>
        
        <div class="hero-stats">
          <div class="stat-item">
            <div class="stat-icon">👴</div>
            <div class="stat-value">500+</div>
            <div class="stat-label">服务老人</div>
          </div>
          <div class="stat-item">
            <div class="stat-icon">👩‍⚕️</div>
            <div class="stat-value">50+</div>
            <div class="stat-label">专业陪诊员</div>
          </div>
          <div class="stat-item">
            <div class="stat-icon">⭐</div>
            <div class="stat-value">4.9</div>
            <div class="stat-label">服务评分</div>
          </div>
        </div>
      </div>
    </section>

    <section class="features-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">服务特色</h2>
          <p class="section-description">我们致力于为每一位老人提供最贴心的服务</p>
        </div>
        
        <div class="features-grid">
          <div class="feature-card feature-card-primary" @click="goToProfessionalService">
            <div class="feature-icon">🏥</div>
            <h3 class="feature-title">专业陪诊</h3>
            <p class="feature-desc">经验丰富的陪诊员全程陪伴，协助挂号、就诊、取药</p>
          </div>
          
          <div class="feature-card feature-card-success" @click="goToHealthRecord">
            <div class="feature-icon">📋</div>
            <h3 class="feature-title">健康档案</h3>
            <p class="feature-desc">建立个人健康档案，记录每次就医信息，方便复诊参考</p>
          </div>
          
          <div class="feature-card feature-card-info" @click="goToAppointment">
            <div class="feature-icon">📱</div>
            <h3 class="feature-title">在线预约</h3>
            <p class="feature-desc">便捷的在线预约系统，随时预约服务，一键下单</p>
          </div>
          
          <div class="feature-card feature-card-warning" @click="goToEvaluations">
            <div class="feature-icon">⭐</div>
            <h3 class="feature-title">服务评价</h3>
            <p class="feature-desc">透明的服务评价体系，选择放心服务，安心就医</p>
          </div>
        </div>
      </div>
    </section>

    <section class="services-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">热门服务</h2>
          <p class="section-description">精选优质服务，满足您的不同需求</p>
          <button @click="goToServices" class="btn btn-outline btn-sm">
            查看全部服务
          </button>
        </div>
        
        <div v-if="!serviceStore.loading" class="services-grid">
          <div 
            v-for="service in featuredServices" 
            :key="service.id" 
            class="service-card"
            @click="goToServiceDetail(service.id)"
          >
            <div class="service-header">
              <div class="service-icon">🏥</div>
              <span class="service-tag" :class="service.type === '门诊陪诊' ? 'tag-primary' : service.type === '住院陪护' ? 'tag-success' : 'tag-info'">
                {{ service.type }}
              </span>
            </div>
            <h3 class="service-name">{{ service.name }}</h3>
            <p class="service-desc">{{ service.description }}</p>
            <div class="service-footer">
              <div class="service-price">
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ service.price }}</span>
                <span class="price-unit">/{{ service.unit }}</span>
              </div>
              <button class="btn btn-primary btn-sm">立即预约</button>
            </div>
          </div>
        </div>
        
        <div v-else class="loading-center">
          <div class="loading"></div>
          <p class="loading-text">加载中...</p>
        </div>
      </div>
    </section>

    <section class="testimonials-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">用户评价</h2>
          <p class="section-description">听听老人们怎么说</p>
        </div>
        
        <div class="testimonials-grid">
          <div class="testimonial-card">
            <div class="testimonial-content">
              <div class="stars">⭐⭐⭐⭐⭐</div>
              <p>"陪诊员非常细心，全程照顾得很好，让我老伴儿看病不再发愁了！"</p>
            </div>
            <div class="testimonial-author">
              <div class="author-avatar">王</div>
              <div class="author-info">
                <div class="author-name">王阿姨</div>
                <div class="author-role">老人用户</div>
              </div>
            </div>
          </div>
          
          <div class="testimonial-card">
            <div class="testimonial-content">
              <div class="stars">⭐⭐⭐⭐⭐</div>
              <p>"服务很专业，预约方便，陪诊员准时到达，态度也很好！"</p>
            </div>
            <div class="testimonial-author">
              <div class="author-avatar">李</div>
              <div class="author-info">
                <div class="author-name">李先生</div>
                <div class="author-role">家属</div>
              </div>
            </div>
          </div>
          
          <div class="testimonial-card">
            <div class="testimonial-content">
              <div class="stars">⭐⭐⭐⭐⭐</div>
              <p>"健康档案功能很实用，可以随时查看以前的就医记录！"</p>
            </div>
            <div class="testimonial-author">
              <div class="author-avatar">张</div>
              <div class="author-info">
                <div class="author-name">张叔叔</div>
                <div class="author-role">老人用户</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="cta-section">
      <div class="container">
        <div class="cta-content">
          <h2 class="cta-title">开始您的陪诊之旅</h2>
          <p class="cta-desc">立即注册，享受专业贴心的陪诊服务</p>
          <div class="cta-actions">
            <button v-if="!userStore.isLoggedIn" @click="goToLogin" class="btn btn-primary btn-lg">
              <span class="btn-icon">🚀</span>
              <span>开始使用</span>
            </button>
            <button v-else @click="goToServices" class="btn btn-primary btn-lg">
              <span class="btn-icon">🏥</span>
              <span>预约服务</span>
            </button>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.home-page {
  min-height: 100vh;
}

.hero-section {
  position: relative;
  padding: 5rem 0;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
}

.bg-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.15;
}

.bg-circle-1 {
  width: 300px;
  height: 300px;
  background: #FFD966;
  top: -100px;
  right: -50px;
}

.bg-circle-2 {
  width: 200px;
  height: 200px;
  background: #F8BBD9;
  bottom: -50px;
  left: -30px;
}

.bg-circle-3 {
  width: 150px;
  height: 150px;
  background: #BBDEFB;
  top: 50%;
  left: 20%;
}

.bg-circle-4 {
  width: 100px;
  height: 100px;
  background: #AED581;
  bottom: 20%;
  right: 25%;
}

.hero-container {
  position: relative;
  z-index: 1;
  text-align: center;
  padding-bottom: 2rem;
}

.hero-content {
  max-width: 700px;
  margin: 0 auto 3rem;
}

.hero-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.hero-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: white;
  margin-bottom: 1rem;
  letter-spacing: -0.025em;
}

.hero-subtitle {
  font-size: 1.25rem;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 2rem;
  line-height: 1.6;
}

.hero-actions {
  display: flex;
  justify-content: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.btn-lg {
  padding: 1rem 2rem;
  font-size: 1.1rem;
}

.btn-icon {
  font-size: 1.1rem;
}

.hero-stats {
  display: flex;
  justify-content: center;
  gap: 3rem;
  flex-wrap: wrap;
  padding-top: 2rem;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}

.stat-item {
  text-align: center;
  min-width: 100px;
}

.stat-icon {
  font-size: 2rem;
  margin-bottom: 0.5rem;
}

.stat-value {
  font-size: 1.75rem;
  font-weight: 700;
  color: white;
}

.stat-label {
  font-size: 0.9rem;
  color: rgba(255, 255, 255, 0.8);
}

.features-section {
  padding: 4rem 0;
  background: var(--background-warm);
}

.section-header {
  text-align: center;
  margin-bottom: 3rem;
}

.section-title {
  font-size: 2rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 0.75rem;
}

.section-description {
  font-size: 1rem;
  color: var(--text-secondary);
  margin-bottom: 1rem;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1.5rem;
}

.feature-card {
  padding: 2rem;
  border-radius: 20px;
  text-align: center;
  transition: all 0.3s ease;
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.feature-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-lg);
}

.feature-card-primary {
  background: linear-gradient(135deg, rgba(245, 166, 35, 0.1) 0%, rgba(230, 126, 34, 0.05) 100%);
}

.feature-card-success {
  background: linear-gradient(135deg, rgba(124, 179, 66, 0.1) 0%, rgba(85, 139, 47, 0.05) 100%);
}

.feature-card-info {
  background: linear-gradient(135deg, rgba(66, 165, 245, 0.1) 0%, rgba(66, 165, 245, 0.05) 100%);
}

.feature-card-warning {
  background: linear-gradient(135deg, rgba(244, 143, 177, 0.1) 0%, rgba(244, 143, 177, 0.05) 100%);
}

.feature-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.feature-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 0.75rem;
}

.feature-desc {
  font-size: 0.95rem;
  color: var(--text-secondary);
  line-height: 1.6;
  margin: 0;
}

.services-section {
  padding: 4rem 0;
  background: white;
}

.section-header {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.services-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
}

.service-card {
  padding: 1.75rem;
  background: var(--background-warm);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid var(--border-color);
}

.service-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
  border-color: var(--primary-light);
}

.service-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.service-icon {
  font-size: 2.5rem;
}

.service-tag {
  font-size: 0.8rem;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
}

.service-name {
  font-size: 1.25rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 0.75rem;
}

.service-desc {
  font-size: 0.95rem;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 1.25rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.service-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.service-price {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.price-symbol {
  font-size: 1rem;
  color: var(--primary-dark);
}

.price-value {
  font-size: 1.75rem;
  font-weight: 700;
  color: var(--primary-dark);
}

.price-unit {
  font-size: 0.875rem;
  color: var(--text-secondary);
}

.btn-sm {
  padding: 0.5rem 1rem;
  font-size: 0.9rem;
}

.loading-center {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem;
}

.loading-text {
  margin-top: 1rem;
  color: var(--text-secondary);
}

.testimonials-section {
  padding: 4rem 0;
  background: linear-gradient(135deg, #FCE4EC 0%, #E3F2FD 100%);
}

.testimonials-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
}

.testimonial-card {
  padding: 1.75rem;
  background: white;
  border-radius: 20px;
  box-shadow: var(--shadow-sm);
  transition: all 0.3s ease;
}

.testimonial-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.testimonial-content {
  margin-bottom: 1.5rem;
}

.stars {
  font-size: 1.25rem;
  margin-bottom: 1rem;
}

.testimonial-content p {
  font-size: 0.95rem;
  color: var(--text-secondary);
  line-height: 1.6;
  font-style: italic;
}

.testimonial-author {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.author-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: var(--primary-gradient);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
  font-weight: 600;
}

.author-info {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-primary);
}

.author-role {
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.cta-section {
  padding: 4rem 0;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  text-align: center;
}

.cta-content {
  max-width: 600px;
  margin: 0 auto;
}

.cta-title {
  font-size: 2rem;
  font-weight: 600;
  color: white;
  margin-bottom: 0.75rem;
}

.cta-desc {
  font-size: 1.1rem;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 2rem;
}

.cta-actions {
  display: flex;
  justify-content: center;
  gap: 1rem;
}

@media (max-width: 768px) {
  .hero-section {
    padding: 3.5rem 0;
  }
  
  .hero-title {
    font-size: 2rem;
  }
  
  .hero-subtitle {
    font-size: 1.1rem;
  }
  
  .hero-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .hero-stats {
    gap: 1.5rem;
  }
  
  .stat-value {
    font-size: 1.5rem;
  }
  
  .section-title {
    font-size: 1.75rem;
  }
  
  .features-grid,
  .services-grid,
  .testimonials-grid {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
  
  .feature-card,
  .service-card,
  .testimonial-card {
    padding: 1.5rem;
  }
  
  .cta-title {
    font-size: 1.75rem;
  }
  
  .cta-actions {
    flex-direction: column;
    align-items: center;
  }
}

@media (max-width: 480px) {
  .hero-icon {
    font-size: 3rem;
  }
  
  .hero-title {
    font-size: 1.75rem;
  }
  
  .hero-subtitle {
    font-size: 1rem;
  }
  
  .btn-lg {
    padding: 0.875rem 1.5rem;
    font-size: 1rem;
  }
  
  .stat-item {
    min-width: 80px;
  }
  
  .stat-value {
    font-size: 1.3rem;
  }
  
  .service-price .price-value {
    font-size: 1.5rem;
  }
}
</style>
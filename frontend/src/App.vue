<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from './store/user'
import { useMessageStore } from './store/message'
import { api } from './store/user'
import MessageToast from './components/MessageToast.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const messageStore = useMessageStore()

const isLoggedIn = computed(() => userStore.isLoggedIn)
const isCompanion = computed(() => userStore.userInfo?.role === 'companion')
const isCommunityAdmin = computed(() => userStore.userInfo?.role === 'community_admin')
const isSystemAdmin = computed(() => userStore.userInfo?.role === 'system_admin')
const isAdmin = computed(() => isCommunityAdmin.value || isSystemAdmin.value)
const isElderly = computed(() => userStore.userInfo?.role === 'elderly_user')
const userPoints = computed(() => userStore.userInfo?.points || 0)
const unreadNotificationCount = ref(0)
const isMobileMenuOpen = ref(false)

const isAuthPage = computed(() => {
  const authRoutes = ['login', 'register']
  return authRoutes.includes(route.name)
})

const fetchUnreadCount = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const response = await api.get('/notifications/unread-count')
    unreadNotificationCount.value = response.data?.count || 0
  } catch (error) {
    unreadNotificationCount.value = 0
  }
}

const logout = () => {
  userStore.logout()
  router.push('/login')
}

const toggleMobileMenu = () => {
  isMobileMenuOpen.value = !isMobileMenuOpen.value
}

onMounted(() => {
  fetchUnreadCount()
})
</script>

<template>
  <div class="app-container">
    <template v-if="!isAuthPage">
      <nav class="navbar-main">
        <div class="container">
          <div class="navbar-header">
            <a href="/" class="navbar-brand">
              <span class="brand-icon">💝</span>
              <span class="brand-text">社区陪诊</span>
            </a>
            <button class="navbar-toggle" @click="toggleMobileMenu">
              <span class="toggle-icon">{{ isMobileMenuOpen ? '✕' : '☰' }}</span>
            </button>
          </div>
          
          <div class="navbar-menu" :class="{ 'navbar-menu-active': isMobileMenuOpen }">
            <ul class="menu-items">
              <li class="menu-item">
                <a href="/" class="menu-link" :class="{ active: route.path === '/' }">
                  <span class="menu-icon">🏠</span>
                  <span class="menu-text">首页</span>
                </a>
              </li>
              <li class="menu-item">
                <a href="/services" class="menu-link" :class="{ active: route.path.startsWith('/services') }">
                  <span class="menu-icon">🏥</span>
                  <span class="menu-text">服务列表</span>
                </a>
              </li>
              <li class="menu-item" v-if="isLoggedIn && (isCompanion || isAdmin)">
                <a href="/orders" class="menu-link" :class="{ active: route.path.startsWith('/orders') }">
                  <span class="menu-icon">📋</span>
                  <span class="menu-text">我的订单</span>
                </a>
              </li>
              <li class="menu-item" v-if="isLoggedIn && isElderly">
                <a href="/health-record" class="menu-link" :class="{ active: route.path.startsWith('/health-record') }">
                  <span class="menu-icon">📊</span>
                  <span class="menu-text">健康档案</span>
                </a>
              </li>
              <li class="menu-item">
                <a href="/evaluations" class="menu-link" :class="{ active: route.path.startsWith('/evaluations') }">
                  <span class="menu-icon">⭐</span>
                  <span class="menu-text">服务评价</span>
                </a>
              </li>
              <li class="menu-item" v-if="isLoggedIn">
                <a href="/notifications" class="menu-link notification-link" :class="{ active: route.path.startsWith('/notifications') }">
                  <span class="menu-icon">🔔</span>
                  <span class="menu-text">我的通知</span>
                  <span v-if="unreadNotificationCount > 0" class="notification-badge">{{ unreadNotificationCount > 99 ? '99+' : unreadNotificationCount }}</span>
                </a>
              </li>
              <li class="menu-item" v-if="isLoggedIn">
                <a href="/feedback" class="menu-link" :class="{ active: route.path.startsWith('/feedback') }">
                  <span class="menu-icon">💬</span>
                  <span class="menu-text">我的反馈</span>
                </a>
              </li>
              <li class="menu-item" v-if="isLoggedIn && isAdmin">
                <a href="/admin" class="menu-link" :class="{ active: route.path.startsWith('/admin') && !isSystemAdmin }">
                  <span class="menu-icon">⚙️</span>
                  <span class="menu-text">管理中心</span>
                </a>
              </li>
              <li class="menu-item" v-if="isLoggedIn && isSystemAdmin">
                <a href="/system-admin" class="menu-link system-admin-link" :class="{ active: route.path.startsWith('/system-admin') }">
                  <span class="menu-icon">🛡️</span>
                  <span class="menu-text">系统管理</span>
                </a>
              </li>
              <li class="menu-item points-item" v-if="isLoggedIn && isCompanion">
                <div class="points-badge">
                  <span class="points-icon">🌟</span>
                  <span class="points-text">{{ userPoints }} 积分</span>
                </div>
              </li>
              <li class="menu-item" v-if="isLoggedIn">
                <a href="/profile" class="menu-link" :class="{ active: route.path.startsWith('/profile') }">
                  <span class="menu-icon">👤</span>
                  <span class="menu-text">个人中心</span>
                </a>
              </li>
              <li class="menu-item" v-if="!isLoggedIn">
                <a href="/login" class="menu-link btn-login" :class="{ active: route.path === '/login' }">
                  <span class="menu-icon">🔐</span>
                  <span class="menu-text">登录</span>
                </a>
              </li>
              <li class="menu-item" v-if="!isLoggedIn">
                <a href="/register" class="menu-link btn-register" :class="{ active: route.path === '/register' }">
                  <span class="menu-icon">📝</span>
                  <span class="menu-text">注册</span>
                </a>
              </li>
              <li class="menu-item" v-if="isLoggedIn">
                <a href="#" @click.prevent="logout" class="menu-link btn-logout">
                  <span class="menu-icon">🚪</span>
                  <span class="menu-text">退出</span>
                </a>
              </li>
            </ul>
          </div>
        </div>
      </nav>

      <main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="slide-up" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>

      <footer class="footer-main">
        <div class="container">
          <div class="footer-content">
            <div class="footer-section footer-about">
              <div class="footer-logo">
                <span class="logo-icon">💝</span>
                <span class="logo-text">社区老人陪诊系统</span>
              </div>
              <p class="footer-desc">为老年人提供专业的陪诊服务，让就医更加安心、便捷</p>
              <div class="footer-social">
                <span class="social-icon">📞</span>
                <span class="social-text">400-123-4567</span>
              </div>
              <div class="footer-social">
                <span class="social-icon">📧</span>
                <span class="social-text">contact@example.com</span>
              </div>
            </div>
            
            <div class="footer-section footer-links">
              <h4 class="section-title">快速链接</h4>
              <ul class="link-list">
                <li><a href="/">首页</a></li>
                <li><a href="/services">服务列表</a></li>
                <li><a href="/evaluations">服务评价</a></li>
                <li><a href="/feedback">意见反馈</a></li>
              </ul>
            </div>
            
            <div class="footer-section footer-services">
              <h4 class="section-title">服务项目</h4>
              <ul class="service-list">
                <li>门诊陪诊</li>
                <li>住院陪护</li>
                <li>健康检查</li>
                <li>取药送药</li>
              </ul>
            </div>
            
            <div class="footer-section footer-help">
              <h4 class="section-title">帮助中心</h4>
              <ul class="help-list">
                <li><a href="#">使用指南</a></li>
                <li><a href="#">常见问题</a></li>
                <li><a href="#">服务条款</a></li>
                <li><a href="#">隐私政策</a></li>
              </ul>
            </div>
          </div>
          
          <div class="footer-bottom">
            <div class="bottom-content">
              <p>&copy; 2026 社区老人陪诊系统 · 用心陪伴每一位老人</p>
            </div>
          </div>
        </div>
      </footer>
    </template>

    <template v-else>
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </template>

    <MessageToast 
      :message="messageStore.message"
      :type="messageStore.type"
      :visible="messageStore.visible"
      @close="messageStore.hide"
    />
  </div>
</template>

<style scoped>
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--background-gradient-main);
}

.navbar-main {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  color: var(--text-white);
  padding: 0.75rem 0;
  box-shadow: var(--shadow-md);
  position: sticky;
  top: 0;
  z-index: 1000;
  transition: all var(--transition-normal);
}

.navbar-main .container {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.navbar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.navbar-brand {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  text-decoration: none;
  color: var(--text-white);
}

.brand-icon {
  font-size: 1.5rem;
}

.brand-text {
  font-size: 1.35rem;
  font-weight: 600;
  letter-spacing: 0.05em;
}

.navbar-toggle {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: var(--text-white);
  padding: 0.5rem 0.75rem;
  border-radius: var(--border-radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.navbar-toggle:hover {
  background: rgba(255, 255, 255, 0.3);
}

.toggle-icon {
  font-size: 1.25rem;
}

.navbar-menu {
  display: none;
  opacity: 0;
  transform: translateY(-10px);
  transition: all var(--transition-normal);
}

.navbar-menu-active {
  display: block;
  opacity: 1;
  transform: translateY(0);
}

.menu-items {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.menu-item {
  margin: 0;
}

.menu-link {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.625rem 1rem;
  color: rgba(255, 255, 255, 0.95);
  text-decoration: none;
  border-radius: var(--border-radius-md);
  transition: all var(--transition-fast);
  font-size: 0.95rem;
}

.menu-link:hover {
  background: rgba(255, 255, 255, 0.15);
  color: var(--text-white);
}

.menu-link.active {
  background: rgba(255, 255, 255, 0.25);
  font-weight: 500;
}

.menu-icon {
  font-size: 1rem;
}

.menu-text {
  font-size: 0.95rem;
}

.notification-link {
  position: relative;
}

.notification-badge {
  position: absolute;
  top: 4px;
  right: 8px;
  background: linear-gradient(135deg, #E74C3C 0%, #C0392B 100%);
  color: var(--text-white);
  font-size: 0.65rem;
  font-weight: 700;
  padding: 1px 5px;
  border-radius: var(--border-radius-full);
  min-width: 18px;
  text-align: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.points-item {
  margin: 0.25rem 0;
}

.points-badge {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  background: rgba(255, 215, 0, 0.2);
  border-radius: var(--border-radius-md);
  border: 1px solid rgba(255, 215, 0, 0.3);
}

.points-icon {
  font-size: 1rem;
}

.points-text {
  color: #FFD700;
  font-weight: 600;
  font-size: 0.9rem;
}

.btn-login,
.btn-register,
.btn-logout {
  background: rgba(255, 255, 255, 0.15);
  margin-top: 0.25rem;
}

.btn-login:hover,
.btn-register:hover,
.btn-logout:hover {
  background: rgba(255, 255, 255, 0.25);
}

.system-admin-link {
  background: linear-gradient(135deg, rgba(244, 143, 177, 0.3) 0%, rgba(244, 143, 177, 0.2) 100%);
  border: 1px solid rgba(244, 143, 177, 0.4);
}

.system-admin-link:hover {
  background: linear-gradient(135deg, rgba(244, 143, 177, 0.4) 0%, rgba(244, 143, 177, 0.3) 100%);
}

.system-admin-link.active {
  background: linear-gradient(135deg, #F48FB1 0%, #F06292 100%);
  font-weight: 600;
}

.main-content {
  flex: 1;
  padding: var(--spacing-xl) 0;
}

.footer-main {
  background: linear-gradient(135deg, #2C3E50 0%, #34495E 100%);
  color: rgba(255, 255, 255, 0.9);
  padding: var(--spacing-2xl) 0 var(--spacing-lg);
  margin-top: auto;
}

.footer-content {
  display: grid;
  grid-template-columns: 1fr;
  gap: var(--spacing-xl);
  margin-bottom: var(--spacing-xl);
}

.footer-section {
  padding: 0;
}

.footer-about {
  text-align: center;
}

.footer-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  margin-bottom: var(--spacing-md);
}

.logo-icon {
  font-size: 1.5rem;
}

.logo-text {
  font-size: 1.25rem;
  font-weight: 600;
}

.footer-desc {
  color: rgba(255, 255, 255, 0.7);
  font-size: 0.9rem;
  line-height: 1.6;
  margin-bottom: var(--spacing-md);
}

.footer-social {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  margin-bottom: var(--spacing-sm);
}

.social-icon {
  font-size: 0.95rem;
}

.social-text {
  font-size: 0.85rem;
  color: rgba(255, 255, 255, 0.75);
}

.footer-links,
.footer-services,
.footer-help {
  text-align: center;
}

.section-title {
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: var(--spacing-md);
  color: var(--text-white);
}

.link-list,
.service-list,
.help-list {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.link-list a,
.help-list a {
  color: rgba(255, 255, 255, 0.7);
  text-decoration: none;
  font-size: 0.9rem;
  transition: color var(--transition-fast);
}

.link-list a:hover,
.help-list a:hover {
  color: var(--primary-light);
}

.service-list li {
  color: rgba(255, 255, 255, 0.7);
  font-size: 0.9rem;
}

.footer-bottom {
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding-top: var(--spacing-lg);
}

.bottom-content {
  text-align: center;
}

.bottom-content p {
  color: rgba(255, 255, 255, 0.6);
  font-size: 0.85rem;
  margin: 0;
}

@media (min-width: 768px) {
  .navbar-main .container {
    flex-direction: row;
    align-items: center;
    gap: 0;
  }

  .navbar-header {
    flex: 1;
  }

  .navbar-toggle {
    display: none;
  }

  .navbar-menu {
    display: block;
    opacity: 1;
    transform: translateY(0);
    flex: 3;
  }

  .menu-items {
    flex-direction: row;
    flex-wrap: wrap;
    justify-content: flex-end;
    gap: 0.5rem;
    align-items: center;
  }

  .menu-link {
    padding: 0.5rem 0.75rem;
    font-size: 0.9rem;
  }

  .notification-badge {
    top: -4px;
    right: -8px;
  }

  .footer-content {
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: var(--spacing-xl);
  }

  .footer-about {
    text-align: left;
  }

  .footer-logo {
    justify-content: flex-start;
  }

  .footer-social {
    justify-content: flex-start;
  }

  .footer-links,
  .footer-services,
  .footer-help {
    text-align: left;
  }
}

@media (min-width: 992px) {
  .navbar-main {
    padding: 0.625rem 0;
  }

  .menu-items {
    gap: 0.75rem;
  }

  .menu-link {
    padding: 0.5rem 1rem;
    font-size: 0.95rem;
  }
}
</style>
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()

const username = ref('')
const password = ref('')
const selectedRole = ref('')
const selectedAdminType = ref('')
const showAdminDropdown = ref(false)
const roles = [
  { value: 'elderly_user', label: '老人用户', color: 'primary' },
  { value: 'companion', label: '陪诊员', color: 'success' },
  { value: 'admin', label: '管理员', color: 'info' }
]
const adminTypes = [
  { value: 'community_admin', label: '社区管理员' },
  { value: 'system_admin', label: '系统管理员' }
]
const error = ref('')
const loading = ref(false)

const handleLogin = async () => {
  if (!username.value || !password.value) {
    error.value = '请输入用户名和密码'
    return
  }

  if (!selectedRole.value) {
    error.value = '请选择角色'
    return
  }

  if (selectedRole.value === 'admin' && !selectedAdminType.value) {
    error.value = '请选择管理员类型'
    return
  }

  loading.value = true
  error.value = ''

  try {
    const roleToLogin = selectedRole.value === 'admin' ? selectedAdminType.value : selectedRole.value
    await userStore.login(username.value, password.value, roleToLogin)
    router.push('/')
  } catch (err) {
    error.value = userStore.error || '登录失败，请检查用户名、密码和角色'
  } finally {
    loading.value = false
  }
}

const selectRole = (roleValue) => {
  selectedRole.value = roleValue
  if (roleValue !== 'admin') {
    selectedAdminType.value = ''
    showAdminDropdown.value = false
  }
}

const selectAdminType = (adminType) => {
  selectedAdminType.value = adminType
  showAdminDropdown.value = false
}

const goToRegister = () => {
  router.push('/register')
}

onMounted(() => {
  document.body.classList.add('login-page')
  return () => {
    document.body.classList.remove('login-page')
  }
})
</script>

<template>
  <div class="login-wrapper">
    <div class="login-background">
      <div class="bg-decoration bg-decoration-1"></div>
      <div class="bg-decoration bg-decoration-2"></div>
      <div class="bg-decoration bg-decoration-3"></div>
      <div class="bg-decoration bg-decoration-4"></div>
      <div class="bg-decoration bg-decoration-5"></div>
      
      <div class="hero-illustration">
        <svg viewBox="0 0 400 300" class="illustration-svg">
          <defs>
            <linearGradient id="grad1" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" style="stop-color:#F5A623;stop-opacity:0.8" />
              <stop offset="100%" style="stop-color:#E67E22;stop-opacity:0.8" />
            </linearGradient>
            <linearGradient id="grad2" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" style="stop-color:#7CB342;stop-opacity:0.8" />
              <stop offset="100%" style="stop-color:#558B2F;stop-opacity:0.8" />
            </linearGradient>
            <filter id="shadow">
              <feDropShadow dx="2" dy="4" stdDeviation="3" flood-opacity="0.2"/>
            </filter>
          </defs>
          
          <ellipse cx="200" cy="280" rx="180" ry="20" fill="#F0E6D2" opacity="0.6"/>
          
          <g transform="translate(80, 100)" filter="url(#shadow)">
            <ellipse cx="45" cy="60" rx="38" ry="45" fill="url(#grad1)"/>
            <circle cx="45" cy="35" r="28" fill="#FFF8E1"/>
            <circle cx="35" cy="30" r="4" fill="#2C3E50"/>
            <circle cx="55" cy="30" r="4" fill="#2C3E50"/>
            <path d="M35 42 Q45 50 55 42" stroke="#E67E22" stroke-width="2" fill="none"/>
            <rect x="20" y="80" width="50" height="70" rx="8" fill="#FFF"/>
            <rect x="25" y="88" width="12" height="40" rx="3" fill="#FCE4EC"/>
            <rect x="43" y="88" width="12" height="40" rx="3" fill="#BBDEFB"/>
            <path d="M15 100 Q5 95 -5 100" stroke="#FFF" stroke-width="8" fill="none" opacity="0.8"/>
            <path d="M90 100 Q100 95 110 100" stroke="#FFF" stroke-width="8" fill="none" opacity="0.8"/>
          </g>
          
          <g transform="translate(220, 90)" filter="url(#shadow)">
            <ellipse cx="35" cy="50" rx="30" ry="38" fill="url(#grad2)"/>
            <circle cx="35" cy="28" r="22" fill="#FFF8E1"/>
            <circle cx="28" cy="24" r="3" fill="#2C3E50"/>
            <circle cx="42" cy="24" r="3" fill="#2C3E50"/>
            <path d="M28 35 Q35 40 42 35" stroke="#558B2F" stroke-width="1.5" fill="none"/>
            <rect x="15" y="65" width="40" height="55" rx="6" fill="#FFF"/>
            <rect x="18" y="72" width="24" height="35" rx="4" fill="#E3F2FD"/>
            <rect x="42" y="72" width="8" height="35" rx="2" fill="#F8BBD9"/>
            <line x1="0" y1="75" x2="15" y2="75" stroke="#FFF" stroke-width="6"/>
            <line x1="75" y1="75" x2="95" y2="75" stroke="#FFF" stroke-width="6"/>
            <circle cx="95" cy="75" r="8" fill="#FFD966" opacity="0.8"/>
          </g>
          
          <g transform="translate(160, 200)">
            <path d="M0 0 Q30 -25 60 0" stroke="#F8BBD9" stroke-width="3" fill="none" opacity="0.5"/>
            <path d="M20 -5 Q50 -30 80 -5" stroke="#BBDEFB" stroke-width="3" fill="none" opacity="0.5"/>
          </g>
          
          <circle cx="60" cy="60" r="15" fill="#F8BBD9" opacity="0.3"/>
          <circle cx="340" cy="80" r="20" fill="#BBDEFB" opacity="0.3"/>
          <circle cx="360" cy="220" r="12" fill="#AED581" opacity="0.3"/>
          <circle cx="40" cy="200" r="18" fill="#FFD966" opacity="0.25"/>
          
          <path d="M10 120 Q50 100 90 120 T170 115" stroke="#F5A623" stroke-width="2" fill="none" opacity="0.2"/>
          <path d="M230 80 Q270 60 310 80 T390 75" stroke="#7CB342" stroke-width="2" fill="none" opacity="0.2"/>
        </svg>
      </div>
    </div>
    
    <div class="login-container">
      <div class="login-card glass-effect">
        <div class="card-header">
          <div class="header-icon">💝</div>
          <h2 class="card-title">欢迎回来</h2>
          <p class="card-subtitle">登录您的账号，开始使用陪诊服务</p>
        </div>
        
        <div class="card-body">
          <form @submit.prevent="handleLogin" class="login-form">
            <div class="form-group">
              <label class="form-label">
                <span class="label-icon">👤</span>
                <span class="label-text">用户名</span>
              </label>
              <input 
                type="text" 
                v-model="username" 
                placeholder="请输入用户名"
                class="form-input"
                :class="{ 'input-error': error }"
                autocomplete="username"
              />
            </div>
            
            <div class="form-group">
              <label class="form-label">
                <span class="label-icon">🔑</span>
                <span class="label-text">密码</span>
              </label>
              <input 
                type="password" 
                v-model="password" 
                placeholder="请输入密码"
                class="form-input"
                :class="{ 'input-error': error }"
                autocomplete="current-password"
              />
            </div>
            
            <div v-if="error" class="form-error">
              <span class="error-icon">⚠️</span>
              <span class="error-text">{{ error }}</span>
            </div>
            
            <button type="submit" class="btn-login-submit" :disabled="loading">
              <span v-if="loading" class="loading"></span>
              <span>{{ loading ? '登录中...' : '登录' }}</span>
            </button>
          </form>
          
          <div class="role-section">
            <div class="role-header">
              <span class="role-icon">👥</span>
              <span class="role-title">选择角色</span>
            </div>
            <div class="role-grid">
              <div 
                v-for="role in roles" 
                :key="role.value"
                class="role-option"
                :class="[`role-${role.color}`, { 'role-selected': selectedRole === role.value }]"
                @click="selectRole(role.value)"
              >
                <span class="role-indicator" :class="{ 'indicator-checked': selectedRole === role.value }"></span>
                <span class="role-label">{{ role.label }}</span>
                
                <!-- 管理员下拉框 -->
                <div v-if="role.value === 'admin' && selectedRole === 'admin'" class="admin-dropdown">
                  <div class="dropdown-trigger" @click.stop="showAdminDropdown = !showAdminDropdown">
                    <span>{{ selectedAdminType ? (selectedAdminType === 'community_admin' ? '社区管理员' : '系统管理员') : '请选择' }}</span>
                    <span class="dropdown-arrow">{{ showAdminDropdown ? '▲' : '▼' }}</span>
                  </div>
                  <div v-if="showAdminDropdown" class="dropdown-menu">
                    <div 
                      v-for="adminType in adminTypes" 
                      :key="adminType.value"
                      class="dropdown-item"
                      :class="{ 'item-selected': selectedAdminType === adminType.value }"
                      @click.stop="selectAdminType(adminType.value)"
                    >
                      {{ adminType.label }}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="card-footer">
          <p class="footer-text">还没有账号？</p>
          <button type="button" class="btn-register-link" @click="goToRegister">
            立即注册
          </button>
        </div>
      </div>
    </div>
    
    <div class="login-footer">
      <p>&copy; 2026 社区老人陪诊系统 · 用心陪伴每一位老人</p>
    </div>
  </div>
</template>

<style scoped>
.login-wrapper {
  min-height: 100vh;
  min-height: 100dvh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FFFAF0 0%, #FFF8E1 30%, #FCE4EC 60%, #E3F2FD 100%);
  padding: 1rem;
  position: relative;
  overflow: hidden;
  width: 100%;
}

.login-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.bg-decoration {
  position: absolute;
  border-radius: 50%;
  opacity: 0.3;
}

.bg-decoration-1 {
  width: 200px;
  height: 200px;
  background: linear-gradient(135deg, #F8BBD9 0%, #F48FB1 100%);
  top: -50px;
  right: -50px;
}

.bg-decoration-2 {
  width: 150px;
  height: 150px;
  background: linear-gradient(135deg, #BBDEFB 0%, #42A5F5 100%);
  bottom: -30px;
  left: -30px;
}

.bg-decoration-3 {
  width: 120px;
  height: 120px;
  background: linear-gradient(135deg, #AED581 0%, #558B2F 100%);
  top: 30%;
  right: 20%;
}

.bg-decoration-4 {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #FFD966 0%, #F5A623 100%);
  bottom: 25%;
  right: 10%;
}

.bg-decoration-5 {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #E1BEE7 0%, #BA68C8 100%);
  top: 20%;
  left: 15%;
}

.hero-illustration {
  position: absolute;
  bottom: 5%;
  left: 50%;
  transform: translateX(-50%);
  opacity: 0.4;
}

.illustration-svg {
  width: 320px;
  height: 240px;
}

@media (min-width: 768px) {
  .hero-illustration {
    bottom: 0;
    opacity: 0.35;
  }
  
  .illustration-svg {
    width: 400px;
    height: 300px;
  }
}

.login-container {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 720px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1.5rem;
}

.login-card {
  width: 100%;
  padding: 1.75rem;
  border-radius: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.card-header {
  text-align: center;
  margin-bottom: 1.5rem;
}

.header-icon {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
}

.card-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 0.375rem;
}

.card-subtitle {
  font-size: 0.9rem;
  color: var(--text-secondary);
  margin: 0;
}

.card-body {
  display: flex;
  gap: 2rem;
  align-items: flex-start;
}

.login-form {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.375rem;
}

.form-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.85rem;
  font-weight: 500;
  color: var(--text-primary);
}

.label-icon {
  font-size: 0.9rem;
}

.label-text {
  color: var(--text-secondary);
}

.form-input {
  padding: 0.75rem 1rem;
  border: 2px solid var(--border-color);
  border-radius: 12px;
  font-size: 0.95rem;
  background: rgba(255, 255, 255, 0.8);
  transition: all 0.25s ease;
}

.form-input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(245, 166, 35, 0.15);
}

.form-input::placeholder {
  color: var(--text-light);
}

.form-input.input-error {
  border-color: var(--error-color);
}

.role-section {
  flex: 1;
  min-width: 220px;
  padding: 1rem;
  background: rgba(245, 166, 35, 0.05);
  border-radius: 16px;
  border: 1px solid rgba(245, 166, 35, 0.15);
}

.role-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
  padding-bottom: 0.75rem;
  border-bottom: 1px solid rgba(0, 0, 0, 0.08);
}

.role-icon {
  font-size: 1rem;
}

.role-title {
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--text-primary);
}

.role-grid {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.role-option {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 0.5rem;
  padding: 0.625rem 0.75rem;
  border: 2px solid var(--border-color);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.25s ease;
  background: rgba(255, 255, 255, 0.7);
}

.role-option:hover {
  border-color: var(--primary-light);
  background: rgba(245, 166, 35, 0.1);
}

.role-option.role-primary {
  border-color: rgba(245, 166, 35, 0.3);
}

.role-option.role-success {
  border-color: rgba(124, 179, 66, 0.3);
}

.role-option.role-info {
  border-color: rgba(66, 165, 245, 0.3);
}

.role-option.role-warning {
  border-color: rgba(244, 143, 177, 0.3);
}

.role-option.role-selected {
  border-color: var(--primary-color);
  background: rgba(245, 166, 35, 0.1);
}

.role-option .role-indicator.indicator-checked {
  background: var(--primary-gradient);
  border-color: var(--primary-color);
  transform: scale(1);
}

.role-option .role-label {
  font-weight: normal;
}

.role-option.role-selected .role-label {
  font-weight: 600;
  color: var(--primary-color);
}

.admin-dropdown {
  width: 100%;
  margin-top: 0.75rem;
  position: relative;
}

.dropdown-trigger {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.5rem 0.75rem;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.85rem;
  color: var(--text-secondary);
  transition: all 0.2s ease;
}

.dropdown-trigger:hover {
  border-color: var(--primary-light);
}

.dropdown-arrow {
  font-size: 0.7rem;
  color: var(--text-light);
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  margin-top: 0.25rem;
  background: white;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  z-index: 10;
  overflow: hidden;
}

.dropdown-item {
  padding: 0.625rem 0.75rem;
  font-size: 0.85rem;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s ease;
}

.dropdown-item:hover {
  background: rgba(245, 166, 35, 0.1);
  color: var(--primary-color);
}

.dropdown-item.item-selected {
  background: rgba(245, 166, 35, 0.15);
  color: var(--primary-color);
  font-weight: 600;
}

.role-radio {
  display: none;
}

.role-indicator {
  width: 14px;
  height: 14px;
  border: 2px solid var(--border-color);
  border-radius: 50%;
  transition: all 0.25s ease;
  transform: scale(0.85);
  flex-shrink: 0;
}

.role-label {
  font-size: 0.85rem;
  color: var(--text-secondary);
}

.form-error {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.625rem;
  background: rgba(231, 76, 60, 0.08);
  border-radius: 10px;
  border-left: 3px solid var(--error-color);
}

.error-icon {
  font-size: 0.9rem;
}

.error-text {
  font-size: 0.825rem;
  color: var(--error-color);
}

.btn-login-submit {
  width: 100%;
  padding: 0.75rem;
  background: var(--primary-gradient);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 0.95rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  box-shadow: 0 4px 12px rgba(245, 166, 35, 0.3);
}

.btn-login-submit:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(245, 166, 35, 0.4);
}

.btn-login-submit:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.card-footer {
  margin-top: 1.25rem;
  padding-top: 1rem;
  border-top: 1px solid rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.footer-text {
  font-size: 0.825rem;
  color: var(--text-secondary);
  margin: 0;
}

.btn-register-link {
  background: none;
  border: none;
  color: var(--primary-color);
  font-size: 0.825rem;
  font-weight: 600;
  cursor: pointer;
  transition: color 0.2s ease;
}

.btn-register-link:hover {
  color: var(--primary-dark);
}

.login-footer {
  text-align: center;
  padding-top: 1rem;
  padding-bottom: 1rem;
  flex-shrink: 0;
  width: 100%;
  max-width: 720px;
}

.login-footer p {
  font-size: 0.75rem;
  color: var(--text-light);
  margin: 0;
}

@media (max-width: 640px) {
  .login-wrapper {
    padding: 0.5rem;
    justify-content: flex-start;
    padding-top: 2rem;
  }
  
  .login-container {
    max-width: 100%;
  }
  
  .login-card {
    padding: 1.25rem;
  }
  
  .card-body {
    flex-direction: column;
    gap: 1.25rem;
  }
  
  .card-title {
    font-size: 1.35rem;
  }
  
  .role-section {
    min-width: auto;
    padding: 0.875rem;
  }
  
  .role-grid {
    flex-direction: row;
    flex-wrap: wrap;
    gap: 0.375rem;
  }
  
  .role-option {
    flex: 1;
    min-width: calc(50% - 0.1875rem);
    justify-content: center;
    padding: 0.5rem 0.5rem;
  }
  
  .role-label {
    font-size: 0.8rem;
  }
  
  .login-footer {
    padding-top: 0.75rem;
    padding-bottom: 0.75rem;
  }
}

@media (max-width: 480px) {
  .role-option {
    min-width: calc(50% - 0.1875rem);
    padding: 0.5rem 0.375rem;
  }
  
  .role-label {
    font-size: 0.75rem;
  }
  
  .login-card {
    padding: 1rem;
  }
  
  .card-header {
    margin-bottom: 1rem;
  }
  
  .header-icon {
    font-size: 2rem;
  }
  
  .card-title {
    font-size: 1.25rem;
  }
  
  .login-container {
    padding-top: 1rem;
    padding-bottom: 1rem;
    gap: 1rem;
  }
}
</style>

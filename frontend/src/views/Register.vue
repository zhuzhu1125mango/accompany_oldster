<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()

// 基本表单字段
const username = ref('')
const password = ref('')
const confirmPassword = ref('')
const email = ref('')
const phone = ref('')

// 角色相关
const selectedRole = ref('')
const roles = [
  { value: 'elderly_user', label: '老人用户' },
  { value: 'companion', label: '陪诊员' },
  { value: 'community_admin', label: '社区管理员' }
]

const elderlyFields = reactive({
  age: '',
  gender: '',
  emergencyContact: '',
  emergencyPhone: ''
})

const companionFields = reactive({
  realName: '',
  idCard: '',
  experience: '',
  specialties: ''
})

const adminFields = reactive({
  department: '',
  position: ''
})
const error = ref('')
const loading = ref(false)

const handleRegister = async () => {
  error.value = ''

  if (!username.value || !password.value || !confirmPassword.value || !email.value || !phone.value) {
    error.value = '请填写所有必填字段'
    return
  }

  if (!selectedRole.value) {
    error.value = '请选择角色'
    return
  }

  if (password.value !== confirmPassword.value) {
    error.value = '两次输入的密码不一致'
    return
  }

  if (password.value.length < 8) {
    error.value = '密码长度至少为8位'
    return
  }

  if (selectedRole.value === 'elderly_user') {
    if (!elderlyFields.age || !elderlyFields.gender || !elderlyFields.emergencyContact || !elderlyFields.emergencyPhone) {
      error.value = '请填写老人用户的所有必填字段'
      return
    }
  } else if (selectedRole.value === 'companion') {
    if (!companionFields.realName || !companionFields.idCard || !companionFields.experience) {
      error.value = '请填写陪诊员的所有必填字段'
      return
    }
  } else if (selectedRole.value === 'community_admin') {
    if (!adminFields.department || !adminFields.position) {
      error.value = '请填写社区管理员的所有必填字段'
      return
    }
  }

  loading.value = true

  try {
    // 只发送后端 UserRegisterDTO 中定义的字段
    const registerData = {
      username: username.value,
      password: password.value,
      email: email.value,
      phone: phone.value,
      name: username.value,
      roleName: selectedRole.value
    }

    if (selectedRole.value === 'elderly_user') {
      Object.assign(registerData, {
        age: parseInt(elderlyFields.age) || 0,
        gender: elderlyFields.gender
      })
    } else if (selectedRole.value === 'companion') {
      Object.assign(registerData, {
        name: companionFields.realName,
        idCard: companionFields.idCard
      })
    }

    console.log('发送的注册数据:', registerData)
    await userStore.register(registerData)
    router.push('/login')
  } catch (err) {
    // 打印完整的错误信息到控制台
    console.error('=== 注册错误详情 ===')
    console.error('完整错误对象:', err)
    console.error('响应状态:', err.response?.status)
    console.error('响应数据:', err.response?.data)
    console.error('响应头:', err.response?.headers)
    console.error('====================')

    // 显示详细的错误信息
    if (err.response?.data) {
      console.log('解析错误详情:', err.response.data)
      
      if (err.response.data.details?.length > 0) {
        // 优先显示字段验证错误
        error.value = err.response.data.details.map(d => `${d.field}: ${d.message}`).join('; ')
      } else if (err.response.data.message) {
        error.value = err.response.data.message
      } else if (err.response.data.error) {
        error.value = err.response.data.error
      } else {
        error.value = JSON.stringify(err.response.data)
      }
    } else {
      error.value = userStore.error || '注册失败，请稍后重试'
    }
  } finally {
    loading.value = false
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<template>
  <div class="register">
    <div class="container">
      <div class="register-form card">
        <h2 class="form-title">注册</h2>
        <form @submit.prevent="handleRegister">
          <!-- 基本信息 -->
          <div class="form-group">
            <label for="username">用户名</label>
            <input 
              type="text" 
              id="username" 
              v-model="username" 
              placeholder="请输入用户名"
              required
            >
          </div>
          <div class="form-group">
            <label for="password">密码</label>
            <input
              type="password"
              id="password"
              v-model="password"
              placeholder="请输入密码（至少8位）"
              required
            >
          </div>
          <div class="form-group">
            <label for="confirmPassword">确认密码</label>
            <input 
              type="password" 
              id="confirmPassword" 
              v-model="confirmPassword" 
              placeholder="请再次输入密码"
              required
            >
          </div>
          <div class="form-group">
            <label for="email">邮箱</label>
            <input 
              type="email" 
              id="email" 
              v-model="email" 
              placeholder="请输入邮箱"
              required
            >
          </div>
          <div class="form-group">
            <label for="phone">手机号</label>
            <input 
              type="tel" 
              id="phone" 
              v-model="phone" 
              placeholder="请输入手机号"
              required
            >
          </div>
          
          <!-- 角色选择 -->
          <div class="form-group">
            <label>角色选择</label>
            <div class="role-selector">
              <label 
                v-for="role in roles" 
                :key="role.value"
                class="role-option"
              >
                <input 
                  type="radio" 
                  v-model="selectedRole" 
                  :value="role.value"
                  required
                >
                <span class="role-label">{{ role.label }}</span>
              </label>
            </div>
          </div>
          
          <!-- 老人用户特有字段 -->
          <div v-if="selectedRole === 'elderly_user'" class="role-specific-fields">
            <h3 class="section-subtitle">老人用户信息</h3>
            <div class="form-group">
              <label for="age">年龄</label>
              <input
                type="number"
                id="age"
                v-model="elderlyFields.age"
                placeholder="请输入年龄"
                required
              >
            </div>
            <div class="form-group">
              <label for="gender">性别</label>
              <select id="gender" v-model="elderlyFields.gender" required>
                <option value="">请选择性别</option>
                <option value="MALE">男</option>
                <option value="FEMALE">女</option>
              </select>
            </div>
            <div class="form-group">
              <label for="emergencyContact">紧急联系人</label>
              <input
                type="text"
                id="emergencyContact"
                v-model="elderlyFields.emergencyContact"
                placeholder="请输入紧急联系人"
                required
              >
            </div>
            <div class="form-group">
              <label for="emergencyPhone">紧急联系电话</label>
              <input
                type="tel"
                id="emergencyPhone"
                v-model="elderlyFields.emergencyPhone"
                placeholder="请输入紧急联系电话"
                required
              >
            </div>
          </div>

          <!-- 陪诊员特有字段 -->
          <div v-if="selectedRole === 'companion'" class="role-specific-fields">
            <h3 class="section-subtitle">陪诊员信息</h3>
            <div class="form-group">
              <label for="realName">真实姓名</label>
              <input
                type="text"
                id="realName"
                v-model="companionFields.realName"
                placeholder="请输入真实姓名"
                required
              >
            </div>
            <div class="form-group">
              <label for="idCard">身份证号</label>
              <input
                type="text"
                id="idCard"
                v-model="companionFields.idCard"
                placeholder="请输入身份证号"
                required
              >
            </div>
            <div class="form-group">
              <label for="experience">工作经验</label>
              <input
                type="text"
                id="experience"
                v-model="companionFields.experience"
                placeholder="请输入工作经验（如：3年）"
                required
              >
            </div>
            <div class="form-group">
              <label for="specialties">专长领域</label>
              <input
                type="text"
                id="specialties"
                v-model="companionFields.specialties"
                placeholder="请输入专长领域（如：内科、外科等）"
              >
            </div>
          </div>

          <!-- 社区管理员特有字段 -->
          <div v-if="selectedRole === 'community_admin'" class="role-specific-fields">
            <h3 class="section-subtitle">社区管理员信息</h3>
            <div class="form-group">
              <label for="department">部门</label>
              <input
                type="text"
                id="department"
                v-model="adminFields.department"
                placeholder="请输入部门"
                required
              >
            </div>
            <div class="form-group">
              <label for="position">职位</label>
              <input
                type="text"
                id="position"
                v-model="adminFields.position"
                placeholder="请输入职位"
                required
              >
            </div>
          </div>
          
          <div v-if="error" class="error-message">
            {{ error }}
          </div>
          <button type="submit" class="btn btn-primary" :disabled="loading">
            <span v-if="loading" class="loading"></span>
            {{ loading ? '注册中...' : '注册' }}
          </button>
        </form>
        <div class="login-link">
          已有账号？ <a href="#" @click.prevent="goToLogin">立即登录</a>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.register {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--background-color);
  padding: 1rem;
  position: relative;
}

.register::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, var(--primary-light) 0%, var(--primary-color) 100%);
  opacity: 0.05;
  z-index: 0;
}

.container {
  max-width: 600px;
  width: 100%;
  position: relative;
  z-index: 1;
}

.register-form {
  padding: var(--spacing-xl);
  text-align: center;
}

.form-title {
  margin-bottom: var(--spacing-xl);
  color: var(--text-primary);
  font-size: 1.75rem;
  font-weight: 600;
  position: relative;
  padding-bottom: var(--spacing-md);
}

.form-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background-color: var(--primary-color);
  border-radius: var(--border-radius-full);
}

.form-group {
  margin-bottom: var(--spacing-lg);
  text-align: left;
}

.form-group label {
  display: block;
  margin-bottom: var(--spacing-sm);
  color: var(--text-secondary);
  font-weight: 500;
  font-size: 0.9rem;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 0.875rem;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius-md);
  font-size: 1rem;
  transition: all var(--transition-fast);
  background-color: var(--card-background);
}

.form-group input:focus,
.form-group select:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(124, 131, 253, 0.1);
}

/* 角色选择 */
.role-selector {
  display: flex;
  gap: var(--spacing-md);
  flex-wrap: wrap;
}

.role-option {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-md);
  border: 2px solid var(--border-color);
  border-radius: var(--border-radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  flex: 1;
  min-width: 120px;
}

.role-option:hover {
  border-color: var(--primary-light);
  background-color: rgba(124, 131, 253, 0.05);
}

.role-option input[type="radio"] {
  width: auto;
  accent-color: var(--primary-color);
}

.role-option input[type="radio"]:checked + .role-label {
  color: var(--primary-color);
  font-weight: 600;
}

.role-option input[type="radio"]:checked {
  border-color: var(--primary-color);
  background-color: rgba(124, 131, 253, 0.1);
}

.role-label {
  font-size: 0.9rem;
  color: var(--text-secondary);
  transition: color var(--transition-fast);
}

/* 角色特有字段 */
.role-specific-fields {
  margin-top: var(--spacing-xl);
  padding-top: var(--spacing-xl);
  border-top: 1px solid var(--border-color);
}

.section-subtitle {
  font-size: 1.1rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--spacing-lg);
  text-align: left;
}

.error-message {
  background-color: rgba(245, 101, 101, 0.1);
  color: var(--error-color);
  padding: var(--spacing-md);
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-lg);
  font-size: 0.9rem;
  border-left: 4px solid var(--error-color);
  text-align: left;
}

.btn {
  width: 100%;
  padding: 0.875rem;
  border: none;
  border-radius: var(--border-radius-md);
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-normal);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
}

.btn-primary {
  background-color: var(--primary-color);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background-color: var(--primary-dark);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(124, 131, 253, 0.3);
}

.btn-primary:disabled {
  background-color: var(--primary-light);
  cursor: not-allowed;
  opacity: 0.7;
}

.login-link {
  text-align: center;
  margin-top: var(--spacing-lg);
  color: var(--text-secondary);
  font-size: 0.9rem;
}

.login-link a {
  color: var(--primary-color);
  text-decoration: none;
  font-weight: 500;
  transition: color var(--transition-fast);
  position: relative;
  padding-bottom: 2px;
}

.login-link a:hover {
  color: var(--primary-dark);
}

.login-link a::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 1px;
  background-color: var(--primary-color);
  transition: width var(--transition-fast);
}

.login-link a:hover::after {
  width: 100%;
}

@media (max-width: 768px) {
  .register-form {
    padding: var(--spacing-lg);
  }
  
  .form-title {
    font-size: 1.5rem;
  }
  
  .role-selector {
    flex-direction: column;
  }
  
  .role-option {
    min-width: 100%;
  }
  
  .form-group input,
  .form-group select {
    padding: 0.75rem;
  }
  
  .btn {
    padding: 0.75rem;
  }
}
</style>
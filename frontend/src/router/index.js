import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/services',
    name: 'Services',
    component: () => import('../views/Services.vue')
  },
  {
    path: '/service/:id',
    name: 'ServiceDetail',
    component: () => import('../views/ServiceDetail.vue')
  },
  {
    path: '/appointment',
    name: 'Appointment',
    component: () => import('../views/Appointment.vue')
  },
  {
    path: '/appointment/:serviceId',
    name: 'AppointmentWithService',
    component: () => import('../views/Appointment.vue')
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('../views/Orders.vue')
  },
  {
    path: '/health-record',
    name: 'HealthRecord',
    component: () => import('../views/HealthRecord.vue')
  },
  {
    path: '/evaluations',
    name: 'Evaluations',
    component: () => import('../views/Evaluations.vue')
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/Admin.vue')
  },
  {
    path: '/system-admin',
    name: 'SystemAdmin',
    component: () => import('../views/SystemAdmin.vue')
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue')
  },
  {
    path: '/points',
    name: 'PointsDetail',
    component: () => import('../views/PointsDetail.vue')
  },
  {
    path: '/feedback',
    name: 'Feedback',
    component: () => import('../views/Feedback.vue')
  },
  {
    path: '/admin/feedback',
    name: 'AdminFeedback',
    component: () => import('../views/AdminFeedback.vue')
  },
  {
    path: '/notifications',
    name: 'Notifications',
    component: () => import('../views/Notifications.vue')
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: () => import('../views/Statistics.vue')
  },
  {
    path: '/admin/service-types',
    name: 'ServiceTypes',
    component: () => import('../views/ServiceTypes.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 【安全修复】从 JWT token payload 解码获取角色。
 * 不再信任 localStorage 的 userRole 字段（可被用户直接篡改），
 * 而是从后端签发的不可伪造 JWT payload 中读取真实角色。
 * 冲突位置：原 rolePermissions[localStorage.getItem('userRole')] 现改为 decodeRoleFromToken()。
 */
function decodeRoleFromToken(token) {
  if (!token) return null
  try {
    // JWT payload 在第二段，用 Base64 解码（不含 signature 验签，仅用于前端展示）
    const base64Url = token.split('.')[1]
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    )
    const payload = JSON.parse(jsonPayload)
    return payload.role || null
  } catch (e) {
    return null
  }
}

// 基于角色的路由权限配置
const rolePermissions = {
  'elderly_user': ['/', '/services', '/service/:id', '/appointment', '/appointment/:serviceId', '/health-record', '/evaluations', '/profile', '/feedback', '/notifications', '/points'],
  'companion': ['/', '/services', '/service/:id', '/appointment', '/appointment/:serviceId', '/orders', '/evaluations', '/profile', '/feedback', '/notifications', '/points'],
  'community_admin': ['/', '/services', '/service/:id', '/orders', '/health-record', '/evaluations', '/admin', '/profile', '/feedback', '/admin/feedback', '/notifications', '/statistics', '/admin/service-types', '/points'],
  'system_admin': ['/', '/services', '/service/:id', '/orders', '/health-record', '/evaluations', '/admin', '/system-admin', '/profile', '/feedback', '/admin/feedback', '/notifications', '/statistics', '/admin/service-types', '/points']
}

// 不需要认证的页面
const publicPages = ['/login', '/register']

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  // 【安全修复】从 token 解码获取角色，而非从 localStorage 读取（后者可被用户直接篡改）
  const userRole = decodeRoleFromToken(token)
  const authRequired = !publicPages.includes(to.path)

  if (authRequired && !token) {
    next('/login')
  } else if (authRequired && token && !userRole) {
    // token 存在但解码失败，清除无效 token
    localStorage.removeItem('token')
    localStorage.removeItem('userRole')
    next('/login')
  } else if (authRequired && userRole) {
    const allowedRoutes = rolePermissions[userRole] || []
    const isAllowed = allowedRoutes.some(route => {
      if (route.includes(':')) {
        const routeRegex = new RegExp(`^${route.replace(/:\w+/g, '[^/]+')}$`)
        return routeRegex.test(to.path)
      }
      return to.path === route
    })

    if (isAllowed) {
      next()
    } else {
      // 无权限访问，重定向到首页
      next('/')
    }
  } else {
    next()
  }
})

export default router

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

// 路由守卫，处理身份验证和角色权限
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userRole = localStorage.getItem('userRole')
  
  console.log('路由守卫:', {
    to: to.path,
    from: from.path,
    token: !!token,
    userRole: userRole
  })
  
  // 不需要认证的页面
  const publicPages = ['/login', '/register']
  const authRequired = !publicPages.includes(to.path)
  
  // 基于角色的路由权限
  const rolePermissions = {
    'elderly_user': ['/', '/services', '/service/:id', '/health-record', '/evaluations', '/profile', '/feedback', '/notifications'],
    'companion': ['/', '/services', '/service/:id', '/orders', '/evaluations', '/profile', '/feedback', '/notifications'],
    'community_admin': ['/', '/services', '/service/:id', '/orders', '/health-record', '/evaluations', '/admin', '/profile', '/feedback', '/admin/feedback', '/notifications', '/statistics', '/admin/service-types'],
    'system_admin': ['/', '/services', '/service/:id', '/orders', '/health-record', '/evaluations', '/system-admin', '/profile', '/feedback', '/admin/feedback', '/notifications', '/statistics', '/admin/service-types']
  }
  
  if (authRequired && !token) {
    console.log('需要认证但没有token，重定向到/login')
    next('/login')
  } else if (authRequired && token && !userRole) {
    console.log('有token但没有userRole，重定向到/login')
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
      console.log('角色权限检查通过，允许访问')
      next()
    } else {
      console.log('角色权限检查不通过，重定向到/')
      next('/')
    }
  } else {
    console.log('公共页面或其他情况，允许访问')
    next()
  }
})

export default router
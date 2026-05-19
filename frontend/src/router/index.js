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

function getStoredUserInfo() {
  try {
    return JSON.parse(localStorage.getItem('userInfo') || 'null')
  } catch {
    localStorage.removeItem('userInfo')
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
  const userInfo = getStoredUserInfo()
  const userRole = userInfo?.role
  const authRequired = !publicPages.includes(to.path)

  if (authRequired && !userInfo) {
    next('/login')
  } else if (authRequired && userInfo && !userRole) {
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
      next('/')
    }
  } else {
    next()
  }
})

export default router

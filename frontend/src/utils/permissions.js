export const ROLES = {
  ELDERLY_USER: 'elderly_user',
  COMPANION: 'companion',
  COMMUNITY_ADMIN: 'community_admin',
  SYSTEM_ADMIN: 'system_admin'
}

export const ROLE_LABELS = {
  [ROLES.ELDERLY_USER]: '老人用户',
  [ROLES.COMPANION]: '陪诊员',
  [ROLES.COMMUNITY_ADMIN]: '社区管理员',
  [ROLES.SYSTEM_ADMIN]: '系统管理员'
}

const ROLE_ALIASES = {
  老人用户: ROLES.ELDERLY_USER,
  陪诊员: ROLES.COMPANION,
  社区管理员: ROLES.COMMUNITY_ADMIN,
  系统管理员: ROLES.SYSTEM_ADMIN
}

export function normalizeUserRole(role) {
  if (!role || typeof role !== 'string') {
    return null
  }

  const normalized = role.trim()
  return ROLE_ALIASES[normalized] || normalized
}

export function getRoleLabel(role) {
  const normalizedRole = normalizeUserRole(role)
  return ROLE_LABELS[normalizedRole] || role || ''
}

export const NAVIGATION_ITEMS = {
  home: {
    icon: '🏠',
    text: '首页',
    path: '/',
    roles: [ROLES.ELDERLY_USER, ROLES.COMPANION, ROLES.COMMUNITY_ADMIN, ROLES.SYSTEM_ADMIN]
  },
  services: {
    icon: '🏥',
    text: '服务列表',
    path: '/services',
    roles: [ROLES.ELDERLY_USER, ROLES.COMPANION, ROLES.COMMUNITY_ADMIN, ROLES.SYSTEM_ADMIN]
  },
  orders: {
    icon: '📋',
    text: '我的订单',
    path: '/orders',
    roles: [ROLES.COMPANION, ROLES.COMMUNITY_ADMIN, ROLES.SYSTEM_ADMIN]
  },
  healthRecord: {
    icon: '📊',
    text: '健康档案',
    path: '/health-record',
    roles: [ROLES.ELDERLY_USER, ROLES.COMMUNITY_ADMIN, ROLES.SYSTEM_ADMIN]
  },
  evaluations: {
    icon: '⭐',
    text: '服务评价',
    path: '/evaluations',
    roles: [ROLES.ELDERLY_USER, ROLES.COMPANION, ROLES.COMMUNITY_ADMIN, ROLES.SYSTEM_ADMIN]
  },
  notifications: {
    icon: '🔔',
    text: '我的通知',
    path: '/notifications',
    roles: [ROLES.ELDERLY_USER, ROLES.COMPANION, ROLES.COMMUNITY_ADMIN, ROLES.SYSTEM_ADMIN]
  },
  feedback: {
    icon: '💬',
    text: '我的反馈',
    path: '/feedback',
    roles: [ROLES.ELDERLY_USER, ROLES.COMPANION, ROLES.COMMUNITY_ADMIN, ROLES.SYSTEM_ADMIN]
  },
  admin: {
    icon: '⚙️',
    text: '管理中心',
    path: '/admin',
    roles: [ROLES.COMMUNITY_ADMIN, ROLES.SYSTEM_ADMIN]
  },
  systemAdmin: {
    icon: '🛡️',
    text: '系统管理',
    path: '/system-admin',
    roles: [ROLES.SYSTEM_ADMIN]
  },
  points: {
    icon: '🌟',
    text: '积分',
    path: '/points',
    roles: [ROLES.COMPANION]
  },
  profile: {
    icon: '👤',
    text: '个人中心',
    path: '/profile',
    roles: [ROLES.ELDERLY_USER, ROLES.COMPANION, ROLES.COMMUNITY_ADMIN, ROLES.SYSTEM_ADMIN]
  }
}

export function getUserNavigationItems(userRole) {
  const normalizedRole = normalizeUserRole(userRole)
  if (!normalizedRole) return []
  
  return Object.values(NAVIGATION_ITEMS).filter(item => 
    item.roles.includes(normalizedRole)
  )
}

export function hasAccess(userRole, navigationKey) {
  const item = NAVIGATION_ITEMS[navigationKey]
  if (!item) return false
  return item.roles.includes(normalizeUserRole(userRole))
}

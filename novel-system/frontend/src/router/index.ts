import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

export type RoleType = 'USER' | 'AUTHOR' | 'ADMIN'

export interface CustomRouteMeta {
  title?: string
  requiresAuth?: boolean
  role?: RoleType
  keepAlive?: boolean
  hidden?: boolean
}

declare module 'vue-router' {
  interface RouteMeta extends CustomRouteMeta {}
}

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/home',
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('@/views/Search.vue'),
  },
  {
    path: '/hot',
    name: 'HotRank',
    component: () => import('@/views/HotRank.vue'),
  },
  {
    path: '/new',
    name: 'NewRank',
    component: () => import('@/views/NewRank.vue'),
  },
  {
    path: '/novel/:id',
    name: 'NovelDetail',
    component: () => import('@/views/NovelDetail.vue'),
  },
  {
    path: '/novel/:novelId/chapter/:chapterId',
    name: 'ChapterContent',
    component: () => import('@/views/ChapterContent.vue'),
  },
  {
    path: '/news/:id',
    name: 'NewsDetail',
    component: () => import('@/views/NewsDetail.vue'),
  },
  {
    path: '/author',
    name: 'AuthorCenter',
    component: () => import('@/views/AuthorCenter.vue'),
    meta: { requiresAuth: true, role: 'AUTHOR' },
  },
  {
    path: '/author/stats',
    name: 'AuthorStats',
    component: () => import('@/views/AuthorStats.vue'),
    meta: { requiresAuth: true, role: 'AUTHOR' },
  },
  {
    path: '/author/income',
    name: 'AuthorIncome',
    component: () => import('@/views/AuthorIncome.vue'),
    meta: { requiresAuth: true, role: 'AUTHOR' },
  },
  {
    path: '/user',
    name: 'UserCenter',
    component: () => import('@/views/UserCenter.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/user/recharge',
    name: 'Recharge',
    component: () => import('@/views/Recharge.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/user/vip',
    name: 'Vip',
    component: () => import('@/views/Vip.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/user/feedback',
    name: 'FeedbackHistory',
    component: () => import('@/views/FeedbackHistory.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/user/notifications',
    name: 'NotificationList',
    component: () => import('@/views/NotificationList.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/recharge',
    redirect: '/user/recharge',
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/AdminLogin.vue'),
  },
  {
    path: '/admin/dashboard',
    name: 'AdminDashboard',
    component: () => import('@/views/Admin.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
  },
  {
    path: '/admin/users',
    name: 'UserManagement',
    component: () => import('@/views/Admin.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
  },
  {
    path: '/admin/content-audit',
    name: 'ContentAudit',
    component: () => import('@/views/ContentAudit.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
  },
  {
    path: '/admin/orders',
    name: 'OrderManagement',
    component: () => import('@/views/OrderManagement.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
  },
  {
    path: '/admin/finance',
    name: 'FinancialManagement',
    component: () => import('@/views/FinancialManagement.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
  },
  {
    path: '/admin/news',
    name: 'NewsManagement',
    component: () => import('@/views/NewsManagement.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
  },
  {
    path: '/admin/feedbacks',
    name: 'FeedbackManagement',
    component: () => import('@/views/FeedbackManagement.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
  },
  {
    path: '/admin/novels',
    name: 'NovelManagement',
    component: () => import('@/views/Admin.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
  },
  {
    path: '/admin/reviews',
    name: 'ReviewManagement',
    component: () => import('@/views/ContentAudit.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
  },
  {
    path: '/admin',
    redirect: '/admin/login',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

const PUBLIC_PATHS = ['/home', '/search', '/hot', '/new', '/novel', '/chapter', '/login', '/register', '/admin/login']

const isPublicPath = (path: string): boolean => {
  return PUBLIC_PATHS.some((p) => path.startsWith(p))
}

const hasPermission = (userRole: RoleType | undefined, requiredRole: RoleType | undefined): boolean => {
  if (!requiredRole) return true
  if (userRole === 'ADMIN') return true
  return userRole === requiredRole
}

let lastRefreshTime = 0
const REFRESH_INTERVAL = 5 * 60 * 1000

const refreshUserFromServer = async (): Promise<any> => {
  const now = Date.now()

  if (now - lastRefreshTime < REFRESH_INTERVAL) {
    const cachedUser = JSON.parse(localStorage.getItem('user') || 'null')
    return cachedUser
  }

  try {
    const userStore = useUserStore()
    if (userStore.token) {
      await userStore.refreshToken()
      lastRefreshTime = now
      return userStore.user
    }
  } catch (error) {
    console.error('刷新用户信息失败', error)
    const userStore = useUserStore()
    userStore.logout()
  }
  return null
}

router.beforeEach(async (to, from) => {
  const token = localStorage.getItem('token')
  const userStore = useUserStore()
  let user = userStore.user || JSON.parse(localStorage.getItem('user') || 'null')

  if (to.meta.requiresAuth && !token) {
    if (to.meta.role === 'ADMIN') {
      return '/admin/login'
    } else {
      return '/login'
    }
  }

  if (to.meta.role && token) {
    const serverUser = await refreshUserFromServer()
    if (serverUser) {
      user = serverUser
    } else if (!user) {
      if (to.meta.role === 'ADMIN') {
        return '/admin/login'
      } else {
        return '/login'
      }
    }
  }

  if (to.meta.role === 'ADMIN' && user?.role !== 'ADMIN') {
    ElMessage.error('无管理员权限')
    return '/home'
  }

  if (to.meta.role && !hasPermission(user?.role, to.meta.role)) {
    if (user?.role === 'ADMIN') {
      return true
    } else if (to.meta.role === 'AUTHOR') {
      ElMessage.warning('您还没有作者权限，请先申请成为作者')
      return '/user'
    } else {
      return '/home'
    }
  }

  return true
})

export default router

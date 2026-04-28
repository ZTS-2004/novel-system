import { createRouter, createWebHistory } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const routes = [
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

const apiClient = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

let lastRefreshTime = 0
const REFRESH_INTERVAL = 5 * 60 * 1000 // 5分钟缓存

const refreshUserFromServer = async () => {
  const now = Date.now()

  if (now - lastRefreshTime < REFRESH_INTERVAL) {
    const cachedUser = JSON.parse(localStorage.getItem('user') || 'null')
    return cachedUser
  }

  try {
    const token = localStorage.getItem('token')
    const res = await apiClient.get('/users/me', {
      headers: { Authorization: `Bearer ${token}` },
    })
    if (res.data?.code === 200 && res.data?.data) {
      localStorage.setItem('user', JSON.stringify(res.data.data))
      const userStore = useUserStore()
      userStore.updateUser(res.data.data)
      lastRefreshTime = now
      return res.data.data
    }
  } catch (error) {
    console.error('刷新用户信息失败', error)
    if (error.response?.status === 401 || error.response?.status === 403) {
      const userStore = useUserStore()
      userStore.logout()
    }
  }
  return null
}

const hasPermission = (userRole, requiredRole) => {
  if (!requiredRole) return true
  if (userRole === 'ADMIN') return true
  return userRole === requiredRole
}

router.beforeEach(async (to, from, next) => {
  const token = localStorage.getItem('token')
  let user = JSON.parse(localStorage.getItem('user') || 'null')

  if (to.meta.requiresAuth && !token) {
    if (to.meta.role === 'ADMIN') {
      next('/admin/login')
    } else if (to.meta.role === 'AUTHOR') {
      next('/login')
    } else {
      next('/login')
    }
    return
  }

  if (to.meta.role && token) {
    const serverUser = await refreshUserFromServer()
    if (serverUser) {
      user = serverUser
    } else if (!user) {
      if (to.meta.role === 'ADMIN') {
        next('/admin/login')
      } else {
        next('/login')
      }
      return
    }
  }

  if (to.meta.role === 'ADMIN' && user?.role !== 'ADMIN') {
    ElMessage.error('无管理员权限')
    next('/home')
    return
  }

  if (to.meta.role && !hasPermission(user?.role, to.meta.role)) {
    if (user?.role === 'ADMIN') {
      next()
    } else if (to.meta.role === 'AUTHOR') {
      ElMessage.warning('您还没有作者权限，请先申请成为作者')
      next('/user')
    } else {
      next('/home')
    }
    return
  }

  next()
})

export default router

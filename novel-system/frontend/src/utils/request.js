import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const PUBLIC_PATHS = ['/home', '/search', '/hot', '/new', '/novel', '/chapter', '/login', '/register']

const isPublicPath = () => {
  const currentPath = window.location.pathname
  return PUBLIC_PATHS.some((path) => currentPath.startsWith(path))
}

const DEFAULT_CACHE_TIME = 5 * 60 * 1000
const MAX_CACHE_SIZE = 100

const cacheManager = {
  cache: new Map(),
  accessOrder: [],

  get(key) {
    const item = this.cache.get(key)
    if (!item) return null
    if (Date.now() > item.expireTime) {
      this.cache.delete(key)
      this.accessOrder = this.accessOrder.filter((k) => k !== key)
      return null
    }
    this.accessOrder = this.accessOrder.filter((k) => k !== key)
    this.accessOrder.push(key)
    return item.data
  },

  set(key, data, ttl = DEFAULT_CACHE_TIME) {
    if (this.cache.size >= MAX_CACHE_SIZE && !this.cache.has(key)) {
      const oldestKey = this.accessOrder.shift()
      if (oldestKey) this.cache.delete(oldestKey)
    }
    this.cache.set(key, {
      data,
      expireTime: Date.now() + ttl,
    })
    this.accessOrder = this.accessOrder.filter((k) => k !== key)
    this.accessOrder.push(key)
  },

  delete(key) {
    this.cache.delete(key)
    this.accessOrder = this.accessOrder.filter((k) => k !== key)
  },

  clear() {
    this.cache.clear()
    this.accessOrder = []
  },
}

const requestQueue = new Map()

const API = {
  auth: {
    login: { method: 'POST', path: '/users/login' },
    register: { method: 'POST', path: '/users/register' },
    currentUser: { method: 'GET', path: '/users/me' },
    updatePassword: { method: 'PUT', path: '/users/password' },
    updateProfile: { method: 'PUT', path: '/users/me/profile' },
    updatePenName: { method: 'PUT', path: '/users/me/pen-name' },
    getUserInfo: { method: 'GET', path: '/users/me' },
    refreshToken: { method: 'POST', path: '/users/refresh-token' },
  },
  novels: {
    list: { method: 'GET', path: '/novels' },
    detail: (id) => ({ method: 'GET', path: `/novels/${id}` }),
    hot: { method: 'GET', path: '/novels/hot' },
    new: { method: 'GET', path: '/novels/new' },
    recent: { method: 'GET', path: '/novels/recent' },
    chapters: (novelId) => ({ method: 'GET', path: `/novels/${novelId}/chapters` }),
    chapterContent: (novelId, chapterId) => ({ method: 'GET', path: `/novels/${novelId}/chapters/${chapterId}` }),
    checkShelve: (novelId) => ({ method: 'GET', path: `/novels/${novelId}/check-shelve` }),
    comments: (novelId) => ({ method: 'GET', path: `/novels/${novelId}/comments` }),
    addComment: (novelId) => ({ method: 'POST', path: `/novels/${novelId}/comments` }),
    deleteComment: (novelId, commentId) => ({ method: 'DELETE', path: `/novels/${novelId}/comments/${commentId}` }),
    replyComment: (novelId, commentId) => ({
      method: 'POST',
      path: `/novels/${novelId}/comments/${commentId}/replies`,
    }),
    getReplies: (novelId, commentId) => ({ method: 'GET', path: `/novels/${novelId}/comments/${commentId}/replies` }),
    likeComment: (novelId, commentId) => ({ method: 'POST', path: `/novels/${novelId}/comments/${commentId}/like` }),
    purchase: { method: 'POST', path: '/users/me/purchases' },
  },
  reader: {
    hot: { method: 'GET', path: '/novels/hot' },
    new: { method: 'GET', path: '/novels/new' },
    recent: { method: 'GET', path: '/novels/recent' },
    categories: { method: 'GET', path: '/categories' },
    search: { method: 'GET', path: '/search' },
    saveHistory: { method: 'POST', path: '/users/me/history' },
    history: { method: 'GET', path: '/users/me/history' },
    historyProgress: (novelId) => ({ method: 'GET', path: `/users/me/history/${novelId}` }),
    recommendations: { method: 'GET', path: '/users/me/recommendations' },
    stats: { method: 'GET', path: '/users/me/stats' },
  },
  chapters: {
    list: (novelId) => ({ method: 'GET', path: `/novels/${novelId}/chapters` }),
    content: (novelId, id) => ({ method: 'GET', path: `/novels/${novelId}/chapters/${id}` }),
  },
  wallet: {
    recharge: { method: 'POST', path: '/users/me/wallet/recharge' },
    balance: { method: 'GET', path: '/users/me/wallet/balance' },
    balanceDetail: { method: 'GET', path: '/users/me/wallet/balance/detail' },
    rechargeHistory: { method: 'GET', path: '/users/me/wallet/recharges' },
  },
  purchases: {
    create: { method: 'POST', path: '/users/me/purchases' },
    list: { method: 'GET', path: '/users/me/purchases' },
    history: { method: 'GET', path: '/users/me/purchases/history' },
    chapterIds: (novelId) => ({ method: 'GET', path: `/users/me/purchases/chapters/${novelId}` }),
  },
  orders: {
    list: { method: 'GET', path: '/users/me/orders' },
    detail: (orderNo) => ({ method: 'GET', path: `/users/me/orders/${orderNo}` }),
  },
  favorites: {
    add: (novelId) => ({ method: 'POST', path: `/users/me/favorites/${novelId}` }),
    remove: (novelId) => ({ method: 'DELETE', path: `/users/me/favorites/${novelId}` }),
    check: (novelId) => ({ method: 'GET', path: `/users/me/favorites/${novelId}/status` }),
    list: { method: 'GET', path: '/users/me/favorites' },
  },
  notification: {
    list: { method: 'GET', path: '/users/me/notifications' },
    unreadCount: { method: 'GET', path: '/users/me/notifications/unread-count' },
    markRead: (id) => ({ method: 'PATCH', path: `/users/me/notifications/${id}/read` }),
    markAllRead: { method: 'PATCH', path: '/users/me/notifications/read-all' },
    delete: (id) => ({ method: 'DELETE', path: `/users/me/notifications/${id}` }),
    active: { method: 'GET', path: '/notifications/active' },
    published: { method: 'GET', path: '/notifications/published' },
    detail: (id) => ({ method: 'GET', path: `/notifications/${id}` }),
  },
  similar: (id) => ({ method: 'GET', path: `/novels/${id}/similar` }),
  upload: {
    cover: { method: 'POST', path: '/upload/cover' },
    avatar: { method: 'POST', path: '/upload/avatar' },
    randomCover: { method: 'GET', path: '/upload/random-cover' },
  },
  author: {
    apply: { method: 'POST', path: '/authors/apply' },
    applyStatus: { method: 'GET', path: '/authors/apply/status' },
    novels: { method: 'GET', path: '/authors/novels' },
    novelDetail: (id) => ({ method: 'GET', path: `/authors/novels/${id}` }),
    createNovel: { method: 'POST', path: '/authors/novels' },
    updateNovel: (id) => ({ method: 'PUT', path: `/authors/novels/${id}` }),
    deleteNovel: (id) => ({ method: 'DELETE', path: `/authors/novels/${id}` }),
    shelveNovel: (novelId) => ({ method: 'PUT', path: `/authors/novels/${novelId}/shelve` }),
    unshelveNovel: (novelId) => ({ method: 'PUT', path: `/authors/novels/${novelId}/unshelve` }),
    chapters: (novelId) => ({ method: 'GET', path: `/authors/novels/${novelId}/chapters` }),
    chapterDetail: (id) => ({ method: 'GET', path: `/authors/chapters/${id}` }),
    createChapter: (novelId) => ({ method: 'POST', path: `/authors/novels/${novelId}/chapters` }),
    updateChapter: (id) => ({ method: 'PUT', path: `/authors/chapters/${id}` }),
    deleteChapter: (id) => ({ method: 'DELETE', path: `/authors/chapters/${id}` }),
    chapterOrder: (novelId) => ({ method: 'PUT', path: `/authors/novels/${novelId}/chapters/order` }),
    stats: { method: 'GET', path: '/authors/stats' },
    income: {
      stats: { method: 'GET', path: '/authors/me/income/stats' },
      records: { method: 'GET', path: '/authors/me/income/records' },
      withdrawals: { method: 'GET', path: '/authors/me/income/withdrawals' },
      withdrawalStats: { method: 'GET', path: '/authors/me/income/withdrawals/stats' },
      withdraw: { method: 'POST', path: '/authors/me/income/withdrawals' },
    },
  },
  admin: {
    login: { method: 'POST', path: '/admin/login' },
    stats: { method: 'GET', path: '/admin/stats' },
    pendingNovels: { method: 'GET', path: '/admin/reviews/novels' },
    pendingChapters: { method: 'GET', path: '/admin/reviews/chapters' },
    reviewNovel: (id) => ({ method: 'POST', path: `/admin/reviews/novels/${id}` }),
    reviewChapter: (id) => ({ method: 'POST', path: `/admin/reviews/chapters/${id}` }),
    deleteChapter: (id) => ({ method: 'DELETE', path: `/admin/chapters/${id}` }),
    batchDeleteChapters: { method: 'DELETE', path: '/admin/chapters' },
    users: { method: 'GET', path: '/admin/users' },
    updateUserStatus: (id) => ({ method: 'PATCH', path: `/admin/users/${id}/status` }),
    updateUserRole: (id) => ({ method: 'PATCH', path: `/admin/users/${id}/role` }),
    deleteUser: (id) => ({ method: 'DELETE', path: `/admin/users/${id}` }),
    batchDeleteUsers: { method: 'DELETE', path: '/admin/users' },
    novels: { method: 'GET', path: '/admin/novels' },
    offlineNovel: (id) => ({ method: 'PATCH', path: `/admin/novels/${id}/offline` }),
    onlineNovel: (id) => ({ method: 'PATCH', path: `/admin/novels/${id}/online` }),
    updateNovelCover: (id) => ({ method: 'PATCH', path: `/admin/novels/${id}/cover` }),
    deleteNovel: (id) => ({ method: 'DELETE', path: `/admin/novels/${id}` }),
    batchDeleteNovels: { method: 'DELETE', path: '/admin/novels' },
    approveAuthor: (userId) => ({ method: 'POST', path: `/admin/author-applies/${userId}/approve` }),
    authorApplies: { method: 'GET', path: '/admin/author-applies' },
    reviewApply: (id) => ({ method: 'POST', path: `/admin/author-applies/${id}/review` }),
    deleteAuthorApply: (id) => ({ method: 'DELETE', path: `/admin/author-applies/${id}` }),
    batchDeleteAuthorApplies: { method: 'DELETE', path: '/admin/author-applies' },
    recharges: { method: 'GET', path: '/admin/recharges' },
    rechargeCancel: (id) => ({ method: 'POST', path: `/admin/recharges/${id}/cancel` }),
    rechargeRefund: (id) => ({ method: 'POST', path: `/admin/recharges/${id}/refund` }),
    deleteRecharge: (id) => ({ method: 'DELETE', path: `/admin/recharges/${id}` }),
    reviews: { method: 'GET', path: '/admin/reviews' },
    purchases: { method: 'GET', path: '/admin/purchases' },
    searchPurchases: { method: 'GET', path: '/admin/purchases/search' },
    purchaseRefund: (id) => ({ method: 'POST', path: `/admin/purchases/${id}/refund` }),
    deleteOrder: (id) => ({ method: 'DELETE', path: `/admin/orders/${id}` }),
    batchDeleteOrders: { method: 'DELETE', path: '/admin/orders' },
    getHotNovels: { method: 'GET', path: '/admin/novels/hot' },
    getPurchaseRanking: { method: 'GET', path: '/admin/novels/purchase-ranking' },
    withdrawals: { method: 'GET', path: '/admin/withdrawals' },
    approveWithdrawal: (id) => ({ method: 'PATCH', path: `/admin/withdrawals/${id}` }),
    getComments: { method: 'GET', path: '/admin/comments' },
    deleteComment: (id) => ({ method: 'DELETE', path: `/admin/comments/${id}` }),
    batchDeleteComments: { method: 'DELETE', path: '/admin/comments' },
    feedbacks: { method: 'GET', path: '/admin/feedbacks' },
    feedbackDetail: (id) => ({ method: 'GET', path: `/admin/feedbacks/${id}` }),
    handleFeedback: (id) => ({ method: 'POST', path: `/admin/feedbacks/${id}/handle` }),
    deleteFeedback: (id) => ({ method: 'DELETE', path: `/admin/feedbacks/${id}` }),
    batchDeleteFeedbacks: { method: 'DELETE', path: '/admin/feedbacks' },
  },
  ai: {
    chat: { method: 'POST', path: '/ai/chat' },
    expand: { method: 'POST', path: '/ai/expand' },
    config: { method: 'GET', path: '/ai/config' },
    configDefault: { method: 'GET', path: '/ai/config/default' },
    configSave: { method: 'POST', path: '/ai/config' },
    configUpdate: { method: 'PUT', path: '/ai/config' },
    configDelete: (id) => ({ method: 'DELETE', path: `/ai/config/${id}` }),
    configSetDefault: (id) => ({ method: 'POST', path: `/ai/config/default/${id}` }),
  },
  customer: {
    chat: { method: 'POST', path: '/customer/chat' },
    startSession: { method: 'POST', path: '/customer/session/start' },
    conversations: { method: 'GET', path: '/customer/conversations' },
    messages: (sessionId) => ({ method: 'GET', path: `/customer/messages?sessionId=${sessionId}` }),
    close: (sessionId) => ({ method: 'POST', path: `/customer/close?sessionId=${sessionId}` }),
    transfer: (sessionId) => ({ method: 'POST', path: `/customer/transfer?sessionId=${sessionId}` }),
    rate: (sessionId, rating) => ({ method: 'POST', path: `/customer/rate?sessionId=${sessionId}&rating=${rating}` }),
    quickReplies: { method: 'GET', path: '/customer/quick-replies' },
  },
  feedback: {
    create: { method: 'POST', path: '/feedbacks' },
    myList: { method: 'GET', path: '/feedbacks/my' },
    detail: (id) => ({ method: 'GET', path: `/feedbacks/${id}` }),
  },
  news: {
    carousel: { method: 'GET', path: '/news/carousel' },
    list: { method: 'GET', path: '/news/carousel' },
    detail: (id) => ({ method: 'GET', path: `/news/${id}` }),
  },
  adminNews: {
    list: { method: 'GET', path: '/admin/news' },
    detail: (id) => ({ method: 'GET', path: `/admin/news/${id}` }),
    create: { method: 'POST', path: '/admin/news' },
    update: (id) => ({ method: 'PUT', path: `/admin/news/${id}` }),
    delete: (id) => ({ method: 'DELETE', path: `/admin/news/${id}` }),
    updateStatus: (id) => ({ method: 'PUT', path: `/admin/news/${id}/status` }),
    updateCarousel: (id) => ({ method: 'PUT', path: `/admin/news/${id}/carousel` }),
    batchDelete: { method: 'POST', path: '/admin/news/batch-delete' },
    batchUpdateStatus: { method: 'POST', path: '/admin/news/batch-status' },
    batchUpdateCarousel: { method: 'POST', path: '/admin/news/batch-carousel' },
  },
}

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8',
  },
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    if (config.data instanceof FormData) {
      delete config.headers['Content-Type']
    }
    config._isGetRequest = config.method === 'GET' || config.method === 'get'
    config._requestId = generateRequestId()
    config._startTime = Date.now()
    console.log(`[API请求:${config._requestId}] ${config.method?.toUpperCase()} ${config.url}`, {
      params: config.params,
      data: config.data instanceof FormData ? '[FormData]' : config.data,
    })
    return config
  },
  (error) => {
    console.error('[API请求配置错误]', error)
    return Promise.reject(error)
  }
)

const generateRequestId = () => {
  return `req_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
}

const SILENT_ERROR_CODES = [404, 409, 410, 422]

request.interceptors.response.use(
  (response) => {
    const config = response.config
    const duration = Date.now() - (config._startTime || Date.now())
    console.log(`[API响应:${config._requestId}] ${config.method?.toUpperCase()} ${config.url} - ${duration}ms`, {
      code: response.data?.code,
      message: response.data?.message,
    })

    const res = response.data
    const isGetRequest = response.config._isGetRequest
    if (res.code === 401 || res.code === 1003) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      if (!isPublicPath()) {
        router.push('/login')
      }
      ElMessage.warning('登录已过期，请重新登录')
      return Promise.reject(new Error(res.message || '登录已过期'))
    }
    if (res.code !== 200 && res.code !== 201 && res.code !== 204) {
      if (!isGetRequest || !SILENT_ERROR_CODES.includes(res.code)) {
        ElMessage.error(res.message || '请求失败')
      }
      console.warn(`[API业务错误:${config._requestId}] code=${res.code}, message=${res.message}`)
      const err = new Error(res.message || '请求失败')
      err.code = res.code
      return Promise.reject(err)
    }
    return res
  },
  (error) => {
    const config = error.config || {}
    const duration = Date.now() - (config._startTime || Date.now())
    const status = error.response?.status
    const data = error.response?.data

    if (status !== 401) {
      console.error(
        `[API响应错误:${config._requestId || 'unknown'}] ${config.method?.toUpperCase()} ${config.url} - ${duration}ms`,
        {
          status: status,
          message: error.message,
          data: data,
        }
      )
    }

    const isGetRequest = error.config?._isGetRequest
    const isSilent = error.config?._silent
    if (error.response) {
      if (status === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        if (!isSilent && !isPublicPath()) {
          router.push('/login')
        }
        if (!isSilent) {
          ElMessage.warning('登录已过期，请重新登录')
        }
      } else if (status === 403) {
        ElMessage.error(data?.message || '没有权限访问此资源')
      } else if (status >= 500) {
        ElMessage.error('服务器繁忙，请稍后再试')
        console.error(`[API服务端错误] status=${status}, url=${config.url}`, data)
      } else if (status === 404) {
        if (!isGetRequest) {
          ElMessage.error(data?.message || '请求的资源不存在')
        }
      } else if (status === 429) {
        ElMessage.warning('操作过于频繁，请稍后再试')
      } else {
        // 检查是否是 Token 过期错误且是 GET 请求
        const isTokenExpiredError = data?.message?.includes('Token已过期') || data?.message?.includes('token expired')
        if (!isGetRequest || !isTokenExpiredError) {
          ElMessage.error(data?.message || `请求失败 (${status})`)
        }
      }
      if (data && data.code !== undefined) {
        const err = new Error(data.message || '请求失败')
        err.code = data.code
        return Promise.reject(err)
      } else {
        const err = new Error(data?.message || '系统内部错误')
        err.code = status
        return Promise.reject(err)
      }
    } else if (error.request) {
      console.error('[API网络错误] 请求未收到响应', error.request)
      ElMessage.error('网络连接失败，请检查您的网络')
    } else {
      console.error('[API请求错误]', error.message)
      if (!isGetRequest) {
        ElMessage.error(error.message || '请求失败')
      }
    }
    return Promise.reject(error)
  }
)

const requestWithCache = async (method, url, config = {}) => {
  const { useCache = false, cacheTime = DEFAULT_CACHE_TIME, ...rest } = config
  const cacheKey = useCache ? `${method}:${url}:${JSON.stringify(rest.params || rest.data || {})}` : null

  if (useCache && method === 'GET' && cacheKey) {
    const cachedData = cacheManager.get(cacheKey)
    if (cachedData) {
      return cachedData
    }
  }

  const response = await request({ method, url, ...rest })

  if (useCache && cacheKey && response.code === 200) {
    cacheManager.set(cacheKey, response, cacheTime)
  }

  return response
}

export { API, request, requestWithCache, cacheManager }

export const formatNumber = (num) => {
  if (!num) return '0'
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toString()
}

export const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`

  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

export const vLazy = {
  mounted(el, binding) {
    const defaultSrc = el.src
    el.src = ''

    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            el.src = binding.value || defaultSrc
            observer.unobserve(el)
          }
        })
      },
      { threshold: 0.1 }
    )

    observer.observe(el)

    el._lazyObserver = observer
  },
  beforeUnmount(el) {
    if (el._lazyObserver) {
      el._lazyObserver.disconnect()
    }
  },
}

export const getFileUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  if (path.startsWith('/default-cover')) return path
  if (path.startsWith('/uploads')) return path.replace('/uploads', '/api/upload')
  if (path.startsWith('/upload')) return `/api${path}`
  const normalizedPath = path.startsWith('/') ? path.slice(1) : path
  return `/api/upload/${normalizedPath}`
}

export default request

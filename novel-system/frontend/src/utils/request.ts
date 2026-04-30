import axios from 'axios'
import type { AxiosInstance, AxiosRequestConfig, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import type { ApiResponse } from '@/types'

const PUBLIC_PATHS = ['/home', '/search', '/hot', '/new', '/novel', '/chapter', '/login', '/register']

const isPublicPath = (): boolean => {
  const currentPath = window.location.pathname
  return PUBLIC_PATHS.some((path) => currentPath.startsWith(path))
}

const DEFAULT_CACHE_TIME = 5 * 60 * 1000
const MAX_CACHE_SIZE = 100

interface CacheItem {
  data: any
  expireTime: number
}

const cacheManager = {
  cache: new Map<string, CacheItem>(),
  accessOrder: [] as string[],

  get(key: string): any | null {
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

  set(key: string, data: any, ttl: number = DEFAULT_CACHE_TIME): void {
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

  delete(key: string): void {
    this.cache.delete(key)
    this.accessOrder = this.accessOrder.filter((k) => k !== key)
  },

  clear(): void {
    this.cache.clear()
    this.accessOrder = []
  },
}

const requestQueue = new Map<string, any>()

interface ApiEndpoint {
  method: string
  path: string | ((...args: any[]) => string)
}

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
    detail: (id: number) => ({ method: 'GET', path: `/novels/${id}` }),
    hot: { method: 'GET', path: '/novels/hot' },
    new: { method: 'GET', path: '/novels/new' },
    recent: { method: 'GET', path: '/novels/recent' },
    chapters: (novelId: number) => ({ method: 'GET', path: `/novels/${novelId}/chapters` }),
    chapterContent: (novelId: number, chapterId: number) => ({ method: 'GET', path: `/novels/${novelId}/chapters/${chapterId}` }),
    checkShelve: (novelId: number) => ({ method: 'GET', path: `/novels/${novelId}/check-shelve` }),
    comments: (novelId: number) => ({ method: 'GET', path: `/novels/${novelId}/comments` }),
    addComment: (novelId: number) => ({ method: 'POST', path: `/novels/${novelId}/comments` }),
    deleteComment: (novelId: number, commentId: number) => ({ method: 'DELETE', path: `/novels/${novelId}/comments/${commentId}` }),
    replyComment: (novelId: number, commentId: number) => ({
      method: 'POST',
      path: `/novels/${novelId}/comments/${commentId}/replies`,
    }),
    getReplies: (novelId: number, commentId: number) => ({ method: 'GET', path: `/novels/${novelId}/comments/${commentId}/replies` }),
    likeComment: (novelId: number, commentId: number) => ({ method: 'POST', path: `/novels/${novelId}/comments/${commentId}/like` }),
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
    historyProgress: (novelId: number) => ({ method: 'GET', path: `/users/me/history/${novelId}` }),
    recommendations: { method: 'GET', path: '/users/me/recommendations' },
    stats: { method: 'GET', path: '/users/me/stats' },
  },
  chapters: {
    list: (novelId: number) => ({ method: 'GET', path: `/novels/${novelId}/chapters` }),
    content: (novelId: number, id: number) => ({ method: 'GET', path: `/novels/${novelId}/chapters/${id}` }),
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
    chapterIds: (novelId: number) => ({ method: 'GET', path: `/users/me/purchases/chapters/${novelId}` }),
  },
  orders: {
    list: { method: 'GET', path: '/users/me/orders' },
    detail: (orderNo: string) => ({ method: 'GET', path: `/users/me/orders/${orderNo}` }),
  },
  favorites: {
    add: (novelId: number) => ({ method: 'POST', path: `/users/me/favorites/${novelId}` }),
    remove: (novelId: number) => ({ method: 'DELETE', path: `/users/me/favorites/${novelId}` }),
    check: (novelId: number) => ({ method: 'GET', path: `/users/me/favorites/${novelId}/status` }),
    list: { method: 'GET', path: '/users/me/favorites' },
  },
  notification: {
    list: { method: 'GET', path: '/users/me/notifications' },
    unreadCount: { method: 'GET', path: '/users/me/notifications/unread-count' },
    markRead: (id: number) => ({ method: 'PATCH', path: `/users/me/notifications/${id}/read` }),
    markAllRead: { method: 'PATCH', path: '/users/me/notifications/read-all' },
    delete: (id: number) => ({ method: 'DELETE', path: `/users/me/notifications/${id}` }),
    active: { method: 'GET', path: '/notifications/active' },
    published: { method: 'GET', path: '/notifications/published' },
    detail: (id: number) => ({ method: 'GET', path: `/notifications/${id}` }),
  },
  similar: (id: number) => ({ method: 'GET', path: `/novels/${id}/similar` }),
  upload: {
    cover: { method: 'POST', path: '/upload/cover' },
    avatar: { method: 'POST', path: '/upload/avatar' },
    randomCover: { method: 'GET', path: '/upload/random-cover' },
  },
  author: {
    apply: { method: 'POST', path: '/authors/apply' },
    applyStatus: { method: 'GET', path: '/authors/apply/status' },
    novels: { method: 'GET', path: '/authors/novels' },
    novelDetail: (id: number) => ({ method: 'GET', path: `/authors/novels/${id}` }),
    createNovel: { method: 'POST', path: '/authors/novels' },
    updateNovel: (id: number) => ({ method: 'PUT', path: `/authors/novels/${id}` }),
    deleteNovel: (id: number) => ({ method: 'DELETE', path: `/authors/novels/${id}` }),
    shelveNovel: (novelId: number) => ({ method: 'PUT', path: `/authors/novels/${novelId}/shelve` }),
    unshelveNovel: (novelId: number) => ({ method: 'PUT', path: `/authors/novels/${novelId}/unshelve` }),
    chapters: (novelId: number) => ({ method: 'GET', path: `/authors/novels/${novelId}/chapters` }),
    chapterDetail: (id: number) => ({ method: 'GET', path: `/authors/chapters/${id}` }),
    createChapter: (novelId: number) => ({ method: 'POST', path: `/authors/novels/${novelId}/chapters` }),
    updateChapter: (id: number) => ({ method: 'PUT', path: `/authors/chapters/${id}` }),
    deleteChapter: (id: number) => ({ method: 'DELETE', path: `/authors/chapters/${id}` }),
    chapterOrder: (novelId: number) => ({ method: 'PUT', path: `/authors/novels/${novelId}/chapters/order` }),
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
    reviewNovel: (id: number) => ({ method: 'POST', path: `/admin/reviews/novels/${id}` }),
    reviewChapter: (id: number) => ({ method: 'POST', path: `/admin/reviews/chapters/${id}` }),
    deleteChapter: (id: number) => ({ method: 'DELETE', path: `/admin/chapters/${id}` }),
    batchDeleteChapters: { method: 'DELETE', path: '/admin/chapters' },
    users: { method: 'GET', path: '/admin/users' },
    updateUserStatus: (id: number) => ({ method: 'PATCH', path: `/admin/users/${id}/status` }),
    updateUserRole: (id: number) => ({ method: 'PATCH', path: `/admin/users/${id}/role` }),
    deleteUser: (id: number) => ({ method: 'DELETE', path: `/admin/users/${id}` }),
    batchDeleteUsers: { method: 'DELETE', path: '/admin/users' },
    novels: { method: 'GET', path: '/admin/novels' },
    offlineNovel: (id: number) => ({ method: 'PATCH', path: `/admin/novels/${id}/offline` }),
    onlineNovel: (id: number) => ({ method: 'PATCH', path: `/admin/novels/${id}/online` }),
    updateNovelCover: (id: number) => ({ method: 'PATCH', path: `/admin/novels/${id}/cover` }),
    deleteNovel: (id: number) => ({ method: 'DELETE', path: `/admin/novels/${id}` }),
    batchDeleteNovels: { method: 'DELETE', path: '/admin/novels' },
    approveAuthor: (userId: number) => ({ method: 'POST', path: `/admin/author-applies/${userId}/approve` }),
    authorApplies: { method: 'GET', path: '/admin/author-applies' },
    reviewApply: (id: number) => ({ method: 'POST', path: `/admin/author-applies/${id}/review` }),
    deleteAuthorApply: (id: number) => ({ method: 'DELETE', path: `/admin/author-applies/${id}` }),
    batchDeleteAuthorApplies: { method: 'DELETE', path: '/admin/author-applies' },
    recharges: { method: 'GET', path: '/admin/recharges' },
    rechargeCancel: (id: number) => ({ method: 'POST', path: `/admin/recharges/${id}/cancel` }),
    rechargeRefund: (id: number) => ({ method: 'POST', path: `/admin/recharges/${id}/refund` }),
    deleteRecharge: (id: number) => ({ method: 'DELETE', path: `/admin/recharges/${id}` }),
    reviews: { method: 'GET', path: '/admin/reviews' },
    purchases: { method: 'GET', path: '/admin/purchases' },
    searchPurchases: { method: 'GET', path: '/admin/purchases/search' },
    purchaseRefund: (id: number) => ({ method: 'POST', path: `/admin/purchases/${id}/refund` }),
    deleteOrder: (id: number) => ({ method: 'DELETE', path: `/admin/orders/${id}` }),
    batchDeleteOrders: { method: 'DELETE', path: '/admin/orders' },
    getHotNovels: { method: 'GET', path: '/admin/novels/hot' },
    getPurchaseRanking: { method: 'GET', path: '/admin/novels/purchase-ranking' },
    withdrawals: { method: 'GET', path: '/admin/withdrawals' },
    approveWithdrawal: (id: number) => ({ method: 'PATCH', path: `/admin/withdrawals/${id}` }),
    getComments: { method: 'GET', path: '/admin/comments' },
    deleteComment: (id: number) => ({ method: 'DELETE', path: `/admin/comments/${id}` }),
    batchDeleteComments: { method: 'DELETE', path: '/admin/comments' },
    feedbacks: { method: 'GET', path: '/admin/feedbacks' },
    feedbackDetail: (id: number) => ({ method: 'GET', path: `/admin/feedbacks/${id}` }),
    handleFeedback: (id: number) => ({ method: 'POST', path: `/admin/feedbacks/${id}/handle` }),
    deleteFeedback: (id: number) => ({ method: 'DELETE', path: `/admin/feedbacks/${id}` }),
    batchDeleteFeedbacks: { method: 'DELETE', path: '/admin/feedbacks' },
  },
  ai: {
    chat: { method: 'POST', path: '/ai/chat' },
    expand: { method: 'POST', path: '/ai/expand' },
    config: { method: 'GET', path: '/ai/config' },
    configDefault: { method: 'GET', path: '/ai/config/default' },
    configSave: { method: 'POST', path: '/ai/config' },
    configUpdate: { method: 'PUT', path: '/ai/config' },
    configDelete: (id: number) => ({ method: 'DELETE', path: `/ai/config/${id}` }),
    configSetDefault: (id: number) => ({ method: 'POST', path: `/ai/config/default/${id}` }),
  },
  customer: {
    chat: { method: 'POST', path: '/customer/chat' },
    startSession: { method: 'POST', path: '/customer/session/start' },
    conversations: { method: 'GET', path: '/customer/conversations' },
    messages: (sessionId: string) => ({ method: 'GET', path: `/customer/messages?sessionId=${sessionId}` }),
    close: (sessionId: string) => ({ method: 'POST', path: `/customer/close?sessionId=${sessionId}` }),
    transfer: (sessionId: string) => ({ method: 'POST', path: `/customer/transfer?sessionId=${sessionId}` }),
    rate: (sessionId: string, rating: number) => ({ method: 'POST', path: `/customer/rate?sessionId=${sessionId}&rating=${rating}` }),
    quickReplies: { method: 'GET', path: '/customer/quick-replies' },
  },
  feedback: {
    create: { method: 'POST', path: '/feedbacks' },
    myList: { method: 'GET', path: '/feedbacks/my' },
    detail: (id: number) => ({ method: 'GET', path: `/feedbacks/${id}` }),
  },
  news: {
    carousel: { method: 'GET', path: '/news/carousel' },
    list: { method: 'GET', path: '/news/carousel' },
    detail: (id: number) => ({ method: 'GET', path: `/news/${id}` }),
  },
  adminNews: {
    list: { method: 'GET', path: '/admin/news' },
    detail: (id: number) => ({ method: 'GET', path: `/admin/news/${id}` }),
    create: { method: 'POST', path: '/admin/news' },
    update: (id: number) => ({ method: 'PUT', path: `/admin/news/${id}` }),
    delete: (id: number) => ({ method: 'DELETE', path: `/admin/news/${id}` }),
    updateStatus: (id: number) => ({ method: 'PUT', path: `/admin/news/${id}/status` }),
    updateCarousel: (id: number) => ({ method: 'PUT', path: `/admin/news/${id}/carousel` }),
    batchDelete: { method: 'POST', path: '/admin/news/batch-delete' },
    batchUpdateStatus: { method: 'POST', path: '/admin/news/batch-status' },
    batchUpdateCarousel: { method: 'POST', path: '/admin/news/batch-carousel' },
  },
}

const request: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8',
  },
})

request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // 从 Pinia store 的持久化 key 中读取 token
    const storedUser = localStorage.getItem('novel-user')
    let token: string | null = null
    if (storedUser) {
      try {
        const parsed = JSON.parse(storedUser)
        token = parsed.token || null
      } catch (e) {
        // 如果解析失败，尝试直接从 localStorage 读取
        token = localStorage.getItem('token')
      }
    } else {
      // 兼容旧的存储方式
      token = localStorage.getItem('token')
    }
    
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    if (config.data instanceof FormData) {
      delete config.headers['Content-Type']
    }
    ;(config as any)._isGetRequest = config.method === 'GET' || config.method === 'get'
    ;(config as any)._requestId = generateRequestId()
    ;(config as any)._startTime = Date.now()
    console.log(`[API请求:${(config as any)._requestId}] ${config.method?.toUpperCase()} ${config.url}`, {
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

const generateRequestId = (): string => {
  return `req_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
}

const SILENT_ERROR_CODES = [404, 409, 410, 422]

request.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    const config = response.config as any
    const duration = Date.now() - (config._startTime || Date.now())
    console.log(`[API响应:${config._requestId}] ${config.method?.toUpperCase()} ${config.url} - ${duration}ms`, {
      code: response.data?.code,
      message: response.data?.message,
    })

    const res = response.data
    const isGetRequest = config._isGetRequest
    if (res.code === 401 || res.code === 1003) {
      const hadToken = Boolean(localStorage.getItem('novel-user') || localStorage.getItem('token'))
      localStorage.removeItem('novel-user')
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      if (!isPublicPath()) {
        router.push('/login')
      }
      ElMessage.warning(hadToken ? '登录已过期，请重新登录' : '请先登录')
      return Promise.reject(new Error(res.message || (hadToken ? '登录已过期' : '请先登录')))
    }
    if (res.code !== 200 && res.code !== 201 && res.code !== 204) {
      if (!isGetRequest || !SILENT_ERROR_CODES.includes(res.code)) {
        ElMessage.error(res.message || '请求失败')
      }
      console.warn(`[API业务错误:${config._requestId}] code=${res.code}, message=${res.message}`)
      const err: any = new Error(res.message || '请求失败')
      err.code = res.code
      return Promise.reject(err)
    }
    return res
  },
  (error) => {
    const config = (error.config || {}) as any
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
        localStorage.removeItem('novel-user')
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
        const isTokenExpiredError = data?.message?.includes('Token已过期') || data?.message?.includes('token expired')
        if (!isGetRequest || !isTokenExpiredError) {
          ElMessage.error(data?.message || `请求失败 (${status})`)
        }
      }
      if (data && data.code !== undefined) {
        const err: any = new Error(data.message || '请求失败')
        err.code = data.code
        return Promise.reject(err)
      } else {
        const err: any = new Error(data?.message || '系统内部错误')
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

interface RequestWithCacheConfig extends AxiosRequestConfig {
  useCache?: boolean
  cacheTime?: number
}

const requestWithCache = async (method: string, url: string, config: RequestWithCacheConfig = {}): Promise<ApiResponse> => {
  const { useCache = false, cacheTime = DEFAULT_CACHE_TIME, ...rest } = config
  const cacheKey = useCache ? `${method}:${url}:${JSON.stringify(rest.params || rest.data || {})}` : null

  if (useCache && method === 'GET' && cacheKey) {
    const cachedData = cacheManager.get(cacheKey)
    if (cachedData) {
      return cachedData
    }
  }

  const response = await request({ method, url, ...rest })

  if (useCache && cacheKey && (response as any).code === 200) {
    cacheManager.set(cacheKey, response, cacheTime)
  }

  return response as ApiResponse
}

export { API, request, requestWithCache, cacheManager }

export const formatNumber = (num: number | string): string => {
  if (!num) return '0'
  const numVal = typeof num === 'string' ? parseFloat(num) : num
  if (numVal >= 10000) {
    return (numVal / 10000).toFixed(1) + '万'
  }
  return numVal.toString()
}

export const formatTime = (time: string | Date): string => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`

  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

export const vLazy = {
  mounted(el: HTMLImageElement, binding: any) {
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
    ;(el as any)._lazyObserver = observer
  },
  beforeUnmount(el: HTMLImageElement) {
    if ((el as any)._lazyObserver) {
      ;(el as any)._lazyObserver.disconnect()
    }
  },
}

export const getFileUrl = (path: string): string => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  if (path.startsWith('/default-cover')) return path
  if (path.startsWith('/uploads')) return path.replace('/uploads', '/api/upload')
  if (path.startsWith('/upload')) return `/api${path}`
  const normalizedPath = path.startsWith('/') ? path.slice(1) : path
  return `/api/upload/${normalizedPath}`
}

export default request

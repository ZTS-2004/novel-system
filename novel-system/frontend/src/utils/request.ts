import axios from 'axios'
import type { AxiosInstance, AxiosRequestConfig, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import type { ApiResponse } from '@/types'
import { logger } from '@/utils/logger'
import { isPublicPath } from '@/constants'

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
    login: { method: 'POST', path: '/api/users/login' },
    register: { method: 'POST', path: '/api/users/register' },
    currentUser: { method: 'GET', path: '/api/users/me' },
    updatePassword: { method: 'PUT', path: '/api/users/password' },
    updateProfile: { method: 'PUT', path: '/api/users/me/profile' },
    updatePenName: { method: 'PUT', path: '/api/users/me/pen-name' },
    getUserInfo: { method: 'GET', path: '/api/users/me' },
    refreshToken: { method: 'POST', path: '/api/users/refresh-token' },
  },
  novels: {
    list: { method: 'GET', path: '/api/novels' },
    detail: (id: number) => ({ method: 'GET', path: `/api/novels/${id}` }),
    hot: { method: 'GET', path: '/api/novels/hot' },
    new: { method: 'GET', path: '/api/novels/new' },
    recent: { method: 'GET', path: '/api/novels/recent' },
    chapters: (novelId: number) => ({ method: 'GET', path: `/api/novels/${novelId}/chapters` }),
    chapterContent: (novelId: number, chapterId: number) => ({ method: 'GET', path: `/api/novels/${novelId}/chapters/${chapterId}` }),
    checkShelve: (novelId: number) => ({ method: 'GET', path: `/api/novels/${novelId}/check-shelve` }),
    comments: (novelId: number) => ({ method: 'GET', path: `/api/novels/${novelId}/comments` }),
    addComment: (novelId: number) => ({ method: 'POST', path: `/api/novels/${novelId}/comments` }),
    deleteComment: (novelId: number, commentId: number) => ({ method: 'DELETE', path: `/api/novels/${novelId}/comments/${commentId}` }),
    replyComment: (novelId: number, commentId: number) => ({
      method: 'POST',
      path: `/api/novels/${novelId}/comments/${commentId}/replies`,
    }),
    getReplies: (novelId: number, commentId: number) => ({ method: 'GET', path: `/api/novels/${novelId}/comments/${commentId}/replies` }),
    likeComment: (novelId: number, commentId: number) => ({ method: 'POST', path: `/api/novels/${novelId}/comments/${commentId}/like` }),
    purchase: { method: 'POST', path: '/api/users/me/purchases' },
  },
  reader: {
    hot: { method: 'GET', path: '/api/novels/hot' },
    new: { method: 'GET', path: '/api/novels/new' },
    recent: { method: 'GET', path: '/api/novels/recent' },
    categories: { method: 'GET', path: '/api/categories' },
    search: { method: 'GET', path: '/api/search' },
    saveHistory: { method: 'POST', path: '/api/users/me/history' },
    history: { method: 'GET', path: '/api/users/me/history' },
    historyProgress: (novelId: number) => ({ method: 'GET', path: `/api/users/me/history/${novelId}` }),
    recommendations: { method: 'GET', path: '/api/users/me/recommendations' },
    stats: { method: 'GET', path: '/api/users/me/stats' },
  },
  chapters: {
    list: (novelId: number) => ({ method: 'GET', path: `/api/novels/${novelId}/chapters` }),
    content: (novelId: number, id: number) => ({ method: 'GET', path: `/api/novels/${novelId}/chapters/${id}` }),
  },
  wallet: {
    recharge: { method: 'POST', path: '/api/users/me/wallet/recharge' },
    balance: { method: 'GET', path: '/api/users/me/wallet/balance' },
    balanceDetail: { method: 'GET', path: '/api/users/me/wallet/balance/detail' },
    rechargeHistory: { method: 'GET', path: '/api/users/me/wallet/recharges' },
  },
  purchases: {
    create: { method: 'POST', path: '/api/users/me/purchases' },
    list: { method: 'GET', path: '/api/users/me/purchases' },
    history: { method: 'GET', path: '/api/users/me/purchases/history' },
    chapterIds: (novelId: number) => ({ method: 'GET', path: `/api/users/me/purchases/chapters/${novelId}` }),
  },
  orders: {
    list: { method: 'GET', path: '/api/users/me/orders' },
    detail: (orderNo: string) => ({ method: 'GET', path: `/api/users/me/orders/${orderNo}` }),
  },
  favorites: {
    add: (novelId: number) => ({ method: 'POST', path: `/api/users/me/favorites/${novelId}` }),
    remove: (novelId: number) => ({ method: 'DELETE', path: `/api/users/me/favorites/${novelId}` }),
    check: (novelId: number) => ({ method: 'GET', path: `/api/users/me/favorites/${novelId}/status` }),
    list: { method: 'GET', path: '/api/users/me/favorites' },
  },
  notification: {
    list: { method: 'GET', path: '/api/users/me/notifications' },
    unreadCount: { method: 'GET', path: '/api/users/me/notifications/unread-count' },
    markRead: (id: number) => ({ method: 'PATCH', path: `/api/users/me/notifications/${id}/read` }),
    markAllRead: { method: 'PATCH', path: '/api/users/me/notifications/read-all' },
    delete: (id: number) => ({ method: 'DELETE', path: `/api/users/me/notifications/${id}` }),
    active: { method: 'GET', path: '/api/notifications/active' },
    published: { method: 'GET', path: '/api/notifications/published' },
    detail: (id: number) => ({ method: 'GET', path: `/api/notifications/${id}` }),
  },
  similar: (id: number) => ({ method: 'GET', path: `/api/novels/${id}/similar` }),
  upload: {
    cover: { method: 'POST', path: '/api/upload/cover' },
    avatar: { method: 'POST', path: '/api/upload/avatar' },
    randomCover: { method: 'GET', path: '/api/upload/random-cover' },
  },
  author: {
    apply: { method: 'POST', path: '/api/authors/apply' },
    applyStatus: { method: 'GET', path: '/api/authors/apply/status' },
    novels: { method: 'GET', path: '/api/authors/novels' },
    novelDetail: (id: number) => ({ method: 'GET', path: `/api/authors/novels/${id}` }),
    createNovel: { method: 'POST', path: '/api/authors/novels' },
    updateNovel: (id: number) => ({ method: 'PUT', path: `/api/authors/novels/${id}` }),
    deleteNovel: (id: number) => ({ method: 'DELETE', path: `/api/authors/novels/${id}` }),
    shelveNovel: (novelId: number) => ({ method: 'PUT', path: `/api/authors/novels/${novelId}/shelve` }),
    unshelveNovel: (novelId: number) => ({ method: 'PUT', path: `/api/authors/novels/${novelId}/unshelve` }),
    chapters: (novelId: number) => ({ method: 'GET', path: `/api/authors/novels/${novelId}/chapters` }),
    chapterDetail: (id: number) => ({ method: 'GET', path: `/api/authors/chapters/${id}` }),
    createChapter: (novelId: number) => ({ method: 'POST', path: `/api/authors/novels/${novelId}/chapters` }),
    updateChapter: (id: number) => ({ method: 'PUT', path: `/api/authors/chapters/${id}` }),
    deleteChapter: (id: number) => ({ method: 'DELETE', path: `/api/authors/chapters/${id}` }),
    chapterOrder: (novelId: number) => ({ method: 'PUT', path: `/api/authors/novels/${novelId}/chapters/order` }),
    stats: { method: 'GET', path: '/api/authors/stats' },
    income: {
      stats: { method: 'GET', path: '/api/authors/me/income/stats' },
      records: { method: 'GET', path: '/api/authors/me/income/records' },
      withdrawals: { method: 'GET', path: '/api/authors/me/income/withdrawals' },
      withdrawalStats: { method: 'GET', path: '/api/authors/me/income/withdrawals/stats' },
      withdraw: { method: 'POST', path: '/api/authors/me/income/withdrawals' },
    },
  },
  admin: {
    login: { method: 'POST', path: '/api/admin/login' },
    stats: { method: 'GET', path: '/api/admin/stats' },
    pendingNovels: { method: 'GET', path: '/api/admin/reviews/novels' },
    pendingChapters: { method: 'GET', path: '/api/admin/reviews/chapters' },
    reviewNovel: (id: number) => ({ method: 'POST', path: `/api/admin/reviews/novels/${id}` }),
    reviewChapter: (id: number) => ({ method: 'POST', path: `/api/admin/reviews/chapters/${id}` }),
    deleteChapter: (id: number) => ({ method: 'DELETE', path: `/api/admin/chapters/${id}` }),
    batchDeleteChapters: { method: 'DELETE', path: '/api/admin/chapters' },
    users: { method: 'GET', path: '/api/admin/users' },
    updateUserStatus: (id: number) => ({ method: 'PATCH', path: `/api/admin/users/${id}/status` }),
    updateUserRole: (id: number) => ({ method: 'PATCH', path: `/api/admin/users/${id}/role` }),
    deleteUser: (id: number) => ({ method: 'DELETE', path: `/api/admin/users/${id}` }),
    batchDeleteUsers: { method: 'DELETE', path: '/api/admin/users' },
    novels: { method: 'GET', path: '/api/admin/novels' },
    offlineNovel: (id: number) => ({ method: 'PATCH', path: `/api/admin/novels/${id}/offline` }),
    onlineNovel: (id: number) => ({ method: 'PATCH', path: `/api/admin/novels/${id}/online` }),
    updateNovelCover: (id: number) => ({ method: 'PATCH', path: `/api/admin/novels/${id}/cover` }),
    deleteNovel: (id: number) => ({ method: 'DELETE', path: `/api/admin/novels/${id}` }),
    batchDeleteNovels: { method: 'DELETE', path: '/api/admin/novels' },
    approveAuthor: (userId: number) => ({ method: 'POST', path: `/api/admin/author-applies/${userId}/approve` }),
    authorApplies: { method: 'GET', path: '/api/admin/author-applies' },
    reviewApply: (id: number) => ({ method: 'POST', path: `/api/admin/author-applies/${id}/review` }),
    deleteAuthorApply: (id: number) => ({ method: 'DELETE', path: `/api/admin/author-applies/${id}` }),
    batchDeleteAuthorApplies: { method: 'DELETE', path: '/api/admin/author-applies' },
    recharges: { method: 'GET', path: '/api/admin/recharges' },
    rechargeCancel: (id: number) => ({ method: 'POST', path: `/api/admin/recharges/${id}/cancel` }),
    rechargeRefund: (id: number) => ({ method: 'POST', path: `/api/admin/recharges/${id}/refund` }),
    deleteRecharge: (id: number) => ({ method: 'DELETE', path: `/api/admin/recharges/${id}` }),
    reviews: { method: 'GET', path: '/api/admin/reviews' },
    purchases: { method: 'GET', path: '/api/admin/purchases' },
    searchPurchases: { method: 'GET', path: '/api/admin/purchases/search' },
    purchaseRefund: (id: number) => ({ method: 'POST', path: `/api/admin/purchases/${id}/refund` }),
    deleteOrder: (id: number) => ({ method: 'DELETE', path: `/api/admin/orders/${id}` }),
    batchDeleteOrders: { method: 'DELETE', path: '/api/admin/orders' },
    getHotNovels: { method: 'GET', path: '/api/admin/novels/hot' },
    getPurchaseRanking: { method: 'GET', path: '/api/admin/novels/purchase-ranking' },
    withdrawals: { method: 'GET', path: '/api/admin/withdrawals' },
    approveWithdrawal: (id: number) => ({ method: 'PATCH', path: `/api/admin/withdrawals/${id}` }),
    getComments: { method: 'GET', path: '/api/admin/comments' },
    deleteComment: (id: number) => ({ method: 'DELETE', path: `/api/admin/comments/${id}` }),
    batchDeleteComments: { method: 'DELETE', path: '/api/admin/comments' },
    reviewComment: (id: number) => ({ method: 'PUT', path: `/api/admin/comments/${id}/review` }),
    feedbacks: { method: 'GET', path: '/api/admin/feedbacks' },
    feedbackDetail: (id: number) => ({ method: 'GET', path: `/api/admin/feedbacks/${id}` }),
    handleFeedback: (id: number) => ({ method: 'POST', path: `/api/admin/feedbacks/${id}/handle` }),
    deleteFeedback: (id: number) => ({ method: 'DELETE', path: `/api/admin/feedbacks/${id}` }),
    batchDeleteFeedbacks: { method: 'DELETE', path: '/api/admin/feedbacks' },
  },
  ai: {
    chat: { method: 'POST', path: '/api/ai/chat' },
    expand: { method: 'POST', path: '/api/ai/expand' },
    config: { method: 'GET', path: '/api/ai/config' },
    configDefault: { method: 'GET', path: '/api/ai/config/default' },
    configSave: { method: 'POST', path: '/api/ai/config' },
    configUpdate: { method: 'PUT', path: '/api/ai/config' },
    configDelete: (id: number) => ({ method: 'DELETE', path: `/api/ai/config/${id}` }),
    configSetDefault: (id: number) => ({ method: 'POST', path: `/api/ai/config/default/${id}` }),
  },
  customer: {
    chat: { method: 'POST', path: '/api/customer/chat' },
    startSession: { method: 'POST', path: '/api/customer/session/start' },
    conversations: { method: 'GET', path: '/api/customer/conversations' },
    messages: (sessionId: string) => ({ method: 'GET', path: `/api/customer/messages?sessionId=${sessionId}` }),
    close: (sessionId: string) => ({ method: 'POST', path: `/api/customer/close?sessionId=${sessionId}` }),
    transfer: (sessionId: string) => ({ method: 'POST', path: `/api/customer/transfer?sessionId=${sessionId}` }),
    rate: (sessionId: string, rating: number) => ({ method: 'POST', path: `/api/customer/rate?sessionId=${sessionId}&rating=${rating}` }),
    quickReplies: { method: 'GET', path: '/api/customer/quick-replies' },
  },
  feedback: {
    create: { method: 'POST', path: '/api/feedbacks' },
    myList: { method: 'GET', path: '/api/feedbacks/my' },
    detail: (id: number) => ({ method: 'GET', path: `/api/feedbacks/${id}` }),
  },
  news: {
    carousel: { method: 'GET', path: '/api/news/carousel' },
    list: { method: 'GET', path: '/api/news/carousel' },
    detail: (id: number) => ({ method: 'GET', path: `/api/news/${id}` }),
  },
  adminNews: {
    list: { method: 'GET', path: '/api/admin/news' },
    detail: (id: number) => ({ method: 'GET', path: `/api/admin/news/${id}` }),
    create: { method: 'POST', path: '/api/admin/news' },
    update: (id: number) => ({ method: 'PUT', path: `/api/admin/news/${id}` }),
    delete: (id: number) => ({ method: 'DELETE', path: `/api/admin/news/${id}` }),
    updateStatus: (id: number) => ({ method: 'PUT', path: `/api/admin/news/${id}/status` }),
    updateCarousel: (id: number) => ({ method: 'PUT', path: `/api/admin/news/${id}/carousel` }),
    batchDelete: { method: 'POST', path: '/api/admin/news/batch-delete' },
    batchUpdateStatus: { method: 'POST', path: '/api/admin/news/batch-status' },
    batchUpdateCarousel: { method: 'POST', path: '/api/admin/news/batch-carousel' },
  },
}

const request: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8',
  },
})

// 扩展 Axios 配置类型
interface ExtendedAxiosRequestConfig extends InternalAxiosRequestConfig {
  _isGetRequest?: boolean
  _requestId?: string
  _startTime?: number
  _silent?: boolean
}

// 扩展错误配置类型
interface ExtendedErrorConfig extends AxiosRequestConfig {
  _isGetRequest?: boolean
  _requestId?: string
  _startTime?: number
  _silent?: boolean
}

// 业务错误类型
interface BusinessError extends Error {
  code?: number
}

request.interceptors.request.use(
  (config: ExtendedAxiosRequestConfig) => {
    // 从 Pinia store 的持久化 key 中读取 token
    const storedUser = localStorage.getItem('novel-user')
    let token: string | null = null
    if (storedUser) {
      try {
        const parsed = JSON.parse(storedUser)
        token = parsed.token || null
      } catch (e) {
        // 如果解析失败,尝试直接从 localStorage 读取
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

const generateRequestId = (): string => {
  return `req_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
}

const SILENT_ERROR_CODES = [404, 409, 410, 422]

request.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    const config = response.config as ExtendedAxiosRequestConfig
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
      ElMessage.warning(hadToken ? '登录已过期,请重新登录' : '请先登录')
      return Promise.reject(new Error(res.message || (hadToken ? '登录已过期' : '请先登录')))
    }
    if (res.code !== 200 && res.code !== 201 && res.code !== 204) {
      if (!isGetRequest || !SILENT_ERROR_CODES.includes(res.code)) {
        ElMessage.error(res.message || '请求失败')
      }
      console.warn(`[API业务错误:${config._requestId}] code=${res.code}, message=${res.message}`)
      const err: BusinessError = new Error(res.message || '请求失败')
      err.code = res.code
      return Promise.reject(err)
    }
    return res
  },
  (error) => {
    const config = (error.config || {}) as ExtendedErrorConfig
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
          ElMessage.warning('登录已过期,请重新登录')
        }
      } else if (status === 403) {
        ElMessage.error(data?.message || '没有权限访问此资源')
      } else if (status >= 500) {
        ElMessage.error('服务器繁忙,请稍后再试')
        console.error(`[API服务端错误] status=${status}, url=${config.url}`, data)
      } else if (status === 404) {
        if (!isGetRequest) {
          ElMessage.error(data?.message || '请求的资源不存在')
        }
      } else if (status === 429) {
        ElMessage.warning('操作过于频繁,请稍后再试')
      } else {
        const isTokenExpiredError = data?.message?.includes('Token已过期') || data?.message?.includes('token expired')
        if (!isGetRequest || !isTokenExpiredError) {
          ElMessage.error(data?.message || `请求失败 (${status})`)
        }
      }
      if (data && data.code !== undefined) {
        const err: BusinessError = new Error(data.message || '请求失败')
        err.code = data.code
        return Promise.reject(err)
      } else {
        const err: BusinessError = new Error(data?.message || '系统内部错误')
        err.code = status
        return Promise.reject(err)
      }
    } else if (error.request) {
      console.error('[API网络错误] 请求未收到响应', error.request)
      ElMessage.error('网络连接失败,请检查您的网络')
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

  if (useCache && cacheKey && response.code === 200) {
    cacheManager.set(cacheKey, response, cacheTime)
  }

  return response as ApiResponse
}

export { API, request, requestWithCache, cacheManager }

/**
 * 获取当前登录用户的 token
 * 兼容 Pinia 持久化插件的存储格式和旧的独立 token 存储格式
 */
export const getToken = (): string | null => {
  const storedUser = localStorage.getItem('novel-user')
  if (storedUser) {
    try {
      const parsed = JSON.parse(storedUser)
      return parsed.token || null
    } catch (e) {
      return localStorage.getItem('token')
    }
  }
  return localStorage.getItem('token')
}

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

export const getFileUrl = (path: string | undefined | null): string => {
  if (!path || typeof path !== 'string') return ''
  if (path.startsWith('http')) return path
  if (path.startsWith('/default-cover')) return path
  if (path.startsWith('/uploads')) return path.replace('/uploads', '/api/upload')
  if (path.startsWith('/upload')) return `/api${path}`
  const normalizedPath = path.startsWith('/') ? path.slice(1) : path
  return `/api/upload/${normalizedPath}`
}

export default request

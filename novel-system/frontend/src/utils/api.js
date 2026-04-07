import { ElMessage } from 'element-plus'

const API = {
  auth: {
    login: { method: 'POST', path: '/users/login' },
    register: { method: 'POST', path: '/users/register' },
    currentUser: { method: 'GET', path: '/users/me' },
    updatePassword: { method: 'PUT', path: '/users/password' }
  },
  novels: {
    list: { method: 'GET', path: '/novels' },
    detail: (id) => ({ method: 'GET', path: `/novels/${id}` }),
    hot: { method: 'GET', path: '/novels/hot' },
    new: { method: 'GET', path: '/novels/new' },
    recent: { method: 'GET', path: '/novels/recent' },
    chapters: (novelId) => ({ method: 'GET', path: `/novels/${novelId}/chapters` }),
    chapterContent: (novelId, chapterId) => ({ method: 'GET', path: `/novels/${novelId}/chapters/${chapterId}` }),
    comments: (novelId) => ({ method: 'GET', path: `/novels/${novelId}/comments` }),
    addComment: (novelId) => ({ method: 'POST', path: `/novels/${novelId}/comments` }),
    deleteComment: (novelId, commentId) => ({ method: 'DELETE', path: `/novels/${novelId}/comments/${commentId}` }),
    likeComment: (novelId, commentId) => ({ method: 'POST', path: `/novels/${novelId}/comments/${commentId}/like` }),
    rating: (novelId) => ({ method: 'GET', path: `/novels/${novelId}/rating` }),
    rate: (novelId) => ({ method: 'POST', path: `/novels/${novelId}/rating` }),
    subscribe: (novelId) => ({ method: 'POST', path: `/novels/${novelId}/subscribe` }),
    unsubscribe: (novelId) => ({ method: 'DELETE', path: `/novels/${novelId}/subscribe` }),
    subscribeStatus: (novelId) => ({ method: 'GET', path: `/novels/${novelId}/subscribe/status` })
  },
  chapters: {
    list: (novelId) => ({ method: 'GET', path: `/novels/${novelId}/chapters` }),
    content: (novelId, id) => ({ method: 'GET', path: `/novels/${novelId}/chapters/${id}` })
  },
  wallet: {
    recharge: { method: 'POST', path: '/users/me/wallet/recharge' },
    balance: { method: 'GET', path: '/users/me/wallet/balance' },
    balanceDetail: { method: 'GET', path: '/users/me/wallet/balance/detail' },
    rechargeHistory: { method: 'GET', path: '/users/me/wallet/recharges' }
  },
  purchases: {
    create: { method: 'POST', path: '/users/me/purchases' },
    list: { method: 'GET', path: '/users/me/purchases' },
    subscriptions: { method: 'GET', path: '/users/me/subscriptions' },
    history: { method: 'GET', path: '/users/me/purchases/history' },
    chapterIds: (novelId) => ({ method: 'GET', path: `/users/me/purchases/chapters/${novelId}` })
  },
  favorites: {
    add: (novelId) => ({ method: 'POST', path: `/users/me/favorites/${novelId}` }),
    remove: (novelId) => ({ method: 'DELETE', path: `/users/me/favorites/${novelId}` }),
    check: (novelId) => ({ method: 'GET', path: `/users/me/favorites/${novelId}/status` }),
    list: { method: 'GET', path: '/users/me/favorites' }
  },
  upload: {
    cover: { method: 'POST', path: '/upload/cover' },
    avatar: { method: 'POST', path: '/upload/avatar' }
  },
  author: {
    apply: { method: 'POST', path: '/authors/apply' },
    applyStatus: { method: 'GET', path: '/authors/apply/status' },
    novels: { method: 'GET', path: '/authors/novels' },
    novel: (id) => ({ method: 'GET', path: `/authors/novels/${id}` }),
    createNovel: { method: 'POST', path: '/authors/novels' },
    updateNovel: (id) => ({ method: 'PUT', path: `/authors/novels/${id}` }),
    deleteNovel: (id) => ({ method: 'DELETE', path: `/authors/novels/${id}` }),
    chapters: (novelId) => ({ method: 'GET', path: `/authors/novels/${novelId}/chapters` }),
    chapterDetail: (id) => ({ method: 'GET', path: `/authors/chapters/${id}` }),
    createChapter: (novelId) => ({ method: 'POST', path: `/authors/novels/${novelId}/chapters` }),
    updateChapter: (id) => ({ method: 'PUT', path: `/authors/chapters/${id}` }),
    deleteChapter: (id) => ({ method: 'DELETE', path: `/authors/chapters/${id}` }),
    chapterOrder: (novelId) => ({ method: 'PUT', path: `/authors/novels/${novelId}/chapters/order` }),
    stats: { method: 'GET', path: '/authors/stats' },
    updatePenName: { method: 'PUT', path: '/authors/pen-name' }
  },
  admin: {
    login: { method: 'POST', path: '/admin/login' },
    stats: { method: 'GET', path: '/admin/stats' },
    pendingNovels: { method: 'GET', path: '/admin/reviews/novels' },
    pendingChapters: { method: 'GET', path: '/admin/reviews/chapters' },
    reviewNovel: (id) => ({ method: 'POST', path: `/admin/reviews/novels/${id}` }),
    reviewChapter: (id) => ({ method: 'POST', path: `/admin/reviews/chapters/${id}` }),
    users: { method: 'GET', path: '/admin/users' },
    updateUserStatus: (id) => ({ method: 'PATCH', path: `/admin/users/${id}/status` }),
    updateUserRole: (id) => ({ method: 'PATCH', path: `/admin/users/${id}/role` }),
    deleteUser: (id) => ({ method: 'DELETE', path: `/admin/users/${id}` }),
    batchDeleteUsers: { method: 'DELETE', path: '/admin/users' },
    novels: { method: 'GET', path: '/admin/novels' },
    offlineNovel: (id) => ({ method: 'PATCH', path: `/admin/novels/${id}/offline` }),
    onlineNovel: (id) => ({ method: 'PATCH', path: `/admin/novels/${id}/online` }),
    deleteNovel: (id) => ({ method: 'DELETE', path: `/admin/novels/${id}` }),
    batchDeleteNovels: { method: 'DELETE', path: '/admin/novels' },
    updateNovelCover: (id) => ({ method: 'PATCH', path: `/admin/novels/${id}/cover` }),
    approveAuthor: (userId) => ({ method: 'POST', path: `/admin/author-applies/${userId}/approve` }),
    authorApplies: { method: 'GET', path: '/admin/author-applies' },
    reviewApply: (id) => ({ method: 'POST', path: `/admin/author-applies/${id}/review` }),
    deleteAuthorApply: (id) => ({ method: 'DELETE', path: `/admin/author-applies/${id}` }),
    batchDeleteAuthorApplies: { method: 'DELETE', path: '/admin/author-applies' },
    recharges: { method: 'GET', path: '/admin/recharges' },
    rechargeRefund: (id) => ({ method: 'POST', path: `/admin/recharges/${id}/refund` }),
    purchases: { method: 'GET', path: '/admin/purchases' },
    purchaseRefund: (id) => ({ method: 'POST', path: `/admin/purchases/${id}/refund` }),
    searchPurchases: { method: 'GET', path: '/admin/purchases/search' },
    deleteOrder: (id) => ({ method: 'DELETE', path: `/admin/orders/${id}` }),
    batchDeleteOrders: { method: 'DELETE', path: '/admin/orders' },
    withdrawals: { method: 'GET', path: '/admin/withdrawals' },
    approveWithdrawal: (id) => ({ method: 'PATCH', path: `/admin/withdrawals/${id}` }),
    notifications: { method: 'GET', path: '/admin/notifications' },
    deleteNotifications: (ids) => ({ method: 'DELETE', path: '/admin/notifications', data: { ids } }),
    markNotificationRead: (id) => ({ method: 'PATCH', path: `/admin/notifications/${id}/read` }),
    getComments: { method: 'GET', path: '/admin/comments' },
    deleteComment: (id) => ({ method: 'DELETE', path: `/admin/comments/${id}` }),
    batchDeleteComments: { method: 'DELETE', path: '/admin/comments' },
    deleteChapter: (id) => ({ method: 'DELETE', path: `/admin/chapters/${id}` }),
    batchDeleteChapters: { method: 'DELETE', path: '/admin/chapters' },
    hotNovels: { method: 'GET', path: '/admin/novels/hot' },
    purchaseRanking: { method: 'GET', path: '/admin/novels/purchase-ranking' }
  },
  reader: {
    search: { method: 'GET', path: '/search' },
    categories: { method: 'GET', path: '/categories' },
    recommendations: { method: 'GET', path: '/users/me/recommendations' }
  },
  notification: {
    list: { method: 'GET', path: '/users/me/notifications' },
    unreadCount: { method: 'GET', path: '/users/me/notifications/unread-count' },
    markRead: (id) => ({ method: 'PATCH', path: `/users/me/notifications/${id}/read` }),
    markAllRead: { method: 'PATCH', path: '/users/me/notifications/read-all' },
    delete: (id) => ({ method: 'DELETE', path: `/users/me/notifications/${id}` }),
    detail: (id) => ({ method: 'GET', path: `/users/me/notifications/${id}` })
  },
  feedback: {
    create: { method: 'POST', path: '/feedbacks' },
    myList: { method: 'GET', path: '/feedbacks/my' },
    detail: (id) => ({ method: 'GET', path: `/feedbacks/${id}` })
  },
  adminFeedback: {
    list: { method: 'GET', path: '/admin/feedbacks' },
    detail: (id) => ({ method: 'GET', path: `/admin/feedbacks/${id}` }),
    handle: (id) => ({ method: 'POST', path: `/admin/feedbacks/${id}/handle` }),
    delete: (id) => ({ method: 'DELETE', path: `/admin/feedbacks/${id}` }),
    batchDelete: { method: 'DELETE', path: '/admin/feedbacks' }
  },
  income: {
    stats: { method: 'GET', path: '/authors/me/income/stats' },
    list: { method: 'GET', path: '/authors/me/income/records' },
    withdraw: { method: 'POST', path: '/authors/me/income/withdrawals' },
    withdrawals: { method: 'GET', path: '/authors/me/income/withdrawals' },
    withdrawalHistory: { method: 'GET', path: '/authors/me/income/withdrawals/history' }
  },
  subscriptions: {
    list: { method: 'GET', path: '/users/me/subscriptions' },
    subscribe: (novelId) => ({ method: 'POST', path: `/novels/${novelId}/subscribe` }),
    unsubscribe: (novelId) => ({ method: 'DELETE', path: `/novels/${novelId}/subscribe` }),
    status: (novelId) => ({ method: 'GET', path: `/novels/${novelId}/subscribe/status` })
  },
  history: {
    save: { method: 'POST', path: '/users/me/history' },
    list: { method: 'GET', path: '/users/me/history' },
    progress: (novelId) => ({ method: 'GET', path: `/users/me/history/${novelId}` })
  },
  similar: (id) => ({ method: 'GET', path: `/novels/${id}/similar` }),
  ai: {
    expand: { method: 'POST', path: '/ai/expand' },
    config: { method: 'GET', path: '/ai/config' },
    configDefault: { method: 'GET', path: '/ai/config/default' },
    configSave: { method: 'POST', path: '/ai/config' },
    configUpdate: { method: 'PUT', path: '/ai/config' },
    configDelete: (id) => ({ method: 'DELETE', path: `/ai/config/${id}` }),
    configSetDefault: (id) => ({ method: 'POST', path: `/ai/config/default/${id}` })
  }
}

function buildPath(pathTemplate, params = {}) {
  let path = pathTemplate
  Object.keys(params).forEach(key => {
    path = path.replace(new RegExp(`\\{${key}\\}`, 'g'), params[key])
  })
  return path
}

function getApiPath(apiKey, params) {
  const keys = apiKey.split('.')
  let current = API
  for (const key of keys) {
    current = current[key]
  }
  if (typeof current === 'function') {
    const { method, path } = current(params)
    return { method, path }
  }
  if (typeof current === 'object' && current.method) {
    return { method: current.method, path: current.path }
  }
  return { method: 'GET', path: '/' }
}

const request = {
  get(apiKey, params = {}, query = {}) {
    const { path } = getApiPath(apiKey, params)
    return this.request({ method: 'GET', path, params: query })
  },
  post(apiKey, data = {}, params = {}) {
    const { path } = getApiPath(apiKey, params)
    return this.request({ method: 'POST', path, data })
  },
  put(apiKey, data = {}, params = {}) {
    const { path } = getApiPath(apiKey, params)
    return this.request({ method: 'PUT', path, data })
  },
  patch(apiKey, data = {}, params = {}) {
    const { path } = getApiPath(apiKey, params)
    return this.request({ method: 'PATCH', path, data })
  },
  delete(apiKey, data = {}, params = {}) {
    const { path } = getApiPath(apiKey, params)
    return this.request({ method: 'DELETE', path, data })
  },
  async request({ method, path, data, params }) {
    const queryString = params ? '?' + new URLSearchParams(params).toString() : ''
    const fullPath = `${buildPath(path)}${queryString}`
    
    const config = {
      method,
      url: fullPath,
      headers: {}
    }
    
    if (data && !(data instanceof FormData)) {
      config.headers['Content-Type'] = 'application/json'
    }
    
    if (data) {
      config.data = data
    }
    
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    
    return this.execute(config)
  },
  async execute(config) {
    const { default: axios } = await import('axios')
    const instance = axios.create({
      baseURL: '',
      timeout: 10000
    })
    
    instance.interceptors.response.use(
      response => {
        const res = response.data
        if (res.code !== 200 && res.code !== 201 && res.code !== 204) {
          if (res.code === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('user')
            window.location.href = '/login'
          } else if (res.code !== 403) {
            ElMessage.error(res.message || '璇锋眰澶辫触')
          }
          return Promise.reject(new Error(res.message || '璇锋眰澶辫触'))
        }
        return res
      },
      error => {
        if (error.response?.status === 401) {
          localStorage.removeItem('token')
          localStorage.removeItem('user')
          window.location.href = '/login'
        } else if (error.response?.status !== 403) {
          ElMessage.error(error.message || '缃戠粶寮傚父锛岃绋嶅悗閲嶈瘯')
        }
        return Promise.reject(error)
      }
    )
    
    return instance(config)
  }
}

export { API, request }
export default request


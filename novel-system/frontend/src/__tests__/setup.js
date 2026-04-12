import { vi } from 'vitest'
import { config } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'

const mockElMessage = {
  success: vi.fn(),
  error: vi.fn(),
  warning: vi.fn(),
  info: vi.fn()
}

const mockElMessageBox = {
  confirm: vi.fn(),
  alert: vi.fn()
}

vi.mock('element-plus', () => {
  const createStub = (name) => ({
    name,
    inheritAttrs: false,
    template: `<div data-stub="${name}" v-bind="$attrs"><slot /></div>`
  })
  return {
    ElMessage: mockElMessage,
    ElMessageBox: mockElMessageBox,
    ElButton: {
      name: 'ElButton',
      inheritAttrs: false,
      props: ['loading', 'type', 'disabled'],
      template: `<button v-bind="$attrs" :disabled="loading || disabled"><slot /></button>`
    },
    ElInput: {
      name: 'ElInput',
      inheritAttrs: false,
      props: ['modelValue'],
      emits: ['update:modelValue'],
      template: `<input v-bind="$attrs" :value="modelValue" @input="$emit('update:modelValue', $event.target.value)" />`
    },
    ElForm: {
      name: 'ElForm',
      inheritAttrs: false,
      props: ['model', 'rules'],
      methods: {
        validate: vi.fn((cb) => {
          if (cb) cb(true)
          return Promise.resolve(true)
        }),
        resetFields: vi.fn(),
        validateField: vi.fn()
      },
      template: `<form v-bind="$attrs"><slot /></form>`
    },
    ElFormItem: createStub('ElFormItem'),
    ElIcon: createStub('ElIcon'),
    ElPagination: createStub('ElPagination'),
    ElDrawer: createStub('ElDrawer'),
    ElDialog: createStub('ElDialog'),
    ElTag: createStub('ElTag'),
    ElEmpty: createStub('ElEmpty'),
    ElSkeleton: createStub('ElSkeleton'),
    ElBadge: createStub('ElBadge'),
    ElRadioGroup: createStub('ElRadioGroup'),
    ElRadioButton: createStub('ElRadioButton'),
    ElSlider: createStub('ElSlider'),
    ElTooltip: createStub('ElTooltip'),
    ElAvatar: createStub('ElAvatar'),
    ElSkeletonItem: createStub('ElSkeletonItem'),
    ElUpload: createStub('ElUpload'),
    ElSelect: createStub('ElSelect'),
    ElOption: createStub('ElOption'),
    ElSwitch: createStub('ElSwitch'),
    ElTabs: createStub('ElTabs'),
    ElTabPane: createStub('ElTabPane'),
    ElDropdown: createStub('ElDropdown'),
    ElDropdownMenu: createStub('ElDropdownMenu'),
    ElDropdownItem: createStub('ElDropdownItem'),
    ElCard: createStub('ElCard'),
    ElImage: createStub('ElImage'),
    ElProgress: createStub('ElProgress'),
    ElRate: createStub('ElRate'),
    ElCheckbox: createStub('ElCheckbox'),
    ElPopover: createStub('ElPopover'),
    ElAlert: createStub('ElAlert'),
    ElDivider: createStub('ElDivider'),
    ElSteps: createStub('ElSteps'),
    ElStep: createStub('ElStep'),
    ElTable: createStub('ElTable'),
    ElTableColumn: createStub('ElTableColumn'),
    ElCascader: createStub('ElCascader'),
    ElDatePicker: createStub('ElDatePicker'),
    ElTimePicker: createStub('ElTimePicker'),
    ElInputNumber: createStub('ElInputNumber'),
    ElCollapse: createStub('ElCollapse'),
    ElCollapseItem: createStub('ElCollapseItem'),
    ElCarousel: createStub('ElCarousel'),
    ElCarouselItem: createStub('ElCarouselItem'),
    ElTree: createStub('ElTree'),
    ElTransfer: createStub('ElTransfer'),
    ElColorPicker: createStub('ElColorPicker'),
    ElAutocomplete: createStub('ElAutocomplete'),
    ElScrollbar: createStub('ElScrollbar'),
    ElBacktop: createStub('ElBacktop'),
    ElLoading: { directive: vi.fn(), service: vi.fn() }
  }
})

vi.mock('@element-plus/icons-vue', () => {
  return new Proxy({}, {
    get(_target, prop) {
      return { name: prop, template: `<i>${String(prop)}</i>` }
    }
  })
})

vi.mock('@/utils/request', () => {
  const mockRequest = vi.fn()
  mockRequest.mockResolvedValue({ code: 200, data: {} })

  const API = {
    auth: {
      login: { method: 'POST', path: '/users/login' },
      register: { method: 'POST', path: '/users/register' },
      currentUser: { method: 'GET', path: '/users/me' },
      updatePassword: { method: 'PUT', path: '/users/password' },
      updateProfile: { method: 'PUT', path: '/users/me/profile' },
      refreshToken: { method: 'POST', path: '/users/refresh-token' }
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
      replyComment: (novelId, commentId) => ({ method: 'POST', path: `/novels/${novelId}/comments/${commentId}/replies` }),
      getReplies: (novelId, commentId) => ({ method: 'GET', path: `/novels/${novelId}/comments/${commentId}/replies` }),
      likeComment: (novelId, commentId) => ({ method: 'POST', path: `/novels/${novelId}/comments/${commentId}/like` }),
      purchase: { method: 'POST', path: '/users/me/purchases' }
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
      stats: { method: 'GET', path: '/users/me/stats' }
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
      history: { method: 'GET', path: '/users/me/purchases/history' },
      chapterIds: (novelId) => ({ method: 'GET', path: `/users/me/purchases/chapters/${novelId}` })
    },
    orders: {
      list: { method: 'GET', path: '/users/me/orders' },
      detail: (orderNo) => ({ method: 'GET', path: `/users/me/orders/${orderNo}` })
    },
    favorites: {
      add: (novelId) => ({ method: 'POST', path: `/users/me/favorites/${novelId}` }),
      remove: (novelId) => ({ method: 'DELETE', path: `/users/me/favorites/${novelId}` }),
      check: (novelId) => ({ method: 'GET', path: `/users/me/favorites/${novelId}/status` }),
      list: { method: 'GET', path: '/users/me/favorites' }
    },
    notification: {
      list: { method: 'GET', path: '/users/me/notifications' },
      unreadCount: { method: 'GET', path: '/users/me/notifications/unread-count' },
      markRead: (id) => ({ method: 'PATCH', path: `/users/me/notifications/${id}/read` }),
      markAllRead: { method: 'PATCH', path: '/users/me/notifications/read-all' },
      delete: (id) => ({ method: 'DELETE', path: `/users/me/notifications/${id}` }),
      active: { method: 'GET', path: '/notifications/active' },
      published: { method: 'GET', path: '/notifications/published' },
      detail: (id) => ({ method: 'GET', path: `/notifications/${id}` })
    },
    ai: {
      chat: { method: 'POST', path: '/ai/chat' },
      expand: { method: 'POST', path: '/ai/expand' },
      config: { method: 'GET', path: '/ai/config' }
    },
    customer: {
      chat: { method: 'POST', path: '/customer/chat' },
      startSession: { method: 'POST', path: '/customer/session/start' },
      conversations: { method: 'GET', path: '/customer/conversations' },
      messages: (sessionId) => ({ method: 'GET', path: `/customer/messages?sessionId=${sessionId}` }),
      close: (sessionId) => ({ method: 'POST', path: `/customer/close?sessionId=${sessionId}` }),
      transfer: (sessionId) => ({ method: 'POST', path: `/customer/transfer?sessionId=${sessionId}` }),
      rate: (sessionId, rating) => ({ method: 'POST', path: `/customer/rate?sessionId=${sessionId}&rating=${rating}` }),
      quickReplies: { method: 'GET', path: '/customer/quick-replies' }
    },
    feedback: {
      create: { method: 'POST', path: '/feedbacks' },
      myList: { method: 'GET', path: '/feedbacks/my' },
      detail: (id) => ({ method: 'GET', path: `/feedbacks/${id}` })
    },
    upload: {
      cover: { method: 'POST', path: '/upload/cover' },
      avatar: { method: 'POST', path: '/upload/avatar' }
    },
    author: {
      apply: { method: 'POST', path: '/authors/apply' },
      applyStatus: { method: 'GET', path: '/authors/apply/status' },
      novels: { method: 'GET', path: '/authors/novels' },
      stats: { method: 'GET', path: '/authors/stats' },
      income: {
        stats: { method: 'GET', path: '/authors/income/stats' },
        records: { method: 'GET', path: '/authors/income/records' }
      }
    },
    admin: {
      login: { method: 'POST', path: '/admin/login' },
      stats: { method: 'GET', path: '/admin/stats' },
      users: { method: 'GET', path: '/admin/users' },
      novels: { method: 'GET', path: '/admin/novels' }
    }
  }

  const getFileUrl = (path) => {
    if (!path) return ''
    if (path.startsWith('http')) return path
    if (path.startsWith('/uploads')) return path.replace('/uploads', '/api/upload')
    if (path.startsWith('/upload')) return `/api${path}`
    const normalizedPath = path.startsWith('/') ? path.slice(1) : path
    return `/api/upload/${normalizedPath}`
  }

  const formatTime = (time) => {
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

  const formatNumber = (num) => {
    if (!num) return '0'
    if (num >= 10000) return (num / 10000).toFixed(1) + '万'
    return num.toString()
  }

  return {
    default: mockRequest,
    request: mockRequest,
    API,
    getFileUrl,
    formatTime,
    formatNumber
  }
})

vi.mock('vue-router', async () => {
  const actual = await vi.importActual('vue-router')
  return {
    ...actual,
    useRouter: () => ({
      push: vi.fn(),
      replace: vi.fn(),
      go: vi.fn(),
      back: vi.fn(),
      forward: vi.fn(),
      currentRoute: { value: { query: {}, params: {}, path: '/' } }
    }),
    useRoute: () => ({
      query: {},
      params: {},
      path: '/',
      meta: {}
    })
  }
})

Object.defineProperty(window, 'localStorage', {
  value: {
    getItem: vi.fn((key) => {
      const store = {}
      return store[key] || null
    }),
    setItem: vi.fn(),
    removeItem: vi.fn(),
    clear: vi.fn()
  },
  writable: true
})

Object.defineProperty(window, 'sessionStorage', {
  value: {
    getItem: vi.fn(() => null),
    setItem: vi.fn(),
    removeItem: vi.fn(),
    clear: vi.fn()
  },
  writable: true
})

Object.defineProperty(window, 'matchMedia', {
  writable: true,
  value: vi.fn().mockImplementation(query => ({
    matches: false,
    media: query,
    onchange: null,
    addListener: vi.fn(),
    removeListener: vi.fn(),
    addEventListener: vi.fn(),
    removeEventListener: vi.fn(),
    dispatchEvent: vi.fn()
  }))
})

Object.defineProperty(window, 'scrollTo', {
  writable: true,
  value: vi.fn()
})

Element.prototype.scrollTo = vi.fn()
Element.prototype.scrollIntoView = vi.fn()
HTMLElement.prototype.scrollTo = vi.fn()

Object.assign(navigator, {
  clipboard: {
    writeText: vi.fn().mockResolvedValue(undefined),
    readText: vi.fn().mockResolvedValue('')
  }
})

Object.defineProperty(window, 'IntersectionObserver', {
  writable: true,
  value: vi.fn().mockImplementation(() => ({
    observe: vi.fn(),
    unobserve: vi.fn(),
    disconnect: vi.fn()
  }))
})

config.global.stubs = {
  'el-button': true,
  'el-input': true,
  'el-form': true,
  'el-form-item': true,
  'el-icon': true,
  'el-message': true,
  'el-pagination': true,
  'el-drawer': true,
  'el-dialog': true,
  'el-tag': true,
  'el-empty': true,
  'el-skeleton': true,
  'el-badge': true,
  'el-radio-group': true,
  'el-radio-button': true,
  'el-slider': true,
  'el-tooltip': true,
  'el-avatar': true,
  'router-link': true,
  'router-view': true
}

beforeEach(() => {
  setActivePinia(createPinia())
  vi.clearAllMocks()
})

export { mockElMessage, mockElMessageBox }

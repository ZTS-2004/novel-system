import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
import ChapterContent from '@/views/ChapterContent.vue'

vi.mock('@/utils/request')

const mockChapter = {
  id: 1,
  novelId: 1,
  novelTitle: '测试小说',
  title: '第一章 开始',
  chapterOrder: 1,
  content: '<p>这是章节内容，用于测试阅读器功能。</p><p>第二段内容。</p>',
  canRead: true,
  price: 0,
  novelPrice: 100,
  remainingPrice: 100,
  chapterPrice: 10
}

const mockChapters = [
  { id: 1, title: '第一章 开始', price: 0, isPurchased: true, status: 1 },
  { id: 2, title: '第二章 发展', price: 5, isPurchased: false, status: 1 },
  { id: 3, title: '第三章 高潮', price: 5, isPurchased: false, status: 1 }
]

describe('ChapterContent.vue - 章节阅读器组件', () => {
  let wrapper
  let userStore

  const createWrapper = (props = {}) => {
    return mount(ChapterContent, {
      global: {
        stubs: {
          'el-icon': true,
          'el-drawer': {
            template: '<div v-if="modelValue"><slot /></div>',
            props: ['modelValue', 'direction', 'size', 'withHeader']
          },
          'el-dialog': {
            template: '<div v-if="modelValue"><slot /></div>',
            props: ['modelValue', 'title', 'width', 'closeOnClickModal']
          },
          'el-button': {
            template: '<button :disabled="disabled" @click="$emit(\'click\')"><slot /></button>',
            props: ['type', 'size', 'disabled', 'loading'],
            emits: ['click']
          },
          'el-slider': {
            template: '<input type="range" />',
            props: ['modelValue', 'min', 'max', 'step', 'showTooltip']
          },
          'el-tag': {
            template: '<span><slot /></span>',
            props: ['size', 'type']
          },
          'feedback-dialog': true
        },
        mocks: {
          $route: {
            params: { novelId: '1', chapterId: '1' },
            query: {},
            path: '/novel/1/chapter/1'
          },
          $router: {
            push: vi.fn(),
            back: vi.fn()
          }
        }
      }
    })
  }

  beforeEach(() => {
    vi.clearAllMocks()
    request.mockReset()
  })

  describe('组件渲染正确性', () => {
    it('应渲染阅读器容器', () => {
      wrapper = createWrapper()
      expect(wrapper.find('.reader-container').exists()).toBe(true)
    })

    it('应渲染章节标题', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.chapter-heading').exists()).toBe(true)
    })

    it('应渲染章节内容区域', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.chapter-content').exists()).toBe(true)
    })

    it('可阅读章节应显示"本章完"标记', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { ...mockChapter, canRead: true }
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.chapter-end').exists()).toBe(true)
      expect(wrapper.find('.end-text').text()).toBe('本章完')
    })

    it('不可阅读章节应显示付费墙', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { ...mockChapter, canRead: false, needLogin: false }
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.chapter-paywall').exists()).toBe(true)
      expect(wrapper.find('.paywall-title').text()).toBe('付费章节')
    })

    it('未登录用户应显示登录提示', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { ...mockChapter, canRead: false, needLogin: true }
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.paywall-title').text()).toBe('登录后阅读')
    })
  })

  describe('翻页功能', () => {
    it('应渲染上一章和下一章按钮', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      const navBtns = wrapper.findAll('.nav-btn')
      expect(navBtns.length).toBeGreaterThanOrEqual(3)
    })

    it('第一章时上一章按钮应禁用', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      const prevBtn = wrapper.findAll('.nav-btn')[0]
      expect(prevBtn.attributes('disabled')).toBeDefined()
    })
  })

  describe('阅读设置 - 字体与主题', () => {
    it('应渲染阅读设置按钮', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      const settingsBtn = wrapper.findAll('.header-btn').find(btn => btn.text().includes('') || btn.findComponent({ name: 'el-icon' }).exists())
      expect(settingsBtn).toBeDefined()
    })

    it('默认主题应为浅色模式', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.reader-container').classes()).not.toContain('theme-night')
    })

    it('应支持切换夜间模式', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      await wrapper.vm.$nextTick()

      wrapper.vm.readerTheme = 'night'
      await wrapper.vm.$nextTick()

      expect(wrapper.find('.reader-container').classes()).toContain('theme-night')
    })

    it('应支持调整字体大小', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      wrapper.vm.fontSize = 20
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.fontSize).toBe(20)
    })

    it('字体大小应限制在12-32范围内', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      wrapper.vm.fontSize = 5
      await wrapper.vm.$nextTick()
      expect(wrapper.vm.fontSize).toBeGreaterThanOrEqual(12)

      wrapper.vm.fontSize = 50
      await wrapper.vm.$nextTick()
      expect(wrapper.vm.fontSize).toBeLessThanOrEqual(32)
    })
  })

  describe('章节目录', () => {
    it('应渲染目录按钮', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      const catalogBtn = wrapper.findAll('.header-btn')
      expect(catalogBtn.length).toBeGreaterThan(0)
    })

    it('打开目录应显示章节列表', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      wrapper.vm.showCatalog = true
      await wrapper.vm.$nextTick()

      expect(wrapper.find('.catalog-panel').exists()).toBe(true)
      expect(wrapper.find('.chapter-count').text()).toContain('3')
    })
  })

  describe('阅读进度', () => {
    it('应显示阅读进度条', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.reading-progress-bar').exists()).toBe(true)
    })

    it('应显示阅读进度百分比', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: mockChapter
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.progress-text').exists()).toBe(true)
    })
  })

  describe('付费墙交互', () => {
    it('付费章节应显示价格信息', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { ...mockChapter, canRead: false, needLogin: false, chapterPrice: 10, novelPrice: 100 }
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.paywall-price-info').exists()).toBe(true)
    })

    it('付费章节应显示购买按钮', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { ...mockChapter, canRead: false, needLogin: false }
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockChapters, total: 3 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.paywall-actions').exists()).toBe(true)
    })
  })
})

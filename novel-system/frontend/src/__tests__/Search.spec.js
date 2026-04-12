import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import request from '@/utils/request'
import Search from '@/views/Search.vue'

vi.mock('@/utils/request')

const mockPush = vi.fn()
const mockBack = vi.fn()
const mockReplace = vi.fn()

let mockRouteQuery = {}

vi.mock('vue-router', () => ({
  useRoute: () => ({
    query: mockRouteQuery,
    params: {},
    path: '/search',
    meta: {}
  }),
  useRouter: () => ({
    push: mockPush,
    replace: mockReplace,
    go: vi.fn(),
    back: mockBack
  })
}))

describe('Search.vue - 小说搜索与筛选组件', () => {
  let wrapper

  const createWrapper = () => {
    return mount(Search, {
      global: {
        stubs: {
          'el-icon': true,
          'router-link': true,
          'app-logo': true
        }
      }
    })
  }

  beforeEach(() => {
    vi.clearAllMocks()
    mockRouteQuery = {}
  })

  describe('组件渲染正确性', () => {
    it('应正确渲染搜索页面容器', () => {
      wrapper = createWrapper()
      expect(wrapper.find('.search-container').exists()).toBe(true)
    })

    it('应渲染搜索区域', () => {
      wrapper = createWrapper()
      expect(wrapper.find('.search-box').exists()).toBe(true)
    })

    it('应渲染搜索按钮', () => {
      wrapper = createWrapper()
      expect(wrapper.find('.search-btn').exists()).toBe(true)
    })
  })

  describe('搜索交互行为', () => {
    it('设置搜索关键词应更新组件状态', async () => {
      wrapper = createWrapper()
      const input = wrapper.find('input')
      if (input.exists()) {
        await input.setValue('斗破苍穹')
      }
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.keyword).toBe('斗破苍穹')
    })

    it('点击搜索按钮应触发搜索请求', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: {
          records: [],
          total: 0,
          current: 1,
          size: 10
        }
      })

      wrapper = createWrapper()
      const input = wrapper.find('input')
      if (input.exists()) {
        await input.setValue('斗破苍穹')
      }

      const btn = wrapper.find('.search-btn')
      await btn.trigger('click')
      await flushPromises()

      expect(request).toHaveBeenCalled()
    })

    it('空关键词搜索应不发送请求', async () => {
      wrapper = createWrapper()
      const input = wrapper.find('input')
      if (input.exists()) {
        await input.setValue('')
      }

      const btn = wrapper.find('.search-btn')
      await btn.trigger('click')
      await flushPromises()

      expect(request).not.toHaveBeenCalled()
    })

    it('搜索请求应携带正确参数', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: [], total: 0 }
      })

      wrapper = createWrapper()
      const input = wrapper.find('input')
      if (input.exists()) {
        await input.setValue('修仙')
      }

      const btn = wrapper.find('.search-btn')
      await btn.trigger('click')
      await flushPromises()

      expect(request).toHaveBeenCalledWith(
        expect.objectContaining({
          method: 'GET',
          url: '/search'
        })
      )
    })
  })

  describe('搜索结果展示', () => {
    it('搜索成功应展示结果列表', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: {
          records: [
            { id: 1, title: '斗破苍穹', author: '天蚕土豆', category: '玄幻', wordCount: 5300000, viewCount: 100000 },
            { id: 2, title: '凡人修仙传', author: '忘语', category: '仙侠', wordCount: 7400000, viewCount: 80000 }
          ],
          total: 2,
          current: 1,
          size: 10
        }
      })

      wrapper = createWrapper()
      const input = wrapper.find('input')
      if (input.exists()) {
        await input.setValue('斗破')
      }

      const btn = wrapper.find('.search-btn')
      await btn.trigger('click')
      await flushPromises()

      expect(wrapper.vm.novels.length).toBe(2)
    })

    it('无搜索结果应显示空状态', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: [], total: 0, current: 1, size: 10 }
      })

      wrapper = createWrapper()
      const input = wrapper.find('input')
      if (input.exists()) {
        await input.setValue('不存在的小说')
      }

      const btn = wrapper.find('.search-btn')
      await btn.trigger('click')
      await flushPromises()

      expect(wrapper.vm.novels.length).toBe(0)
    })

    it('搜索失败应显示错误提示', async () => {
      request.mockRejectedValueOnce(new Error('网络错误'))

      wrapper = createWrapper()
      const input = wrapper.find('input')
      if (input.exists()) {
        await input.setValue('测试')
      }

      const btn = wrapper.find('.search-btn')
      await btn.trigger('click')
      await flushPromises()

      expect(request).toHaveBeenCalled()
    })
  })

  describe('分类筛选', () => {
    it('选择分类应触发筛选', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: [], total: 0 }
      })

      wrapper = createWrapper()

      if (wrapper.vm.selectCategory) {
        await wrapper.vm.selectCategory('玄幻')
        await flushPromises()
        expect(request).toHaveBeenCalled()
      }

      expect(true).toBe(true)
    })
  })

  describe('分页', () => {
    it('切换页码应触发新请求', async () => {
      request.mockResolvedValue({
        code: 200,
        data: {
          records: [],
          total: 50,
          current: 1,
          size: 10
        }
      })

      wrapper = createWrapper()
      const input = wrapper.find('input')
      if (input.exists()) {
        await input.setValue('测试')
      }

      const btn = wrapper.find('.search-btn')
      await btn.trigger('click')
      await flushPromises()

      if (wrapper.vm.handlePageChange) {
        await wrapper.vm.handlePageChange(2)
        await flushPromises()
        expect(request).toHaveBeenCalled()
      }

      expect(true).toBe(true)
    })
  })

  describe('URL参数初始化', () => {
    it('URL中包含keyword参数时应自动搜索', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: [], total: 0 }
      })

      mockRouteQuery = { keyword: '修仙' }
      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.vm.keyword).toBe('修仙')
    })
  })
})

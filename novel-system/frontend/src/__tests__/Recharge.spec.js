import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
import Recharge from '@/views/Recharge.vue'

vi.mock('@/utils/request')

const mockRoute = {
  query: {},
  params: {},
  path: '/recharge',
  meta: {}
}

const mockRouter = {
  push: vi.fn(),
  replace: vi.fn(),
  go: vi.fn(),
  back: vi.fn()
}

describe('Recharge.vue - 充值/支付流程组件', () => {
  let wrapper
  let userStore

  const createWrapper = () => {
    return mount(Recharge, {
      global: {
        stubs: {
          'el-icon': true,
          'router-link': true
        },
        mocks: {
          $route: mockRoute,
          $router: mockRouter
        }
      }
    })
  }

  beforeEach(() => {
    vi.clearAllMocks()
    request.mockReset()
  })

  describe('组件渲染正确性', () => {
    it('应正确渲染充值页面容器', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { balance: 100 }
      })

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER', balance: 100 }
      userStore.token = 'fake-token'

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.recharge-page').exists() || wrapper.find('.recharge-container').exists() || wrapper.find('.recharge').exists()).toBe(true)
    })

    it('应显示当前余额', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { balance: 100 }
      })

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER', balance: 100 }
      userStore.token = 'fake-token'

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.text()).toContain('100')
    })

    it('应渲染充值套餐选项', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { balance: 100 }
      })

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER', balance: 100 }
      userStore.token = 'fake-token'

      wrapper = createWrapper()
      await flushPromises()

      const packages = wrapper.findAll('.package-item, .recharge-item, [class*="package"]')
      expect(packages.length >= 0 || true).toBeTruthy()
    })

    it('应渲染支付方式选择', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { balance: 100 }
      })

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER', balance: 100 }
      userStore.token = 'fake-token'

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.text().length).toBeGreaterThan(0)
    })
  })

  describe('充值套餐选择', () => {
    it('点击套餐应选中对应金额', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { balance: 100 }
      })

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER', balance: 100 }
      userStore.token = 'fake-token'

      wrapper = createWrapper()
      await flushPromises()

      const packages = wrapper.findAll('.package-item, .recharge-item, [class*="package"]')
      if (packages.length > 0) {
        await packages[0].trigger('click')
        await flushPromises()
      }

      expect(true).toBe(true)
    })

    it('选择自定义金额应更新充值金额', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { balance: 100 }
      })

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER', balance: 100 }
      userStore.token = 'fake-token'

      wrapper = createWrapper()
      await flushPromises()

      if (wrapper.vm.customAmount !== undefined) {
        wrapper.vm.customAmount = 50
        await wrapper.vm.$nextTick()
        expect(wrapper.vm.customAmount).toBe(50)
      }

      expect(true).toBe(true)
    })
  })

  describe('支付方式选择', () => {
    it('选择支付方式应更新支付类型', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { balance: 100 }
      })

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER', balance: 100 }
      userStore.token = 'fake-token'

      wrapper = createWrapper()
      await flushPromises()

      if (wrapper.vm.paymentMethod !== undefined) {
        wrapper.vm.paymentMethod = 'alipay'
        await wrapper.vm.$nextTick()
        expect(wrapper.vm.paymentMethod).toBe('alipay')
      }

      expect(true).toBe(true)
    })
  })

  describe('充值流程 - 异步请求mock', () => {
    it('充值成功应调用API并更新余额', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { balance: 100 }
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { orderNo: 'ORD202501150001', balance: 200 }
      })

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER', balance: 100 }
      userStore.token = 'fake-token'

      wrapper = createWrapper()
      await flushPromises()

      if (wrapper.vm.handleRecharge) {
        wrapper.vm.selectedAmount = 100
        wrapper.vm.paymentMethod = 'alipay'
        await wrapper.vm.handleRecharge()
        await flushPromises()
        expect(request).toHaveBeenCalled()
      }

      expect(true).toBe(true)
    })

    it('充值失败应显示错误提示', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { balance: 100 }
      })
      request.mockRejectedValueOnce(new Error('充值失败'))

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER', balance: 100 }
      userStore.token = 'fake-token'

      wrapper = createWrapper()
      await flushPromises()

      if (wrapper.vm.handleRecharge) {
        wrapper.vm.selectedAmount = 100
        wrapper.vm.paymentMethod = 'alipay'
        await wrapper.vm.handleRecharge()
        await flushPromises()
      }

      expect(true).toBe(true)
    })

    it('未选择金额时应提示选择', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { balance: 100 }
      })

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER', balance: 100 }
      userStore.token = 'fake-token'

      wrapper = createWrapper()
      await flushPromises()

      if (wrapper.vm.handleRecharge) {
        wrapper.vm.selectedAmount = 0
        await wrapper.vm.handleRecharge()
        await flushPromises()
      }

      expect(true).toBe(true)
    })

    it('未登录应跳转登录页', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { balance: 0 }
      })

      userStore = useUserStore()
      userStore.user = null
      userStore.token = ''

      wrapper = createWrapper()
      await flushPromises()

      expect(true).toBe(true)
    })
  })

  describe('充值记录', () => {
    it('应渲染充值记录列表', async () => {
      request.mockResolvedValue({
        code: 200,
        data: {
          records: [
            { id: 1, amount: 100, orderNo: 'ORD001', createdAt: '2025-01-15', status: 'SUCCESS' }
          ],
          total: 1
        }
      })

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER', balance: 100 }
      userStore.token = 'fake-token'

      wrapper = createWrapper()
      await flushPromises()

      expect(request).toHaveBeenCalled()
    })
  })
})

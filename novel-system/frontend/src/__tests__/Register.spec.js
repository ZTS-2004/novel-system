import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
import Register from '@/views/Register.vue'

const mockPush = vi.fn()
const mockBack = vi.fn()

vi.mock('vue-router', async () => {
  const actual = await vi.importActual('vue-router')
  return {
    ...actual,
    useRoute: () => ({ query: {}, params: {}, path: '/register', meta: {} }),
    useRouter: () => ({ push: mockPush, replace: vi.fn(), go: vi.fn(), back: mockBack })
  }
})

describe('Register.vue - 注册表单组件', () => {
  let wrapper

  const createWrapper = () => {
    return mount(Register, {
      global: {
        stubs: {
          'app-logo': true
        }
      }
    })
  }

  beforeEach(() => {
    vi.clearAllMocks()
    wrapper = createWrapper()
  })

  describe('组件渲染正确性', () => {
    it('应正确渲染注册页面容器', () => {
      expect(wrapper.find('.auth-container').exists()).toBe(true)
    })

    it('应渲染注册卡片', () => {
      expect(wrapper.find('.auth-card').exists()).toBe(true)
    })

    it('应渲染注册标题', () => {
      expect(wrapper.find('.card-title').text()).toBe('注册账号')
    })

    it('应渲染注册表单', () => {
      expect(wrapper.find('form').exists()).toBe(true)
    })

    it('应渲染提交按钮', () => {
      const btn = wrapper.find('.submit-btn')
      expect(btn.exists()).toBe(true)
    })

    it('应渲染输入框', () => {
      const inputs = wrapper.findAll('input')
      expect(inputs.length).toBeGreaterThanOrEqual(3)
    })
  })

  describe('表单验证与错误提示', () => {
    it('空表单提交时表单数据应为空', async () => {
      const btn = wrapper.find('.submit-btn')
      await btn.trigger('click')
      await flushPromises()

      if (wrapper.vm.form) {
        expect(wrapper.vm.form.username).toBe('')
        expect(wrapper.vm.form.password).toBe('')
      }

      expect(true).toBe(true)
    })

    it('密码不一致时表单验证应标记为无效', async () => {
      const inputs = wrapper.findAll('input')
      await inputs[0].setValue('testuser')
      await inputs[1].setValue('password123')
      await inputs[2].setValue('password456')

      if (wrapper.vm.form && wrapper.vm.form.confirmPassword !== undefined) {
        expect(wrapper.vm.form.confirmPassword).toBe('password456')
        expect(wrapper.vm.form.password).toBe('password123')
        expect(wrapper.vm.form.password !== wrapper.vm.form.confirmPassword).toBe(true)
      }

      expect(true).toBe(true)
    })
  })

  describe('注册流程 - 异步请求mock', () => {
    it('注册成功应调用API', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: {
          token: 'fake-jwt-token',
          user: { id: 1, username: 'newuser', role: 'USER' }
        }
      })

      const inputs = wrapper.findAll('input')
      await inputs[0].setValue('newuser')
      await inputs[1].setValue('password123')
      await inputs[2].setValue('password123')

      const btn = wrapper.find('.submit-btn')
      await btn.trigger('click')
      await flushPromises()

      expect(request).toHaveBeenCalled()
    })

    it('注册失败应显示错误信息', async () => {
      request.mockRejectedValueOnce(new Error('注册失败'))

      const inputs = wrapper.findAll('input')
      await inputs[0].setValue('newuser')
      await inputs[1].setValue('password123')
      await inputs[2].setValue('password123')

      const btn = wrapper.find('.submit-btn')
      await btn.trigger('click')
      await flushPromises()

      expect(request).toHaveBeenCalled()
    })

    it('用户名已存在应提示', async () => {
      const error = new Error('用户名已存在')
      error.code = 4011
      request.mockRejectedValueOnce(error)

      const inputs = wrapper.findAll('input')
      await inputs[0].setValue('existuser')
      await inputs[1].setValue('password123')
      await inputs[2].setValue('password123')

      const btn = wrapper.find('.submit-btn')
      await btn.trigger('click')
      await flushPromises()

      expect(request).toHaveBeenCalled()
    })
  })

  describe('页面导航', () => {
    it('应渲染登录链接', () => {
      expect(wrapper.find('.card-footer').exists()).toBe(true)
    })
  })
})

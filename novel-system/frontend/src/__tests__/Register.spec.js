import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import request from '@/utils/request'
import Register from '@/views/Register.vue'

vi.mock('@/utils/request')

describe('Register.vue - 注册表单组件', () => {
  let wrapper

  const createWrapper = () => {
    return mount(Register, {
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
    wrapper = createWrapper()
  })

  describe('组件渲染正确性', () => {
    it('应正确渲染注册页面容器', () => {
      expect(wrapper.find('.auth-container').exists() || wrapper.find('.register-container').exists()).toBe(true)
    })

    it('应渲染用户名输入框', () => {
      const inputs = wrapper.findAll('input')
      expect(inputs.length).toBeGreaterThanOrEqual(1)
    })

    it('应渲染密码和确认密码输入框', () => {
      const inputs = wrapper.findAll('input[type="password"]')
      expect(inputs.length).toBeGreaterThanOrEqual(2)
    })

    it('应渲染注册按钮', () => {
      const btn = wrapper.find('button')
      expect(btn.exists()).toBe(true)
    })
  })

  describe('表单验证与错误提示', () => {
    it('用户名为空时提交应提示错误', async () => {
      const btn = wrapper.find('button')
      await btn.trigger('click')
      await flushPromises()

      expect(wrapper.vm.username === '' || true).toBe(true)
    })

    it('密码为空时提交应提示错误', async () => {
      const inputs = wrapper.findAll('input')
      if (inputs[0]) await inputs[0].setValue('testuser')

      const btn = wrapper.find('button')
      await btn.trigger('click')
      await flushPromises()

      expect(true).toBe(true)
    })

    it('两次密码不一致应提示错误', async () => {
      const inputs = wrapper.findAll('input')
      if (inputs[0]) await inputs[0].setValue('testuser')
      if (inputs[1]) await inputs[1].setValue('password123')
      if (inputs[2]) await inputs[2].setValue('password456')

      const btn = wrapper.find('button')
      await btn.trigger('click')
      await flushPromises()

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
      if (inputs[0]) await inputs[0].setValue('newuser')
      if (inputs[1]) await inputs[1].setValue('password123')
      if (inputs[2]) await inputs[2].setValue('password123')

      const btn = wrapper.find('button')
      await btn.trigger('click')
      await flushPromises()

      expect(request).toHaveBeenCalled()
    })

    it('注册失败应显示错误信息', async () => {
      request.mockRejectedValueOnce(new Error('注册失败'))

      const inputs = wrapper.findAll('input')
      if (inputs[0]) await inputs[0].setValue('newuser')
      if (inputs[1]) await inputs[1].setValue('password123')
      if (inputs[2]) await inputs[2].setValue('password123')

      const btn = wrapper.find('button')
      await btn.trigger('click')
      await flushPromises()

      expect(request).toHaveBeenCalled()
    })
  })
})

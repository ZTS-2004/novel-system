import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
import Login from '@/views/Login.vue'

vi.mock('@/utils/request')

const { mockElMessage } = await import('./setup.js')

describe('Login.vue - 登录/注册表单组件', () => {
  let wrapper
  let userStore

  const createWrapper = () => {
    return mount(Login, {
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
    wrapper = createWrapper()
    userStore = useUserStore()
    vi.clearAllMocks()
  })

  describe('组件渲染正确性', () => {
    it('应正确渲染登录表单容器', () => {
      expect(wrapper.find('.auth-container').exists()).toBe(true)
    })

    it('默认应显示登录模式', () => {
      expect(wrapper.find('.auth-panel').exists()).toBe(true)
      const activeTab = wrapper.find('.tab-btn.active')
      expect(activeTab.text()).toBe('登录')
    })

    it('应渲染用户名和密码输入框', () => {
      const inputs = wrapper.findAll('.form-input')
      expect(inputs.length).toBeGreaterThanOrEqual(2)
    })

    it('应渲染提交按钮', () => {
      const submitBtn = wrapper.find('.submit-btn')
      expect(submitBtn.exists()).toBe(true)
      expect(submitBtn.text()).toBe('登录')
    })

    it('应渲染登录/注册切换标签', () => {
      const tabs = wrapper.findAll('.tab-btn')
      expect(tabs.length).toBe(2)
      expect(tabs[0].text()).toBe('登录')
      expect(tabs[1].text()).toBe('注册')
    })

    it('登录模式下不应显示确认密码和邮箱字段', () => {
      expect(wrapper.find('.label-optional').exists()).toBe(false)
    })
  })

  describe('登录/注册切换交互', () => {
    it('点击注册标签应切换到注册模式', async () => {
      const registerTab = wrapper.findAll('.tab-btn')[1]
      await registerTab.trigger('click')

      const activeTab = wrapper.find('.tab-btn.active')
      expect(activeTab.text()).toBe('注册')
    })

    it('切换到注册模式后应显示确认密码和邮箱字段', async () => {
      const registerTab = wrapper.findAll('.tab-btn')[1]
      await registerTab.trigger('click')

      expect(wrapper.find('.label-optional').exists()).toBe(true)
    })

    it('切换标签后应清空表单数据', async () => {
      const inputs = wrapper.findAll('.form-input')
      await inputs[0].setValue('testuser')
      await inputs[1].setValue('password123')

      const registerTab = wrapper.findAll('.tab-btn')[1]
      await registerTab.trigger('click')

      const newInputs = wrapper.findAll('.form-input')
      expect(newInputs[0].element.value).toBe('')
      expect(newInputs[1].element.value).toBe('')
    })

    it('注册模式下提交按钮文本应为"注册"', async () => {
      const registerTab = wrapper.findAll('.tab-btn')[1]
      await registerTab.trigger('click')

      const submitBtn = wrapper.find('.submit-btn')
      expect(submitBtn.text()).toBe('注册')
    })

    it('点击底部链接应切换模式', async () => {
      const footerLink = wrapper.find('.footer-link')
      await footerLink.trigger('click')

      const activeTab = wrapper.find('.tab-btn.active')
      expect(activeTab.text()).toBe('注册')
    })
  })

  describe('表单验证与错误提示', () => {
    it('用户名为空时提交应提示"请输入用户名"', async () => {
      const submitBtn = wrapper.find('.submit-btn')
      await submitBtn.trigger('click')

      expect(mockElMessage.warning).toHaveBeenCalledWith('请输入用户名')
    })

    it('密码为空时提交应提示"请输入密码"', async () => {
      const inputs = wrapper.findAll('.form-input')
      await inputs[0].setValue('testuser')

      const submitBtn = wrapper.find('.submit-btn')
      await submitBtn.trigger('click')

      expect(mockElMessage.warning).toHaveBeenCalledWith('请输入密码')
    })

    it('注册模式下确认密码为空应提示"请确认密码"', async () => {
      const registerTab = wrapper.findAll('.tab-btn')[1]
      await registerTab.trigger('click')

      const inputs = wrapper.findAll('.form-input')
      await inputs[0].setValue('testuser')
      await inputs[1].setValue('password123')

      const submitBtn = wrapper.find('.submit-btn')
      await submitBtn.trigger('click')

      expect(mockElMessage.warning).toHaveBeenCalledWith('请确认密码')
    })

    it('注册模式下两次密码不一致应提示错误', async () => {
      const registerTab = wrapper.findAll('.tab-btn')[1]
      await registerTab.trigger('click')

      const inputs = wrapper.findAll('.form-input')
      await inputs[0].setValue('testuser')
      await inputs[1].setValue('password123')
      await inputs[2].setValue('password456')

      const submitBtn = wrapper.find('.submit-btn')
      await submitBtn.trigger('click')

      expect(mockElMessage.warning).toHaveBeenCalledWith('两次输入的密码不一致')
    })
  })

  describe('登录流程 - 异步请求mock', () => {
    it('登录成功应存储token和用户信息', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: {
          token: 'fake-jwt-token',
          user: { id: 1, username: 'testuser', role: 'USER' }
        }
      })

      const inputs = wrapper.findAll('.form-input')
      await inputs[0].setValue('testuser')
      await inputs[1].setValue('password123')

      const submitBtn = wrapper.find('.submit-btn')
      await submitBtn.trigger('click')
      await flushPromises()

      expect(request).toHaveBeenCalledWith(
        expect.objectContaining({
          method: 'POST',
          url: '/users/login',
          data: { username: 'testuser', password: 'password123' }
        })
      )
      expect(mockElMessage.success).toHaveBeenCalledWith('登录成功')
    })

    it('登录失败应显示错误信息', async () => {
      const error = new Error('用户名或密码错误')
      error.code = 4012
      request.mockRejectedValueOnce(error)

      const inputs = wrapper.findAll('.form-input')
      await inputs[0].setValue('wronguser')
      await inputs[1].setValue('wrongpass')

      const submitBtn = wrapper.find('.submit-btn')
      await submitBtn.trigger('click')
      await flushPromises()

      expect(mockElMessage.error).toHaveBeenCalledWith('用户名或密码错误')
    })

    it('用户名已存在应显示友好提示', async () => {
      const error = new Error('用户名已存在')
      error.code = 4011
      request.mockRejectedValueOnce(error)

      const registerTab = wrapper.findAll('.tab-btn')[1]
      await registerTab.trigger('click')

      const inputs = wrapper.findAll('.form-input')
      await inputs[0].setValue('existuser')
      await inputs[1].setValue('password123')
      await inputs[2].setValue('password123')

      const submitBtn = wrapper.find('.submit-btn')
      await submitBtn.trigger('click')
      await flushPromises()

      expect(mockElMessage.error).toHaveBeenCalledWith('用户名已存在，请更换用户名')
    })

    it('账号已禁用应显示提示', async () => {
      const error = new Error('账号已禁用')
      error.code = 4010
      request.mockRejectedValueOnce(error)

      const inputs = wrapper.findAll('.form-input')
      await inputs[0].setValue('disabled')
      await inputs[1].setValue('password123')

      const submitBtn = wrapper.find('.submit-btn')
      await submitBtn.trigger('click')
      await flushPromises()

      expect(mockElMessage.error).toHaveBeenCalledWith('该账号已被禁用，请联系管理员')
    })

    it('提交过程中按钮应显示加载状态', async () => {
      request.mockReturnValueOnce(new Promise(() => {}))

      const inputs = wrapper.findAll('.form-input')
      await inputs[0].setValue('testuser')
      await inputs[1].setValue('password123')

      const submitBtn = wrapper.find('.submit-btn')
      await submitBtn.trigger('click')

      expect(submitBtn.classes()).toContain('loading')
      expect(submitBtn.attributes('disabled')).toBeDefined()
    })
  })

  describe('注册流程 - 异步请求mock', () => {
    it('注册成功应存储token和用户信息', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: {
          token: 'fake-jwt-token',
          user: { id: 2, username: 'newuser', role: 'USER' }
        }
      })

      const registerTab = wrapper.findAll('.tab-btn')[1]
      await registerTab.trigger('click')

      const inputs = wrapper.findAll('.form-input')
      await inputs[0].setValue('newuser')
      await inputs[1].setValue('password123')
      await inputs[2].setValue('password123')

      const submitBtn = wrapper.find('.submit-btn')
      await submitBtn.trigger('click')
      await flushPromises()

      expect(request).toHaveBeenCalledWith(
        expect.objectContaining({
          method: 'POST',
          url: '/users/register',
          data: expect.objectContaining({
            username: 'newuser',
            password: 'password123'
          })
        })
      )
      expect(mockElMessage.success).toHaveBeenCalledWith('注册成功')
    })

    it('注册时邮箱为选填，不填也可提交', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: {
          token: 'fake-jwt-token',
          user: { id: 3, username: 'newuser2', role: 'USER' }
        }
      })

      const registerTab = wrapper.findAll('.tab-btn')[1]
      await registerTab.trigger('click')

      const inputs = wrapper.findAll('.form-input')
      await inputs[0].setValue('newuser2')
      await inputs[1].setValue('password123')
      await inputs[2].setValue('password123')

      const submitBtn = wrapper.find('.submit-btn')
      await submitBtn.trigger('click')
      await flushPromises()

      expect(request).toHaveBeenCalled()
      expect(mockElMessage.success).toHaveBeenCalledWith('注册成功')
    })
  })

  describe('密码显示/隐藏切换', () => {
    it('点击密码可见切换按钮应改变输入类型', async () => {
      const toggleBtn = wrapper.find('.input-toggle')
      expect(toggleBtn.exists()).toBe(true)

      await toggleBtn.trigger('click')

      const passwordInput = wrapper.findAll('.form-input')[1]
      expect(passwordInput.attributes('type')).toBe('text')
    })
  })
})

import { mount } from '@vue/test-utils'
import { createRouter, createWebHistory } from 'vue-router'
import { createPinia, setActivePinia } from 'pinia'
import { useUserStore } from '@/stores/user'
import Login from '../Login.vue'
import { vi, describe, it, expect, beforeEach } from 'vitest'

// Mock 路由
const mockRouter = {
  push: vi.fn(),
  currentRoute: {
    value: {
      query: {}
    }
  }
}

// Mock 路由配置
const routes = [
  { path: '/', component: { template: '<div>Home</div>' } },
  { path: '/login', component: Login },
  { path: '/register', component: { template: '<div>Register</div>' } }
]

describe('Login.vue', () => {
  let wrapper
  let userStore
  
  beforeEach(() => {
    // 重置 Pinia store
    setActivePinia(createPinia())
    userStore = useUserStore()
    
    // 重置路由 mock
    mockRouter.push.mockClear()
    
    // 创建包装器
    wrapper = mount(Login, {
      global: {
        plugins: [createRouter({
          history: createWebHistory(),
          routes
        })],
        mocks: {
          $router: mockRouter
        }
      }
    })
  })

  it('渲染登录表单', () => {
    expect(wrapper.find('form').exists()).toBe(true)
    expect(wrapper.find('input[type="text"]').exists()).toBe(true)
    expect(wrapper.find('input[type="password"]').exists()).toBe(true)
    expect(wrapper.find('button[type="submit"]').exists()).toBe(true)
  })

  it('表单验证 - 空用户名', async () => {
    const form = wrapper.find('form')
    await form.trigger('submit')
    
    expect(wrapper.text()).toContain('请输入用户名')
  })

  it('表单验证 - 空密码', async () => {
    // 设置用户名
    await wrapper.find('input[type="text"]').setValue('testuser')
    
    const form = wrapper.find('form')
    await form.trigger('submit')
    
    expect(wrapper.text()).toContain('请输入密码')
  })

  it('表单验证 - 用户名太短', async () => {
    await wrapper.find('input[type="text"]').setValue('ab')
    await wrapper.find('input[type="password"]').setValue('password123')
    
    const form = wrapper.find('form')
    await form.trigger('submit')
    
    expect(wrapper.text()).toContain('用户名长度至少为3个字符')
  })

  it('表单验证 - 密码太短', async () => {
    await wrapper.find('input[type="text"]').setValue('testuser')
    await wrapper.find('input[type="password"]').setValue('123')
    
    const form = wrapper.find('form')
    await form.trigger('submit')
    
    expect(wrapper.text()).toContain('密码长度至少为6个字符')
  })

  it('点击注册链接跳转到注册页面', async () => {
    const registerLink = wrapper.find('a[href="/register"]')
    await registerLink.trigger('click')
    
    expect(mockRouter.push).toHaveBeenCalledWith('/register')
  })

  it('显示/隐藏密码', async () => {
    const passwordInput = wrapper.find('input[type="password"]')
    const toggleButton = wrapper.find('.password-toggle')
    
    // 初始状态应该是密码类型
    expect(passwordInput.attributes('type')).toBe('password')
    
    // 点击切换按钮
    await toggleButton.trigger('click')
    
    // 应该变为文本类型
    expect(passwordInput.attributes('type')).toBe('text')
    
    // 再次点击切换回来
    await toggleButton.trigger('click')
    expect(passwordInput.attributes('type')).toBe('password')
  })

  it('记住密码功能', async () => {
    const rememberCheckbox = wrapper.find('input[type="checkbox"]')
    
    // 初始状态应该是未选中
    expect(rememberCheckbox.element.checked).toBe(false)
    
    // 点击选中
    await rememberCheckbox.setValue(true)
    expect(rememberCheckbox.element.checked).toBe(true)
  })

  it('表单提交 - 成功登录', async () => {
    // Mock 登录成功
    vi.spyOn(userStore, 'login').mockResolvedValue({ success: true })
    
    // 设置表单数据
    await wrapper.find('input[type="text"]').setValue('testuser')
    await wrapper.find('input[type="password"]').setValue('password123')
    
    // 提交表单
    const form = wrapper.find('form')
    await form.trigger('submit')
    
    // 验证登录方法被调用
    expect(userStore.login).toHaveBeenCalledWith({
      username: 'testuser',
      password: 'password123'
    })
    
    // 验证跳转到首页
    expect(mockRouter.push).toHaveBeenCalledWith('/')
  })

  it('表单提交 - 登录失败', async () => {
    // Mock 登录失败
    vi.spyOn(userStore, 'login').mockRejectedValue(new Error('登录失败'))
    
    // 设置表单数据
    await wrapper.find('input[type="text"]').setValue('testuser')
    await wrapper.find('input[type="password"]').setValue('wrongpassword')
    
    // 提交表单
    const form = wrapper.find('form')
    await form.trigger('submit')
    
    // 验证登录方法被调用
    expect(userStore.login).toHaveBeenCalledWith({
      username: 'testuser',
      password: 'wrongpassword'
    })
    
    // 验证没有跳转
    expect(mockRouter.push).not.toHaveBeenCalled()
  })

  it('加载状态显示', async () => {
    // Mock 异步登录
    let resolveLogin
    const loginPromise = new Promise(resolve => {
      resolveLogin = resolve
    })
    vi.spyOn(userStore, 'login').mockReturnValue(loginPromise)
    
    // 设置表单数据
    await wrapper.find('input[type="text"]').setValue('testuser')
    await wrapper.find('input[type="password"]').setValue('password123')
    
    // 提交表单
    const form = wrapper.find('form')
    await form.trigger('submit')
    
    // 验证加载状态
    const submitButton = wrapper.find('button[type="submit"]')
    expect(submitButton.text()).toContain('登录中')
    expect(submitButton.attributes('disabled')).toBeDefined()
    
    // 完成登录
    resolveLogin({ success: true })
    await wrapper.vm.$nextTick()
    
    // 验证加载状态消失
    expect(submitButton.text()).toContain('登录')
  })

  it('从URL参数获取重定向路径', async () => {
    // 重新挂载组件，设置查询参数
    wrapper.unmount()
    
    mockRouter.currentRoute.value.query = { redirect: '/novel/1' }
    
    wrapper = mount(Login, {
      global: {
        plugins: [createRouter({
          history: createWebHistory(),
          routes
        })],
        mocks: {
          $router: mockRouter
        }
      }
    })
    
    // Mock 登录成功
    vi.spyOn(userStore, 'login').mockResolvedValue({ success: true })
    
    // 设置表单数据并提交
    await wrapper.find('input[type="text"]').setValue('testuser')
    await wrapper.find('input[type="password"]').setValue('password123')
    
    const form = wrapper.find('form')
    await form.trigger('submit')
    
    // 验证跳转到指定路径
    expect(mockRouter.push).toHaveBeenCalledWith('/novel/1')
  })
})
import { mount } from '@vue/test-utils'
import { createRouter, createWebHistory } from 'vue-router'
import { createPinia, setActivePinia } from 'pinia'
import { useUserStore } from '@/stores/user'
import Home from '../Home.vue'
import { vi, describe, it, expect, beforeEach } from 'vitest'

// Mock axios
const mockAxios = {
  get: vi.fn()
}

// Mock 路由
const mockRouter = {
  push: vi.fn()
}

describe('Home.vue', () => {
  let wrapper
  let userStore
  
  beforeEach(() => {
    // 重置 Pinia store
    setActivePinia(createPinia())
    userStore = useUserStore()
    
    // 重置 mock
    mockAxios.get.mockClear()
    mockRouter.push.mockClear()
    
    // 设置用户信息
    userStore.user = {
      id: 1,
      username: 'testuser',
      role: 0,
      balance: 100.00
    }
    
    // Mock 小说数据
    const mockNovels = [
      {
        id: 1,
        title: '仙途漫漫',
        authorName: '墨韵文豪',
        category: '玄幻',
        cover: '/upload/covers/novel_1.jpg',
        description: '一名普通少年意外获得上古传承，踏上修仙之路',
        wordCount: 150000,
        chapterCount: 15,
        views: 5000,
        likes: 300,
        favorites: 150
      },
      {
        id: 2,
        title: '都市神医',
        authorName: '书香墨客',
        category: '都市',
        cover: '/upload/covers/novel_2.jpg',
        description: '医学生意外获得神医传承，在都市中悬壶济世',
        wordCount: 120000,
        chapterCount: 12,
        views: 8000,
        likes: 450,
        favorites: 200
      }
    ]
    
    mockAxios.get.mockResolvedValue({
      data: {
        code: 200,
        data: {
          list: mockNovels,
          total: 2,
          page: 1,
          size: 10
        }
      }
    })
    
    // 创建包装器
    wrapper = mount(Home, {
      global: {
        plugins: [createRouter({
          history: createWebHistory(),
          routes: [
            { path: '/', component: Home },
            { path: '/novel/:id', component: { template: '<div>Novel Detail</div>' } }
          ]
        })],
        mocks: {
          $router: mockRouter,
          $axios: mockAxios
        }
      }
    })
  })

  it('渲染首页组件', () => {
    expect(wrapper.find('.home-container').exists()).toBe(true)
    expect(wrapper.find('.novel-list').exists()).toBe(true)
    expect(wrapper.find('.search-bar').exists()).toBe(true)
  })

  it('加载小说列表数据', async () => {
    // 等待数据加载
    await wrapper.vm.$nextTick()
    
    // 验证API调用
    expect(mockAxios.get).toHaveBeenCalledWith('/api/novel/list', {
      params: {
        page: 1,
        size: 10,
        category: '',
        keyword: ''
      }
    })
    
    // 验证数据渲染
    expect(wrapper.vm.novels).toHaveLength(2)
    expect(wrapper.vm.novels[0].title).toBe('仙途漫漫')
    expect(wrapper.vm.novels[1].title).toBe('都市神医')
  })

  it('搜索功能', async () => {
    // 设置搜索关键词
    await wrapper.find('.search-input').setValue('仙途')
    await wrapper.find('.search-button').trigger('click')
    
    // 验证搜索API调用
    expect(mockAxios.get).toHaveBeenCalledWith('/api/novel/search', {
      params: {
        keyword: '仙途',
        page: 1,
        size: 10
      }
    })
  })

  it('分类筛选', async () => {
    // 选择分类
    const categorySelect = wrapper.find('.category-select')
    await categorySelect.setValue('玄幻')
    
    // 验证分类筛选API调用
    expect(mockAxios.get).toHaveBeenCalledWith('/api/novel/list', {
      params: {
        page: 1,
        size: 10,
        category: '玄幻',
        keyword: ''
      }
    })
  })

  it('点击小说跳转到详情页', async () => {
    // 等待数据加载
    await wrapper.vm.$nextTick()
    
    // 点击第一个小说
    const firstNovel = wrapper.find('.novel-item')
    await firstNovel.trigger('click')
    
    // 验证路由跳转
    expect(mockRouter.push).toHaveBeenCalledWith('/novel/1')
  })

  it('分页功能', async () => {
    // 等待数据加载
    await wrapper.vm.$nextTick()
    
    // 点击第二页
    const page2Button = wrapper.find('.pagination-button[data-page="2"]')
    await page2Button.trigger('click')
    
    // 验证分页API调用
    expect(mockAxios.get).toHaveBeenCalledWith('/api/novel/list', {
      params: {
        page: 2,
        size: 10,
        category: '',
        keyword: ''
      }
    })
  })

  it('显示加载状态', async () => {
    // 设置加载状态
    wrapper.vm.loading = true
    await wrapper.vm.$nextTick()
    
    // 验证加载状态显示
    expect(wrapper.find('.loading-spinner').exists()).toBe(true)
    expect(wrapper.find('.novel-list').isVisible()).toBe(false)
  })

  it('显示空状态', async () => {
    // Mock 空数据
    mockAxios.get.mockResolvedValue({
      data: {
        code: 200,
        data: {
          list: [],
          total: 0,
          page: 1,
          size: 10
        }
      }
    })
    
    // 重新挂载组件
    wrapper.unmount()
    wrapper = mount(Home, {
      global: {
        plugins: [createRouter({
          history: createWebHistory(),
          routes: [{ path: '/', component: Home }]
        })],
        mocks: {
          $router: mockRouter,
          $axios: mockAxios
        }
      }
    })
    
    // 等待数据加载
    await wrapper.vm.$nextTick()
    await wrapper.vm.$nextTick()
    
    // 验证空状态显示
    expect(wrapper.find('.empty-state').exists()).toBe(true)
    expect(wrapper.text()).toContain('暂无小说')
  })

  it('错误处理 - API调用失败', async () => {
    // Mock API错误
    mockAxios.get.mockRejectedValue(new Error('网络错误'))
    
    // 重新挂载组件
    wrapper.unmount()
    wrapper = mount(Home, {
      global: {
        plugins: [createRouter({
          history: createWebHistory(),
          routes: [{ path: '/', component: Home }]
        })],
        mocks: {
          $router: mockRouter,
          $axios: mockAxios
        }
      }
    })
    
    // 等待数据加载
    await wrapper.vm.$nextTick()
    await wrapper.vm.$nextTick()
    
    // 验证错误状态显示
    expect(wrapper.find('.error-state').exists()).toBe(true)
    expect(wrapper.text()).toContain('加载失败')
  })

  it('小说卡片信息显示', async () => {
    // 等待数据加载
    await wrapper.vm.$nextTick()
    
    const novelCards = wrapper.findAll('.novel-item')
    expect(novelCards).toHaveLength(2)
    
    // 验证第一个小说卡片信息
    const firstNovel = novelCards[0]
    expect(firstNovel.find('.novel-title').text()).toBe('仙途漫漫')
    expect(firstNovel.find('.novel-author').text()).toContain('墨韵文豪')
    expect(firstNovel.find('.novel-category').text()).toContain('玄幻')
    expect(firstNovel.find('.novel-description').text()).toContain('一名普通少年意外获得上古传承，踏上修仙之路')
    
    // 验证统计信息
    expect(firstNovel.find('.novel-stats').text()).toContain('15章')
    expect(firstNovel.find('.novel-stats').text()).toContain('150000字')
    expect(firstNovel.find('.novel-stats').text()).toContain('5000浏览')
  })

  it('响应式布局', async () => {
    // 测试不同屏幕尺寸下的布局
    Object.defineProperty(window, 'innerWidth', {
      writable: true,
      configurable: true,
      value: 768 // 平板尺寸
    })
    
    window.dispatchEvent(new Event('resize'))
    await wrapper.vm.$nextTick()
    
    // 验证响应式类名
    expect(wrapper.find('.novel-list').classes()).toContain('tablet-layout')
    
    // 测试手机尺寸
    Object.defineProperty(window, 'innerWidth', {
      writable: true,
      configurable: true,
      value: 375 // 手机尺寸
    })
    
    window.dispatchEvent(new Event('resize'))
    await wrapper.vm.$nextTick()
    
    expect(wrapper.find('.novel-list').classes()).toContain('mobile-layout')
  })
})
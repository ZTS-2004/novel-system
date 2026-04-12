import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
import CustomerService from '@/components/CustomerService.vue'

vi.mock('@/utils/request')
vi.mock('element-plus', async () => {
  const actual = await vi.importActual('element-plus')
  return {
    ...actual,
    ElMessage: {
      success: vi.fn(),
      error: vi.fn(),
      warning: vi.fn()
    }
  }
})

describe('CustomerService.vue - AI客服对话组件', () => {
  let wrapper
  let userStore

  const createWrapper = () => {
    return mount(CustomerService, {
      global: {
        stubs: {
          'el-icon': true,
          'el-input': {
            template: '<textarea :value="modelValue" @input="$emit(\'update:modelValue\', $event.target.value)" />',
            props: ['modelValue', 'placeholder', 'rows', 'type', 'resize', 'disabled'],
            emits: ['update:modelValue']
          },
          'el-button': {
            template: '<button :disabled="disabled" :loading="loading" @click="$emit(\'click\')"><slot /></button>',
            props: ['type', 'size', 'disabled', 'loading', 'circle', 'link'],
            emits: ['click']
          },
          'el-badge': {
            template: '<div><slot /></div>',
            props: ['value', 'hidden', 'max']
          },
          'el-tooltip': {
            template: '<div><slot /></div>',
            props: ['content', 'placement', 'showAfter']
          }
        }
      }
    })
  }

  beforeEach(() => {
    vi.clearAllMocks()
    request.mockReset()
    vi.useFakeTimers()
  })

  afterEach(() => {
    vi.useRealTimers()
  })

  describe('组件渲染正确性', () => {
    it('初始状态应显示浮动触发按钮', () => {
      wrapper = createWrapper()
      expect(wrapper.find('.chat-toggle').exists()).toBe(true)
    })

    it('点击浮动按钮应显示聊天窗口', async () => {
      wrapper = createWrapper()
      const toggle = wrapper.find('.chat-toggle')
      await toggle.trigger('click')

      expect(wrapper.vm.visible).toBe(true)
      expect(wrapper.find('.ai-assistant').exists()).toBe(true)
    })

    it('聊天窗口应包含头部、消息区域和输入区域', async () => {
      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      await wrapper.vm.$nextTick()

      expect(wrapper.find('.chat-header').exists()).toBe(true)
      expect(wrapper.find('.messages-container').exists()).toBe(true)
      expect(wrapper.find('.chat-input').exists()).toBe(true)
    })

    it('应显示AI助手标题', async () => {
      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      await wrapper.vm.$nextTick()

      expect(wrapper.find('.chat-title').text()).toBe('智能小助手')
    })

    it('空消息列表应显示欢迎提示', async () => {
      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      wrapper.vm.messages = []
      await wrapper.vm.$nextTick()

      expect(wrapper.find('.empty-chat').exists()).toBe(true)
      expect(wrapper.text()).toContain('您好！我是智能小助手')
    })
  })

  describe('聊天窗口交互', () => {
    it('点击关闭按钮应隐藏聊天窗口', async () => {
      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      await wrapper.vm.$nextTick()

      await wrapper.vm.closeChat()
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.visible).toBe(false)
    })

    it('点击展开/收起按钮应切换展开状态', async () => {
      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      await wrapper.vm.$nextTick()

      await wrapper.vm.toggleExpand()
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.isExpanded).toBe(false)
    })

    it('应显示在线状态', async () => {
      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      wrapper.vm.isTyping = false
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.statusText).toBe('在线')
    })

    it('AI回复中应显示"正在回复..."', async () => {
      wrapper = createWrapper()
      wrapper.vm.isTyping = true
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.statusText).toBe('正在回复...')
    })
  })

  describe('发送消息 - 异步请求mock', () => {
    it('发送消息应调用AI聊天API', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { answer: '这是AI的回复' }
      })

      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER' }
      userStore.token = 'fake-token'

      wrapper.vm.inputMessage = '你好'
      await wrapper.vm.$nextTick()

      await wrapper.vm.sendMessage()
      await flushPromises()

      expect(request).toHaveBeenCalledWith(
        expect.objectContaining({
          method: 'POST',
          url: '/ai/chat',
          data: { message: '你好' }
        })
      )
    })

    it('发送消息后应添加用户消息到列表', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { answer: '你好！有什么可以帮你的？' }
      })

      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER' }
      userStore.token = 'fake-token'

      wrapper.vm.inputMessage = '你好'
      await wrapper.vm.$nextTick()

      await wrapper.vm.sendMessage()
      await flushPromises()

      const userMessages = wrapper.vm.messages.filter(m => m.role === 'user')
      expect(userMessages.length).toBe(1)
      expect(userMessages[0].content).toBe('你好')
    })

    it('AI回复应添加到消息列表', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { answer: '你好！有什么可以帮你的？' }
      })

      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER' }
      userStore.token = 'fake-token'

      wrapper.vm.inputMessage = '你好'
      await wrapper.vm.$nextTick()

      await wrapper.vm.sendMessage()
      await flushPromises()
      vi.advanceTimersByTime(5000)

      const aiMessages = wrapper.vm.messages.filter(m => m.role === 'assistant')
      expect(aiMessages.length).toBe(1)
      expect(aiMessages[0].content).toBe('你好！有什么可以帮你的？')
    })

    it('空消息不应发送', async () => {
      wrapper = createWrapper()
      wrapper.vm.inputMessage = ''
      await wrapper.vm.$nextTick()

      await wrapper.vm.sendMessage()
      await flushPromises()

      expect(request).not.toHaveBeenCalled()
    })

    it('AI正在回复时不应发送新消息', async () => {
      wrapper = createWrapper()
      wrapper.vm.isTyping = true
      wrapper.vm.inputMessage = '测试'
      await wrapper.vm.$nextTick()

      await wrapper.vm.sendMessage()
      await flushPromises()

      expect(request).not.toHaveBeenCalled()
    })

    it('请求失败应显示错误消息', async () => {
      request.mockRejectedValueOnce(new Error('网络错误'))

      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER' }
      userStore.token = 'fake-token'

      wrapper.vm.inputMessage = '你好'
      await wrapper.vm.$nextTick()

      await wrapper.vm.sendMessage()
      await flushPromises()
      vi.advanceTimersByTime(5000)

      const errorMessages = wrapper.vm.messages.filter(m => m.isError)
      expect(errorMessages.length).toBe(1)
    })
  })

  describe('快捷问题建议', () => {
    it('应显示快捷建议按钮', async () => {
      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      wrapper.vm.messages = []
      await wrapper.vm.$nextTick()

      expect(wrapper.find('.quick-suggestions').exists()).toBe(true)
    })

    it('点击快捷建议应发送对应问题', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { answer: '推荐几本小说' }
      })

      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER' }
      userStore.token = 'fake-token'

      const suggestion = { label: '推荐小说', icon: 'Star', question: '推荐几本热门好看的小说' }
      await wrapper.vm.sendQuickSuggestion(suggestion)
      await flushPromises()

      expect(wrapper.vm.inputMessage).toBe('')
      expect(request).toHaveBeenCalled()
    })
  })

  describe('主题切换', () => {
    it('点击主题切换按钮应切换深色模式', async () => {
      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      await wrapper.vm.$nextTick()

      const initialDark = wrapper.vm.isDark
      await wrapper.vm.toggleTheme()
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.isDark).toBe(!initialDark)
    })
  })

  describe('消息复制', () => {
    it('复制消息应调用剪贴板API', async () => {
      Object.assign(navigator, {
        clipboard: {
          writeText: vi.fn().mockResolvedValueOnce(undefined)
        }
      })

      wrapper = createWrapper()
      await wrapper.vm.copyMessage('测试消息')
      await flushPromises()

      expect(navigator.clipboard.writeText).toHaveBeenCalledWith('测试消息')
      expect(ElMessage.success).toHaveBeenCalledWith('已复制到剪贴板')
    })
  })

  describe('消息格式化', () => {
    it('应正确格式化加粗文本', () => {
      wrapper = createWrapper()
      const result = wrapper.vm.formatMessage('**加粗**')
      expect(result).toContain('<strong>加粗</strong>')
    })

    it('应正确格式化换行', () => {
      wrapper = createWrapper()
      const result = wrapper.vm.formatMessage('第一行\n第二行')
      expect(result).toContain('<br>')
    })

    it('应正确格式化代码', () => {
      wrapper = createWrapper()
      const result = wrapper.vm.formatMessage('`code`')
      expect(result).toContain('<code>code</code>')
    })

    it('空内容应返回空字符串', () => {
      wrapper = createWrapper()
      expect(wrapper.vm.formatMessage('')).toBe('')
      expect(wrapper.vm.formatMessage(null)).toBe('')
    })
  })

  describe('管理员功能', () => {
    it('管理员应看到数据分析标签', async () => {
      wrapper = createWrapper()
      wrapper.vm.visible = true
      wrapper.vm.isExpanded = true
      userStore = useUserStore()
      userStore.user = { id: 1, username: 'admin', role: 'ADMIN' }
      userStore.token = 'fake-token'
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.isAdmin).toBe(true)
      expect(wrapper.find('[class*="tab"]').exists() || wrapper.find('.tab-bar').exists()).toBe(true)
    })

    it('普通用户不应看到数据分析标签', async () => {
      wrapper = createWrapper()
      userStore = useUserStore()
      userStore.user = { id: 1, username: 'user', role: 'USER' }
      userStore.token = 'fake-token'
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.isAdmin).toBe(false)
    })
  })
})

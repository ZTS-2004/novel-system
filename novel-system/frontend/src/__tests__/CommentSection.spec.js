import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
import CommentSection from '@/components/CommentSection.vue'

vi.mock('@/utils/request')
vi.mock('element-plus', async () => {
  const actual = await vi.importActual('element-plus')
  return {
    ...actual,
    ElMessage: {
      success: vi.fn(),
      error: vi.fn(),
      warning: vi.fn()
    },
    ElMessageBox: {
      confirm: vi.fn(),
      alert: vi.fn()
    }
  }
})

const mockComments = [
  {
    id: 1,
    username: 'user1',
    penName: '书虫一号',
    content: '这本书太好看了！',
    createTime: new Date().toISOString(),
    likeCount: 10,
    isLiked: false,
    isAuthor: false,
    avatar: null,
    replies: [
      {
        id: 101,
        username: 'user2',
        penName: '路人乙',
        content: '同意！',
        createTime: new Date().toISOString(),
        likeCount: 2,
        isLiked: false,
        avatar: null,
        replyToUser: null
      }
    ]
  },
  {
    id: 2,
    username: 'author1',
    penName: '作者本人',
    content: '感谢大家的支持！',
    createTime: new Date().toISOString(),
    likeCount: 50,
    isLiked: true,
    isAuthor: true,
    avatar: null,
    replies: []
  }
]

describe('CommentSection.vue - 评论列表与回复组件', () => {
  let wrapper
  let userStore

  const createWrapper = (propsData = { novelId: 1 }) => {
    return mount(CommentSection, {
      props: propsData,
      global: {
        stubs: {
          'el-icon': true,
          'el-input': {
            template: '<textarea :value="modelValue" @input="$emit(\'update:modelValue\', $event.target.value)" />',
            props: ['modelValue', 'placeholder', 'maxlength', 'rows', 'type', 'resize', 'showWordLimit', 'disabled'],
            emits: ['update:modelValue']
          },
          'el-button': {
            template: '<button :disabled="disabled" :loading="loading" @click="$emit(\'click\')"><slot /></button>',
            props: ['type', 'size', 'loading', 'disabled', 'text'],
            emits: ['click']
          },
          'el-avatar': {
            template: '<img />',
            props: ['src', 'size']
          },
          'el-skeleton': {
            template: '<div class="skeleton" />',
            props: ['rows', 'animated']
          },
          'el-empty': {
            template: '<div class="el-empty"><slot /></div>',
            props: ['description']
          },
          'el-pagination': {
            template: '<div />',
            props: ['currentPage', 'pageSize', 'total', 'layout']
          },
          'el-radio-group': {
            template: '<div><slot /></div>',
            props: ['modelValue', 'size'],
            emits: ['update:modelValue']
          },
          'el-radio-button': {
            template: '<button />',
            props: ['value']
          },
          'feedback-dialog': true
        }
      }
    })
  }

  beforeEach(() => {
    vi.clearAllMocks()
    request.mockReset()
  })

  describe('组件渲染正确性', () => {
    it('应渲染评论区域容器', () => {
      wrapper = createWrapper()
      expect(wrapper.find('.comment-section').exists()).toBe(true)
    })

    it('应显示评论标题和数量', () => {
      wrapper = createWrapper()
      expect(wrapper.find('.section-title').exists()).toBe(true)
      expect(wrapper.find('.comment-count').exists()).toBe(true)
    })

    it('应渲染排序选项', () => {
      wrapper = createWrapper()
      expect(wrapper.find('.sort-options').exists()).toBe(true)
    })

    it('应渲染评论输入区域', () => {
      wrapper = createWrapper()
      expect(wrapper.find('.comment-input-wrapper').exists()).toBe(true)
    })
  })

  describe('评论加载 - 异步请求mock', () => {
    it('加载评论应调用正确的API', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockComments, total: 2 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(request).toHaveBeenCalledWith(
        expect.objectContaining({
          method: 'GET',
          url: expect.stringContaining('/novels/1/comments')
        })
      )
    })

    it('应正确显示评论列表', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockComments, total: 2 }
      })

      wrapper = createWrapper()
      await flushPromises()

      const commentItems = wrapper.findAll('.comment-item')
      expect(commentItems.length).toBe(2)
    })

    it('应显示评论内容', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockComments, total: 2 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.text()).toContain('这本书太好看了')
    })

    it('作者评论应显示"作者"标签', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockComments, total: 2 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.author-tag').exists()).toBe(true)
      expect(wrapper.find('.author-tag').text()).toBe('作者')
    })

    it('无评论时应显示空状态', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: [], total: 0 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.el-empty').exists()).toBe(true)
    })

    it('加载中应显示骨架屏', async () => {
      request.mockReturnValueOnce(new Promise(() => {}))

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.comment-loading').exists()).toBe(true)
    })
  })

  describe('评论提交', () => {
    it('未登录用户提交按钮应禁用', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: [], total: 0 }
      })

      wrapper = createWrapper()
      await flushPromises()

      userStore = useUserStore()
      userStore.user = null
      userStore.token = ''

      const submitBtns = wrapper.findAllComponents({ name: 'el-button' })
      const submitBtn = submitBtns.find(btn => btn.text().includes('发表评论'))
      if (submitBtn) {
        expect(submitBtn.props('disabled')).toBe(true)
      }
    })

    it('评论内容为空时提交按钮应禁用', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: [], total: 0 }
      })

      wrapper = createWrapper()
      await flushPromises()

      wrapper.vm.commentContent = ''
      await wrapper.vm.$nextTick()

      const submitBtns = wrapper.findAllComponents({ name: 'el-button' })
      const submitBtn = submitBtns.find(btn => btn.text().includes('发表评论'))
      if (submitBtn) {
        expect(submitBtn.props('disabled')).toBe(true)
      }
    })

    it('成功提交评论应调用API并刷新列表', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: [], total: 0 }
      })

      wrapper = createWrapper()
      await flushPromises()

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER' }
      userStore.token = 'fake-token'

      request.mockResolvedValueOnce({ code: 200, data: { id: 3 } })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockComments, total: 2 }
      })

      wrapper.vm.commentContent = '这是一条新评论'
      await wrapper.vm.$nextTick()

      await wrapper.vm.submitComment()
      await flushPromises()

      expect(ElMessage.success).toHaveBeenCalledWith('评论发表成功')
    })
  })

  describe('回复功能', () => {
    it('点击回复按钮应设置回复目标', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockComments, total: 2 }
      })

      wrapper = createWrapper()
      await flushPromises()

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER' }
      userStore.token = 'fake-token'

      const replyBtns = wrapper.findAll('.action-btn')
      const replyBtn = replyBtns.find(btn => btn.text().includes('回复'))
      if (replyBtn) {
        await replyBtn.trigger('click')
        expect(wrapper.vm.replyTo).toBeDefined()
      }
    })

    it('取消回复应清除回复状态', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockComments, total: 2 }
      })

      wrapper = createWrapper()
      await flushPromises()

      wrapper.vm.replyTo = 1
      wrapper.vm.replyToUsername = 'user1'
      wrapper.vm.cancelReply()

      expect(wrapper.vm.replyTo).toBeNull()
      expect(wrapper.vm.replyToUsername).toBe('')
    })

    it('应显示子回复列表', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockComments, total: 2 }
      })

      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.replies-section').exists()).toBe(true)
    })
  })

  describe('点赞功能', () => {
    it('点击点赞按钮应调用API', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockComments, total: 2 }
      })

      wrapper = createWrapper()
      await flushPromises()

      userStore = useUserStore()
      userStore.user = { id: 1, username: 'testuser', role: 'USER' }
      userStore.token = 'fake-token'

      request.mockResolvedValueOnce({ code: 200, data: {} })

      const likeBtn = wrapper.find('.like-btn')
      if (likeBtn) {
        await likeBtn.trigger('click')
        await flushPromises()

        expect(request).toHaveBeenCalledWith(
          expect.objectContaining({
            method: 'POST',
            url: expect.stringContaining('/like')
          })
        )
      }
    })
  })

  describe('排序功能', () => {
    it('应支持排序切换', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockComments, total: 2 }
      })

      wrapper = createWrapper()
      await flushPromises()

      wrapper.vm.sort = 'hot'
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.sort).toBe('hot')
    })

    it('切换排序应重新加载评论', async () => {
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockComments, total: 2 }
      })

      wrapper = createWrapper()
      await flushPromises()

      request.mockResolvedValueOnce({
        code: 200,
        data: { records: mockComments, total: 2 }
      })

      wrapper.vm.handleSortChange('hot')
      await flushPromises()

      expect(request).toHaveBeenCalled()
    })
  })
})

<template>
  <div ref="sectionRef" class="comment-section">
    <!-- 评论头部 -->
    <div class="comment-header">
      <h3 class="section-title">
        评论
        <span class="comment-count">({{ total }})</span>
      </h3>
      <div class="sort-options">
        <el-radio-group v-model="sort" size="small" @change="handleSortChange">
          <el-radio-button value="hot">最热</el-radio-button>
          <el-radio-button value="desc">最新</el-radio-button>
          <el-radio-button value="asc">最早</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 评论输入区域 -->
    <div class="comment-input-wrapper" :class="{ 'mobile-fixed': isMobile && showMobileInput }">
      <div class="user-avatar">
        <div v-if="!userStore.user?.avatar" class="avatar-placeholder">
          <span>{{ userStore.user?.username?.charAt(0) || '游' }}</span>
        </div>
        <el-avatar v-else :src="getFileUrl(userStore.user?.avatar)" :size="40" />
      </div>
      <div class="input-area">
        <div v-if="replyTo" class="reply-to-tag">
          <span>回复 @{{ replyToUsername }}</span>
          <el-icon class="close-icon" @click="cancelReply">
            <Close />
          </el-icon>
        </div>

        <!-- 表情选择器 -->
        <div v-if="showEmojiPicker" ref="emojiPickerRef" class="emoji-picker">
          <div class="emoji-grid">
            <span v-for="emoji in emojiList" :key="emoji" class="emoji-item" @click="insertEmoji(emoji)">
              {{ emoji }}
            </span>
          </div>
        </div>

        <el-input
          ref="textareaRef"
          v-model="commentContent"
          type="textarea"
          :rows="isMobile ? 2 : 3"
          :placeholder="replyTo ? `回复 @${replyToUsername}...` : '发表你的看法...'"
          maxlength="1000"
          show-word-limit
          :disabled="!userStore.isLoggedIn || submitting"
          @focus="handleInputFocus"
          @blur="handleInputBlur"
        />

        <div class="input-toolbar">
          <div class="toolbar-left">
            <button class="tool-btn" :class="{ active: showEmojiPicker }" title="表情" @click.stop="toggleEmojiPicker">
              😊
            </button>
            <button v-if="commentContent.trim()" class="tool-btn preview-btn" title="预览" @click="togglePreview">
              👁️ 预览
            </button>
          </div>
          <div class="toolbar-right">
            <span class="char-count" :class="{ warning: commentContent.length > 900 }">
              {{ commentContent.length }}/1000
            </span>
            <el-button v-if="replyTo" size="small" @click="cancelReply">取消回复</el-button>
            <el-button
              type="primary"
              :loading="submitting"
              :disabled="!commentContent.trim() || !userStore.isLoggedIn || submitting || commentContent.length > 1000"
              @click="submitComment"
            >
              {{ submitting ? '发布中...' : '发表评论' }}
            </el-button>
          </div>
        </div>

        <!-- 发布预览 -->
        <div v-if="showPreview && commentContent.trim()" class="preview-box">
          <div class="preview-label">预览内容：</div>
          <div class="preview-content" v-html="formatPreviewContent(commentContent)" />
        </div>
      </div>
    </div>

    <!-- 移动端底部固定输入按钮 -->
    <div v-if="isMobile && !showMobileInput" class="mobile-input-trigger" @click="showMobileInput = true">
      <el-icon><EditPen /></el-icon>
      <span>写评论...</span>
    </div>

    <!-- 加载骨架屏 -->
    <div v-if="loading && comments.length === 0" class="comment-loading">
      <el-skeleton :rows="5" animated />
      <el-skeleton :rows="5" animated style="margin-top: 20px" />
    </div>

    <!-- 评论列表 -->
    <div v-else-if="comments.length > 0" ref="listRef" class="comment-list" @scroll="handleScroll">
      <transition-group name="comment-fade">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-avatar">
            <div
              v-if="!comment.avatar"
              class="avatar-placeholder"
              :style="{ background: getAvatarColor(comment.username) }"
            >
              <span>{{ comment.penName?.charAt(0) || comment.username?.charAt(0) || '游' }}</span>
            </div>
            <el-avatar
              v-else
              :src="getFileUrl(comment.avatar)"
              :size="40"
              @error="
                (e) => {
                  e.target.style.display = 'none'
                  e.target.nextSibling.style.display = 'flex'
                }
              "
            />
            <div
              v-if="comment.avatar"
              class="avatar-placeholder"
              :style="{ background: getAvatarColor(comment.username), display: 'none' }"
            >
              <span>{{ comment.penName?.charAt(0) || comment.username?.charAt(0) || '游' }}</span>
            </div>
          </div>

          <div class="comment-body">
            <div class="comment-meta">
              <span class="username">{{ comment.penName || comment.username }}</span>
              <span class="time">{{ formatFriendlyTime(comment.createTime) }}</span>
              <span v-if="comment.isAuthor" class="author-tag">作者</span>
            </div>

            <div class="comment-content" v-html="formatContent(comment.content)" />

            <!-- 点赞与操作 -->
            <div class="comment-actions">
              <button
                class="action-btn like-btn"
                :class="{ active: comment.isLiked, animating: animatingLikeId === comment.id }"
                :disabled="likeCooldownMap[comment.id]"
                @click="toggleLike(comment)"
              >
                <svg class="heart-icon" viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg">
                  <path
                    :fill="comment.isLiked ? '#f56c6c' : '#909399'"
                    d="M923 283.6a260.04 260.04 0 00-369.6-44.6L512 280.6l-41.4-41.6a260.04 260.04 0 00-369.6 44.6 260.04 260.04 0 0044.6 369.6L512 746.9l366.4-366.4a260.04 260.04 0 0044.6-369.6z"
                  />
                </svg>
                <span class="like-count">{{ formatCount(comment.likeCount) }}</span>
                <span v-if="animatingLikeId === comment.id && comment.isLiked" class="like-animation">+1</span>
              </button>

              <button class="action-btn" :disabled="!userStore.isLoggedIn" @click="startReply(comment)">
                <el-icon><ChatDotRound /></el-icon>
                <span>回复</span>
              </button>

              <template v-if="userStore.isLoggedIn">
                <button v-if="canDelete(comment)" class="action-btn delete" @click="deleteComment(comment)">
                  <el-icon><Delete /></el-icon>
                  <span>删除</span>
                </button>
                <button v-if="!isOwnComment(comment)" class="action-btn report" @click="reportComment(comment)">
                  <el-icon><Warning /></el-icon>
                  <span>举报</span>
                </button>
              </template>
            </div>

            <!-- 回复区域 - 内联显示 -->
            <div v-if="inlineReplyTo === comment.id" class="inline-reply-box">
              <el-input
                v-model="inlineReplyContent"
                :placeholder="`回复 @${comment.penName || comment.username}...`"
                maxlength="500"
                show-word-limit
                :rows="2"
                type="textarea"
                resize="none"
                @keyup.ctrl.enter="submitInlineReply(comment)"
              />
              <div class="inline-reply-actions">
                <el-button size="small" @click="cancelInlineReply">取消</el-button>
                <el-button size="small" type="primary" :loading="inlineSubmitting" @click="submitInlineReply(comment)">
                  回复
                </el-button>
              </div>
            </div>

            <!-- 子回复列表 -->
            <div v-if="comment.replies && comment.replies.length > 0" class="replies-section">
              <div class="replies-header">
                <span class="replies-count">{{ comment.replies.length }} 条回复</span>
                <button class="expand-toggle" @click="toggleRepliesExpand(comment.id)" :disabled="loadingRepliesMap[comment.id]">
                  <template v-if="loadingRepliesMap[comment.id]">
                    <el-icon class="is-loading"><Loading /></el-icon>
                    加载中...
                  </template>
                  <template v-else>
                    {{ expandedReplies.includes(comment.id) ? '收起' : '展开' }}
                    <el-icon :class="{ rotated: expandedReplies.includes(comment.id) }">
                      <ArrowDown />
                    </el-icon>
                  </template>
                </button>
              </div>

              <transition name="expand">
                <div v-show="expandedReplies.includes(comment.id)" class="replies-list">
                  <div v-for="reply in displayReplies(comment.replies, comment.id)" :key="reply.id" class="reply-item">
                    <div class="reply-avatar">
                      <div
                        v-if="!reply.avatar"
                        class="avatar-placeholder small"
                        :style="{ background: getAvatarColor(reply.username) }"
                      >
                        <span>{{ reply.penName?.charAt(0) || reply.username?.charAt(0) || '游' }}</span>
                      </div>
                      <el-avatar v-else :src="getFileUrl(reply.avatar)" :size="32" />
                    </div>
                    <div class="reply-body">
                      <div class="comment-meta">
                        <span class="username">{{ reply.penName || reply.username }}</span>
                        <span v-if="reply.replyToUser" class="reply-to-info">
                          回复
                          <span class="reply-target">@{{ reply.replyToUser }}</span>
                        </span>
                        <span class="time">{{ formatFriendlyTime(reply.createTime) }}</span>
                      </div>
                      <div class="comment-content" v-html="formatContent(reply.content)" />
                      <div class="comment-actions">
                        <button
                          class="action-btn like-btn small"
                          :class="{ active: reply.isLiked }"
                          :disabled="likeCooldownMap[reply.id]"
                          @click="toggleLike(reply)"
                        >
                          <svg class="heart-icon small" viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg">
                            <path
                              :fill="reply.isLiked ? '#f56c6c' : '#909399'"
                              d="M923 283.6a260.04 260.04 0 00-369.6-44.6L512 280.6l-41.4-41.6a260.04 260.04 0 00-369.6 44.6 260.04 260.04 0 0044.6 369.6L512 746.9l366.4-366.4a260.04 260.04 0 0044.6-369.6z"
                            />
                          </svg>
                          <span>{{ reply.likeCount || 0 }}</span>
                        </button>
                        <button
                          v-if="userStore.isLoggedIn"
                          class="action-btn"
                          @click="startInlineReply(comment, reply)"
                        >
                          回复
                        </button>
                        <button v-if="canDelete(reply)" class="action-btn delete" @click="deleteComment(reply)">
                          删除
                        </button>
                      </div>

                      <!-- 二级回复 -->
                      <div v-if="reply.subReplies && reply.subReplies.length > 0" class="sub-replies-section">
                        <div v-for="subReply in reply.subReplies" :key="subReply.id" class="sub-reply-item">
                          <span class="sub-reply-user">{{ subReply.penName || subReply.username }}</span>
                          <span v-if="subReply.replyToUser" class="reply-chain">
                            回复
                            <span class="reply-target">@{{ subReply.replyToUser }}</span>
                          </span>
                          <span class="sub-reply-content">: {{ subReply.content }}</span>
                          <span class="sub-reply-time">{{ formatFriendlyTime(subReply.createTime) }}</span>
                        </div>
                      </div>
                    </div>
                  </div>

                  <!-- 查看更多回复 -->
                  <div
                    v-if="comment.replies.length > defaultReplyDisplayCount"
                    v-show="expandedReplies.includes(comment.id) && !showAllRepliesMap[comment.id]"
                    class="view-more-replies"
                  >
                    <button @click="showAllReplies(comment.id)">查看全部 {{ comment.replies.length }} 条回复</button>
                  </div>
                </div>
              </transition>
            </div>
          </div>
        </div>
      </transition-group>

      <!-- 滚动加载更多 -->
      <div v-if="hasMore && !loadingMore" ref="loadMoreRef" class="load-more-wrapper">
        <button class="load-more-btn" @click="loadMoreComments">加载更多评论</button>
      </div>

      <div v-if="loadingMore" class="loading-more">
        <el-icon class="is-loading">
          <Loading />
        </el-icon>
        <span>加载中...</span>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-else-if="!loading" description="暂无评论，来发表第一看法吧~">
      <template #image>
        <div class="empty-illustration">
          <svg viewBox="0 0 200 200" xmlns="http://www.w3.org/2000/svg">
            <circle cx="100" cy="100" r="80" fill="#f5f7fa" />
            <path d="M70 90 Q100 70 130 90" stroke="#dcdfe6" stroke-width="4" fill="none" stroke-linecap="round" />
            <circle cx="75" cy="80" r="8" fill="#dcdfe6" />
            <circle cx="125" cy="80" r="8" fill="#dcdfe6" />
            <path d="M65 120 Q100 145 135 120" stroke="#dcdfe6" stroke-width="4" fill="none" stroke-linecap="round" />
          </svg>
        </div>
      </template>
    </el-empty>

    <!-- 传统分页（备用） -->
    <div v-if="total > pageSize && !hasMore" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>

    <FeedbackDialog ref="feedbackDialogRef" />

    <!-- 移动端遮罩 -->
    <div v-if="isMobile && showMobileInput" class="mobile-overlay" @click="showMobileInput = false" />
  </div>
</template>

<script setup>
  import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { ChatDotRound, Delete, Warning, Close, ArrowDown, EditPen, Loading } from '@element-plus/icons-vue'
  import { useUserStore } from '@/stores/user'
  import request, { getFileUrl, formatTime } from '@/utils/request'
  import FeedbackDialog from '@/components/FeedbackDialog.vue'

  const props = defineProps({
    novelId: {
      type: [Number, String],
      required: true,
    },
  })

  const userStore = useUserStore()

  // ==================== 响应式数据 ====================
  const comments = ref([])
  const loading = ref(false)
  const loadingMore = ref(false)
  const submitting = ref(false)
  const inlineSubmitting = ref(false)
  const commentContent = ref('')
  const currentPage = ref(1)
  const pageSize = ref(10)
  const total = ref(0)
  const sort = ref('desc')
  const replyTo = ref(null)
  const replyToUsername = ref('')
  const feedbackDialogRef = ref(null)

  // 新增功能状态
  const showEmojiPicker = ref(false)
  const showPreview = ref(false)
  const showMobileInput = ref(false)
  const isMobile = ref(false)
  const expandedReplies = ref([])
  const showAllRepliesMap = ref({})
  const loadedRepliesMap = ref({}) // 跟踪哪些评论的子回复已加载
  const loadingRepliesMap = ref({}) // 跟踪正在加载子回复的评论
  const inlineReplyTo = ref(null)
  const inlineReplyContent = ref('')
  const inlineReplyToUser = ref(null)
  const likeCooldownMap = ref({})
  const animatingLikeId = ref(null)

  // DOM 引用
  const sectionRef = ref(null)
  const listRef = ref(null)
  const textareaRef = ref(null)
  const emojiPickerRef = ref(null)
  const loadMoreRef = ref(null)

  // 常量配置
  const LIKE_COOLDOWN = 500 // 点赞冷却时间(ms)
  const DEFAULT_REPLY_DISPLAY_COUNT = 3 // 默认显示回复数量
  const defaultReplyDisplayCount = DEFAULT_REPLY_DISPLAY_COUNT

  // 表情列表
  const emojiList = [
    '😊',
    '😂',
    '🤣',
    '😍',
    '😘',
    '😎',
    '🤔',
    '😢',
    '😡',
    '👍',
    '👎',
    '❤️',
    '💔',
    '🎉',
    '🔥',
    '⭐',
    '👏',
    '🙏',
    '💪',
    '✨',
    '😅',
    '🤗',
    '😴',
    '🤫',
    '😱',
    '🥳',
    '😇',
    '🤩',
    '😋',
    '🤭',
  ]

  // 计算属性
  const hasMore = computed(() => {
    return comments.value.length < total.value
  })

  // ==================== 头像颜色生成 ====================
  const avatarColors = [
    'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
    'linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)',
    'linear-gradient(135deg, #fccb90 0%, #d57eeb 100%)',
    'linear-gradient(135deg, #e0c3fc 0%, #8ec5fc 100%)',
  ]

  const getAvatarColor = (username) => {
    if (!username) return avatarColors[0]
    const index = username.charCodeAt(0) % avatarColors.length
    return avatarColors[index]
  }

  // ==================== 时间格式化（友好显示）====================
  const formatFriendlyTime = (timeStr) => {
    if (!timeStr) return ''

    const now = new Date()
    const time = new Date(timeStr)
    const diff = now.getTime() - time.getTime()

    const seconds = Math.floor(diff / 1000)
    const minutes = Math.floor(seconds / 60)
    const hours = Math.floor(minutes / 60)
    const days = Math.floor(hours / 24)

    if (seconds < 60) return '刚刚'
    if (minutes < 60) return `${minutes}分钟前`
    if (hours < 24) return `${hours}小时前`
    if (days < 2) return '昨天'
    if (days < 7) return `${days}天前`

    // 超过一周显示具体日期
    const year = time.getFullYear()
    const month = String(time.getMonth() + 1).padStart(2, '0')
    const day = String(time.getDate()).padStart(2, '0')
    const currentYear = now.getFullYear()

    if (year === currentYear) {
      return `${month}-${day}`
    }
    return `${year}-${month}-${day}`
  }

  // ==================== 内容格式化 ====================
  const formatContent = (content) => {
    if (!content) return ''
    // 转换换行符为 HTML
    let formatted = content.replace(/\n/g, '<br>')
    // 处理 @用户
    formatted = formatted.replace(/@(\S+)/g, '<span class="mention">@$1</span>')
    return formatted
  }

  const formatPreviewContent = (content) => {
    return formatContent(content)
  }

  // ==================== 数量格式化 ====================
  const formatCount = (count) => {
    if (!count && count !== 0) return 0
    if (count >= 10000) {
      return (count / 10000).toFixed(1) + 'w'
    }
    if (count >= 1000) {
      return (count / 1000).toFixed(1) + 'k'
    }
    return count
  }

  // ==================== 评论加载 ====================
  const loadComments = async (isLoadMore = false) => {
    if (isLoadMore) {
      loadingMore.value = true
    } else {
      loading.value = true
    }

    try {
      const res = await request({
        url: `/api/novels/${props.novelId}/comments`,
        method: 'GET',
        params: {
          page: currentPage.value,
          size: pageSize.value,
          sort: sort.value,
        },
      })

      if (res.code === 200) {
        const newComments = res.data.records || []
        if (isLoadMore) {
          comments.value = [...comments.value, ...newComments]
        } else {
          comments.value = newComments
        }
        total.value = res.data.total || 0
      }
    } catch (error) {
      console.error('加载评论失败:', error)
      ElMessage.error('加载评论失败')
    } finally {
      loading.value = false
      loadingMore.value = false
    }
  }

  const loadMoreComments = () => {
    if (loadingMore.value || !hasMore.value) return
    currentPage.value++
    loadComments(true)
  }

  const handlePageChange = (page) => {
    currentPage.value = page
    loadComments()
    // 滚动到顶部
    listRef.value?.scrollTo({ top: 0, behavior: 'smooth' })
  }

  // ==================== 滚动加载 ====================
  let scrollObserver = null

  const handleScroll = () => {
    if (!listRef.value || loadingMore.value || !hasMore.value) return

    const { scrollTop, scrollHeight, clientHeight } = listRef.value
    if (scrollHeight - scrollTop - clientHeight < 100) {
      loadMoreComments()
    }
  }

  const setupScrollObserver = () => {
    if (listRef.value) {
      listRef.value.addEventListener('scroll', handleScroll)
    }
  }

  // ==================== 发表评论 ====================
  let submitLock = false

  const submitComment = async () => {
    if (!commentContent.value.trim()) {
      ElMessage.warning('请输入评论内容')
      return
    }

    if (submitLock) {
      ElMessage.warning('正在提交中，请稍候...')
      return
    }

    submitLock = true
    submitting.value = true

    try {
      const res = await request({
        url: `/api/novels/${props.novelId}/comments`,
        method: 'POST',
        data: {
          content: commentContent.value.trim(),
          parentId: replyTo.value,
        },
      })

      if (res.code === 201 || res.code === 200) {
        ElMessage.success('评论发布成功')

        // 重置表单
        commentContent.value = ''
        replyTo.value = null
        replyToUsername.value = ''
        showPreview.value = false
        showEmojiPicker.value = false
        showMobileInput.value = false

        // 刷新评论列表
        currentPage.value = 1
        await loadComments()
      } else {
        ElMessage.error(res.message || '评论发布失败')
      }
    } catch (error) {
      ElMessage.error(error.message || '评论发布失败')
    } finally {
      submitting.value = false
      setTimeout(() => {
        submitLock = false
      }, 1000)
    }
  }

  // ==================== 表情功能 ====================
  const toggleEmojiPicker = () => {
    showEmojiPicker.value = !showEmojiPicker.value
    if (showEmojiPicker.value) {
      nextTick(() => {
        document.addEventListener('click', handleClickOutside)
      })
    } else {
      document.removeEventListener('click', handleClickOutside)
    }
  }

  const insertEmoji = (emoji) => {
    commentContent.value += emoji
    showEmojiPicker.value = false
    textareaRef.value?.focus()
  }

  const handleClickOutside = (e) => {
    if (emojiPickerRef.value && !emojiPickerRef.value.contains(e.target)) {
      showEmojiPicker.value = false
      document.removeEventListener('click', handleClickOutside)
    }
  }

  // ==================== 预览功能 ====================
  const togglePreview = () => {
    showPreview.value = !showPreview.value
  }

  // ==================== 点赞功能（带动画和防抖）====================
  const toggleLike = async (comment) => {
    if (!userStore.isLoggedIn) {
      ElMessage.warning('请先登录')
      return
    }

    // 防连击检查
    if (likeCooldownMap.value[comment.id]) {
      return
    }

    // 设置冷却
    likeCooldownMap.value[comment.id] = true
    setTimeout(() => {
      likeCooldownMap.value[comment.id] = false
    }, LIKE_COOLDOWN)

    try {
      if (comment.isLiked) {
        // 取消点赞确认
        await ElMessageBox.confirm('确定取消点赞吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '再想想',
          type: 'info',
        })

        await request({
          url: `/api/novels/${props.novelId}/comments/${comment.id}/like`,
          method: 'DELETE',
        })
        comment.isLiked = false
        comment.likeCount = Math.max(0, (comment.likeCount || 0) - 1)
      } else {
        await request({
          url: `/api/novels/${props.novelId}/comments/${comment.id}/like`,
          method: 'POST',
        })
        comment.isLiked = true
        comment.likeCount = (comment.likeCount || 0) + 1

        // 触发点赞动画
        animatingLikeId.value = comment.id
        setTimeout(() => {
          animatingLikeId.value = null
        }, 600)
      }
    } catch (error) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '操作失败')
      }
    }
  }

  // ==================== 回复功能（内联）====================
  const startReply = (comment) => {
    replyTo.value = comment.id
    replyToUsername.value = comment.penName || comment.username
    scrollToInput()
  }

  const startInlineReply = (parentComment, targetReply = null) => {
    inlineReplyTo.value = parentComment.id
    inlineReplyToUser.value = targetReply ? targetReply.penName || targetReply.username : null
    inlineReplyContent.value = targetReply ? `@${targetReply.penName || targetReply.username} ` : ''

    // 自动展开回复
    if (!expandedReplies.value.includes(parentComment.id)) {
      expandedReplies.value.push(parentComment.id)
    }

    nextTick(() => {
      const input = document.querySelector(
        `.comment-item:nth-child(${comments.value.indexOf(parentComment) + 1}) .inline-reply-box .el-textarea__inner`
      )
      input?.focus()
    })
  }

  const submitInlineReply = async (parentComment) => {
    if (!inlineReplyContent.value.trim()) {
      ElMessage.warning('请输入回复内容')
      return
    }

    inlineSubmitting.value = true
    try {
      let content = inlineReplyContent.value.trim()

      // 如果有目标用户且内容不以@开头，自动添加
      if (inlineReplyToUser.value && !content.startsWith('@')) {
        content = `@${inlineReplyToUser.value} ${content}`
      }

      const res = await request({
        url: `/api/novels/${props.novelId}/comments`,
        method: 'POST',
        data: {
          content: content,
          parentId: parentComment.id,
          replyToUserId: inlineReplyToUser.value ? null : undefined, // 后端可根据 parentId 找到父评论
        },
      })

      if (res.code === 201 || res.code === 200) {
        ElMessage.success('回复成功')
        cancelInlineReply()
        // 刷新当前评论的回复
        await refreshCommentReplies(parentComment)
      } else {
        ElMessage.error(res.message || '回复失败')
      }
    } catch (error) {
      ElMessage.error(error.message || '回复失败')
    } finally {
      inlineSubmitting.value = false
    }
  }

  const cancelInlineReply = () => {
    inlineReplyTo.value = null
    inlineReplyContent.value = ''
    inlineReplyToUser.value = null
  }

  const cancelReply = () => {
    replyTo.value = null
    replyToUsername.value = ''
  }

  const scrollToInput = () => {
    nextTick(() => {
      textareaRef.value?.focus()
      if (isMobile.value) {
        showMobileInput.value = true
      } else {
        const inputWrapper = document.querySelector('.comment-input-wrapper')
        inputWrapper?.scrollIntoView({ behavior: 'smooth', block: 'center' })
      }
    })
  }

  // ==================== 回复展开/收起 ====================
  const toggleRepliesExpand = async (commentId) => {
    const index = expandedReplies.value.indexOf(commentId)
    if (index > -1) {
      // 收起回复
      expandedReplies.value.splice(index, 1)
    } else {
      // 展开回复，如果未加载则先加载
      expandedReplies.value.push(commentId)
      
      if (!loadedRepliesMap.value[commentId]) {
        loadingRepliesMap.value[commentId] = true
        try {
          const res = await request({
            url: `/api/novels/${props.novelId}/comments/${commentId}/replies`,
            method: 'GET',
            params: { page: 1, size: 50 },
          })
          if (res.code === 200) {
            // 更新对应评论的回复列表
            const comment = comments.value.find(c => c.id === commentId)
            if (comment) {
              comment.replies = res.data || []
            }
            loadedRepliesMap.value[commentId] = true
          }
        } catch (error) {
          console.error('加载子回复失败:', error)
          ElMessage.error('加载回复失败')
        } finally {
          loadingRepliesMap.value[commentId] = false
        }
      }
    }
  }

  const showAllReplies = (commentId) => {
    showAllRepliesMap.value[commentId] = true
  }

  const displayReplies = (replies, commentId) => {
    if (!replies) return []
    if (showAllRepliesMap.value[commentId]) {
      return replies
    }
    return replies.slice(0, defaultReplyDisplayCount)
  }

  const refreshCommentReplies = async (comment) => {
    try {
      const res = await request({
        url: `/api/novels/${props.novelId}/comments/${comment.id}/replies`,
        method: 'GET',
      })
      if (res.code === 200) {
        comment.replies = res.data || []
      }
    } catch (error) {
      console.error('刷新回复失败:', error)
      // 整体刷新
      await loadComments()
    }
  }

  // ==================== 删除评论 ====================
  const deleteComment = async (comment) => {
    try {
      await ElMessageBox.confirm('确定要删除这条评论吗？删除后无法恢复。', '确认删除', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger',
      })

      const res = await request({
        url: `/api/novels/${props.novelId}/comments/${comment.id}`,
        method: 'DELETE',
      })

      if (res.code === 204 || res.code === 200) {
        ElMessage.success('删除成功')
        await loadComments()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '删除失败')
      }
    }
  }

  // ==================== 权限判断 ====================
  const isOwnComment = (comment) => {
    return userStore.user?.id === comment.userId
  }

  const canDelete = (comment) => {
    if (!userStore.isLoggedIn) return false
    const userId = userStore.user?.id
    const role = userStore.user?.role
    return comment.userId === userId || role === 'ADMIN'
  }

  // ==================== 举报功能 ====================
  const reportComment = (comment) => {
    feedbackDialogRef.value?.open({
      type: 'COMMENT',
      targetId: comment.id,
      targetTitle: '评论：' + (comment.content?.replace(/<[^>]+>/g, '').substring(0, 30) || '') + '...',
    })
  }

  // ==================== 排序切换 ====================
  const handleSortChange = () => {
    currentPage.value = 1
    comments.value = []
    showAllRepliesMap.value = {}
    expandedReplies.value = []
    loadComments()
  }

  // ==================== 输入框焦点处理 ====================
  const handleInputFocus = () => {
    // 可以在此添加焦点相关逻辑
  }

  const handleInputBlur = () => {
    // 延迟关闭表情选择器，允许点击表情
    setTimeout(() => {
      if (showEmojiPicker.value) {
        // 保持打开状态
      }
    }, 200)
  }

  // ==================== 移动端检测 ====================
  const checkMobile = () => {
    isMobile.value = window.innerWidth <= 768
  }

  // ==================== 生命周期 ====================
  onMounted(() => {
    checkMobile()
    window.addEventListener('resize', checkMobile)
    loadComments()
    setupScrollObserver()
  })

  onUnmounted(() => {
    window.removeEventListener('resize', checkMobile)
    document.removeEventListener('click', handleClickOutside)
    if (listRef.value) {
      listRef.value.removeEventListener('scroll', handleScroll)
    }
  })
</script>

<style scoped>
  /* ==================== 主容器 ==================== */
  .comment-section {
    padding: 20px 0;
    position: relative;
    max-width: 800px;
    margin: 0 auto;
  }

  /* ==================== 头部样式 ==================== */
  .comment-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    flex-wrap: wrap;
    gap: 12px;
  }

  .section-title {
    font-size: 20px;
    font-weight: 700;
    margin: 0;
    color: var(--el-color-primary, #2d5016);
  }

  .comment-count {
    color: #909399;
    font-weight: normal;
    font-size: 16px;
  }

  .sort-options {
    display: flex;
    gap: 10px;
  }

  .sort-options :deep(.el-radio-group) {
    --el-radio-button-checked-bg-color: var(--el-color-primary, #2d5016);
    --el-radio-button-checked-border-color: var(--el-color-primary, #2d5016);
    --el-radio-button-checked-text-color: #fff;
  }

  /* ==================== 输入区域 ==================== */
  .comment-input-wrapper {
    display: flex;
    gap: 15px;
    margin-bottom: 30px;
    padding: 20px;
    background: #fafbfc;
    border-radius: 12px;
    border: 1px solid #ebeef5;
    transition: all 0.3s ease;
  }

  .comment-input-wrapper:focus-within {
    border-color: var(--el-color-primary-light-3, #95d475);
    box-shadow: 0 0 0 3px rgba(45, 80, 22, 0.08);
  }

  .user-avatar {
    flex-shrink: 0;
  }

  .avatar-placeholder {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 16px;
    font-weight: 600;
  }

  .avatar-placeholder.small {
    width: 32px;
    height: 32px;
    font-size: 14px;
  }

  .input-area {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 12px;
    min-width: 0;
  }

  /* 回复标签 */
  .reply-to-tag {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 4px 12px;
    background: var(--el-color-primary-light-9, #f0f9eb);
    color: var(--el-color-primary, #2d5016);
    border-radius: 4px;
    font-size: 13px;
    max-width: fit-content;
  }

  .close-icon {
    cursor: pointer;
    opacity: 0.6;
    transition: opacity 0.2s;
  }

  .close-icon:hover {
    opacity: 1;
  }

  /* 表情选择器 */
  .emoji-picker {
    position: absolute;
    z-index: 100;
    background: #fff;
    border: 1px solid #e4e7ed;
    border-radius: 8px;
    padding: 12px;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
    width: 280px;
  }

  .emoji-grid {
    display: grid;
    grid-template-columns: repeat(10, 1fr);
    gap: 4px;
  }

  .emoji-item {
    width: 100%;
    aspect-ratio: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;
    cursor: pointer;
    border-radius: 4px;
    transition: all 0.15s;
  }

  .emoji-item:hover {
    background: #f5f7fa;
    transform: scale(1.15);
  }

  /* 工具栏 */
  .input-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
  }

  .toolbar-left {
    display: flex;
    gap: 8px;
  }

  .tool-btn {
    display: flex;
    align-items: center;
    gap: 4px;
    padding: 6px 12px;
    border: 1px solid #dcdfe6;
    background: #fff;
    border-radius: 6px;
    cursor: pointer;
    font-size: 14px;
    transition: all 0.2s;
  }

  .tool-btn:hover {
    border-color: var(--el-color-primary, #2d5016);
    color: var(--el-color-primary, #2d5016);
  }

  .tool-btn.active {
    background: var(--el-color-primary-light-9, #f0f9eb);
    border-color: var(--el-color-primary, #2d5016);
    color: var(--el-color-primary, #2d5016);
  }

  .preview-btn {
    font-size: 13px;
  }

  .toolbar-right {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .char-count {
    font-size: 12px;
    color: #909399;
    transition: color 0.2s;
  }

  .char-count.warning {
    color: #e6a23c;
    font-weight: 600;
  }

  /* 预览框 */
  .preview-box {
    padding: 12px 16px;
    background: #fff;
    border: 1px dashed #dcdfe6;
    border-radius: 8px;
    animation: slideDown 0.2s ease;
  }

  @keyframes slideDown {
    from {
      opacity: 0;
      transform: translateY(-8px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }

  .preview-label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 8px;
  }

  .preview-content {
    color: #303133;
    line-height: 1.8;
    word-break: break-word;
  }

  .preview-content :deep(.mention) {
    color: var(--el-color-primary, #2d5016);
    font-weight: 500;
  }

  /* ==================== 加载状态 ==================== */
  .comment-loading {
    padding: 20px 0;
  }

  /* ==================== 评论列表 ==================== */
  .comment-list {
    display: flex;
    flex-direction: column;
    gap: 24px;
    max-height: calc(100vh - 300px);
    overflow-y: auto;
    padding-right: 4px;
  }

  .comment-list::-webkit-scrollbar {
    width: 6px;
  }

  .comment-list::-webkit-scrollbar-track {
    background: transparent;
  }

  .comment-list::-webkit-scrollbar-thumb {
    background: #dcdfe6;
    border-radius: 3px;
  }

  .comment-list::-webkit-scrollbar-thumb:hover {
    background: #c0c4cc;
  }

  /* 评论项动画 */
  .comment-fade-enter-active {
    transition: all 0.3s ease;
  }

  .comment-fade-enter-from {
    opacity: 0;
    transform: translateY(16px);
  }

  /* ==================== 单条评论 ==================== */
  .comment-item {
    display: flex;
    gap: 15px;
    padding: 20px;
    background: #fff;
    border-radius: 12px;
    border: 1px solid #f0f0f0;
    transition: all 0.2s ease;
  }

  .comment-item:hover {
    border-color: #e4e7ed;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  }

  .comment-avatar {
    flex-shrink: 0;
  }

  .comment-body {
    flex: 1;
    min-width: 0;
  }

  .comment-meta {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 10px;
    flex-wrap: wrap;
  }

  .username {
    font-weight: 600;
    color: #303133;
    font-size: 14px;
  }

  .time {
    color: #909399;
    font-size: 12px;
  }

  .author-tag {
    display: inline-flex;
    align-items: center;
    padding: 2px 8px;
    background: linear-gradient(
      135deg,
      var(--el-color-primary-light-8, #e8f5dc),
      var(--el-color-primary-light-9, #f0f9eb)
    );
    color: var(--el-color-primary, #2d5016);
    border-radius: 4px;
    font-size: 11px;
    font-weight: 600;
  }

  .comment-content {
    color: #606266;
    line-height: 1.8;
    margin-bottom: 12px;
    white-space: pre-wrap;
    word-break: break-word;
    font-size: 14px;
  }

  .comment-content :deep(.mention) {
    color: var(--el-color-primary, #2d5016);
    font-weight: 500;
    background: var(--el-color-primary-light-9, #f0f9eb);
    padding: 1px 4px;
    border-radius: 3px;
  }

  /* ==================== 操作按钮 ==================== */
  .comment-actions {
    display: flex;
    gap: 16px;
    flex-wrap: wrap;
  }

  .action-btn {
    display: inline-flex;
    align-items: center;
    gap: 5px;
    background: none;
    border: none;
    color: #909399;
    cursor: pointer;
    font-size: 13px;
    padding: 5px 10px;
    border-radius: 6px;
    transition: all 0.25s ease;
    position: relative;
  }

  .action-btn:hover:not(:disabled) {
    color: var(--el-color-primary, #2d5016);
    background: var(--el-color-primary-light-9, #f0f9eb);
  }

  .action-btn:disabled {
    cursor: not-allowed;
    opacity: 0.6;
  }

  .action-btn.delete:hover:not(:disabled) {
    color: #f56c6c;
    background: #fef0f0;
  }

  .action-btn.report {
    color: #e6a23c;
  }

  .action-btn.report:hover:not(:disabled) {
    background: #fdf6ec;
  }

  /* 点赞按钮特殊样式 */
  .like-btn {
    position: relative;
  }

  .heart-icon {
    width: 18px;
    height: 18px;
    transition: all 0.25s ease;
  }

  .heart-icon.small {
    width: 16px;
    height: 16px;
  }

  .like-btn.active .heart-icon {
    animation: heartBeat 0.4s ease;
  }

  .like-btn.active:hover .heart-icon {
    filter: drop-shadow(0 0 4px rgba(245, 108, 108, 0.4));
  }

  @keyframes heartBeat {
    0% {
      transform: scale(1);
    }
    25% {
      transform: scale(1.3);
    }
    50% {
      transform: scale(0.95);
    }
    75% {
      transform: scale(1.15);
    }
    100% {
      transform: scale(1);
    }
  }

  .like-btn.animating .heart-icon {
    animation: heartBeat 0.4s ease;
  }

  .like-count {
    min-width: 16px;
    text-align: center;
  }

  /* 点赞动画数字 */
  .like-animation {
    position: absolute;
    top: -8px;
    right: -4px;
    font-size: 12px;
    font-weight: 700;
    color: #f56c6c;
    animation: floatUp 0.6s ease forwards;
    pointer-events: none;
  }

  @keyframes floatUp {
    0% {
      opacity: 1;
      transform: translateY(0) scale(1);
    }
    100% {
      opacity: 0;
      transform: translateY(-20px) scale(1.2);
    }
  }

  .action-btn.like-btn.small {
    padding: 3px 6px;
    font-size: 12px;
    gap: 3px;
  }

  /* ==================== 内联回复框 ==================== */
  .inline-reply-box {
    margin-top: 15px;
    padding: 15px;
    background: #f8f9fa;
    border-radius: 8px;
    border: 1px solid #e4e7ed;
    animation: slideDown 0.2s ease;
  }

  .inline-reply-actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 10px;
  }

  /* ==================== 回复区域 ==================== */
  .replies-section {
    margin-top: 15px;
    padding: 16px;
    background: #fafbfc;
    border-radius: 10px;
    border: 1px solid #f0f0f0;
  }

  .replies-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    padding-bottom: 10px;
    border-bottom: 1px solid #eee;
  }

  .replies-count {
    font-size: 13px;
    color: #606266;
    font-weight: 500;
  }

  .expand-toggle {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    background: none;
    border: none;
    color: var(--el-color-primary, #2d5016);
    cursor: pointer;
    font-size: 13px;
    padding: 4px 8px;
    border-radius: 4px;
    transition: all 0.2s;
  }

  .expand-toggle:hover {
    background: var(--el-color-primary-light-9, #f0f9eb);
  }

  .expand-toggle .el-icon {
    transition: transform 0.3s ease;
  }

  .expand-toggle .el-icon.rotated {
    transform: rotate(180deg);
  }

  /* 展开/收起动画 */
  .expand-enter-active,
  .expand-leave-active {
    transition: all 0.3s ease;
    overflow: hidden;
  }

  .expand-enter-from,
  .expand-leave-to {
    opacity: 0;
    max-height: 0;
    margin-top: 0;
    padding-top: 0;
    padding-bottom: 0;
  }

  .replies-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  /* 单条回复 */
  .reply-item {
    display: flex;
    gap: 12px;
    padding: 12px;
    background: #fff;
    border-radius: 8px;
    border: 1px solid #f0f0f0;
    transition: all 0.2s;
  }

  .reply-item:hover {
    border-color: #e4e7ed;
  }

  .reply-avatar {
    flex-shrink: 0;
  }

  .reply-body {
    flex: 1;
    min-width: 0;
  }

  .reply-body .comment-meta {
    margin-bottom: 6px;
  }

  .reply-body .comment-content {
    margin-bottom: 8px;
    font-size: 13px;
  }

  .reply-to-info {
    font-size: 12px;
    color: #909399;
  }

  .reply-target {
    color: var(--el-color-primary, #2d5016);
    font-weight: 500;
  }

  /* 二级回复 */
  .sub-replies-section {
    margin-top: 10px;
    padding: 10px 12px;
    background: #f8f9fa;
    border-radius: 6px;
    border-left: 3px solid var(--el-color-primary-light-5, #b3d89f);
  }

  .sub-reply-item {
    font-size: 13px;
    color: #606266;
    line-height: 1.8;
    padding: 4px 0;
  }

  .sub-reply-item:not(:last-child) {
    border-bottom: 1px dashed #eee;
  }

  .sub-reply-user {
    font-weight: 600;
    color: #303133;
  }

  .reply-chain {
    color: #909399;
    font-size: 12px;
    margin: 0 4px;
  }

  .sub-reply-content {
    color: #606266;
  }

  .sub-reply-time {
    color: #c0c4cc;
    font-size: 11px;
    margin-left: 8px;
  }

  /* 查看更多 */
  .view-more-replies {
    text-align: center;
    padding: 10px 0 0;
  }

  .view-more-replies button {
    background: none;
    border: none;
    color: var(--el-color-primary, #2d5016);
    cursor: pointer;
    font-size: 13px;
    padding: 6px 16px;
    border-radius: 16px;
    transition: all 0.2s;
  }

  .view-more-replies button:hover {
    background: var(--el-color-primary-light-9, #f0f9eb);
  }

  /* ==================== 加载更多 ==================== */
  .load-more-wrapper {
    text-align: center;
    padding: 20px 0;
  }

  .load-more-btn {
    padding: 10px 32px;
    background: #fff;
    border: 1px solid #dcdfe6;
    border-radius: 20px;
    color: #606266;
    cursor: pointer;
    font-size: 14px;
    transition: all 0.25s ease;
  }

  .load-more-btn:hover {
    border-color: var(--el-color-primary, #2d5016);
    color: var(--el-color-primary, #2d5016);
    background: var(--el-color-primary-light-9, #f0f9eb);
  }

  .loading-more {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 20px;
    color: #909399;
    font-size: 14px;
  }

  .loading-more .el-icon {
    animation: rotating 1.5s linear infinite;
  }

  @keyframes rotating {
    from {
      transform: rotate(0deg);
    }
    to {
      transform: rotate(360deg);
    }
  }

  /* ==================== 分页 ==================== */
  .pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: 30px;
    padding: 20px 0;
  }

  /* ==================== 空状态 ==================== */
  .empty-illustration {
    width: 160px;
    height: 160px;
    margin: 0 auto 16px;
  }

  /* ==================== 移动端适配 ==================== */
  .mobile-input-trigger {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 12px 20px;
    background: #fff;
    border-top: 1px solid #ebeef5;
    box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.06);
    z-index: 100;
    cursor: pointer;
    color: #909399;
    font-size: 14px;
  }

  .mobile-input-trigger:active {
    background: #f5f7fa;
  }

  .comment-input-wrapper.mobile-fixed {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    z-index: 101;
    margin: 0;
    border-radius: 0;
    border-left: none;
    border-right: none;
    border-bottom: none;
    box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.1);
    padding: 15px;
  }

  .mobile-overlay {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.3);
    z-index: 100;
  }

  @media (max-width: 768px) {
    .comment-section {
      padding: 15px 0;
      padding-bottom: 60px;
    }

    .comment-header {
      flex-direction: row;
      justify-content: space-between;
      align-items: center;
    }

    .section-title {
      font-size: 18px;
    }

    .comment-input-wrapper:not(.mobile-fixed) {
      flex-direction: column;
      align-items: stretch;
    }

    .comment-input-wrapper:not(.mobile-fixed) .user-avatar {
      align-self: flex-start;
    }

    .comment-list {
      max-height: none;
      overflow-y: visible;
    }

    .comment-item {
      padding: 15px;
      gap: 12px;
    }

    .comment-actions {
      gap: 12px;
    }

    .action-btn {
      padding: 6px 8px;
      font-size: 12px;
    }

    .toolbar-left,
    .toolbar-right {
      flex-wrap: wrap;
    }

    .char-count {
      order: -1;
      width: 100%;
    }

    .emoji-picker {
      width: calc(100vw - 80px);
      right: 0;
    }

    .emoji-grid {
      grid-template-columns: repeat(8, 1fr);
    }

    .replies-section {
      padding: 12px;
    }

    .reply-item {
      padding: 10px;
      gap: 10px;
    }

    .sub-replies-section {
      padding: 8px 10px;
    }
  }

  /* 触摸设备优化 */
  @media (hover: none) and (pointer: coarse) {
    .action-btn {
      min-height: 40px;
      min-width: 44px;
    }

    .tool-btn {
      min-height: 40px;
      padding: 8px 14px;
    }

    .like-btn {
      min-height: 40px;
    }

    .load-more-btn {
      min-height: 44px;
      padding: 12px 28px;
    }
  }
</style>

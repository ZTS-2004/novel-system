<template>
  <div v-if="visible" :class="['ai-assistant', { 'is-dark': isDark, 'is-expanded': isExpanded }]">
    <!-- 聊天头部 -->
    <div class="chat-header" @click="toggleExpand">
      <div class="header-info">
        <div class="chat-avatar">
          <el-icon><MagicStick /></el-icon>
        </div>
        <div class="header-text">
          <span class="chat-title">智能小助手</span>
          <span v-if="isExpanded" class="chat-status">{{ statusText }}</span>
        </div>
      </div>
      <div class="header-actions">
        <el-button circle size="small" @click.stop="toggleTheme">
          <el-icon>
            <Moon v-if="!isDark" />
            <Sunny v-else />
          </el-icon>
        </el-button>
        <el-button circle size="small" @click.stop="toggleExpand">
          <el-icon>
            <Top v-if="isExpanded" />
            <Bottom v-else />
          </el-icon>
        </el-button>
        <el-button circle size="small" @click.stop="closeChat">
          <el-icon><Close /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 聊天主体 -->
    <div v-show="isExpanded" class="chat-body">
      <!-- 标签栏 -->
      <div class="tab-bar">
        <div :class="['tab-item', { active: activeTab === 'chat' }]" @click="activeTab = 'chat'">
          <el-icon><ChatDotRound /></el-icon>
          <span>AI对话</span>
        </div>
        <div v-if="isAdmin" :class="['tab-item', { active: activeTab === 'stats' }]" @click="switchToStats">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据分析</span>
        </div>
      </div>

      <!-- 消息列表区域 -->
      <div v-if="activeTab === 'chat'" ref="messagesContainer" class="messages-container">
        <!-- 消息列表 -->
        <div v-for="(msg, index) in messages" :key="msg.id || index" :class="['message-item', `message-${msg.role}`]">
          <!-- AI头像 -->
          <div v-if="msg.role !== 'user'" class="message-avatar ai-avatar">
            <el-icon><Service /></el-icon>
          </div>

          <!-- 用户头像 -->
          <div v-else class="message-avatar user-avatar">
            <el-icon><User /></el-icon>
          </div>

          <!-- 消息内容 -->
          <div class="message-content">
            <!-- 消息气泡 -->
            <div
              :class="['message-bubble', `bubble-${msg.role}`, { 'typing-effect': msg.isTyping }]"
              v-html="formatMessage(msg.displayContent || msg.content)"
            />

            <!-- 消息操作栏 -->
            <div class="message-actions">
              <span class="message-time">{{ formatTime(msg.createdAt) }}</span>
              <el-tooltip content="复制消息" placement="top" :show-after="500">
                <el-button link size="small" class="copy-btn" @click.stop="copyMessage(msg.content)">
                  <el-icon><CopyDocument /></el-icon>
                </el-button>
              </el-tooltip>
              <!-- 错误消息的重试按钮 -->
              <el-tooltip v-if="msg.isError" content="重新发送" placement="top" :show-after="500">
                <el-button link type="danger" size="small" class="retry-btn" @click.stop="retryMessage(index)">
                  <el-icon><RefreshRight /></el-icon>
                </el-button>
              </el-tooltip>
            </div>
          </div>
        </div>

        <!-- AI正在输入指示器 -->
        <div v-if="isTyping && !currentTypingMessageId" class="typing-indicator">
          <div class="avatar-placeholder">
            <el-icon><Service /></el-icon>
          </div>
          <div class="typing-dots">
            <span />
            <span />
            <span />
          </div>
        </div>

        <!-- 空状态展示 -->
        <div v-if="messages.length === 0 && !isTyping" class="empty-chat">
          <div class="empty-animation">
            <div class="empty-icon-wrapper">
              <el-icon class="empty-icon">
                <MagicStick />
              </el-icon>
            </div>
          </div>
          <p class="empty-title">您好！我是智能小助手</p>
          <p class="empty-hint">我可以帮您：</p>
          <ul class="empty-list">
            <li>回答网站使用问题</li>
            <li>分析网站运营数据</li>
            <li>提供小说推荐建议</li>
            <li>解答各类疑问</li>
          </ul>

          <!-- 快捷问题建议按钮 -->
          <div class="quick-suggestions">
            <div class="suggestions-title">快捷提问：</div>
            <div class="suggestion-buttons">
              <el-button
                v-for="(item, idx) in quickSuggestions"
                :key="idx"
                size="small"
                round
                class="quick-suggestion-btn"
                @click="sendQuickSuggestion(item)"
              >
                <el-icon class="btn-icon">
                  <component :is="item.icon" />
                </el-icon>
                {{ item.label }}
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 数据统计区域 -->
      <div v-if="activeTab === 'stats'" class="stats-container">
        <div v-if="statsLoading" class="stats-loading">
          <el-icon class="is-loading loading-icon">
            <Loading />
          </el-icon>
          <span>加载数据中...</span>
        </div>
        <div v-else-if="statsData" class="stats-content">
          <div class="stats-header">
            <h3>📊 网站数据总览</h3>
            <el-button size="small" :loading="statsLoading" @click="loadStats">
              <el-icon><Refresh /></el-icon>
            </el-button>
          </div>

          <div class="stats-cards">
            <div class="stat-card">
              <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-label">用户总数</span>
                <span class="stat-value">{{ statsData.totalUsers || 0 }}</span>
              </div>
            </div>

            <div class="stat-card">
              <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
                <el-icon><Notebook /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-label">小说总数</span>
                <span class="stat-value">{{ statsData.totalNovels || 0 }}</span>
              </div>
            </div>

            <div class="stat-card">
              <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
                <el-icon><Reading /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-label">在线小说</span>
                <span class="stat-value">{{ statsData.onlineNovels || 0 }}</span>
              </div>
            </div>

            <div class="stat-card">
              <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
                <el-icon><Coin /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-label">消费总额</span>
                <span class="stat-value">{{ statsData.totalPurchase || 0 }}</span>
              </div>
            </div>
          </div>

          <div class="stats-charts">
            <div class="chart-section">
              <h4>📈 今日数据</h4>
              <div class="chart-info">
                <div class="chart-item">
                  <span class="chart-label">今日新增用户</span>
                  <span class="chart-value">{{ statsData.todayNewUsers || 0 }}</span>
                </div>
                <div class="chart-item">
                  <span class="chart-label">今日充值</span>
                  <span class="chart-value">{{ statsData.todayRecharge || 0 }} 书币</span>
                </div>
              </div>
            </div>

            <div class="chart-section">
              <h4>📋 待处理事项</h4>
              <div class="pending-items">
                <div class="pending-item">
                  <span>待审核小说</span>
                  <el-tag type="warning" size="small">
                    {{ statsData.pendingNovels || 0 }}
                  </el-tag>
                </div>
                <div class="pending-item">
                  <span>待审核章节</span>
                  <el-tag type="warning" size="small">
                    {{ statsData.pendingChapterCount || 0 }}
                  </el-tag>
                </div>
                <div class="pending-item">
                  <span>待处理反馈</span>
                  <el-tag type="danger" size="small">
                    {{ statsData.pendingFeedbacksCount || 0 }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>

          <div class="stats-actions">
            <el-button type="primary" @click="askAboutStats">
              <el-icon><ChatDotRound /></el-icon>
              询问AI分析
            </el-button>
          </div>
        </div>
        <div v-else class="stats-empty">
          <el-icon><Warning /></el-icon>
          <p>暂无数据权限</p>
        </div>
      </div>

      <!-- 输入区域 -->
      <div v-if="activeTab === 'chat'" class="chat-input">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="2"
          placeholder="输入您的问题...（支持 Ctrl+Enter 发送）"
          :disabled="isTyping"
          resize="none"
          @keydown.enter.ctrl="sendMessage"
        />
        <div class="input-actions">
          <span v-if="isTyping" class="typing-hint">
            <el-icon class="is-loading"><Loading /></el-icon>
            正在思考...
          </span>
          <el-button type="primary" size="small" :disabled="!canSend" :loading="isTyping" @click="sendMessage">
            发送
          </el-button>
        </div>
      </div>
    </div>
  </div>

  <!-- 浮动触发按钮 -->
  <div v-if="!visible" class="chat-toggle" @click="visible = true">
    <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
      <el-icon><MagicStick /></el-icon>
    </el-badge>
  </div>
</template>

<script setup>
  import { ref, computed, watch, nextTick, onMounted, onUnmounted } from 'vue'
  import { useUserStore } from '@/stores/user'
  import { request, API } from '@/utils/request'
  import { ElMessage } from 'element-plus'
  // Element Plus 图标组件
  import {
    MagicStick,
    ChatDotRound,
    DataAnalysis,
    Service,
    User,
    Notebook,
    Reading,
    Coin,
    Refresh,
    Loading,
    Warning,
    CopyDocument,
    RefreshRight,
    Star,
    Wallet,
    EditPen,
    QuestionFilled,
    Moon,
    Sunny,
    Top,
    Bottom,
    Close,
  } from '@element-plus/icons-vue'

  const userStore = useUserStore()
  const isAdmin = computed(() => userStore.user?.role === 'ADMIN')

  /* ==================== 响应式数据 ==================== */
  const visible = ref(false)
  const isExpanded = ref(false)
  const isDark = ref(false)
  const inputMessage = ref('')
  const messages = ref([])
  const isTyping = ref(false)
  const unreadCount = ref(0)
  const activeTab = ref('chat')
  const messagesContainer = ref(null)
  const isSending = ref(false)

  // 打字机效果相关
  let messageIdCounter = 0
  const currentTypingMessageId = ref(null) // 当前正在打字的消息ID
  let typingTimer = null // 打字机定时器
  let typingIndex = 0 // 当前打字位置
  let typingContent = '' // 完整内容
  let currentTypingMsgRef = null // 当前打字的消息对象引用

  // 统计数据相关
  const statsLoading = ref(false)
  const statsData = ref(null)

  /* ==================== 快捷问题建议配置 ==================== */
  const quickSuggestions = [
    { label: '推荐小说', icon: 'Star', question: '推荐几本热门好看的小说' },
    { label: '充值说明', icon: 'Wallet', question: '如何充值书币？有哪些方式？' },
    { label: '作者申请', icon: 'EditPen', question: '如何申请成为作者？需要什么条件？' },
    { label: '常见问题', icon: 'QuestionFilled', question: '网站常见问题和使用指南' },
  ]

  /* ==================== 计算属性 ==================== */
  const statusText = computed(() => {
    if (isTyping.value) return '正在回复...'
    return '在线'
  })

  const canSend = computed(() => {
    return inputMessage.value.trim() && !isTyping.value && !isSending.value
  })

  /* ==================== 监听器 ==================== */
  watch(isExpanded, (newVal) => {
    if (newVal) {
      unreadCount.value = 0
    }
  })

  watch(activeTab, (newVal) => {
    if (newVal === 'chat') {
      unreadCount.value = 0
    }
  })

  const isDarkMode = computed(() => {
    return document.body.classList.contains('dark-mode')
  })

  onMounted(() => {
    isDark.value = isDarkMode.value
  })

  onUnmounted(() => {
    // 组件卸载时清除打字机定时器
    clearTypingTimer()
  })

  /* ==================== 工具函数 ==================== */
  /**
   * 生成唯一消息ID
   */
  const generateMessageId = () => {
    return `msg_${Date.now()}_${++messageIdCounter}`
  }

  /**
   * 格式化消息内容（支持换行、加粗、代码）
   */
  const formatMessage = (content) => {
    if (!content) return ''
    return content
      .replace(/\n/g, '<br>')
      .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
      .replace(/`([^`]+)`/g, '<code>$1</code>')
  }

  /**
   * 格式化时间显示
   */
  const formatTime = (time) => {
    if (!time) return ''
    const date = new Date(time)
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    return `${hours}:${minutes}`
  }

  /**
   * 滚动到消息底部
   */
  const scrollToBottom = () => {
    nextTick(() => {
      if (messagesContainer.value) {
        messagesContainer.value.scrollTo({
          top: messagesContainer.value.scrollHeight,
          behavior: 'smooth',
        })
      }
    })
  }

  /* ==================== 核心功能方法 ==================== */

  /**
   * 发送消息 - 主入口
   */
  const sendMessage = async () => {
    if (!canSend.value) return

    // 清除之前的打字机效果
    clearTypingTimer()

    const message = inputMessage.value.trim()
    inputMessage.value = ''
    isSending.value = true

    // 添加用户消息
    const userMsgId = generateMessageId()
    messages.value.push({
      id: userMsgId,
      role: 'user',
      content: message,
      displayContent: message,
      createdAt: new Date().toISOString(),
      isError: false,
    })
    scrollToBottom()

    // 开始等待AI响应
    isTyping.value = true

    try {
      const res = await request({
        method: 'POST',
        url: '/api/ai/chat',
        data: {
          message: message,
        },
        timeout: 30000, // 30秒超时
      })

      if (res.code === 200) {
        let content = res.data.answer || '抱歉，暂时无法回答这个问题。'

        // 处理推荐小说数据
        if (res.data.novels && res.data.novels.length > 0) {
          content += '\n\n📚 为您推荐：\n'
          res.data.novels.forEach((novel, index) => {
            content += `${index + 1}. 《${novel.title}》- ${novel.authorName} (阅读: ${novel.readCount})\n`
            content += `   ${novel.intro || '暂无简介'}\n\n`
          })
        }

        // 创建AI消息并启动打字机效果
        startTypingEffect(content)
      } else {
        // 业务错误
        startTypingEffect(res.message || '服务异常，请稍后再试。', true)
      }
    } catch (error) {
      console.error('请求失败:', error)
      // 网络错误或超时
      const errorMsg = error.message?.includes('timeout') ? '请求超时，请稍后重试' : '网络错误，请检查连接后重试'
      startTypingEffect(errorMsg, true)
    } finally {
      isSending.value = false
      // 注意：isTyping在打字机效果结束后才会设为false
    }
  }

  /**
   * 启动打字机效果 - 逐字显示AI回复
   * @param {string} content - 要显示的完整内容
   * @param {boolean} isError - 是否是错误消息
   */
  const startTypingEffect = (content, isError = false) => {
    // 创建空消息占位
    const msgId = generateMessageId()
    const msgObj = {
      id: msgId,
      role: 'assistant',
      content: content,
      displayContent: '', // 用于打字机效果的显示内容
      createdAt: new Date().toISOString(),
      isTyping: true,
      isError: isError,
    }

    messages.value.push(msgObj)
    currentTypingMessageId.value = msgId
    currentTypingMsgRef = msgObj
    typingContent = content
    typingIndex = 0

    scrollToBottom()

    // 启动打字机定时器（每30ms显示一个字符）
    typingTimer = setInterval(() => {
      if (typingIndex < typingContent.length) {
        // 每次增加1-3个字符，模拟自然打字速度
        const step = Math.random() > 0.8 ? 3 : Math.random() > 0.5 ? 2 : 1
        typingIndex = Math.min(typingIndex + step, typingContent.length)
        currentTypingMsgRef.displayContent = typingContent.substring(0, typingIndex)
        scrollToBottom()
      } else {
        // 打字完成
        finishTypingEffect()
      }
    }, 30) // 30ms间隔，可根据需要调整速度
  }

  /**
   * 结束打字机效果
   */
  const finishTypingEffect = () => {
    clearTypingTimer()

    if (currentTypingMsgRef) {
      currentTypingMsgRef.displayContent = currentTypingMsgRef.content
      currentTypingMsgRef.isTyping = false
    }

    currentTypingMessageId.value = null
    isTyping.value = false
    currentTypingMsgRef = null
    scrollToBottom()
  }

  /**
   * 清除打字机定时器
   */
  const clearTypingTimer = () => {
    if (typingTimer) {
      clearInterval(typingTimer)
      typingTimer = null
    }
  }

  /**
   * 发送快捷建议问题
   */
  const sendQuickSuggestion = (item) => {
    inputMessage.value = item.question
    sendMessage()
  }

  /**
   * 发送旧版建议（兼容）
   */
  const sendSuggestion = (suggestion) => {
    inputMessage.value = suggestion
    sendMessage()
  }

  /**
   * 复制消息内容
   */
  const copyMessage = async (content) => {
    try {
      // 去除HTML标签，只复制纯文本
      const textContent = content.replace(/<br>/g, '\n').replace(/<[^>]*>/g, '')
      await navigator.clipboard.writeText(textContent)
      ElMessage.success('已复制到剪贴板')
    } catch (error) {
      // 兼容旧浏览器
      const textarea = document.createElement('textarea')
      textarea.value = content.replace(/<br>/g, '\n').replace(/<[^>]*>/g, '')
      textarea.style.position = 'fixed'
      textarea.style.opacity = '0'
      document.body.appendChild(textarea)
      textarea.select()
      try {
        document.execCommand('copy')
        ElMessage.success('已复制到剪贴板')
      } catch (e) {
        ElMessage.error('复制失败，请手动选择复制')
      }
      document.body.removeChild(textarea)
    }
  }

  /**
   * 重试发送失败的消息
   */
  const retryMessage = (index) => {
    if (index < 0 || index >= messages.value.length) return

    const failedMsg = messages.value[index]
    if (!failedMsg || failedMsg.role !== 'assistant' || !failedMsg.isError) return

    // 找到对应的用户消息
    let userMsgIndex = index - 1
    while (userMsgIndex >= 0 && messages.value[userMsgIndex].role !== 'user') {
      userMsgIndex--
    }

    if (userMsgIndex >= 0) {
      const userMsg = messages.value[userMsgIndex]
      // 移除错误消息
      messages.value.splice(index, 1)
      // 重新发送用户消息
      inputMessage.value = userMsg.content
      sendMessage()
    }
  }

  /* ==================== 数据统计相关方法 ==================== */

  /**
   * 切换到统计页面
   */
  const switchToStats = async () => {
    if (!isAdmin.value) return
    activeTab.value = 'stats'
    await loadStats()
  }

  /**
   * 加载统计数据
   */
  const loadStats = async () => {
    statsLoading.value = true
    try {
      const res = await request({
        method: 'GET',
        url: '/admin/stats',
      })
      if (res.code === 200) {
        statsData.value = res.data
      } else {
        statsData.value = null
        ElMessage.warning('暂无数据权限')
      }
    } catch (error) {
      statsData.value = null
      console.error('加载统计数据失败:', error)
      ElMessage.error('加载统计数据失败')
    } finally {
      statsLoading.value = false
    }
  }

  /**
   * 询问AI关于统计数据的问题
   */
  const askAboutStats = () => {
    if (!statsData.value) {
      ElMessage.warning('请先加载数据')
      return
    }

    const data = statsData.value
    const question = `请分析以下网站数据：用户${data.totalUsers || 0}人，小说${data.totalNovels || 0}本（在线${data.onlineNovels || 0}本），今日新增用户${data.todayNewUsers || 0}人，待审核小说${data.pendingNovels || 0}本，待审核章节${data.pendingChaptersCount || 0}章，待处理反馈${data.pendingFeedbacksCount || 0}条。给出一段简短的数据分析。`

    inputMessage.value = question
    activeTab.value = 'chat'
    sendMessage()
  }

  /* ==================== UI控制方法 ==================== */

  /**
   * 关闭聊天窗口
   */
  const closeChat = () => {
    visible.value = false
  }

  /**
   * 切换展开/收起状态
   */
  const toggleExpand = () => {
    isExpanded.value = !isExpanded.value
  }

  /**
   * 切换深色/浅色主题
   */
  const toggleTheme = () => {
    isDark.value = !isDark.value
    document.body.classList.toggle('dark-mode', isDark.value)
    localStorage.setItem('dark-mode', isDark.value)
  }
</script>

<style scoped>
  /* ==================== 全局容器样式 ==================== */
  .ai-assistant {
    position: fixed;
    bottom: 20px;
    right: 20px;
    width: 380px;
    max-width: calc(100vw - 40px);
    background: var(--color-bg-primary, #faf6f0);
    border-radius: var(--radius-xl, 16px);
    box-shadow: var(--shadow-xl, 0 12px 40px rgba(27, 42, 31, 0.15));
    z-index: 9999;
    overflow: hidden;
    transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  }

  .ai-assistant:hover {
    box-shadow: var(--shadow-xl, 0 16px 48px rgba(27, 42, 31, 0.2));
  }

  /* 深色主题变量覆盖 */
  .ai-assistant.is-dark {
    --color-bg-primary: #1a1a2e;
    --color-bg-secondary: #16213e;
    --color-bg-tertiary: #0f3460;
    --color-text-primary: #eaeaea;
    --color-text-secondary: #b0b0b0;
    --color-border: #2a2a4a;
    --color-border-light: #252545;
  }

  /* ==================== 头部样式 ==================== */
  .chat-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 14px 18px;
    background: linear-gradient(135deg, #1b4332 0%, #2d5a47 50%, #3d7a5f 100%);
    color: #faf6f0;
    cursor: pointer;
    position: relative;
    overflow: hidden;
  }

  .chat-header::before {
    content: '';
    position: absolute;
    top: -50%;
    right: -50%;
    width: 200%;
    height: 200%;
    background: radial-gradient(circle, rgba(255, 255, 255, 0.08) 0%, transparent 60%);
    animation: headerShine 6s ease-in-out infinite;
  }

  @keyframes headerShine {
    0%,
    100% {
      transform: translate(0, 0);
    }
    50% {
      transform: translate(-10%, 10%);
    }
  }

  .header-info {
    display: flex;
    align-items: center;
    gap: 12px;
    z-index: 1;
  }

  .chat-avatar {
    width: 44px;
    height: 44px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.2);
    backdrop-filter: blur(10px);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;
    border: 2px solid rgba(255, 255, 255, 0.3);
    transition: transform 0.3s ease;
  }

  .chat-header:hover .chat-avatar {
    transform: scale(1.05) rotate(5deg);
  }

  .header-text {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .chat-title {
    font-size: 16px;
    font-weight: 600;
    letter-spacing: 0.5px;
  }

  .chat-status {
    font-size: 12px;
    opacity: 0.85;
    display: flex;
    align-items: center;
    gap: 6px;
  }

  .chat-status::before {
    content: '';
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: #4ade80;
    animation: pulse 2s ease-in-out infinite;
  }

  @keyframes pulse {
    0%,
    100% {
      opacity: 1;
      transform: scale(1);
    }
    50% {
      opacity: 0.5;
      transform: scale(1.2);
    }
  }

  .header-actions {
    display: flex;
    gap: 8px;
    z-index: 1;
  }

  .header-actions .el-button {
    background: rgba(255, 255, 255, 0.15);
    border: 1px solid rgba(255, 255, 255, 0.2);
    color: #faf6f0;
    backdrop-filter: blur(10px);
    transition: all 0.25s ease;
  }

  .header-actions .el-button:hover {
    background: rgba(255, 255, 255, 0.28);
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }

  /* ==================== 主体区域 ==================== */
  .chat-body {
    display: flex;
    flex-direction: column;
    height: 520px;
    max-height: 70vh;
    background: var(--color-bg-primary, #faf6f0);
  }

  /* ==================== 标签栏样式 ==================== */
  .tab-bar {
    display: flex;
    border-bottom: 1px solid var(--color-border-light, #e8e4dc);
    background: var(--color-bg-secondary, #fff);
    padding: 0 8px;
  }

  .tab-item {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    padding: 12px 8px;
    cursor: pointer;
    font-size: 13px;
    font-weight: 500;
    color: var(--color-text-secondary, #888);
    transition: all 0.25s ease;
    position: relative;
    letter-spacing: 0.3px;
  }

  .tab-item::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 50%;
    width: 0;
    height: 3px;
    background: linear-gradient(90deg, #1b4332, #2d5a47);
    border-radius: 3px 3px 0 0;
    transition: all 0.3s ease;
    transform: translateX(-50%);
  }

  .tab-item:hover {
    color: var(--color-text-primary, #333);
    background: rgba(27, 67, 50, 0.04);
  }

  .tab-item.active {
    color: #1b4332;
    font-weight: 600;
  }

  .tab-item.active::after {
    width: 60%;
  }

  /* ==================== 消息容器 ==================== */
  .messages-container {
    flex: 1;
    overflow-y: auto;
    padding: 20px 16px;
    display: flex;
    flex-direction: column;
    gap: 16px;
    scroll-behavior: smooth;
  }

  .messages-container::-webkit-scrollbar {
    width: 6px;
  }

  .messages-container::-webkit-scrollbar-track {
    background: transparent;
  }

  .messages-container::-webkit-scrollbar-thumb {
    background: rgba(27, 67, 50, 0.2);
    border-radius: 3px;
  }

  .messages-container::-webkit-scrollbar-thumb:hover {
    background: rgba(27, 67, 50, 0.35);
  }

  /* ==================== 消息项样式 ==================== */
  .message-item {
    display: flex;
    gap: 10px;
    max-width: 88%;
    animation: messageSlideIn 0.35s cubic-bezier(0.34, 1.56, 0.64, 1);
  }

  @keyframes messageSlideIn {
    from {
      opacity: 0;
      transform: translateY(12px) scale(0.95);
    }
    to {
      opacity: 1;
      transform: translateY(0) scale(1);
    }
  }

  /* 用户消息靠右 */
  .message-user {
    margin-left: auto;
    flex-direction: row-reverse;
  }

  /* AI消息靠左 */
  .message-assistant {
    margin-right: auto;
  }

  /* ==================== 头像样式 ==================== */
  .message-avatar {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 17px;
    flex-shrink: 0;
    transition: transform 0.25s ease;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }

  .message-avatar:hover {
    transform: scale(1.08);
  }

  /* AI头像 - 竹绿色渐变 */
  .ai-avatar {
    background: linear-gradient(135deg, #a8b892 0%, #8fa376 100%);
    color: #fff;
  }

  /* 用户头像 - 墨绿色 */
  .user-avatar {
    background: linear-gradient(135deg, #1b4332 0%, #2d5a47 100%);
    color: #fff;
  }

  /* ==================== 消息内容区 ==================== */
  .message-content {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0; /* 防止flex子项溢出 */
  }

  .message-user .message-content {
    align-items: flex-end;
  }

  /* ==================== 消息气泡样式（核心优化） ==================== */
  .message-bubble {
    padding: 12px 16px;
    border-radius: 18px;
    font-size: 14px;
    line-height: 1.65;
    word-break: break-word;
    position: relative;
    transition: all 0.25s ease;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  }

  /* 用户消息气泡 - 右侧墨绿色 */
  .bubble-user {
    background: linear-gradient(135deg, #1b4332 0%, #2d5a47 100%);
    color: #faf6f0;
    border-bottom-right-radius: 6px;
    border-top-right-radius: 18px;
    border-top-left-radius: 18px;
    border-bottom-left-radius: 18px;
  }

  .bubble-user:hover {
    box-shadow: 0 4px 20px rgba(27, 67, 50, 0.25);
    transform: translateY(-1px);
  }

  /* AI消息气泡 - 左侧浅色卡片风格 */
  .bubble-assistant {
    background: linear-gradient(135deg, #ffffff 0%, #f8f6f3 100%);
    color: var(--color-text-primary, #2c2c2c);
    border-bottom-left-radius: 6px;
    border-top-right-radius: 18px;
    border-top-left-radius: 18px;
    border-bottom-right-radius: 18px;
    border: 1px solid rgba(27, 67, 50, 0.08);
  }

  .bubble-assistant:hover {
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
    border-color: rgba(27, 67, 50, 0.15);
  }

  /* 错误消息气泡 */
  .bubble-assistant[data-error='true'] {
    background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
    border-color: rgba(239, 68, 68, 0.2);
    color: #dc2626;
  }

  /* 打字机效果光标 */
  .typing-effect::after {
    content: '|';
    animation: cursorBlink 0.8s infinite;
    color: #1b4332;
    font-weight: bold;
    margin-left: 2px;
  }

  @keyframes cursorBlink {
    0%,
    100% {
      opacity: 1;
    }
    50% {
      opacity: 0;
    }
  }

  /* 气泡内文本样式优化 */
  .message-bubble :deep(strong) {
    color: inherit;
    font-weight: 600;
  }

  .message-bubble :deep(code) {
    background: rgba(27, 67, 50, 0.08);
    padding: 2px 6px;
    border-radius: 4px;
    font-family: 'Consolas', 'Monaco', monospace;
    font-size: 13px;
    color: #1b4332;
  }

  .bubble-user :deep(code) {
    background: rgba(255, 255, 255, 0.2);
    color: #faf6f0;
  }

  /* ==================== 消息操作栏（时间、复制、重试） ==================== */
  .message-actions {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 0 4px;
    opacity: 0;
    transition: opacity 0.2s ease;
  }

  .message-item:hover .message-actions {
    opacity: 1;
  }

  .message-time {
    font-size: 11px;
    color: var(--color-text-muted, #aaa);
    white-space: nowrap;
  }

  .copy-btn,
  .retry-btn {
    padding: 2px 4px !important;
    font-size: 13px !important;
    color: var(--color-text-muted, #999) !important;
    transition: all 0.2s ease;
  }

  .copy-btn:hover {
    color: #1b4332 !important;
    transform: scale(1.1);
  }

  .retry-btn:hover {
    color: #ef4444 !important;
    transform: scale(1.1);
  }

  /* ==================== AI正在输入指示器 ==================== */
  .typing-indicator {
    display: flex;
    align-items: center;
    gap: 10px;
    max-width: fit-content;
    animation: fadeInUp 0.3s ease;
  }

  @keyframes fadeInUp {
    from {
      opacity: 0;
      transform: translateY(8px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }

  .avatar-placeholder {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    background: linear-gradient(135deg, #a8b892 0%, #8fa376 100%);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 15px;
    flex-shrink: 0;
  }

  .typing-dots {
    display: flex;
    align-items: center;
    gap: 5px;
    padding: 14px 18px;
    background: linear-gradient(135deg, #ffffff 0%, #f8f6f3 100%);
    border-radius: 18px;
    border-bottom-left-radius: 6px;
    border: 1px solid rgba(27, 67, 50, 0.08);
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  }

  .typing-dots span {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #1b4332;
    animation: typingBounce 1.4s infinite ease-in-out;
  }

  .typing-dots span:nth-child(2) {
    animation-delay: 0.16s;
  }
  .typing-dots span:nth-child(3) {
    animation-delay: 0.32s;
  }

  @keyframes typingBounce {
    0%,
    80%,
    100% {
      transform: translateY(0);
      opacity: 0.4;
    }
    40% {
      transform: translateY(-10px);
      opacity: 1;
    }
  }

  /* ==================== 空状态展示（带引导动画） ==================== */
  .empty-chat {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    text-align: center;
    padding: 24px 20px;
    color: var(--color-text-secondary, #666);
    animation: emptyFadeIn 0.6s ease;
  }

  @keyframes emptyFadeIn {
    from {
      opacity: 0;
      transform: translateY(20px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }

  .empty-animation {
    margin-bottom: 20px;
    position: relative;
  }

  .empty-icon-wrapper {
    width: 72px;
    height: 72px;
    border-radius: 50%;
    background: linear-gradient(135deg, rgba(27, 67, 50, 0.08) 0%, rgba(27, 67, 50, 0.15) 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    position: relative;
    animation: floatIcon 3s ease-in-out infinite;
  }

  @keyframes floatIcon {
    0%,
    100% {
      transform: translateY(0);
    }
    50% {
      transform: translateY(-8px);
    }
  }

  .empty-icon-wrapper::before {
    content: '';
    position: absolute;
    inset: -4px;
    border-radius: 50%;
    border: 2px dashed rgba(27, 67, 50, 0.2);
    animation: rotateRing 12s linear infinite;
  }

  @keyframes rotateRing {
    from {
      transform: rotate(0deg);
    }
    to {
      transform: rotate(360deg);
    }
  }

  .empty-icon {
    font-size: 36px;
    color: #1b4332;
    animation: iconPulse 2s ease-in-out infinite;
  }

  @keyframes iconPulse {
    0%,
    100% {
      transform: scale(1);
      filter: drop-shadow(0 0 0 rgba(27, 67, 50, 0));
    }
    50% {
      transform: scale(1.05);
      filter: drop-shadow(0 0 12px rgba(27, 67, 50, 0.3));
    }
  }

  .empty-title {
    font-size: 17px;
    font-weight: 600;
    color: var(--color-text-primary, #1a1a1a);
    margin: 0 0 8px 0;
    letter-spacing: 0.5px;
  }

  .empty-hint {
    font-size: 13px;
    color: var(--color-text-muted, #999);
    margin: 0 0 12px 0;
  }

  .empty-list {
    list-style: none;
    padding: 0;
    margin: 0 0 24px 0;
    font-size: 13px;
    text-align: left;
    background: rgba(27, 67, 50, 0.03);
    border-radius: 12px;
    padding: 12px 16px;
    width: 100%;
    max-width: 280px;
  }

  .empty-list li {
    padding: 6px 0;
    color: var(--color-text-secondary, #666);
    display: flex;
    align-items: center;
    gap: 8px;
    transition: color 0.2s;
  }

  .empty-list li::before {
    content: '✓';
    color: #1b4332;
    font-weight: bold;
    font-size: 12px;
  }

  .empty-list li:hover {
    color: #1b4332;
  }

  /* ==================== 快捷问题建议按钮 ==================== */
  .quick-suggestions {
    width: 100%;
    max-width: 320px;
  }

  .suggestions-title {
    font-size: 12px;
    color: var(--color-text-muted, #999);
    margin-bottom: 12px;
    font-weight: 500;
    text-transform: uppercase;
    letter-spacing: 1px;
  }

  .suggestion-buttons {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }

  .quick-suggestion-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    padding: 10px 12px !important;
    font-size: 13px !important;
    border-radius: 12px !important;
    background: linear-gradient(135deg, #ffffff 0%, #f8f6f3 100%) !important;
    border: 1px solid rgba(27, 67, 50, 0.12) !important;
    color: var(--color-text-primary, #333) !important;
    transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1) !important;
    font-weight: 500;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  }

  .quick-suggestion-btn:hover {
    background: linear-gradient(135deg, #1b4332 0%, #2d5a47 100%) !important;
    color: #fff !important;
    border-color: transparent !important;
    transform: translateY(-3px) scale(1.02);
    box-shadow: 0 6px 20px rgba(27, 67, 50, 0.25);
  }

  .btn-icon {
    font-size: 15px;
  }

  /* ==================== 数据统计区域 ==================== */
  .stats-container {
    flex: 1;
    overflow-y: auto;
    padding: 16px;
  }

  .stats-loading {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100%;
    gap: 16px;
    color: var(--color-text-secondary, #666);
  }

  .loading-icon {
    font-size: 32px;
    color: #1b4332;
  }

  .stats-content {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .stats-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .stats-header h3 {
    font-size: 16px;
    color: var(--color-text-primary, #1a1a1a);
    font-weight: 600;
  }

  .stats-cards {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .stat-card {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 14px;
    background: var(--color-bg-secondary, #fff);
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
    transition:
      transform 0.25s ease,
      box-shadow 0.25s ease;
  }

  .stat-card:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  }

  .stat-icon {
    width: 44px;
    height: 44px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 20px;
    flex-shrink: 0;
  }

  .stat-info {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .stat-label {
    font-size: 11px;
    color: var(--color-text-muted, #999);
    font-weight: 500;
    text-transform: uppercase;
    letter-spacing: 0.5px;
  }

  .stat-value {
    font-size: 20px;
    font-weight: 700;
    color: var(--color-text-primary, #1a1a1a);
  }

  .stats-charts {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .chart-section {
    background: var(--color-bg-secondary, #fff);
    border-radius: 12px;
    padding: 16px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  }

  .chart-section h4 {
    font-size: 14px;
    margin-bottom: 14px;
    color: var(--color-text-primary, #1a1a1a);
    font-weight: 600;
  }

  .chart-info {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .chart-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 13px;
    padding: 8px 0;
    border-bottom: 1px dashed rgba(0, 0, 0, 0.06);
  }

  .chart-item:last-child {
    border-bottom: none;
  }

  .chart-label {
    color: var(--color-text-secondary, #666);
  }

  .chart-value {
    font-weight: 600;
    color: #1b4332;
    font-size: 14px;
  }

  .pending-items {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .pending-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 13px;
    color: var(--color-text-secondary, #666);
    padding: 8px 0;
  }

  .stats-actions {
    display: flex;
    justify-content: center;
    padding-top: 12px;
  }

  .stats-empty {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100%;
    color: var(--color-text-muted, #999);
    gap: 12px;
  }

  .stats-empty .el-icon {
    font-size: 48px;
    opacity: 0.5;
  }

  /* ==================== 输入区域 ==================== */
  .chat-input {
    padding: 14px 16px;
    border-top: 1px solid var(--color-border-light, #e8e4dc);
    background: var(--color-bg-primary, #faf6f0);
  }

  .chat-input .el-textarea__inner {
    border-radius: 12px;
    border: 1px solid rgba(27, 67, 50, 0.15);
    transition: all 0.25s ease;
    font-size: 14px;
    resize: none;
  }

  .chat-input .el-textarea__inner:focus {
    border-color: #1b4332;
    box-shadow: 0 0 0 3px rgba(27, 67, 50, 0.1);
  }

  .input-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 10px;
  }

  .typing-hint {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #1b4332;
    animation: hintFade 1.5s ease-in-out infinite;
  }

  @keyframes hintFade {
    0%,
    100% {
      opacity: 0.6;
    }
    50% {
      opacity: 1;
    }
  }

  /* ==================== 浮动触发按钮 ==================== */
  .chat-toggle {
    position: fixed;
    bottom: 24px;
    right: 24px;
    width: 60px;
    height: 60px;
    border-radius: 50%;
    background: linear-gradient(135deg, #1b4332 0%, #2d5a47 50%, #3d7a5f 100%);
    color: #faf6f0;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    font-size: 26px;
    box-shadow: 0 6px 24px rgba(27, 67, 50, 0.35);
    z-index: 9999;
    transition: all 0.35s cubic-bezier(0.34, 1.56, 0.64, 1);
    position: relative;
    overflow: hidden;
  }

  .chat-toggle::before {
    content: '';
    position: absolute;
    inset: 0;
    border-radius: 50%;
    background: radial-gradient(circle at 30% 30%, rgba(255, 255, 255, 0.2), transparent 60%);
  }

  .chat-toggle:hover {
    transform: scale(1.1) translateY(-4px);
    box-shadow: 0 10px 36px rgba(27, 67, 50, 0.45);
  }

  .chat-toggle:active {
    transform: scale(0.95);
  }

  /* ==================== 响应式布局（移动端适配） ==================== */
  @media screen and (max-width: 480px) {
    .ai-assistant {
      width: 100vw;
      max-width: 100vw;
      bottom: 0;
      right: 0;
      border-radius: 20px 20px 0 0;
      height: 85vh;
      max-height: 85vh;
    }

    .ai-assistant.is-expanded {
      height: 85vh;
    }

    .chat-body {
      height: calc(85vh - 70px);
      max-height: calc(85vh - 70px);
    }

    .chat-header {
      padding: 16px 20px;
    }

    .chat-avatar {
      width: 48px;
      height: 48px;
      font-size: 24px;
    }

    .chat-title {
      font-size: 17px;
    }

    .messages-container {
      padding: 16px 12px;
      gap: 14px;
    }

    .message-item {
      max-width: 92%;
    }

    .message-bubble {
      padding: 11px 14px;
      font-size: 14px;
      border-radius: 16px;
    }

    .message-avatar {
      width: 34px;
      height: 34px;
      font-size: 16px;
    }

    /* 移动端快捷按钮单列显示 */
    .suggestion-buttons {
      grid-template-columns: 1fr;
    }

    .quick-suggestion-btn {
      padding: 12px 16px !important;
      font-size: 14px !important;
    }

    .empty-chat {
      padding: 20px 16px;
    }

    .empty-icon-wrapper {
      width: 64px;
      height: 64px;
    }

    .empty-icon {
      font-size: 32px;
    }

    .chat-input {
      padding: 12px 14px;
    }

    .chat-input .el-textarea__inner {
      font-size: 15px;
    }

    .chat-toggle {
      width: 56px;
      height: 56px;
      bottom: 20px;
      right: 16px;
      font-size: 24px;
    }

    /* 移动端始终显示操作按钮 */
    .message-actions {
      opacity: 1;
    }

    /* 统计卡片移动端优化 */
    .stats-cards {
      grid-template-columns: 1fr;
      gap: 10px;
    }

    .stat-card {
      padding: 12px;
    }
  }

  @media screen and (max-width: 360px) {
    .ai-assistant {
      border-radius: 16px 16px 0 0;
    }

    .header-actions {
      gap: 4px;
    }

    .header-actions .el-button {
      padding: 6px !important;
    }

    .tab-item {
      padding: 10px 6px;
      font-size: 12px;
    }

    .message-bubble {
      padding: 10px 12px;
      font-size: 13px;
    }

    .suggestion-buttons {
      gap: 8px;
    }
  }

  /* ==================== 平板适配 ==================== */
  @media screen and (min-width: 481px) and (max-width: 768px) {
    .ai-assistant {
      width: 400px;
    }

    .chat-body {
      height: 560px;
      max-height: 65vh;
    }
  }

  /* ==================== 深色主题下的特殊调整 ==================== */
  .ai-assistant.is-dark .bubble-assistant {
    background: linear-gradient(135deg, #252545 0%, #1e1e3a 100%);
    border-color: rgba(255, 255, 255, 0.08);
    color: #eaeaea;
  }

  .ai-assistant.is-dark .bubble-assistant:hover {
    border-color: rgba(255, 255, 255, 0.15);
  }

  .ai-assistant.is-dark .bubble-user {
    background: linear-gradient(135deg, #2d5a47 0%, #3d7a5f 100%);
  }

  .ai-assistant.is-dark .typing-dots {
    background: linear-gradient(135deg, #252545 0%, #1e1e3a 100%);
    border-color: rgba(255, 255, 255, 0.08);
  }

  .ai-assistant.is-dark .typing-dots span {
    background: #4ade80;
  }

  .ai-assistant.is-dark .empty-icon-wrapper {
    background: linear-gradient(135deg, rgba(74, 222, 128, 0.1) 0%, rgba(74, 222, 128, 0.2) 100%);
  }

  .ai-assistant.is-dark .empty-icon {
    color: #4ade80;
  }

  .ai-assistant.is-dark .quick-suggestion-btn {
    background: linear-gradient(135deg, #252545 0%, #1e1e3a 100%) !important;
    border-color: rgba(255, 255, 255, 0.1) !important;
    color: #eaeaea !important;
  }

  .ai-assistant.is-dark .empty-list {
    background: rgba(255, 255, 255, 0.03);
  }

  .ai-assistant.is-dark .message-bubble :deep(code) {
    background: rgba(74, 222, 128, 0.1);
    color: #4ade80;
  }
</style>

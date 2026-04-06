<template>
  <div
    v-if="visible"
    :class="['ai-assistant', { 'is-dark': isDark, 'is-expanded': isExpanded }]"
  >
    <div
      class="chat-header"
      @click="toggleExpand"
    >
      <div class="header-info">
        <div class="chat-avatar">
          <el-icon><MagicStick /></el-icon>
        </div>
        <div class="header-text">
          <span class="chat-title">智能小助手</span>
          <span
            v-if="isExpanded"
            class="chat-status"
          >{{ statusText }}</span>
        </div>
      </div>
      <div class="header-actions">
        <el-button
          :icon="isDark ? 'Sunny' : 'Moon'"
          circle
          size="small"
          @click.stop="toggleTheme"
        />
        <el-button
          :icon="isExpanded ? 'Top' : 'Bottom'"
          circle
          size="small"
          @click.stop="toggleExpand"
        />
        <el-button
          icon="Close"
          circle
          size="small"
          @click.stop="closeChat"
        />
      </div>
    </div>

    <div
      v-show="isExpanded"
      class="chat-body"
    >
      <div class="tab-bar">
        <div
          :class="['tab-item', { active: activeTab === 'chat' }]"
          @click="activeTab = 'chat'"
        >
          <el-icon><ChatDotRound /></el-icon>
          <span>AI对话</span>
        </div>
        <div
          v-if="isAdmin"
          :class="['tab-item', { active: activeTab === 'stats' }]"
          @click="switchToStats"
        >
          <el-icon><DataAnalysis /></el-icon>
          <span>数据分析</span>
        </div>
      </div>

      <div
        v-if="activeTab === 'chat'"
        ref="messagesContainer"
        class="messages-container"
      >
        <div
          v-for="(msg, index) in messages"
          :key="index"
          :class="['message-item', `message-${msg.role}`]"
        >
          <div
            v-if="msg.role !== 'user'"
            class="message-avatar"
          >
            <el-icon><Service /></el-icon>
          </div>
          <div class="message-content">
            <div
              class="message-bubble"
              v-html="formatMessage(msg.content)"
            />
            <div class="message-time">
              {{ formatTime(msg.createdAt) }}
            </div>
          </div>
        </div>

        <div
          v-if="isTyping"
          class="typing-indicator"
        >
          <span /><span /><span />
        </div>

        <div
          v-if="messages.length === 0 && !isTyping"
          class="empty-chat"
        >
          <div class="empty-icon">
            <el-icon><MagicStick /></el-icon>
          </div>
          <p>您好！我是智能小助手</p>
          <p class="empty-hint">
            我可以帮您：
          </p>
          <ul class="empty-list">
            <li>回答网站使用问题</li>
            <li>分析网站运营数据</li>
            <li>提供小说推荐建议</li>
            <li>解答各类疑问</li>
          </ul>
          <div class="suggestion-chips">
            <el-tag
              v-for="suggestion in suggestions"
              :key="suggestion"
              class="suggestion-chip"
              @click="sendSuggestion(suggestion)"
            >
              {{ suggestion }}
            </el-tag>
          </div>
        </div>
      </div>

      <div
        v-if="activeTab === 'stats'"
        class="stats-container"
      >
        <div
          v-if="statsLoading"
          class="stats-loading"
        >
          <el-icon class="is-loading">
            <Loading />
          </el-icon>
          <span>加载数据中...</span>
        </div>
        <div
          v-else-if="statsData"
          class="stats-content"
        >
          <div class="stats-header">
            <h3>📊 网站数据总览</h3>
            <el-button
              size="small"
              :loading="statsLoading"
              @click="loadStats"
            >
              <el-icon><Refresh /></el-icon>
            </el-button>
          </div>

          <div class="stats-cards">
            <div class="stat-card">
              <div
                class="stat-icon"
                style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);"
              >
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-label">用户总数</span>
                <span class="stat-value">{{ statsData.totalUsers || 0 }}</span>
              </div>
            </div>

            <div class="stat-card">
              <div
                class="stat-icon"
                style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);"
              >
                <el-icon><Notebook /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-label">小说总数</span>
                <span class="stat-value">{{ statsData.totalNovels || 0 }}</span>
              </div>
            </div>

            <div class="stat-card">
              <div
                class="stat-icon"
                style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);"
              >
                <el-icon><Reading /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-label">在线小说</span>
                <span class="stat-value">{{ statsData.onlineNovels || 0 }}</span>
              </div>
            </div>

            <div class="stat-card">
              <div
                class="stat-icon"
                style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);"
              >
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
                  <el-tag
                    type="warning"
                    size="small"
                  >
                    {{ statsData.pendingNovels || 0 }}
                  </el-tag>
                </div>
                <div class="pending-item">
                  <span>待审核章节</span>
                  <el-tag
                    type="warning"
                    size="small"
                  >
                    {{ statsData.pendingChapterCount || 0 }}
                  </el-tag>
                </div>
                <div class="pending-item">
                  <span>待处理反馈</span>
                  <el-tag
                    type="danger"
                    size="small"
                  >
                    {{ statsData.pendingFeedbacksCount || 0 }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>

          <div class="stats-actions">
            <el-button
              type="primary"
              @click="askAboutStats"
            >
              <el-icon><ChatDotRound /></el-icon>
              询问AI分析
            </el-button>
          </div>
        </div>
        <div
          v-else
          class="stats-empty"
        >
          <el-icon><Warning /></el-icon>
          <p>暂无数据权限</p>
        </div>
      </div>

      <div
        v-if="activeTab === 'chat'"
        class="chat-input"
      >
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
          <el-button
            type="primary"
            size="small"
            :disabled="!canSend"
            :loading="isTyping"
            @click="sendMessage"
          >
            发送
          </el-button>
        </div>
      </div>
    </div>
  </div>

  <div
    v-if="!visible"
    class="chat-toggle"
    @click="visible = true"
  >
    <el-badge
      :value="unreadCount"
      :hidden="unreadCount === 0"
      :max="99"
    >
      <el-icon><MagicStick /></el-icon>
    </el-badge>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { request, API } from '@/utils/request'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.user?.role === 'ADMIN')

const visible = ref(false)
const isExpanded = ref(true)
const isDark = ref(false)
const inputMessage = ref('')
const messages = ref([])
const isTyping = ref(false)
const unreadCount = ref(0)
const activeTab = ref('chat')
const messagesContainer = ref(null)
const isSending = ref(false)
let messageIdCounter = 0

const generateMessageId = () => {
  return `msg_${Date.now()}_${++messageIdCounter}`
}

const statsLoading = ref(false)
const statsData = ref(null)

const suggestions = [
  '今日网站数据如何？',
  '有哪些待审核内容？',
  '推荐几本好看的小说',
  '网站最近运营情况'
]

const statusText = computed(() => {
  if (isTyping.value) return '正在思考...'
  return '在线'
})

const canSend = computed(() => {
  return inputMessage.value.trim() && !isTyping.value && !isSending.value
})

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

const sendMessage = async () => {
  if (!canSend.value) return

  const message = inputMessage.value.trim()
  inputMessage.value = ''
  isSending.value = true

  const userMsgId = generateMessageId()
  messages.value.push({
    id: userMsgId,
    role: 'user',
    content: message,
    createdAt: new Date().toISOString()
  })
  scrollToBottom()

  isTyping.value = true

  try {
    const res = await request({
      method: 'POST',
      url: '/ai/chat',
      data: {
        question: message
      }
    })

    if (res.code === 200) {
      let content = res.data.answer || '抱歉，暂时无法回答这个问题。'

      if (res.data.novels && res.data.novels.length > 0) {
        content += '\n\n📚 为您推荐：\n'
        res.data.novels.forEach((novel, index) => {
          content += `${index + 1}. 《${novel.title}》- ${novel.authorName} (阅读: ${novel.readCount})\n`
          content += `   ${novel.intro || '暂无简介'}\n\n`
        })
      }

      messages.value.push({
        id: generateMessageId(),
        role: 'assistant',
        content: content,
        createdAt: new Date().toISOString()
      })
    } else {
      messages.value.push({
        id: generateMessageId(),
        role: 'assistant',
        content: res.message || '服务异常，请稍后再试。',
        createdAt: new Date().toISOString()
      })
    }
  } catch (error) {
    messages.value.push({
      id: generateMessageId(),
      role: 'assistant',
      content: '网络错误，请检查连接后重试。',
      createdAt: new Date().toISOString()
    })
  } finally {
    isTyping.value = false
    isSending.value = false
    scrollToBottom()
  }
}

const sendSuggestion = (suggestion) => {
  inputMessage.value = suggestion
  sendMessage()
}

const switchToStats = async () => {
  if (!isAdmin.value) return
  activeTab.value = 'stats'
  await loadStats()
}

const loadStats = async () => {
  statsLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: '/admin/stats'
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
  } finally {
    statsLoading.value = false
  }
}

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

const closeChat = () => {
  visible.value = false
}

const toggleExpand = () => {
  isExpanded.value = !isExpanded.value
}

const toggleTheme = () => {
  isDark.value = !isDark.value
  document.body.classList.toggle('dark-mode', isDark.value)
  localStorage.setItem('dark-mode', isDark.value)
}

const formatMessage = (content) => {
  if (!content) return ''
  return content
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/`([^`]+)`/g, '<code>$1</code>')
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}
</script>

<style scoped>
.ai-assistant {
  position: fixed;
  bottom: 20px;
  right: 20px;
  width: 360px;
  background: var(--color-bg-primary, #FAF6F0);
  border-radius: var(--radius-xl, 12px);
  box-shadow: var(--shadow-xl, 0 8px 24px rgba(27, 42, 31, 0.12));
  z-index: 1000;
  overflow: hidden;
  transition: all 0.3s ease;
}

.ai-assistant.is-dark {
  --color-bg-primary: #1A1A1A;
  --color-bg-secondary: #2A2A2A;
  --color-bg-tertiary: #333333;
  --color-text-primary: #FAF6F0;
  --color-text-secondary: #B0B0B0;
  --color-border: #3A3A3A;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, var(--color-ink, #1B4332), var(--color-ink-light, #2D5A47));
  color: #FAF6F0;
  cursor: pointer;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chat-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.header-text {
  display: flex;
  flex-direction: column;
}

.chat-title {
  font-size: 15px;
  font-weight: 600;
}

.chat-status {
  font-size: 12px;
  opacity: 0.8;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.header-actions .el-button {
  background: rgba(255, 255, 255, 0.15);
  border: none;
  color: #FAF6F0;
}

.header-actions .el-button:hover {
  background: rgba(255, 255, 255, 0.25);
}

.chat-body {
  display: flex;
  flex-direction: column;
  height: 480px;
}

.tab-bar {
  display: flex;
  border-bottom: 1px solid var(--color-border-light, #E8E4DC);
  background: var(--color-bg-secondary, #fff);
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px;
  cursor: pointer;
  font-size: 13px;
  color: var(--color-text-secondary, #666);
  transition: all 0.2s;
}

.tab-item:hover {
  background: var(--color-bg-tertiary, #f5f5f5);
}

.tab-item.active {
  color: var(--color-ink, #1B4332);
  border-bottom: 2px solid var(--color-ink, #1B4332);
  font-weight: 500;
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.message-item {
  display: flex;
  gap: 8px;
  max-width: 85%;
}

.message-user {
  margin-left: auto;
  flex-direction: row-reverse;
}

.message-assistant {
  margin-right: auto;
}

.message-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
  background: var(--color-bamboo-light, #A8B892);
  color: #FAF6F0;
}

.message-user .message-avatar {
  background: var(--color-ink, #1B4332);
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.message-user .message-content {
  align-items: flex-end;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: var(--radius-lg, 8px);
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}

.message-user .message-bubble {
  background: var(--color-ink, #1B4332);
  color: #FAF6F0;
  border-bottom-right-radius: 4px;
}

.message-assistant .message-bubble {
  background: var(--color-bg-tertiary, #F5F0E6);
  color: var(--color-text-primary, #1A1A1A);
  border-bottom-left-radius: 4px;
}

.message-time {
  font-size: 11px;
  color: var(--color-text-muted, #A0A0A0);
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
  background: var(--color-bg-tertiary, #F5F0E6);
  border-radius: var(--radius-lg, 8px);
  width: fit-content;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-text-muted, #A0A0A0);
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) { animation-delay: 0.2s; }
.typing-indicator span:nth-child(3) { animation-delay: 0.4s; }

@keyframes typing {
  0%, 60%, 100% { transform: translateY(0); opacity: 0.4; }
  30% { transform: translateY(-8px); opacity: 1; }
}

.empty-chat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 20px;
  color: var(--color-text-secondary, #666);
}

.empty-icon {
  font-size: 48px;
  color: var(--color-ink, #1B4332);
  margin-bottom: 16px;
}

.empty-chat p { margin: 8px 0; font-size: 14px; }
.empty-hint { font-size: 12px; color: var(--color-text-muted, #999); }

.empty-list {
  list-style: none;
  padding: 0;
  margin: 12px 0;
  font-size: 12px;
  text-align: left;
}

.empty-list li { padding: 4px 0; color: var(--color-text-secondary, #666); }

.suggestion-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
  margin-top: 16px;
}

.suggestion-chip { cursor: pointer; font-size: 12px; }
.suggestion-chip:hover { opacity: 0.8; }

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
  gap: 12px;
  color: var(--color-text-secondary, #666);
}

.stats-content { display: flex; flex-direction: column; gap: 16px; }

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-header h3 { font-size: 15px; color: var(--color-text-primary, #1A1A1A); }

.stats-cards {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: var(--color-bg-secondary, #fff);
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
}

.stat-info { display: flex; flex-direction: column; }
.stat-label { font-size: 11px; color: var(--color-text-muted, #999); }
.stat-value { font-size: 18px; font-weight: 600; color: var(--color-text-primary, #1A1A1A); }

.stats-charts { display: flex; flex-direction: column; gap: 12px; }

.chart-section {
  background: var(--color-bg-secondary, #fff);
  border-radius: 8px;
  padding: 12px;
}

.chart-section h4 { font-size: 13px; margin-bottom: 12px; color: var(--color-text-primary, #1A1A1A); }

.chart-info { display: flex; flex-direction: column; gap: 8px; }
.chart-item { display: flex; justify-content: space-between; font-size: 12px; }
.chart-label { color: var(--color-text-secondary, #666); }
.chart-value { font-weight: 500; color: var(--color-ink, #1B4332); }

.pending-items { display: flex; flex-direction: column; gap: 8px; }
.pending-item { display: flex; justify-content: space-between; align-items: center; font-size: 12px; color: var(--color-text-secondary, #666); }

.stats-actions { display: flex; justify-content: center; padding-top: 8px; }

.stats-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: var(--color-text-muted, #999);
  gap: 12px;
}

.stats-empty .el-icon { font-size: 48px; }

.chat-input {
  padding: 12px 16px;
  border-top: 1px solid var(--color-border-light, #E8E4DC);
  background: var(--color-bg-primary, #FAF6F0);
}

.chat-input .el-textarea__inner { border-radius: var(--radius, 6px); }

.input-actions { display: flex; justify-content: flex-end; gap: 8px; margin-top: 8px; }

.chat-toggle {
  position: fixed;
  bottom: 20px;
  right: 20px;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-ink, #1B4332), var(--color-ink-light, #2D5A47));
  color: #FAF6F0;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 24px;
  box-shadow: var(--shadow-lg, 0 4px 16px rgba(27, 42, 31, 0.1));
  z-index: 1000;
  transition: transform 0.3s ease;
}

.chat-toggle:hover { transform: scale(1.1); }
</style>
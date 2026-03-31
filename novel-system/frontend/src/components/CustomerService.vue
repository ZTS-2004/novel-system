<template>
  <div :class="['customer-service', { 'is-dark': isDark }]" v-if="visible">
    <div class="chat-header" @click="toggleExpand">
      <div class="header-info">
        <div class="chat-avatar">
          <el-icon><ChatDotRound /></el-icon>
        </div>
        <div class="header-text">
          <span class="chat-title">智能客服</span>
          <span class="chat-status" v-if="isExpanded">{{ statusText }}</span>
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
          :icon="Expand ? 'Top' : 'Bottom'"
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

    <div class="chat-body" v-show="isExpanded">
      <div class="messages-container" ref="messagesContainer">
        <div
          v-for="(msg, index) in messages"
          :key="index"
          :class="['message-item', `message-${msg.senderType.toLowerCase()}`]"
        >
          <div class="message-avatar" v-if="msg.senderType !== 'USER'">
            <el-icon v-if="msg.senderType === 'AI'"><Service /></el-icon>
            <el-icon v-else-if="msg.senderType === 'AGENT'"><User /></el-icon>
            <el-icon v-else><InfoFilled /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-bubble" v-html="formatMessage(msg.content)"></div>
            <div class="message-time">{{ formatTime(msg.createdTime) }}</div>
          </div>
        </div>

        <div class="typing-indicator" v-if="isTyping">
          <span></span><span></span><span></span>
        </div>
      </div>

      <div class="quick-replies" v-if="quickReplies.length > 0">
        <el-tag
          v-for="reply in quickReplies"
          :key="reply"
          class="quick-reply-tag"
          @click="sendQuickReply(reply)"
        >
          {{ reply }}
        </el-tag>
      </div>

      <div class="chat-input">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="2"
          :placeholder="'输入您的问题...' + (isLoggedIn ? '' : '（请先登录）')"
          :disabled="!isLoggedIn || isTyping || conversationStatus === 2"
          @keydown.enter.ctrl="sendMessage"
          resize="none"
        />
        <div class="input-actions">
          <el-button
            type="info"
            plain
            size="small"
            @click="showHistoryDialog"
            :disabled="!isLoggedIn"
          >
            历史记录
          </el-button>
          <el-button
            type="warning"
            plain
            size="small"
            @click="transferToHuman"
            :disabled="!canTransfer"
          >
            转人工
          </el-button>
          <el-button
            type="primary"
            size="small"
            @click="sendMessage"
            :disabled="!canSend"
            :loading="isTyping"
          >
            发送
          </el-button>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="historyDialogVisible"
      title="会话历史"
      width="500px"
    >
      <div class="history-list" v-if="conversations.length > 0">
        <div
          v-for="conv in conversations"
          :key="conv.id"
          :class="['history-item', { active: conv.sessionId === currentSessionId }]"
          @click="loadConversation(conv)"
        >
          <div class="history-info">
            <span class="history-time">{{ formatDate(conv.startTime) }}</span>
            <el-tag size="small" :type="getStatusType(conv.status)">
              {{ getStatusText(conv.status) }}
            </el-tag>
          </div>
          <div class="history-meta">
            <span>{{ conv.messageCount }} 条消息</span>
            <el-rate
              v-if="conv.rating"
              v-model="conv.rating"
              disabled
              size="small"
            />
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无会话记录" />
    </el-dialog>

    <el-dialog
      v-model="rateDialogVisible"
      title="服务评价"
      width="400px"
    >
      <div class="rate-content">
        <p>感谢您的使用，请对本次服务进行评价：</p>
        <el-rate v-model="rating" allow-half show-text :texts="['很差', '较差', '一般', '满意', '非常满意']" />
      </div>
      <template #footer>
        <el-button @click="rateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRating">提交评价</el-button>
      </template>
    </el-dialog>
  </div>

  <div class="chat-toggle" v-if="!visible" @click="visible = true">
    <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
      <el-icon><ChatDotRound /></el-icon>
    </el-badge>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { request, API } from '@/utils/request'

const userStore = useUserStore()

const visible = ref(false)
const isExpanded = ref(true)
const isDark = ref(false)
const inputMessage = ref('')
const messages = ref([])
const quickReplies = ref([])
const isTyping = ref(false)
const currentSessionId = ref(null)
const conversationStatus = ref(0)
const unreadCount = ref(0)

const historyDialogVisible = ref(false)
const rateDialogVisible = ref(false)
const rating = ref(5)
const conversations = ref([])

const messagesContainer = ref(null)

const isLoggedIn = computed(() => userStore.isLoggedIn)

const statusText = computed(() => {
  if (conversationStatus.value === 2) return '已转人工客服'
  if (isTyping.value) return '正在输入...'
  return '在线'
})

const canSend = computed(() => {
  return isLoggedIn.value && inputMessage.value.trim() && !isTyping.value
})

const canTransfer = computed(() => {
  return isLoggedIn.value && conversationStatus.value !== 2 && currentSessionId.value
})

const isDarkMode = computed(() => {
  return document.body.classList.contains('dark-mode')
})

onMounted(() => {
  isDark.value = isDarkMode.value
  if (isLoggedIn.value) {
    initSession()
  }
})

watch(isLoggedIn, (newVal) => {
  if (newVal && !currentSessionId.value) {
    initSession()
  }
})

const initSession = async () => {
  try {
    const res = await request({
      method: API.customer.startSession.method,
      url: API.customer.startSession.path
    })
    if (res.code === 200 && res.data) {
      currentSessionId.value = res.data
      await loadMessages()
      await loadQuickReplies()
    }
  } catch (error) {
    console.error('初始化会话失败:', error)
  }
}

const loadMessages = async () => {
  if (!currentSessionId.value) return
  try {
    const res = await request({
      method: API.customer.messages(currentSessionId.value).method,
      url: API.customer.messages(currentSessionId.value).path
    })
    if (res.code === 200 && res.data) {
      messages.value = res.data
      scrollToBottom()
    }
  } catch (error) {
    console.error('加载消息失败:', error)
  }
}

const loadQuickReplies = async (keyword = '') => {
  try {
    const res = await request({
      method: API.customer.quickReplies.method,
      url: API.customer.quickReplies.path,
      params: keyword ? { keyword } : {}
    })
    if (res.code === 200 && res.data) {
      quickReplies.value = res.data
    }
  } catch (error) {
    console.error('加载快捷回复失败:', error)
  }
}

const sendMessage = async () => {
  if (!canSend.value) return

  const message = inputMessage.value.trim()
  inputMessage.value = ''

  messages.value.push({
    senderType: 'USER',
    content: message,
    createdTime: new Date().toISOString()
  })
  scrollToBottom()

  isTyping.value = true

  try {
    const res = await request({
      method: API.customer.chat.method,
      url: API.customer.chat.path,
      data: {
        sessionId: currentSessionId.value,
        message: message
      }
    })

    if (res.code === 200 && res.data) {
      messages.value.push({
        senderType: 'AI',
        content: res.data.message,
        createdTime: new Date().toISOString()
      })

      if (res.data.quickReplies && res.data.quickReplies.length > 0) {
        quickReplies.value = res.data.quickReplies.map(r => r.keyword || r)
      }

      if (res.data.messageType === 'TRANSFER') {
        conversationStatus.value = 2
      }
    }
  } catch (error) {
    messages.value.push({
      senderType: 'SYSTEM',
      content: '抱歉，服务出现异常，请稍后再试。',
      createdTime: new Date().toISOString()
    })
  } finally {
    isTyping.value = false
    scrollToBottom()
  }
}

const sendQuickReply = (reply) => {
  inputMessage.value = reply
  sendMessage()
}

const transferToHuman = async () => {
  if (!canTransfer.value) return

  try {
    const res = await request({
      method: API.customer.transfer(currentSessionId.value).method,
      url: API.customer.transfer(currentSessionId.value).path
    })

    if (res.code === 200) {
      messages.value.push({
        senderType: 'SYSTEM',
        content: '正在为您转接人工客服，请稍候...',
        createdTime: new Date().toISOString()
      })
      conversationStatus.value = 2
      scrollToBottom()
    }
  } catch (error) {
    console.error('转接人工失败:', error)
  }
}

const closeChat = async () => {
  if (currentSessionId.value) {
    try {
      await request({
        method: API.customer.close(currentSessionId.value).method,
        url: API.customer.close(currentSessionId.value).path
      })
    } catch (error) {
      console.error('关闭会话失败:', error)
    }
  }

  if (messages.value.length > 0) {
    rateDialogVisible.value = true
  }

  visible.value = false
}

const showHistoryDialog = async () => {
  try {
    const res = await request({
      method: API.customer.conversations.method,
      url: API.customer.conversations.path
    })
    if (res.code === 200 && res.data) {
      conversations.value = res.data
      historyDialogVisible.value = true
    }
  } catch (error) {
    console.error('加载会话历史失败:', error)
  }
}

const loadConversation = async (conv) => {
  currentSessionId.value = conv.sessionId
  conversationStatus.value = conv.status
  await loadMessages()
  historyDialogVisible.value = false
}

const submitRating = async () => {
  try {
    await request({
      method: API.customer.rate(currentSessionId.value, rating.value).method,
      url: API.customer.rate(currentSessionId.value, rating.value).path
    })
    rateDialogVisible.value = false
  } catch (error) {
    console.error('提交评价失败:', error)
  }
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
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}

const formatDate = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getMonth() + 1}/${date.getDate()} ${formatTime(time)}`
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

const getStatusType = (status) => {
  const types = { 0: 'success', 1: 'info', 2: 'warning' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '进行中', 1: '已关闭', 2: '已转人工' }
  return texts[status] || '未知'
}
</script>

<style scoped>
.customer-service {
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

.customer-service.is-dark {
  --color-bg-primary: #1A1A1A;
  --color-bg-secondary: #2A2A2A;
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
  height: 450px;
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

.message-ai,
.message-agent,
.message-system {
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
}

.message-ai .message-avatar {
  background: var(--color-bamboo-light, #A8B892);
  color: #FAF6F0;
}

.message-agent .message-avatar {
  background: var(--color-vermilion, #C84B31);
  color: #FAF6F0;
}

.message-system .message-avatar {
  background: var(--color-info, #4A7C96);
  color: #FAF6F0;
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

.message-ai .message-bubble,
.message-agent .message-bubble {
  background: var(--color-bg-tertiary, #F5F0E6);
  color: var(--color-text-primary, #1A1A1A);
  border-bottom-left-radius: 4px;
}

.message-system .message-bubble {
  background: var(--color-info, #4A7C96);
  color: #FAF6F0;
  font-size: 13px;
  text-align: center;
}

.is-dark .message-ai .message-bubble,
.is-dark .message-agent .message-bubble {
  background: var(--color-bg-secondary, #2A2A2A);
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

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  30% {
    transform: translateY(-8px);
    opacity: 1;
  }
}

.quick-replies {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 8px 16px;
  border-top: 1px solid var(--color-border-light, #E8E4DC);
}

.quick-reply-tag {
  cursor: pointer;
  font-size: 12px;
}

.quick-reply-tag:hover {
  opacity: 0.8;
}

.chat-input {
  padding: 12px 16px;
  border-top: 1px solid var(--color-border-light, #E8E4DC);
  background: var(--color-bg-primary, #FAF6F0);
}

.chat-input .el-textarea__inner {
  border-radius: var(--radius, 6px);
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 8px;
}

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

.chat-toggle:hover {
  transform: scale(1.1);
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 400px;
  overflow-y: auto;
}

.history-item {
  padding: 12px;
  border: 1px solid var(--color-border, #D4CFC7);
  border-radius: var(--radius, 6px);
  cursor: pointer;
  transition: all 0.2s ease;
}

.history-item:hover {
  background: var(--color-bg-hover, rgba(27, 67, 50, 0.04));
}

.history-item.active {
  border-color: var(--color-ink, #1B4332);
  background: rgba(27, 67, 50, 0.04);
}

.history-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.history-time {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary, #1A1A1A);
}

.history-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: var(--color-text-secondary, #4A4A4A);
}

.rate-content {
  text-align: center;
}

.rate-content p {
  margin-bottom: 20px;
  color: var(--color-text-secondary, #4A4A4A);
}

.rate-content .el-rate {
  font-size: 28px;
}
</style>
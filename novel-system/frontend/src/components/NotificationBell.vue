<template>
  <el-popover v-model:visible="showPopover" placement="bottom" :width="360" trigger="click">
    <template #reference>
      <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99" class="notification-badge">
        <el-button circle>
          <el-icon><Bell /></el-icon>
        </el-button>
      </el-badge>
    </template>

    <div class="notification-panel">
      <div class="notification-header">
        <span>消息通知</span>
        <el-button v-if="unreadCount > 0" type="primary" link size="small" @click="markAllRead">全部已读</el-button>
      </div>

      <div v-loading="loading" class="notification-list">
        <div v-if="notifications.length === 0" class="empty-tip">暂无消息</div>
        <div
          v-for="item in notifications"
          :key="item.id"
          :class="['notification-item', { unread: item.isRead === 0 }]"
          @click="handleClick(item)"
        >
          <div class="item-icon">
            <el-icon :class="getTypeClass(item.type)">
              <component :is="getTypeIcon(item.type)" />
            </el-icon>
          </div>
          <div class="item-content">
            <div class="item-title">
              {{ item.title }}
            </div>
            <div class="item-desc">
              {{ item.content }}
            </div>
            <div class="item-time">
              {{ formatTime(item.createTime) }}
            </div>
          </div>
        </div>
      </div>

      <div v-if="total > 5" class="notification-footer">
        <el-button type="primary" link @click="goToNotificationPage">查看全部 ({{ total }})</el-button>
      </div>
    </div>
  </el-popover>
</template>

<script setup>
  import { ref, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { Bell, Message, Document, Wallet, Promotion } from '@element-plus/icons-vue'
  import { ElMessage } from 'element-plus'
  import request from '@/utils/request'
  import { API } from '@/utils/request'
  import { useUserStore } from '@/stores/user'

  const router = useRouter()
  const userStore = useUserStore()
  const showPopover = ref(false)
  const loading = ref(false)
  const notifications = ref([])
  const unreadCount = ref(0)
  const total = ref(0)

  const loadNotifications = async () => {
    if (!userStore.isLoggedIn) return
    loading.value = true
    try {
      const res = await request({
        method: 'GET',
        url: API.notification.list.path,
        params: { page: 1, size: 5 },
      })
      notifications.value = res.data.records || []
      unreadCount.value = res.data.unreadCount || 0
      total.value = res.data.total || 0
    } catch (error) {
      if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
        notifications.value = []
        unreadCount.value = 0
        return
      }
      console.error('加载通知失败', error)
    } finally {
      loading.value = false
    }
  }

  const markAllRead = async () => {
    if (!userStore.isLoggedIn) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }
    try {
      await request({
        method: 'PATCH',
        url: API.notification.markAllRead.path,
      })
      unreadCount.value = 0
      notifications.value.forEach((item) => (item.isRead = 1))
    } catch (error) {
      console.error('操作失败', error)
    }
  }

  const handleClick = async (item) => {
    if (item.isRead === 0) {
      try {
        await request({
          method: 'PATCH',
          url: API.notification.markRead(item.id).path,
        })
        item.isRead = 1
        unreadCount.value = Math.max(0, unreadCount.value - 1)
      } catch (error) {
        console.error('操作失败', error)
      }
    }

    showPopover.value = false

    const relatedType = item.relatedType || item.type
    const relatedId = item.relatedId
    const novelId = item.novelId
    const chapterId = item.chapterId

    const pathMap = {
      SYSTEM: '/user/notifications',
      PLATFORM_NEWS: relatedId ? `/news/${relatedId}` : '/user/notifications',
      REVIEW: novelId ? `/author/novels/${novelId}` : '/user',
      AUTHOR_APPLY: '/user',
      AUTHOR_STATUS: '/user',
      AUTHOR_REJECTED: '/user?showAuthorReject=1',
      WITHDRAWAL: '/user/income',
      INCOME: '/user/income',
      CHAPTER_UPDATE:
        chapterId && novelId ? `/novel/${novelId}/chapter/${chapterId}` : novelId ? `/novel/${novelId}` : '/home',
      RATING: relatedId ? `/novel/${relatedId}` : '/home',
      FEEDBACK: relatedId ? `/user/feedback/${relatedId}` : '/user/feedback',
      COMMENT: novelId ? `/novel/${novelId}` : '/home',
      COMMENT_REPLY: novelId ? `/novel/${novelId}` : '/home',
      COMMENT_LIKE: novelId ? `/novel/${novelId}` : '/home',
      SUBSCRIBE: novelId ? `/novel/${novelId}` : '/home',
      NOVEL: relatedId ? `/novel/${relatedId}` : '/home',
      CHAPTER:
        chapterId && novelId ? `/novel/${novelId}/chapter/${chapterId}` : novelId ? `/novel/${novelId}` : '/home',
      PURCHASE: '/user/wallet',
      RECHARGE: '/user/wallet',
      NEWS: relatedId ? `/news/${relatedId}` : '/home',
    }

    const jumpPath = item.jumpPath || pathMap[relatedType] || pathMap[item.type] || '/user/notifications'
    router.push(jumpPath)
  }

  const getTypeIcon = (type) => {
    const icons = {
      SYSTEM: Promotion,
      REVIEW: Document,
      INCOME: Wallet,
      COMMENT: Message,
    }
    return icons[type] || Message
  }

  const getTypeClass = (type) => {
    const classes = {
      SYSTEM: 'icon-system',
      REVIEW: 'icon-review',
      INCOME: 'icon-income',
      COMMENT: 'icon-comment',
    }
    return classes[type] || ''
  }

  const formatTime = (time) => {
    if (!time) return ''
    const date = new Date(time)
    const now = new Date()
    const diff = now - date
    if (diff < 60000) return '刚刚'
    if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
    if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
    if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
    return date.toLocaleDateString()
  }

  const goToNotificationPage = () => {
    showPopover.value = false
    router.push('/user/notifications')
  }

  onMounted(() => {
    loadNotifications()
  })

  defineExpose({ loadNotifications, unreadCount })
</script>

<style scoped>
  .notification-badge {
    cursor: pointer;
  }

  .notification-panel {
    max-height: 400px;
  }

  .notification-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    border-bottom: 1px solid #ebeef5;
    font-weight: 500;
  }

  .notification-list {
    max-height: 300px;
    overflow-y: auto;
  }

  .empty-tip {
    text-align: center;
    padding: 40px 0;
    color: #909399;
  }

  .notification-item {
    display: flex;
    padding: 12px 16px;
    cursor: pointer;
    transition: background-color 0.2s;
  }

  .notification-item:hover {
    background-color: #f5f7fa;
  }

  .notification-item.unread {
    background-color: #ecf5ff;
  }

  .item-icon {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 12px;
    background-color: #f0f2f5;
  }

  .item-icon .icon-system {
    color: #409eff;
  }
  .item-icon .icon-review {
    color: #67c23a;
  }
  .item-icon .icon-income {
    color: #e6a23c;
  }
  .item-icon .icon-comment {
    color: #909399;
  }

  .item-content {
    flex: 1;
    min-width: 0;
  }

  .item-title {
    font-size: 14px;
    color: #303133;
    margin-bottom: 4px;
  }

  .item-desc {
    font-size: 12px;
    color: #909399;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .item-time {
    font-size: 12px;
    color: #c0c4cc;
    margin-top: 4px;
  }

  .notification-footer {
    text-align: center;
    padding: 12px;
    border-top: 1px solid #ebeef5;
  }
</style>

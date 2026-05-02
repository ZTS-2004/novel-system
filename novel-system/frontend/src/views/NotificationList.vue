<template>
  <div class="notification-list-container">
    <AppHeader site-name="小说网站" :show-search="false" :show-nav-buttons="true" />

    <main class="main-content">
      <div class="page-header">
        <h1 class="page-title">消息通知</h1>
        <div class="header-actions">
          <el-button v-if="unreadCount > 0" type="primary" @click="markAllRead">
            <el-icon><Check /></el-icon>
            全部已读
          </el-button>
        </div>
      </div>

      <div class="notification-tabs">
        <el-radio-group v-model="filterType" @change="handleTypeChange">
          <el-radio-button :value="null">全部</el-radio-button>
          <el-radio-button value="SYSTEM">系统通知</el-radio-button>
          <el-radio-button value="REVIEW">审核通知</el-radio-button>
          <el-radio-button value="INCOME">收益通知</el-radio-button>
          <el-radio-button value="COMMENT">评论通知</el-radio-button>
        </el-radio-group>
      </div>

      <div v-loading="loading" class="notification-list">
        <div v-if="notifications.length === 0 && !loading" class="empty-state">
          <el-empty description="暂无消息通知">
            <el-button type="primary" @click="$router.push('/home')">去阅读小说</el-button>
          </el-empty>
        </div>

        <div
          v-for="item in notifications"
          :key="item.id"
          :class="['notification-card', { unread: item.isRead === 0 }]"
          @click="handleNotificationClick(item)"
        >
          <div class="notification-icon">
            <el-icon :class="getTypeClass(item.type)">
              <component :is="getTypeIcon(item.type)" />
            </el-icon>
          </div>

          <div class="notification-content">
            <div class="notification-header">
              <span class="notification-title">{{ item.title }}</span>
              <el-tag v-if="item.isRead === 0" type="danger" size="small">未读</el-tag>
            </div>
            <div class="notification-body">
              {{ item.content }}
            </div>
            <div class="notification-footer">
              <span class="notification-time">{{ formatTime(item.createTime) }}</span>
              <span class="notification-type">{{ getTypeDescription(item.type) }}</span>
            </div>
          </div>

          <div class="notification-actions">
            <el-button v-if="item.isRead === 0" type="primary" link size="small" @click.stop="markAsRead(item)">
              标记已读
            </el-button>
            <el-button type="danger" link size="small" @click.stop="deleteNotification(item)">删除</el-button>
          </div>
        </div>
      </div>

      <div v-if="total > pageSize" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadNotifications"
        />
      </div>
    </main>
  </div>
</template>

<script setup>
  import { ref, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { Bell, Message, Document, Wallet, Promotion, Check, Delete, Warning } from '@element-plus/icons-vue'
  import request from '@/utils/request'
  import { API } from '@/utils/request'
  import AppHeader from '@/components/AppHeader.vue'

  const router = useRouter()

  const loading = ref(false)
  const notifications = ref([])
  const total = ref(0)
  const pageSize = ref(10)
  const currentPage = ref(1)
  const filterType = ref(null)
  const unreadCount = ref(0)

  const typeMap = {
    SYSTEM: { icon: Promotion, class: 'icon-system', desc: '系统通知' },
    REVIEW: { icon: Document, class: 'icon-review', desc: '审核通知' },
    INCOME: { icon: Wallet, class: 'icon-income', desc: '收益通知' },
    COMMENT: { icon: Message, class: 'icon-comment', desc: '评论通知' },
    AUTHOR_APPLY: { icon: Warning, class: 'icon-system', desc: '作者申请' },
    WITHDRAWAL: { icon: Wallet, class: 'icon-income', desc: '提现通知' },
    CHAPTER_UPDATE: { icon: Document, class: 'icon-review', desc: '章节更新' },
    FEEDBACK: { icon: Warning, class: 'icon-system', desc: '反馈通知' },
    PLATFORM_NEWS: { icon: Promotion, class: 'icon-system', desc: '平台公告' },
    AUTHOR_STATUS: { icon: Warning, class: 'icon-system', desc: '作者状态' },
    AUTHOR_REJECTED: { icon: Warning, class: 'icon-system', desc: '作者申请被拒绝' },
    RATING: { icon: Message, class: 'icon-comment', desc: '评分通知' },
    COMMENT_REPLY: { icon: Message, class: 'icon-comment', desc: '评论回复' },
    COMMENT_LIKE: { icon: Message, class: 'icon-comment', desc: '评论点赞' },
    SUBSCRIBE: { icon: Document, class: 'icon-review', desc: '订阅通知' },
    NOVEL: { icon: Document, class: 'icon-review', desc: '小说通知' },
    CHAPTER: { icon: Document, class: 'icon-review', desc: '章节通知' },
    PURCHASE: { icon: Wallet, class: 'icon-income', desc: '购买通知' },
    RECHARGE: { icon: Wallet, class: 'icon-income', desc: '充值通知' },
    NEWS: { icon: Promotion, class: 'icon-system', desc: '新闻通知' },
  }

  const getTypeIcon = (type) => {
    return typeMap[type]?.icon || Bell
  }

  const getTypeClass = (type) => {
    return typeMap[type]?.class || ''
  }

  const getTypeDescription = (type) => {
    return typeMap[type]?.desc || '通知'
  }

  const loadNotifications = async () => {
    loading.value = true
    try {
      const params = {
        page: currentPage.value,
        size: pageSize.value,
      }
      if (filterType.value) {
        params.type = filterType.value
      }

      console.log('[通知页面] 开始加载通知数据，参数:', params)

      const res = await request({
        method: 'GET',
        url: API.notification.list.path,
        params,
      })

      console.log('[通知页面] 通知数据加载成功:', res.data)

      notifications.value = res.data.records || []
      total.value = res.data.total || 0
      unreadCount.value = res.data.unreadCount || 0

      console.log('[通知页面] 数据绑定完成，通知数量:', notifications.value.length, '总数:', total.value, '未读:', unreadCount.value)
    } catch (error) {
      console.error('[通知页面] 加载通知失败', error)
      const errorMsg = error.response?.data?.message || error.message || '加载通知失败'
      ElMessage.error(errorMsg)
      
      // 如果是401错误，提示用户登录
      if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
        console.log('[通知页面] 用户未登录，显示空数据')
        notifications.value = []
        total.value = 0
        unreadCount.value = 0
      }
    } finally {
      loading.value = false
    }
  }

  const handleTypeChange = () => {
    currentPage.value = 1
    loadNotifications()
  }

  const markAsRead = async (item) => {
    try {
      console.log('[通知页面] 标记通知为已读，ID:', item.id)
      await request({
        method: 'PATCH',
        url: API.notification.markRead(item.id).path,
      })
      item.isRead = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
      console.log('[通知页面] 标记已读成功，未读数量:', unreadCount.value)
      ElMessage.success('已标记为已读')
    } catch (error) {
      console.error('[通知页面] 标记已读失败', error)
      ElMessage.error('操作失败')
    }
  }

  const markAllRead = async () => {
    try {
      await ElMessageBox.confirm('确定要将所有通知标记为已读吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      })

      console.log('[通知页面] 开始标记全部已读')
      await request({
        method: 'PATCH',
        url: API.notification.markAllRead.path,
      })

      notifications.value.forEach((item) => (item.isRead = 1))
      unreadCount.value = 0
      console.log('[通知页面] 全部标记已读成功')
      ElMessage.success('已全部标记为已读')
    } catch (error) {
      if (error !== 'cancel') {
        console.error('[通知页面] 标记全部已读失败', error)
        ElMessage.error('操作失败')
      }
    }
  }

  const deleteNotification = async (item) => {
    try {
      await ElMessageBox.confirm('确定要删除这条通知吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      })

      console.log('[通知页面] 开始删除通知，ID:', item.id)
      await request({
        method: 'DELETE',
        url: API.notification.delete(item.id).path,
      })

      notifications.value = notifications.value.filter((n) => n.id !== item.id)
      if (item.isRead === 0) {
        unreadCount.value = Math.max(0, unreadCount.value - 1)
      }
      total.value = Math.max(0, total.value - 1)
      console.log('[通知页面] 删除通知成功，剩余数量:', notifications.value.length)
      ElMessage.success('删除成功')
    } catch (error) {
      if (error !== 'cancel') {
        console.error('[通知页面] 删除通知失败', error)
        ElMessage.error('删除失败')
      }
    }
  }

  const handleNotificationClick = async (item) => {
    console.log('[通知页面] 点击通知，ID:', item.id, '类型:', item.type, '已读状态:', item.isRead)
    
    if (item.isRead === 0) {
      try {
        await request({
          method: 'PATCH',
          url: API.notification.markRead(item.id).path,
        })
        item.isRead = 1
        unreadCount.value = Math.max(0, unreadCount.value - 1)
        console.log('[通知页面] 点击通知自动标记已读成功')
      } catch (error) {
        console.error('[通知页面] 点击通知标记已读失败', error)
      }
    }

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
      AUTHOR_REJECTED: '/user',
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

  onMounted(() => {
    loadNotifications()
  })
</script>

<style scoped>
  .notification-list-container {
    min-height: 100vh;
    background: linear-gradient(135deg, #f5f7fa 0%, #e4e8f0 100%);
  }

  .main-content {
    max-width: 900px;
    margin: 0 auto;
    padding: 24px 16px;
  }

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
  }

  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #1e293b;
    margin: 0;
  }

  .header-actions {
    display: flex;
    gap: 12px;
  }

  .notification-tabs {
    margin-bottom: 20px;
  }

  .notification-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .notification-card {
    display: flex;
    align-items: flex-start;
    gap: 16px;
    padding: 20px;
    background: white;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
    cursor: pointer;
    transition: all 0.2s;
  }

  .notification-card:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
  }

  .notification-card.unread {
    background: linear-gradient(135deg, #ffffff 0%, #f0f7ff 100%);
    border-left: 3px solid #409eff;
  }

  .notification-icon {
    width: 48px;
    height: 48px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f5f7fa;
    border-radius: 12px;
    flex-shrink: 0;
  }

  .notification-icon .el-icon {
    font-size: 24px;
    color: #64748b;
  }

  .icon-system {
    color: #909399;
  }

  .icon-review {
    color: #e6a23c;
  }

  .icon-income {
    color: #67c23a;
  }

  .icon-comment {
    color: #409eff;
  }

  .notification-content {
    flex: 1;
    min-width: 0;
  }

  .notification-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
  }

  .notification-title {
    font-size: 16px;
    font-weight: 600;
    color: #1e293b;
  }

  .notification-body {
    font-size: 14px;
    color: #64748b;
    line-height: 1.6;
    margin-bottom: 8px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  .notification-footer {
    display: flex;
    justify-content: space-between;
    font-size: 12px;
    color: #94a3b8;
  }

  .notification-actions {
    display: flex;
    flex-direction: column;
    gap: 4px;
    opacity: 0;
    transition: opacity 0.2s;
  }

  .notification-card:hover .notification-actions {
    opacity: 1;
  }

  .empty-state {
    padding: 60px 0;
  }

  .pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: 24px;
  }

  @media (max-width: 768px) {
    .page-header {
      flex-direction: column;
      align-items: flex-start;
      gap: 12px;
    }

    .notification-card {
      flex-direction: column;
    }

    .notification-icon {
      width: 40px;
      height: 40px;
    }

    .notification-icon .el-icon {
      font-size: 20px;
    }

    .notification-actions {
      flex-direction: row;
      opacity: 1;
      width: 100%;
      justify-content: flex-end;
    }
  }
</style>

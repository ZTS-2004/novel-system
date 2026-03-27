<template>
  <div class="novel-detail-container">
    <AppHeader site-name="小说网站" :show-search="false" :show-nav-buttons="true" />

    <main class="main-content">
      <div v-if="loading" class="loading-wrapper">
        <el-skeleton :rows="10" animated />
      </div>

      <template v-else-if="novel">
        <section class="novel-hero">
          <div class="hero-content">
            <div class="novel-cover">
              <div class="cover-placeholder">
                <span class="cover-text">{{ novel.title?.charAt(0) || '小' }}</span>
              </div>
              <div class="novel-badge" v-if="novel.price === 0">免费</div>
              <div class="novel-badge paid" v-else>{{ novel.price }}阅币</div>
            </div>

            <div class="novel-details">
              <h1 class="novel-title">{{ novel.title }}</h1>

              <div class="novel-author">
                <el-icon><User /></el-icon>
                <span>{{ novel.authorName }}</span>
                <span class="divider">|</span>
                <span class="category">{{ novel.category }}</span>
              </div>

              <div class="novel-stats">
                <div class="stat-item">
                  <span class="stat-value">{{ formatNumber(novel.readCount) }}</span>
                  <span class="stat-label">阅读</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value">{{ novel.chapters?.length || 0 }}</span>
                  <span class="stat-label">章节</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value rating-value">{{ novel.rating?.toFixed(1) || '0.0' }}</span>
                  <span class="stat-label">评分</span>
                </div>
              </div>

              <div class="rating-section">
                <RatingStar :novel-id="novel.id" :rating="novel.rating || 0" :count="novel.ratingCount || 0" :interactive="true" />
              </div>

              <div class="action-buttons">
                <template v-if="!novel.isPurchased && novel.price > 0">
                  <el-button type="primary" size="large" class="primary-btn" @click="handlePurchase">
                    <el-icon><ShoppingCart /></el-icon>
                    立即购买
                  </el-button>
                </template>
                <template v-else>
                  <el-button type="primary" size="large" class="primary-btn" @click="startReading">
                    <el-icon><Reading /></el-icon>
                    开始阅读
                  </el-button>
                </template>
                <el-button
                  size="large"
                  class="secondary-btn"
                  @click="handleFavorite"
                >
                  <el-icon><Star /></el-icon>
                  {{ isFavorite ? '已收藏' : '加入书架' }}
                </el-button>
                <el-button
                  size="large"
                  class="secondary-btn"
                  @click="handleSubscribe"
                >
                  <el-icon><Bell /></el-icon>
                  {{ isSubscribed ? '已订阅' : '订阅' }}
                </el-button>
                
              </div>
            </div>
          </div>
        </section>

        <section class="intro-section">
          <h2 class="section-title">简介</h2>
          <p class="novel-intro">{{ novel.intro || '暂无简介' }}</p>
        </section>

        <section class="chapter-section">
          <div class="section-header">
            <h2 class="section-title">章节目录</h2>
            <span class="chapter-count">共{{ novel.chapters?.length || 0 }}章</span>
          </div>

          <div v-if="novel.chapters && novel.chapters.length > 0" class="chapter-list">
            <div
              v-for="chapter in novel.chapters"
              :key="chapter.id"
              class="chapter-item"
              @click="goChapter(chapter.id)"
            >
              <span class="chapter-order">第{{ chapter.chapterOrder }}章</span>
              <span class="chapter-title">{{ chapter.title }}</span>
              <el-icon class="chapter-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
          <el-empty v-else description="暂无章节" />
        </section>

        <section class="comment-section">
          <div class="section-header">
            <h2 class="section-title">评论区</h2>
            <span class="comment-count">共{{ commentsTotal }}条评论</span>
          </div>

          <div class="comment-input-wrapper">
            <el-input
              v-model="newComment"
              type="textarea"
              :rows="3"
              placeholder="写下你的评论..."
              maxlength="500"
              show-word-limit
            />
            <el-button type="primary" :loading="submitting" @click="submitComment" style="margin-top: 12px;">
              发表评论
            </el-button>
          </div>

          <div class="comments-list">
            <div v-if="commentsLoading" class="comments-loading">
              <el-skeleton :rows="3" animated />
            </div>
            <template v-else-if="comments.length > 0">
              <div v-for="comment in comments" :key="comment.id" class="comment-item">
                <div class="comment-avatar">{{ comment.username?.charAt(0) || '用' }}</div>
                <div class="comment-content">
                  <div class="comment-header">
                    <span class="comment-username">{{ comment.username }}</span>
                    <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
                  </div>
                  <p class="comment-text">{{ comment.content }}</p>
                  <div class="comment-actions">
                    <span class="action-btn" :class="{ liked: comment.isLiked }" @click="handleToggleLike(comment)">
                      <el-icon><Star /></el-icon>
                      {{ comment.likes || 0 }}
                    </span>
                    <span class="action-btn" @click="toggleReplyInput(comment.id)">
                      <el-icon><ChatDotRound /></el-icon>
                      回复
                    </span>
                    <span v-if="userStore.user?.id === comment.userId" class="action-btn delete" @click="deleteComment(comment.id)">
                      删除
                    </span>
                  </div>
                  <div v-if="comment.replies && comment.replies.length > 0" class="replies-section">
                    <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
                      <div class="reply-avatar">{{ reply.username?.charAt(0) || '用' }}</div>
                      <div class="reply-content">
                        <div class="reply-header">
                          <span class="reply-username">{{ reply.username }}</span>
                          <span v-if="reply.replyToUsername"> 回复 <b>{{ reply.replyToUsername }}</b></span>
                          <span class="reply-time">{{ formatTime(reply.createTime) }}</span>
                        </div>
                        <p class="reply-text">{{ reply.content }}</p>
                        <div class="reply-actions">
                          <span class="action-btn" :class="{ liked: reply.isLiked }" @click="handleToggleLike(reply)">
                            <el-icon><Star /></el-icon> {{ reply.likes || 0 }}
                          </span>
                          <span class="action-btn" @click="toggleReplyInput(comment.id, reply.username)">回复</span>
                        </div>
                      </div>
                    </div>
                    <div v-if="comment.replyCount > (comment.replies?.length || 0)" class="view-more-replies">
                      <el-button text size="small" @click="viewAllReplies(comment)">查看全部 {{ comment.replyCount }} 条回复</el-button>
                    </div>
                  </div>
                  <div v-if="replyTarget === comment.id" class="reply-input-wrapper">
                    <el-input v-model="replyContent" :placeholder="replyToUsername ? '回复 @' + replyToUsername : '写下你的回复...'" type="textarea" :rows="2" maxlength="500" show-word-limit />
                    <div class="reply-input-actions">
                      <el-button size="small" @click="cancelReply">取消</el-button>
                      <el-button size="small" type="primary" @click="submitReply(comment.id)">发送</el-button>
                    </div>
                  </div>
                </div>
              </div>
              <div v-if="comments.length < commentsTotal" class="load-more">
                <el-button text @click="loadMoreComments">加载更多评论</el-button>
              </div>
            </template>
            <el-empty v-else description="暂无评论，快来发表你的看法吧" />
          </div>
        </section>
      </template>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, ShoppingCart, Reading, Star, ArrowRight, ChatDotRound, Bell } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { API, formatTime } from '@/utils/request'
import { useUserStore } from '@/stores/user'
import RatingStar from '@/components/RatingStar.vue'
import AppHeader from '@/components/AppHeader.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const novel = ref(null)
const loading = ref(true)
const isFavorite = ref(false)
const isSubscribed = ref(false)

const loadNovelDetail = async () => {
  loading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.novels.detail(route.params.id).path
    })
    novel.value = res.data
    if (userStore.isLoggedIn) {
      loadFavoriteStatus()
      loadSubscriptionStatus()
    }
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const loadFavoriteStatus = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.favorites.check(route.params.id).path
    })
    isFavorite.value = res.data
  } catch (error) {
    console.error('加载收藏状态失败', error)
  }
}

const loadSubscriptionStatus = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.subscriptions.status(route.params.id).path
    })
    isSubscribed.value = res.data?.subscribed || false
  } catch (error) {
    console.error('加载订阅状态失败', error)
  }
}

const handleSubscribe = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    sessionStorage.setItem('redirectAfterLogin', route.fullPath)
    router.push('/login')
    return
  }
  try {
    if (isSubscribed.value) {
      await request({
        method: 'DELETE',
        url: API.subscriptions.unsubscribe(route.params.id).path
      })
      isSubscribed.value = false
      ElMessage.success('已取消订阅')
    } else {
      await request({
        method: 'POST',
        url: API.subscriptions.subscribe(route.params.id).path
      })
      isSubscribed.value = true
      ElMessage.success('订阅成功')
    }
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const handlePurchase = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    await ElMessageBox.confirm('确定购买此章节吗?', '购买确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request({
      method: 'POST',
      url: API.purchases.create.path,
      data: { novelId: route.params.id }
    })
    ElMessage.success('购买成功')
    loadNovelDetail()
  } catch (error) {
    if (error === 'cancel') return
    if (error.code === 4001 || error.message?.includes('余额不足')) {
      ElMessageBox.confirm('余额不足，是否前往充值?', '提示', {
        confirmButtonText: '去充值',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        sessionStorage.setItem('redirectAfterRecharge', route.fullPath)
        sessionStorage.setItem('pendingPurchaseNovelId', route.params.id)
        router.push('/user')
      }).catch(() => {})
    } else {
      ElMessage.error(error.message || '购买失败')
    }
  }
}

const handleFavorite = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    if (isFavorite.value) {
      await request({
        method: 'DELETE',
        url: API.favorites.remove(route.params.id).path
      })
      isFavorite.value = false
      ElMessage.success('已取消收藏')
    } else {
      await request({
        method: 'POST',
        url: API.favorites.add(route.params.id).path
      })
      isFavorite.value = true
      ElMessage.success('已加入书架')
    }
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const startReading = () => {
  if (novel.value.chapters && novel.value.chapters.length > 0) {
    router.push({
      name: 'ChapterContent',
      params: {
        novelId: novel.value.id,
        chapterId: novel.value.chapters[0].id
      }
    })
  }
}

const goChapter = (chapterId) => {
  if (!novel.value.isPurchased && novel.value.price > 0) {
    ElMessage.warning('请先购买小说')
    return
  }
  router.push({
    name: 'ChapterContent',
    params: {
      novelId: novel.value.id,
      chapterId: chapterId
    }
  })
}

const formatNumber = (num) => {
  if (!num) return '0'
  if (num >= 10000) return (num / 10000).toFixed(1) + '万'
  return num.toString()
}

const comments = ref([])
const commentsTotal = ref(0)
const commentsLoading = ref(false)
const commentsPage = ref(1)
const newComment = ref('')
const submitting = ref(false)
const replyTarget = ref(null)
const replyContent = ref('')
const replyToUsername = ref('')

const loadComments = async (page = 1) => {
  commentsLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.novels.comments(route.params.id).path,
      params: { page, size: 10 }
    })
    if (page === 1) {
      comments.value = res.data.records || []
    } else {
      comments.value = [...comments.value, ...(res.data.records || [])]
    }
    commentsTotal.value = res.data.total || 0
    commentsPage.value = page
  } catch (error) {
    console.error('加载评论失败', error)
  } finally {
    commentsLoading.value = false
  }
}

const loadMoreComments = () => {
  loadComments(commentsPage.value + 1)
}

const submitComment = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submitting.value = true
  try {
    await request({
      method: 'POST',
      url: API.novels.addComment(route.params.id).path,
      data: {
        novelId: route.params.id,
        content: newComment.value.trim()
      }
    })
    ElMessage.success('评论发表成功')
    newComment.value = ''
    loadComments(1)
  } catch (error) {
    ElMessage.error(error.message || '评论发表失败')
  } finally {
    submitting.value = false
  }
}

const handleToggleLike = async (item) => {
  try {
    const res = await request({
      method: 'POST',
      url: API.novels.likeComment(route.params.id, item.id).path
    })
    item.isLiked = res.data.liked
    item.likes = res.data.likes
  } catch (error) {
    ElMessage.error(error.message || '点赞失败')
  }
}

const toggleReplyInput = (commentId, toUsername) => {
  if (replyTarget.value === commentId) {
    cancelReply()
  } else {
    replyTarget.value = commentId
    replyToUsername.value = toUsername || ''
    replyContent.value = ''
  }
}

const cancelReply = () => {
  replyTarget.value = null
  replyContent.value = ''
  replyToUsername.value = ''
}

const submitReply = async (commentId) => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  try {
    await request({
      method: 'POST',
      url: API.novels.replyComment(route.params.id, commentId).path,
      data: { content: replyContent.value.trim() }
    })
    ElMessage.success('回复成功')
    cancelReply()
    loadComments(commentsPage.value)
  } catch (error) {
    ElMessage.error(error.message || '回复失败')
  }
}

const viewAllReplies = async (comment) => {
  try {
    const res = await request({
      method: 'GET',
      url: API.novels.getReplies(route.params.id, comment.id).path,
      params: { page: 1, size: 50 }
    })
    comment.replies = res.data.records
  } catch (error) {
    ElMessage.error('加载回复失败')
  }
}

const deleteComment = async (commentId) => {
  try {
    await ElMessageBox.confirm('确定删除此条评论吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request({
      method: 'DELETE',
      url: API.novels.deleteComment(route.params.id, commentId).path
    })
    ElMessage.success('删除成功')
    comments.value = comments.value.filter(c => c.id !== commentId)
    commentsTotal.value--
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

onMounted(() => {
  loadNovelDetail()
  loadComments(1)
})
</script>

<style scoped>
.novel-detail-container {
  min-height: 100vh;
  background: var(--bg-primary);
}

.header {
  background: var(--bg-header);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 20px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  text-decoration: none;
}

.main-content {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px;
}

.loading-wrapper {
  padding: 40px 0;
}

.novel-hero {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 32px;
  margin-bottom: 24px;
}

.hero-content {
  display: flex;
  gap: 32px;
}

.novel-cover {
  position: relative;
  width: 160px;
  height: 220px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-text {
  font-size: 64px;
  font-weight: 700;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.novel-badge {
  position: absolute;
  top: 0;
  right: 0;
  background: #67c23a;
  color: white;
  padding: 4px 12px;
  font-size: 12px;
  border-radius: 0 8px 0 8px;
}

.novel-badge.paid {
  background: #e6a23c;
}

.novel-details {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.novel-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 12px 0;
}

.novel-author {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
  margin-bottom: 20px;
}

.novel-author .divider {
  color: var(--border-color);
}

.category {
  background: var(--bg-tag);
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.novel-stats {
  display: flex;
  gap: 24px;
  margin-bottom: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
}

.rating-value {
  color: #f56c6c;
}

.stat-label {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
}

.rating-section {
  margin-bottom: 20px;
}

.action-buttons {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.primary-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.primary-btn:hover {
  opacity: 0.9;
}

.secondary-btn {
  background: var(--bg-tag);
  border: 1px solid var(--border-color);
}

.intro-section {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 12px 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.novel-intro {
  color: var(--text-secondary);
  line-height: 1.8;
  margin: 0;
}

.chapter-section {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
}

.chapter-count {
  color: var(--text-secondary);
  font-size: 14px;
}

.chapter-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.chapter-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: var(--bg-primary);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.chapter-item:hover {
  background: var(--bg-tag);
}

.chapter-order {
  color: var(--text-secondary);
  font-size: 14px;
  width: 80px;
}

.chapter-title {
  flex: 1;
  color: var(--text-primary);
}

.chapter-arrow {
  color: var(--text-secondary);
}

.comment-section {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 24px;
}

.comment-count {
  color: var(--text-secondary);
  font-size: 14px;
}

.comment-input-wrapper {
  margin-bottom: 24px;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comments-loading {
  padding: 20px 0;
}

.comment-item {
  display: flex;
  gap: 12px;
}

.comment-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  flex-shrink: 0;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-username {
  font-weight: 600;
  color: var(--text-primary);
}

.comment-time {
  color: var(--text-secondary);
  font-size: 12px;
}

.comment-text {
  color: var(--text-secondary);
  line-height: 1.6;
  margin: 0 0 8px 0;
}

.comment-actions {
  display: flex;
  gap: 16px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: color 0.2s;
}

.action-btn:hover {
  color: var(--text-primary);
}

.action-btn.liked {
  color: #f56c6c;
}

.action-btn.delete {
  color: #f56c6c;
}

.replies-section {
  margin-top: 12px;
  padding-left: 16px;
  border-left: 2px solid var(--border-color);
}

.reply-item {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.reply-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
}

.reply-content {
  flex: 1;
}

.reply-header {
  font-size: 13px;
  margin-bottom: 4px;
}

.reply-username {
  font-weight: 600;
  color: var(--text-primary);
}

.reply-time {
  color: var(--text-secondary);
  font-size: 12px;
  margin-left: 8px;
}

.reply-text {
  color: var(--text-secondary);
  line-height: 1.5;
  margin: 0;
  font-size: 13px;
}

.reply-actions {
  display: flex;
  gap: 12px;
  margin-top: 4px;
}

.view-more-replies {
  margin-top: 8px;
}

.reply-input-wrapper {
  margin-top: 12px;
}

.reply-input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 8px;
}

.load-more {
  text-align: center;
  padding: 16px 0;
}

@media (max-width: 640px) {
  .hero-content {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .novel-cover {
    width: 140px;
    height: 190px;
  }

  .novel-title {
    font-size: 22px;
  }

  .novel-stats {
    justify-content: center;
  }

  .action-buttons {
    justify-content: center;
  }
}
</style>

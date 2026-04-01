<template>
  <div class="comment-section">
    <div class="comment-header">
      <h3 class="section-title">
        评论 <span class="comment-count">({{ total }})</span>
      </h3>
      <div class="sort-options">
        <el-radio-group
          v-model="sort"
          size="small"
          @change="handleSortChange"
        >
          <el-radio-button value="desc">
            最新
          </el-radio-button>
          <el-radio-button value="asc">
            最早
          </el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <div class="comment-input-wrapper">
      <div class="user-avatar">
        <div
          v-if="!userStore.userInfo?.avatar"
          class="avatar-placeholder"
        >
          <span>{{ userStore.userInfo?.username?.charAt(0) || '游' }}</span>
        </div>
        <el-avatar
          v-else
          :src="userStore.userInfo.avatar"
          :size="40"
        />
      </div>
      <div class="input-area">
        <el-input
          v-model="commentContent"
          type="textarea"
          :rows="3"
          :placeholder="replyTo ? `回复 @${replyToUsername}...` : '发表你的看法...'"
          maxlength="1000"
          show-word-limit
          :disabled="!userStore.isLoggedIn"
        />
        <div class="input-actions">
          <el-button
            v-if="replyTo"
            type="text"
            @click="cancelReply"
          >
            取消回复
          </el-button>
          <el-button
            type="primary"
            :loading="submitting"
            :disabled="!commentContent.trim() || !userStore.isLoggedIn"
            @click="submitComment"
          >
            {{ submitting ? '发布中...' : '发表评论' }}
          </el-button>
        </div>
      </div>
    </div>

    <div
      v-if="loading"
      class="comment-loading"
    >
      <el-skeleton
        :rows="3"
        animated
      />
    </div>

    <div
      v-else-if="comments.length > 0"
      class="comment-list"
    >
      <div
        v-for="comment in comments"
        :key="comment.id"
        class="comment-item"
      >
        <div class="comment-avatar">
          <div
            v-if="!comment.avatar"
            class="avatar-placeholder"
          >
            <span>{{ comment.username?.charAt(0) || '游' }}</span>
          </div>
          <el-avatar
            v-else
            :src="comment.avatar"
            :size="40"
          />
        </div>
        <div class="comment-body">
          <div class="comment-meta">
            <span class="username">{{ comment.penName || comment.username }}</span>
            <span class="time">{{ formatTime(comment.createTime) }}</span>
          </div>
          <div
            class="comment-content"
            v-html="comment.content"
          />
          <div class="comment-actions">
            <button
              class="action-btn"
              :class="{ active: comment.isLiked }"
              @click="toggleLike(comment)"
            >
              <el-icon><component :is="comment.isLiked ? 'Star' : 'Star'" /></el-icon>
              <span>{{ comment.likeCount || 0 }}</span>
            </button>
            <button
              class="action-btn"
              :disabled="!userStore.isLoggedIn"
              @click="startReply(comment)"
            >
              <el-icon><ChatDotRound /></el-icon>
              <span>回复</span>
            </button>
            <button
              v-if="canDelete(comment)"
              class="action-btn delete"
              @click="deleteComment(comment)"
            >
              <el-icon><Delete /></el-icon>
              <span>删除</span>
            </button>
            <button
              v-if="userStore.isLoggedIn && !isOwnComment(comment)"
              class="action-btn report"
              @click="reportComment(comment)"
            >
              <el-icon><Warning /></el-icon>
              <span>举报</span>
            </button>
          </div>

          <div
            v-if="comment.replies && comment.replies.length > 0"
            class="replies-section"
          >
            <div
              v-for="reply in comment.replies"
              :key="reply.id"
              class="reply-item"
            >
              <div class="reply-avatar">
                <div
                  v-if="!reply.avatar"
                  class="avatar-placeholder small"
                >
                  <span>{{ reply.username?.charAt(0) || '游' }}</span>
                </div>
                <el-avatar
                  v-else
                  :src="reply.avatar"
                  :size="32"
                />
              </div>
              <div class="reply-body">
                <div class="comment-meta">
                  <span class="username">{{ reply.penName || reply.username }}</span>
                  <span class="time">{{ formatTime(reply.createTime) }}</span>
                </div>
                <div
                  class="comment-content"
                  v-html="reply.content"
                />
                <div class="comment-actions">
                  <button
                    v-if="canDelete(reply)"
                    class="action-btn delete"
                    @click="deleteComment(reply)"
                  >
                    <el-icon><Delete /></el-icon>
                    <span>删除</span>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-empty
      v-else
      description="暂无评论，来发表第一看法吧~"
    />

    <div
      v-if="total > pageSize"
      class="pagination-wrapper"
    >
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadComments"
      />
    </div>

    <FeedbackDialog ref="feedbackDialogRef" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotRound, Delete, Star, Warning } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { formatTime } from '@/utils/request'
import request from '@/utils/request'
import FeedbackDialog from '@/components/FeedbackDialog.vue'

const props = defineProps({
  novelId: {
    type: [Number, String],
    required: true
  }
})

const userStore = useUserStore()

const comments = ref([])
const loading = ref(false)
const submitting = ref(false)
const commentContent = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const sort = ref('desc')
const replyTo = ref(null)
const replyToUsername = ref('')
const feedbackDialogRef = ref(null)

const reportComment = (comment) => {
  feedbackDialogRef.value?.open({
    type: 'COMMENT',
    targetId: comment.id,
    targetTitle: '评论：' + (comment.content?.replace(/<[^>]+>/g, '').substring(0, 30) || '') + '...'
  })
}

const isOwnComment = (comment) => {
  return userStore.userInfo?.id === comment.userId
}

const loadComments = async () => {
  loading.value = true
  try {
    const res = await request({
      url: `/novels/${props.novelId}/comments`,
      method: 'GET',
      params: {
        page: currentPage.value,
        size: pageSize.value,
        sort: sort.value
      }
    })
    if (res.code === 200) {
      comments.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载评论失败:', error)
  } finally {
    loading.value = false
  }
}

const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  submitting.value = true
  try {
    const res = await request({
      url: `/novels/${props.novelId}/comments`,
      method: 'POST',
      data: {
        content: commentContent.value,
        parentId: replyTo.value
      }
    })
    if (res.code === 201 || res.code === 200) {
      ElMessage.success('评论发布成功')
      commentContent.value = ''
      replyTo.value = null
      replyToUsername.value = ''
      currentPage.value = 1
      loadComments()
    } else {
      ElMessage.error(res.message || '评论发布失败')
    }
  } catch (error) {
    ElMessage.error(error.message || '评论发布失败')
  } finally {
    submitting.value = false
  }
}

const toggleLike = async (comment) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    if (comment.isLiked) {
      await request({
        url: `/novels/${props.novelId}/comments/${comment.id}/like`,
        method: 'DELETE'
      })
      comment.isLiked = false
      comment.likeCount = Math.max(0, (comment.likeCount || 0) - 1)
    } else {
      await request({
        url: `/novels/${props.novelId}/comments/${comment.id}/like`,
        method: 'POST'
      })
      comment.isLiked = true
      comment.likeCount = (comment.likeCount || 0) + 1
    }
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const startReply = (comment) => {
  replyTo.value = comment.id
  replyToUsername.value = comment.penName || comment.username
  document.querySelector('.comment-input-wrapper .el-textarea__inner')?.focus()
}

const cancelReply = () => {
  replyTo.value = null
  replyToUsername.value = ''
}

const deleteComment = async (comment) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条评论吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const res = await request({
      url: `/novels/${props.novelId}/comments/${comment.id}`,
      method: 'DELETE'
    })
    if (res.code === 204 || res.code === 200) {
      ElMessage.success('删除成功')
      loadComments()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const canDelete = (comment) => {
  if (!userStore.isLoggedIn) return false
  const userId = userStore.userInfo?.id
  const role = userStore.userInfo?.role
  return comment.userId === userId || role === 'ADMIN'
}

const handleSortChange = () => {
  currentPage.value = 1
  loadComments()
}

onMounted(() => {
  loadComments()
})
</script>

<style scoped>
.comment-section {
  padding: 20px 0;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  color: #303133;
}

.comment-count {
  color: #909399;
  font-weight: normal;
}

.sort-options {
  display: flex;
  gap: 10px;
}

.comment-input-wrapper {
  display: flex;
  gap: 15px;
  margin-bottom: 30px;
}

.user-avatar {
  flex-shrink: 0;
}

.avatar-placeholder {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
  gap: 10px;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.comment-loading {
  padding: 20px 0;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  display: flex;
  gap: 15px;
}

.comment-body {
  flex: 1;
}

.comment-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.username {
  font-weight: 600;
  color: #303133;
}

.time {
  color: #909399;
  font-size: 12px;
}

.comment-content {
  color: #606266;
  line-height: 1.8;
  margin-bottom: 10px;
  white-space: pre-wrap;
  word-break: break-word;
}

.comment-actions {
  display: flex;
  gap: 20px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  background: none;
  border: none;
  color: #909399;
  cursor: pointer;
  font-size: 13px;
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.2s;
}

.action-btn:hover {
  color: #409eff;
  background: #f5f7fa;
}

.action-btn.active {
  color: #ff9800;
}

.action-btn.delete:hover {
  color: #f56c6c;
  background: #fef0f0;
}

.replies-section {
  margin-top: 15px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.reply-item {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.reply-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.reply-avatar {
  flex-shrink: 0;
}

.reply-body {
  flex: 1;
}

.reply-body .comment-content {
  margin-bottom: 5px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media (max-width: 768px) {
  .comment-input-wrapper {
    flex-direction: column;
  }

  .user-avatar {
    display: flex;
    justify-content: center;
  }

  .comment-header {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }

  .comment-actions {
    flex-wrap: wrap;
  }
}

.action-btn.report {
  color: var(--warning-color, #e6a23c);
}
</style>

<template>
  <div class="feedback-history-container">
    <AppHeader
      site-name="小说网站"
      :show-search="false"
      :show-nav-buttons="true"
    />

    <main class="main-content">
      <div class="page-header">
        <h1 class="page-title">
          我的反馈
        </h1>
        <el-button
          type="primary"
          @click="$router.push('/home')"
        >
          <el-icon><Plus /></el-icon>
          提交新反馈
        </el-button>
      </div>

      <div class="feedback-tabs">
        <el-radio-group
          v-model="filterStatus"
          @change="handleFilterChange"
        >
          <el-radio-button :value="null">
            全部
          </el-radio-button>
          <el-radio-button :value="0">
            待处理
          </el-radio-button>
          <el-radio-button :value="1">
            处理中
          </el-radio-button>
          <el-radio-button :value="2">
            已处理
          </el-radio-button>
          <el-radio-button :value="3">
            已驳回
          </el-radio-button>
        </el-radio-group>
      </div>

      <div
        v-loading="loading"
        class="feedback-list"
      >
        <div
          v-if="feedbacks.length === 0 && !loading"
          class="empty-state"
        >
          <el-empty description="暂无反馈记录">
            <el-button
              type="primary"
              @click="$router.push('/home')"
            >
              去阅读小说
            </el-button>
          </el-empty>
        </div>

        <div
          v-for="feedback in feedbacks"
          :key="feedback.id"
          class="feedback-card"
          @click="viewDetail(feedback)"
        >
          <div class="feedback-header">
            <div class="feedback-type">
              <el-tag
                :type="getTypeTagType(feedback.type)"
                size="small"
              >
                {{ feedback.typeDescription }}
              </el-tag>
              <el-tag
                v-if="feedback.priority === 1"
                type="danger"
                size="small"
                effect="dark"
              >
                紧急
              </el-tag>
            </div>
            <div class="feedback-status">
              <el-tag
                :type="getStatusTagType(feedback.status)"
                size="small"
              >
                {{ feedback.statusDescription }}
              </el-tag>
            </div>
          </div>

          <div class="feedback-target">
            <span class="target-label">反馈对象：</span>
            <span class="target-value">{{ feedback.targetTitle }}</span>
          </div>

          <div class="feedback-content">
            <p class="content-text">
              {{ feedback.content }}
            </p>
          </div>

          <div
            v-if="feedback.images"
            class="feedback-images"
          >
            <el-image
              v-for="(img, idx) in feedback.images.split(',')"
              :key="idx"
              :src="getFileUrl(img)"
              :preview-src-list="feedback.images.split(',').map(i => getFileUrl(i))"
              fit="cover"
              class="feedback-image"
            />
          </div>

          <div class="feedback-footer">
            <span class="feedback-time">提交时间：{{ formatTime(feedback.createdTime) }}</span>
            <span
              v-if="feedback.handleTime"
              class="feedback-time"
            >处理时间：{{ formatTime(feedback.handleTime) }}</span>
          </div>

          <div
            v-if="feedback.handleResult"
            class="feedback-result"
          >
            <div class="result-header">
              <el-icon><SuccessFilled /></el-icon>
              <span>处理结果</span>
            </div>
            <p class="result-content">
              {{ feedback.handleResult }}
            </p>
          </div>
        </div>
      </div>

      <div
        v-if="total > pageSize"
        class="pagination-wrapper"
      >
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadFeedbacks"
        />
      </div>
    </main>

    <el-dialog
      v-model="showDetail"
      title="反馈详情"
      width="600px"
    >
      <div
        v-if="currentFeedback"
        class="detail-content"
      >
        <div class="detail-row">
          <span class="detail-label">反馈类型：</span>
          <el-tag
            :type="getTypeTagType(currentFeedback.type)"
            size="small"
          >
            {{ currentFeedback.typeDescription }}
          </el-tag>
        </div>
        <div class="detail-row">
          <span class="detail-label">反馈对象：</span>
          <span class="detail-value">{{ currentFeedback.targetTitle }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">优先级：</span>
          <el-tag
            :type="currentFeedback.priority === 1 ? 'danger' : 'info'"
            size="small"
          >
            {{ currentFeedback.priorityDescription }}
          </el-tag>
        </div>
        <div class="detail-row">
          <span class="detail-label">状态：</span>
          <el-tag
            :type="getStatusTagType(currentFeedback.status)"
            size="small"
          >
            {{ currentFeedback.statusDescription }}
          </el-tag>
        </div>
        <div class="detail-row">
          <span class="detail-label">提交时间：</span>
          <span class="detail-value">{{ formatTime(currentFeedback.createdTime) }}</span>
        </div>
        <div
          v-if="currentFeedback.handleTime"
          class="detail-row"
        >
          <span class="detail-label">处理时间：</span>
          <span class="detail-value">{{ formatTime(currentFeedback.handleTime) }}</span>
        </div>
        <div
          v-if="currentFeedback.handlerName"
          class="detail-row"
        >
          <span class="detail-label">处理人：</span>
          <span class="detail-value">{{ currentFeedback.handlerName }}</span>
        </div>
        <div class="detail-section">
          <span class="detail-label">问题描述：</span>
          <div class="detail-content-box">
            {{ currentFeedback.content }}
          </div>
        </div>
        <div
          v-if="currentFeedback.images"
          class="detail-section"
        >
          <span class="detail-label">截图凭证：</span>
          <div class="detail-images">
            <el-image
              v-for="(img, idx) in currentFeedback.images.split(',')"
              :key="idx"
              :src="getFileUrl(img)"
              :preview-src-list="currentFeedback.images.split(',').map(i => getFileUrl(i))"
              fit="cover"
              class="detail-image"
            />
          </div>
        </div>
        <div
          v-if="currentFeedback.handleResult"
          class="detail-section"
        >
          <span class="detail-label">处理结果：</span>
          <div class="detail-result">
            {{ currentFeedback.handleResult }}
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, SuccessFilled } from '@element-plus/icons-vue'
import AppHeader from '@/components/AppHeader.vue'
import request from '@/utils/request'
import { API, formatTime, getFileUrl } from '@/utils/request'

const router = useRouter()

const loading = ref(false)
const feedbacks = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterStatus = ref(null)
const showDetail = ref(false)
const currentFeedback = ref(null)

const typeTagMap = {
  NOVEL: 'danger',
  CHAPTER: 'warning',
  COMMENT: 'info',
  ORDER: 'success'
}

const statusTagMap = {
  0: 'warning',
  1: 'primary',
  2: 'success',
  3: 'info'
}

const getTypeTagType = (type) => typeTagMap[type] || 'info'
const getStatusTagType = (status) => statusTagMap[status] || 'info'

const loadFeedbacks = async () => {
  loading.value = true
  try {
    const res = await request({
      url: API.feedback.myList.path,
      method: 'GET',
      params: {
        page: currentPage.value,
        size: pageSize.value,
        status: filterStatus.value
      }
    })
    if (res.code === 200) {
      feedbacks.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error(error.message || '加载反馈列表失败')
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  currentPage.value = 1
  loadFeedbacks()
}

const viewDetail = (feedback) => {
  currentFeedback.value = feedback
  showDetail.value = true
}

onMounted(() => {
  loadFeedbacks()
})
</script>

<style scoped>
.feedback-history-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8f0 100%);
}

.main-content {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px;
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
  color: #303133;
}

.feedback-tabs {
  margin-bottom: 20px;
}

.feedback-list {
  min-height: 200px;
}

.feedback-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.feedback-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.feedback-type {
  display: flex;
  gap: 8px;
}

.feedback-target {
  margin-bottom: 12px;
}

.target-label {
  color: #909399;
  font-size: 14px;
}

.target-value {
  color: #409eff;
  font-weight: 500;
}

.feedback-content {
  margin-bottom: 12px;
}

.content-text {
  color: #606266;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.feedback-images {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.feedback-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
}

.feedback-footer {
  display: flex;
  gap: 20px;
  color: #c0c4cc;
  font-size: 12px;
}

.feedback-result {
  margin-top: 16px;
  padding: 12px;
  background: #f0f9eb;
  border-radius: 4px;
  border-left: 3px solid #67c23a;
}

.result-header {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #67c23a;
  font-weight: 500;
  margin-bottom: 8px;
}

.result-content {
  color: #606266;
  line-height: 1.6;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.empty-state {
  padding: 60px 0;
}

.detail-content {
  padding: 10px 0;
}

.detail-row {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.detail-label {
  color: #909399;
  width: 100px;
  flex-shrink: 0;
}

.detail-value {
  color: #303133;
}

.detail-section {
  margin-bottom: 16px;
}

.detail-content-box {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  color: #606266;
  line-height: 1.6;
  white-space: pre-wrap;
}

.detail-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.detail-image {
  width: 120px;
  height: 120px;
  border-radius: 4px;
}

.detail-result {
  background: #f0f9eb;
  padding: 12px;
  border-radius: 4px;
  color: #67c23a;
  line-height: 1.6;
  white-space: pre-wrap;
}
</style>

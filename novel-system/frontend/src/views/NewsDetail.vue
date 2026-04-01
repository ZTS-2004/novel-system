<template>
  <div class="news-detail-page">
    <AppHeader
      site-name="墨韵书阁"
      :show-search="true"
    />

    <div
      v-loading="loading"
      class="news-container"
    >
      <div
        v-if="news"
        class="news-content"
      >
        <div class="news-header">
          <h1 class="news-title">
            {{ news.title }}
          </h1>
          <div class="news-meta">
            <el-tag size="small">
              {{ news.category || '新闻' }}
            </el-tag>
            <span class="meta-item">
              <el-icon><Clock /></el-icon>
              {{ formatDateTime(news.publishTime) }}
            </span>
            <span class="meta-item">
              <el-icon><View /></el-icon>
              {{ news.viewCount || 0 }} 次浏览
            </span>
          </div>
        </div>

        <el-divider />

        <div class="news-body">
          <div
            v-if="news.summary"
            class="news-summary"
          >
            <div class="summary-box">
              <strong>摘要：</strong>{{ news.summary }}
            </div>
          </div>

          <div
            v-if="news.content"
            class="news-text"
          >
            <p style="white-space: pre-wrap; line-height: 1.8;">
              {{ news.content }}
            </p>
          </div>
        </div>

        <div class="news-footer">
          <el-button
            type="primary"
            @click="$router.push('/home')"
          >
            <el-icon><Back /></el-icon>
            返回首页
          </el-button>
        </div>
      </div>

      <div
        v-else-if="!loading"
        class="empty-state"
      >
        <el-empty description="新闻不存在或已下架">
          <el-button
            type="primary"
            @click="$router.push('/home')"
          >
            返回首页
          </el-button>
        </el-empty>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Clock, View, Back } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { API } from '@/utils/request'

const route = useRoute()
const news = ref(null)
const loading = ref(true)

const formatDateTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const loadNews = async () => {
  loading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.news.detail(route.params.id).path
    })
    if (res.code === 200) {
      news.value = res.data
    }
  } catch (error) {
    console.error('加载新闻详情失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadNews()
})
</script>

<style scoped>
.news-detail-page {
  min-height: 100vh;
  background: #f5f5f0;
}

.news-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 40px 20px;
}

.news-content {
  background: #fff;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.news-header {
  margin-bottom: 24px;
}

.news-title {
  font-size: 28px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 16px;
  line-height: 1.4;
}

.news-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  color: #666;
  font-size: 14px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.news-body {
  margin: 24px 0;
}

.news-summary {
  margin-bottom: 24px;
}

.summary-box {
  background: #f9f9f9;
  border-left: 4px solid #1a6e4f;
  padding: 16px 20px;
  border-radius: 4px;
  color: #333;
  line-height: 1.6;
}

.news-text {
  color: #333;
  font-size: 16px;
  line-height: 1.8;
}

.news-footer {
  margin-top: 40px;
  padding-top: 24px;
  border-top: 1px solid #eaeaea;
}

.empty-state {
  background: #fff;
  border-radius: 12px;
  padding: 80px 20px;
  text-align: center;
}
</style>

<template>
  <div
    v-if="newsItems.length > 0"
    class="news-carousel"
  >
    <div
      class="carousel-container"
      @mouseenter="stopAutoPlay"
      @mouseleave="startAutoPlay"
    >
      <div
        class="carousel-track"
        :style="{ transform: `translateX(-${currentIndex * 100}%)` }"
      >
        <div
          v-for="news in newsItems"
          :key="news.id"
          class="carousel-slide"
          @click="handleClick(news)"
        >
          <div class="slide-card">
            <div class="slide-image-wrapper">
              <img
                v-if="news.coverImage"
                :src="getFileUrl(news.coverImage)"
                :alt="news.title"
                class="slide-image"
              >
              <div v-else class="slide-image-placeholder">
                <el-icon :size="48"><Picture /></el-icon>
              </div>
            </div>
            <div class="slide-content">
              <div class="slide-header">
                <el-tag
                  :type="getCategoryType(news.category)"
                  size="small"
                  class="slide-badge"
                >
                  {{ news.category || '新闻' }}
                </el-tag>
                <span v-if="news.isCarousel === 1" class="carousel-tag">
                  <el-icon><Star /></el-icon> 精选
                </span>
              </div>
              <h3 class="slide-title">
                {{ news.title }}
              </h3>
              <p v-if="news.summary" class="slide-summary">
                {{ news.summary }}
              </p>
              <div class="slide-footer">
                <span class="slide-time">
                  <el-icon><Clock /></el-icon>
                  {{ formatDateTime(news.publishTime) }}
                </span>
                <span class="slide-views">
                  <el-icon><View /></el-icon>
                  {{ news.viewCount || 0 }} 浏览
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div
        v-if="newsItems.length > 1"
        class="carousel-indicators"
      >
        <span
          v-for="(_, index) in newsItems"
          :key="index"
          :class="['indicator', { active: index === currentIndex }]"
          @click="goToSlide(index)"
        />
      </div>

      <button
        v-if="newsItems.length > 1"
        class="carousel-btn prev"
        @click="prevSlide"
      >
        <el-icon><ArrowLeft /></el-icon>
      </button>
      <button
        v-if="newsItems.length > 1"
        class="carousel-btn next"
        @click="nextSlide"
      >
        <el-icon><ArrowRight /></el-icon>
      </button>
    </div>

    <el-dialog
      v-model="showDetail"
      :title="currentNews?.title"
      width="800px"
      destroy-on-close
    >
      <div
        v-if="currentNews"
        class="detail-content"
      >
        <div
          v-if="currentNews.coverImage"
          class="detail-cover"
        >
          <img
            :src="getFileUrl(currentNews.coverImage)"
            :alt="currentNews.title"
          >
        </div>
        <div class="detail-header">
          <h2 class="detail-title">
            {{ currentNews.title }}
          </h2>
          <div class="detail-meta">
            <el-tag size="small">
              {{ currentNews.category || '新闻' }}
            </el-tag>
            <span class="detail-time">{{ formatDateTime(currentNews.publishTime) }}</span>
            <span class="detail-views">浏览 {{ currentNews.viewCount || 0 }} 次</span>
          </div>
        </div>
        <el-divider />
        <div class="detail-body">
          <p
            v-if="currentNews.summary"
            class="detail-summary"
          >
            <strong>摘要：</strong>{{ currentNews.summary }}
          </p>
          <div
            v-if="currentNews.content"
            class="detail-text"
          >
            <p style="white-space: pre-wrap;">
              {{ currentNews.content }}
            </p>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showDetail = false">
          关闭
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, ArrowRight, Picture, Star, Clock, View } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { API } from '@/utils/request'

const router = useRouter()
const newsItems = ref([])
const currentIndex = ref(0)
const showDetail = ref(false)
const currentNews = ref(null)
let autoPlayTimer = null

const getFileUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  if (url.startsWith('/uploads')) return url.replace('/uploads', '/api/upload')
  if (url.startsWith('/upload')) return `/api${url}`
  const normalizedPath = url.startsWith('/') ? url.slice(1) : url
  return `/api/upload/${normalizedPath}`
}

const getCategoryType = (category) => {
  const typeMap = {
    '平台公告': 'danger',
    '活动公告': 'warning',
    '作者福利': 'success',
    '其他': 'info'
  }
  return typeMap[category] || ''
}

const loadNews = async () => {
  try {
    console.log('请求URL:', API.news.carousel.path)
    const res = await request({
      method: 'GET',
      url: API.news.carousel.path
    })
    console.log('响应数据:', res)
    if (res.code === 200 && res.data) {
      let items = []
      if (Array.isArray(res.data)) {
        items = res.data
      } else if (res.data.records && Array.isArray(res.data.records)) {
        items = res.data.records
      }
      newsItems.value = items
    }
  } catch (error) {
    console.error('加载轮播新闻失败', error)
    ElMessage.error('加载新闻数据失败，请稍后重试')
  }
}

const goToSlide = (index) => {
  currentIndex.value = index
}

const prevSlide = () => {
  currentIndex.value = currentIndex.value === 0
    ? newsItems.value.length - 1
    : currentIndex.value - 1
}

const nextSlide = () => {
  currentIndex.value = currentIndex.value >= newsItems.value.length - 1
    ? 0
    : currentIndex.value + 1
}

const startAutoPlay = () => {
  if (newsItems.value.length <= 1) return
  stopAutoPlay()
  autoPlayTimer = setInterval(nextSlide, 3000)
}

const stopAutoPlay = () => {
  if (autoPlayTimer) {
    clearInterval(autoPlayTimer)
    autoPlayTimer = null
  }
}

const handleClick = (news) => {
  if (news.redirectUrl) {
    if (news.redirectUrl.startsWith('http')) {
      window.open(news.redirectUrl, '_blank')
    } else {
      router.push(news.redirectUrl)
    }
  } else {
    currentNews.value = news
    showDetail.value = true
  }
}

const formatDateTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  loadNews().then(() => {
    startAutoPlay()
  })
})

onUnmounted(() => {
  stopAutoPlay()
})
</script>

<style scoped>
.news-carousel {
  width: 100%;
  height: 100%;
}

.carousel-container {
  position: relative;
  width: 100%;
  height: 100%;
  min-height: 280px;
  overflow: hidden;
  border-radius: 12px;
  background: linear-gradient(135deg, #1a6e4f 0%, #2d8f6f 100%);
}

.carousel-track {
  display: flex;
  transition: transform 0.5s ease-in-out;
  height: 100%;
}

.carousel-slide {
  min-width: 100%;
  height: 100%;
  cursor: pointer;
  padding: 16px;
  box-sizing: border-box;
}

.slide-card {
  display: flex;
  height: 100%;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.carousel-slide:hover .slide-card {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.slide-image-wrapper {
  width: 45%;
  height: 100%;
  flex-shrink: 0;
  background: #f5f7fa;
}

.slide-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.slide-image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
}

.slide-content {
  flex: 1;
  padding: 24px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.slide-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.slide-badge {
  font-size: 12px;
}

.carousel-tag {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #e6a23c;
}

.slide-title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin: 0 0 12px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.slide-summary {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin: 0 0 16px 0;
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.slide-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
  font-size: 13px;
  color: #909399;
}

.slide-time,
.slide-views {
  display: flex;
  align-items: center;
  gap: 4px;
}

.carousel-indicators {
  position: absolute;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
}

.indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.4);
  cursor: pointer;
  transition: all 0.3s;
}

.indicator.active {
  background: white;
  width: 24px;
  border-radius: 4px;
}

.carousel-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.carousel-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.carousel-btn.prev {
  left: 16px;
}

.carousel-btn.next {
  right: 16px;
}

.detail-content {
  padding: 8px 0;
}

.detail-cover {
  width: 100%;
  max-height: 300px;
  overflow: hidden;
  border-radius: 8px;
  margin-bottom: 16px;
}

.detail-cover img {
  width: 100%;
  object-fit: cover;
}

.detail-text {
  line-height: 1.8;
  color: var(--text-primary);
  white-space: pre-wrap;
}

.detail-meta {
  display: flex;
  gap: 20px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
  color: var(--text-muted);
  font-size: 14px;
}

@media (max-width: 768px) {
  .carousel-container {
    height: 280px;
  }

  .slide-content {
    flex-direction: column;
    padding: 16px;
  }

  .slide-cover {
    width: 100%;
    height: 120px;
  }

  .slide-info {
    padding: 12px 0 0 0;
  }

  .slide-title {
    font-size: 18px;
  }

  .slide-desc {
    font-size: 13px;
    -webkit-line-clamp: 2;
  }

  .carousel-btn {
    width: 32px;
    height: 32px;
  }
}
</style>
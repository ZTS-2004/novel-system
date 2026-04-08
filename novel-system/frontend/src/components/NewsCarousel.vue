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
          <img
            :src="getFileUrl(news.coverImage)"
            :alt="news.title"
            class="slide-image"
          >
          <div class="slide-overlay">
            <div class="slide-title">
              {{ news.title }}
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
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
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
  position: relative;
}

.slide-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.slide-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
  color: white;
}

.slide-overlay .slide-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.5);
}

.slide-content {
  display: flex;
  height: 100%;
  padding: 20px;
  box-sizing: border-box;
}

.slide-cover {
  width: 280px;
  height: 100%;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.slide-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.slide-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 24px;
  color: white;
}

.slide-badge {
  display: inline-block;
  padding: 4px 12px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  font-size: 12px;
  margin-bottom: 12px;
  width: fit-content;
}

.slide-title {
  font-size: 22px;
  font-weight: bold;
  margin: 0 0 12px 0;
  line-height: 1.4;
}

.slide-desc {
  font-size: 14px;
  margin: 0 0 16px 0;
  opacity: 0.9;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.slide-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13px;
  opacity: 0.8;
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
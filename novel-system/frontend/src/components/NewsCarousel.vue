<template>
  <div v-if="newsItems.length > 0" class="news-carousel">
    <div class="carousel-container" @mouseenter="stopAutoPlay" @mouseleave="startAutoPlay">
      <div class="carousel-track" :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
        <div v-for="news in newsItems" :key="news.id" class="carousel-slide" @click="handleClick(news)">
          <img :src="getFileUrl(news.coverImage)" :alt="news.title" class="slide-image" />
          <div class="slide-overlay">
            <div class="slide-title">
              {{ news.title }}
            </div>
          </div>
        </div>
      </div>

      <div v-if="newsItems.length > 1" class="carousel-indicators">
        <span
          v-for="(_, index) in newsItems"
          :key="index"
          :class="['indicator', { active: index === currentIndex }]"
          @click="goToSlide(index)"
        />
      </div>

      <button v-if="newsItems.length > 1" class="carousel-btn prev" @click="prevSlide">
        <el-icon><ArrowLeft /></el-icon>
      </button>
      <button v-if="newsItems.length > 1" class="carousel-btn next" @click="nextSlide">
        <el-icon><ArrowRight /></el-icon>
      </button>
    </div>

    <el-dialog v-model="showDetail" :title="currentNews?.title" width="800px" destroy-on-close>
      <div v-if="currentNews" class="detail-content">
        <div v-if="currentNews.coverImage" class="detail-cover">
          <img :src="getFileUrl(currentNews.coverImage)" :alt="currentNews.title" />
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
          <p v-if="currentNews.summary" class="detail-summary">
            <strong>摘要：</strong>
            {{ currentNews.summary }}
          </p>
          <div v-if="currentNews.content" class="detail-text">
            <p style="white-space: pre-wrap">
              {{ currentNews.content }}
            </p>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showDetail = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
  import { ref, onMounted, onUnmounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage } from 'element-plus'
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
        url: API.news.carousel.path,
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
    currentIndex.value = currentIndex.value === 0 ? newsItems.value.length - 1 : currentIndex.value - 1
  }

  const nextSlide = () => {
    currentIndex.value = currentIndex.value >= newsItems.value.length - 1 ? 0 : currentIndex.value + 1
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
    background: #f5f0e6;
  }

  .carousel-track {
    display: flex;
    transition: transform 0.5s ease-in-out;
    height: 100%;
  }

  .carousel-slide {
    min-width: 100%;
    height: 280px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
  }

  .slide-image {
    width: 100%;
    height: 280px;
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
    text-align: center;
    margin-bottom: 16px;
    background: #f5f7fa;
    border-radius: 8px;
    overflow: hidden;
  }

  .detail-cover img {
    max-width: 100%;
    max-height: 400px;
    object-fit: contain;
    display: block;
    margin: 0 auto;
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

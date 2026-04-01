<template>
  <div
    v-if="notifications.length > 0"
    class="notification-carousel"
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
          v-for="notification in notifications"
          :key="notification.id"
          class="carousel-slide"
          @click="handleClick(notification)"
        >
          <div class="slide-content">
            <div
              v-if="notification.coverImage"
              class="slide-cover"
            >
              <img
                :src="notification.coverImage"
                :alt="notification.title"
              >
            </div>
            <div class="slide-info">
              <div
                v-if="notification.priority >= 5"
                class="slide-badge"
              >
                置顶
              </div>
              <h3 class="slide-title">
                {{ notification.title }}
              </h3>
              <p class="slide-desc">
                {{ notification.content }}
              </p>
              <div class="slide-meta">
                <span class="slide-time">{{ formatTime(notification.publishTime) }}</span>
                <span class="slide-arrow">查看详情 →</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div
        v-if="notifications.length > 1"
        class="carousel-indicators"
      >
        <span
          v-for="(_, index) in notifications"
          :key="index"
          :class="['indicator', { active: index === currentIndex }]"
          @click="goToSlide(index)"
        />
      </div>

      <button
        v-if="notifications.length > 1"
        class="carousel-btn prev"
        @click="prevSlide"
      >
        <el-icon><ArrowLeft /></el-icon>
      </button>
      <button
        v-if="notifications.length > 1"
        class="carousel-btn next"
        @click="nextSlide"
      >
        <el-icon><ArrowRight /></el-icon>
      </button>
    </div>

    <el-dialog
      v-model="showDetail"
      :title="currentNotification?.title"
      width="600px"
      destroy-on-close
    >
      <div
        v-if="currentNotification"
        class="detail-content"
      >
        <div
          v-if="currentNotification.coverImage"
          class="detail-cover"
        >
          <img
            :src="currentNotification.coverImage"
            :alt="currentNotification.title"
          >
        </div>
        <div class="detail-text">
          <p>{{ currentNotification.content }}</p>
        </div>
        <div class="detail-meta">
          <span>发布时间：{{ formatTime(currentNotification.publishTime) }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { API } from '@/utils/request'

const notifications = ref([])
const currentIndex = ref(0)
const showDetail = ref(false)
const currentNotification = ref(null)
let autoPlayTimer = null

const loadNotifications = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.notification.active.path
    })
    notifications.value = res.data || []
  } catch (error) {
    console.error('加载通知失败', error)
  }
}

const goToSlide = (index) => {
  currentIndex.value = index
}

const prevSlide = () => {
  currentIndex.value = currentIndex.value === 0
    ? notifications.value.length - 1
    : currentIndex.value - 1
}

const nextSlide = () => {
  currentIndex.value = currentIndex.value >= notifications.value.length - 1
    ? 0
    : currentIndex.value + 1
}

const startAutoPlay = () => {
  if (notifications.value.length <= 1) return
  stopAutoPlay()
  autoPlayTimer = setInterval(nextSlide, 4000)
}

const stopAutoPlay = () => {
  if (autoPlayTimer) {
    clearInterval(autoPlayTimer)
    autoPlayTimer = null
  }
}

const handleClick = (notification) => {
  currentNotification.value = notification
  showDetail.value = true
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${month}月${day}日`
}

onMounted(() => {
  loadNotifications().then(() => {
    startAutoPlay()
  })
})

onUnmounted(() => {
  stopAutoPlay()
})
</script>

<style scoped>
.notification-carousel {
  width: 100%;
  margin-bottom: 24px;
}

.carousel-container {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.carousel-track {
  display: flex;
  height: 100%;
  transition: transform 0.5s ease;
}

.carousel-slide {
  min-width: 100%;
  height: 100%;
  cursor: pointer;
}

.slide-content {
  display: flex;
  height: 100%;
  padding: 24px;
  color: #fff;
}

.slide-cover {
  width: 280px;
  height: 100%;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
  margin-right: 24px;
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
  position: relative;
}

.slide-badge {
  position: absolute;
  top: 0;
  right: 0;
  background: #ff6b6b;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
}

.slide-title {
  font-size: 24px;
  font-weight: bold;
  margin: 0 0 12px 0;
  line-height: 1.3;
}

.slide-desc {
  font-size: 14px;
  line-height: 1.6;
  opacity: 0.9;
  margin: 0 0 16px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.slide-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  opacity: 0.8;
}

.slide-arrow {
  font-weight: 500;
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
  background: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: all 0.3s;
}

.indicator.active {
  background: #fff;
  width: 24px;
  border-radius: 4px;
}

.carousel-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.3s;
}

.carousel-btn:hover {
  background: rgba(255, 255, 255, 0.4);
}

.carousel-btn.prev {
  left: 16px;
}

.carousel-btn.next {
  right: 16px;
}

.detail-content {
  padding: 0;
}

.detail-cover {
  width: 100%;
  height: 200px;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 16px;
}

.detail-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-text {
  font-size: 15px;
  line-height: 1.8;
  color: #333;
}

.detail-meta {
  margin-top: 16px;
  font-size: 13px;
  color: #999;
  text-align: right;
}
</style>
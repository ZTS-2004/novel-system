<template>
  <div class="carousel-banner">
    <div class="carousel-container">
      <div 
        class="carousel-track" 
        :style="{ transform: `translateX(-${currentIndex * 100}%)` }"
      >
        <div 
          v-for="(banner, index) in banners" 
          :key="banner.id"
          class="carousel-slide"
        >
          <div class="banner-content" :style="{ backgroundImage: `url(${banner.image})` }">
            <div class="banner-overlay"></div>
            <div class="banner-info">
              <span class="banner-tag" v-if="banner.tag">{{ banner.tag }}</span>
              <h3 class="banner-title">{{ banner.title }}</h3>
              <p class="banner-desc">{{ banner.description }}</p>
              <button class="banner-btn" @click="handleClick(banner)">
                {{ banner.buttonText || '查看详情' }}
              </button>
            </div>
          </div>
        </div>
      </div>

      <button class="carousel-arrow prev" @click="prev" v-show="currentIndex > 0">
        <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M15 18L9 12L15 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </button>
      <button class="carousel-arrow next" @click="next" v-show="currentIndex < banners.length - 1">
        <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M9 18L15 12L9 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </button>

      <div class="carousel-indicators">
        <span 
          v-for="(banner, index) in banners" 
          :key="banner.id"
          class="indicator"
          :class="{ active: index === currentIndex }"
          @click="goTo(index)"
        ></span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const props = defineProps({
  banners: {
    type: Array,
    default: () => []
  },
  autoPlay: {
    type: Boolean,
    default: true
  },
  interval: {
    type: Number,
    default: 5000
  }
})

const emit = defineEmits(['click'])

const currentIndex = ref(0)
let timer = null

const prev = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
  }
}

const next = () => {
  if (currentIndex.value < props.banners.length - 1) {
    currentIndex.value++
  }
}

const goTo = (index) => {
  currentIndex.value = index
}

const handleClick = (banner) => {
  if (banner.link) {
    router.push(banner.link)
  }
  emit('click', banner)
}

const startAutoPlay = () => {
  if (props.autoPlay && props.banners.length > 1) {
    timer = setInterval(() => {
      if (currentIndex.value < props.banners.length - 1) {
        currentIndex.value++
      } else {
        currentIndex.value = 0
      }
    }, props.interval)
  }
}

const stopAutoPlay = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

onMounted(() => {
  startAutoPlay()
})

onUnmounted(() => {
  stopAutoPlay()
})
</script>

<style scoped>
.carousel-banner {
  width: 100%;
  margin-bottom: var(--spacing-6);
}

.carousel-container {
  position: relative;
  width: 100%;
  height: 360px;
  border-radius: var(--radius-xl);
  overflow: hidden;
  box-shadow: var(--shadow-lg);
}

.carousel-track {
  display: flex;
  height: 100%;
  transition: transform 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

.carousel-slide {
  min-width: 100%;
  height: 100%;
  position: relative;
}

.banner-content {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  position: relative;
  display: flex;
  align-items: center;
}

.banner-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(
    135deg,
    rgba(27, 67, 50, 0.8) 0%,
    rgba(27, 67, 50, 0.4) 50%,
    rgba(27, 67, 50, 0.2) 100%
  );
}

.banner-info {
  position: relative;
  z-index: 1;
  padding: var(--spacing-8) var(--spacing-12);
  max-width: 600px;
  color: var(--color-text-inverse);
  animation: fadeInUp 0.6s ease-out;
}

.banner-tag {
  display: inline-block;
  padding: 4px 12px;
  background: var(--color-vermilion);
  color: white;
  font-size: var(--font-size-xs);
  font-weight: var(--font-weight-semibold);
  border-radius: var(--radius-full);
  margin-bottom: var(--spacing-3);
  text-transform: uppercase;
  letter-spacing: var(--letter-spacing-wider);
}

.banner-title {
  font-size: var(--font-size-4xl);
  font-weight: var(--font-weight-bold);
  margin-bottom: var(--spacing-3);
  line-height: var(--line-height-tight);
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.banner-desc {
  font-size: var(--font-size-md);
  margin-bottom: var(--spacing-5);
  opacity: 0.95;
  line-height: var(--line-height-relaxed);
}

.banner-btn {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-2);
  padding: var(--spacing-3) var(--spacing-6);
  background: var(--color-text-inverse);
  color: var(--color-ink);
  border: none;
  border-radius: var(--radius);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-semibold);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.banner-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.carousel-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 44px;
  height: 44px;
  background: rgba(255, 255, 255, 0.9);
  border: none;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-ink);
  box-shadow: var(--shadow-md);
  transition: all var(--transition-fast);
  opacity: 0;
}

.carousel-container:hover .carousel-arrow {
  opacity: 1;
}

.carousel-arrow:hover {
  background: white;
  transform: translateY(-50%) scale(1.1);
}

.carousel-arrow.prev {
  left: var(--spacing-4);
}

.carousel-arrow.next {
  right: var(--spacing-4);
}

.carousel-indicators {
  position: absolute;
  bottom: var(--spacing-4);
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: var(--spacing-2);
  z-index: 10;
}

.indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.indicator:hover {
  background: rgba(255, 255, 255, 0.8);
}

.indicator.active {
  width: 24px;
  border-radius: var(--radius-full);
  background: var(--color-text-inverse);
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 768px) {
  .carousel-container {
    height: 240px;
    border-radius: var(--radius-lg);
  }

  .banner-info {
    padding: var(--spacing-4) var(--spacing-6);
  }

  .banner-title {
    font-size: var(--font-size-2xl);
  }

  .banner-desc {
    font-size: var(--font-size-sm);
  }

  .carousel-arrow {
    width: 36px;
    height: 36px;
  }

  .carousel-arrow.prev {
    left: var(--spacing-2);
  }

  .carousel-arrow.next {
    right: var(--spacing-2);
  }
}

@media (max-width: 480px) {
  .carousel-container {
    height: 200px;
  }

  .banner-title {
    font-size: var(--font-size-xl);
  }

  .banner-desc {
    display: none;
  }
}
</style>

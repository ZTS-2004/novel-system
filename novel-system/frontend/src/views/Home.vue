<template>
  <div class="home-container">
    <AppHeader
      site-name="墨韵书阁"
      :show-search="true"
    />

    <main class="main-content">
      <section class="hero-section">
        <div class="hero-content">
          <div class="hero-text">
            <h1 class="hero-title">
              墨韵流转<br>书香致远
            </h1>
            <p class="hero-desc">
              探索无限故事世界，发现属于你的文字天堂
            </p>
          </div>
          <div class="hero-visual">
            <NewsCarousel />
          </div>
        </div>
      </section>

      <nav class="category-nav">
        <div class="category-inner">
          <button
            :class="['category-tab', { active: selectedCategory === '' }]"
            @click="selectCategory('')"
          >
            <span class="tab-icon">
              <svg
                viewBox="0 0 20 20"
                fill="none"
                xmlns="http://www.w3.org/2000/svg"
              >
                <path
                  d="M10 2L2 7L10 12L18 7L10 2Z"
                  stroke="currentColor"
                  stroke-width="1.5"
                  stroke-linejoin="round"
                />
                <path
                  d="M2 12L10 17L18 12"
                  stroke="currentColor"
                  stroke-width="1.5"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                />
                <path
                  d="M2 9.5L10 14.5L18 9.5"
                  stroke="currentColor"
                  stroke-width="1.5"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                />
              </svg>
            </span>
            <span class="tab-text">推荐</span>
          </button>
          <button
            v-for="cat in categories"
            :key="cat"
            :class="['category-tab', { active: selectedCategory === cat }]"
            @click="selectCategory(cat)"
          >
            <span class="tab-text">{{ cat }}</span>
          </button>
          <div class="category-actions">
            <button
              class="rank-btn"
              @click="$router.push('/hot')"
            >
              <svg
                viewBox="0 0 20 20"
                fill="none"
                xmlns="http://www.w3.org/2000/svg"
              >
                <path
                  d="M10 2V18M10 2L6 6M10 2L14 6"
                  stroke="currentColor"
                  stroke-width="1.5"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                />
              </svg>
              热门榜
            </button>
            <button
              class="rank-btn"
              @click="$router.push('/new')"
            >
              <svg
                viewBox="0 0 20 20"
                fill="none"
                xmlns="http://www.w3.org/2000/svg"
              >
                <circle
                  cx="10"
                  cy="10"
                  r="7"
                  stroke="currentColor"
                  stroke-width="1.5"
                />
                <path
                  d="M10 6V10L13 13"
                  stroke="currentColor"
                  stroke-width="1.5"
                  stroke-linecap="round"
                />
              </svg>
              新书榜
            </button>
          </div>
        </div>
      </nav>

      <div class="content-wrapper">
        <div
          v-if="!selectedCategory"
          class="featured-section"
        >
          <div class="section-header">
            <h2 class="section-title">
              <span class="title-deco" />
              热门推荐
            </h2>
          </div>

          <div
            v-if="hotLoading"
            class="loading-grid"
          >
            <div
              v-for="i in (hotNovels.length || 6)"
              :key="i"
              class="skeleton-card"
            >
              <div class="skeleton-cover" />
              <div class="skeleton-info">
                <div class="skeleton-title" />
                <div class="skeleton-meta" />
              </div>
            </div>
          </div>

          <div
            v-else
            class="featured-grid"
          >
            <div
              v-for="(novel, index) in hotNovels"
              :key="novel.id"
              class="featured-card"
              :class="['card-' + (index + 1)]"
              @click="goNovelDetail(novel.id)"
            >
              <div
                class="card-rank"
                :class="'rank-' + (index + 1)"
              >
                {{ index + 1 }}
              </div>
              <div class="card-cover">
                <NovelCover
                  :src="novel.cover"
                  :title="novel.title"
                  :price="novel.price"
                  :novel-id="novel.id"
                  width="100%"
                  height="100%"
                />
              </div>
              <div class="card-info">
                <h3 class="card-title">
                  {{ novel.title }}
                </h3>
                <p class="card-author">
                  {{ novel.authorName || '未知作者' }}
                </p>
                <div class="card-meta">
                  <span class="meta-tag">{{ novel.category }}</span>
                  <span class="meta-count">{{ formatNumber(novel.readCount) }}阅读</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div
          v-if="!selectedCategory"
          class="recent-section"
        >
          <div class="section-header">
            <h2 class="section-title">
              <span class="title-deco" />
              最新章节
            </h2>
          </div>

          <div
            v-if="recentLoading"
            class="loading-list"
          >
            <div
              v-for="i in 8"
              :key="i"
              class="skeleton-row"
            />
          </div>

          <div
            v-else
            class="recent-list"
          >
            <div
              v-for="(item, index) in recentUpdates"
              :key="item.novelId"
              class="recent-item"
              :style="{ animationDelay: index * 0.05 + 's' }"
              @click="goNovelDetail(item.novelId)"
            >
              <div class="recent-indicator" />
              <div class="recent-content">
                <div class="recent-left">
                  <span class="recent-category">{{ item.category }}</span>
                  <h4 class="recent-title">
                    {{ item.novelTitle }}
                  </h4>
                </div>
                <div class="recent-center">
                  <span
                    class="chapter-title"
                    @click.stop="goChapter(item)"
                  >{{ item.title || item.latestChapterTitle }}</span>
                </div>
                <div class="recent-right">
                  <span class="recent-author">{{ item.authorName }}</span>
                  <span class="recent-time">{{ formatTimeAgo(item.updateTime) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="category-section">
          <div class="section-header">
            <h2 class="section-title">
              <span class="title-deco" />
              {{ selectedCategory || '全部' }}作品
            </h2>
            <span class="section-count">共 {{ total }} 部</span>
          </div>

          <div
            v-if="loading"
            class="loading-grid"
          >
            <div
              v-for="i in (novels.length || 8)"
              :key="i"
              class="skeleton-card"
            >
              <div class="skeleton-cover" />
              <div class="skeleton-info">
                <div class="skeleton-title" />
                <div class="skeleton-meta" />
              </div>
            </div>
          </div>

          <div
            v-else-if="novels.length === 0"
            class="empty-state"
          >
            <div class="empty-icon">
              <svg
                viewBox="0 0 80 80"
                fill="none"
                xmlns="http://www.w3.org/2000/svg"
              >
                <rect
                  x="15"
                  y="10"
                  width="50"
                  height="60"
                  rx="4"
                  stroke="currentColor"
                  stroke-width="2"
                />
                <path
                  d="M40 10V70"
                  stroke="currentColor"
                  stroke-width="2"
                />
                <rect
                  x="22"
                  y="20"
                  width="12"
                  height="2"
                  rx="1"
                  fill="currentColor"
                  opacity="0.4"
                />
                <rect
                  x="22"
                  y="26"
                  width="8"
                  height="1.5"
                  rx="0.75"
                  fill="currentColor"
                  opacity="0.3"
                />
              </svg>
            </div>
            <p class="empty-text">
              暂无作品
            </p>
          </div>

          <div
            v-else
            class="novel-grid"
          >
            <div
              v-for="(novel, index) in novels"
              :key="novel.id"
              class="novel-card"
              :style="{ animationDelay: index * 0.04 + 's' }"
              @click="goNovelDetail(novel.id)"
            >
              <div class="novel-cover-wrapper">
                <NovelCover
                  :src="novel.cover"
                  :title="novel.title"
                  :price="novel.price"
                  :novel-id="novel.id"
                  width="100%"
                  height="140px"
                />
              </div>
              <div class="novel-info">
                <h3 class="novel-title">
                  {{ novel.title }}
                </h3>
                <p class="novel-author">
                  <span class="author-icon">
                    <svg
                      viewBox="0 0 16 16"
                      fill="none"
                      xmlns="http://www.w3.org/2000/svg"
                    >
                      <circle
                        cx="8"
                        cy="5"
                        r="2.5"
                        stroke="currentColor"
                        stroke-width="1.2"
                      />
                      <path
                        d="M3 14C3 11.5 5.2 10 8 10C10.8 10 13 11.5 13 14"
                        stroke="currentColor"
                        stroke-width="1.2"
                        stroke-linecap="round"
                      />
                    </svg>
                  </span>
                  {{ novel.authorName || '未知' }}
                </p>
                <p class="novel-intro">
                  {{ novel.intro || '暂无简介' }}
                </p>
                <div class="novel-footer">
                  <span class="footer-tag">{{ novel.category }}</span>
                  <span class="footer-count">{{ formatNumber(novel.readCount) }}阅读</span>
                </div>
              </div>
            </div>
          </div>

          <div
            v-if="total > size"
            class="pagination-wrapper"
          >
            <button
              class="load-more-btn"
              :disabled="loadingMore"
              @click="loadMore"
            >
              <span v-if="loadingMore">加载中...</span>
              <span v-else>加载更多</span>
            </button>
          </div>
        </div>
      </div>
    </main>

    <footer class="footer">
      <div class="footer-content">
        <div class="footer-brand">
          <span class="brand-name">墨韵书阁</span>
          <span class="brand-tagline">传承千载，文脉流芳</span>
        </div>
        <p class="footer-copy">
          © 2026 墨韵书阁 · 让阅读成为一种生活方式
        </p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { API, formatNumber, formatTime } from '@/utils/request'
import AppHeader from '@/components/AppHeader.vue'
import NovelCover from '@/components/NovelCover.vue'
import NotificationCarousel from '@/components/NotificationCarousel.vue'
import NewsCarousel from '@/components/NewsCarousel.vue'

const router = useRouter()

const hotNovels = ref([])
const recentUpdates = ref([])
const novels = ref([])
const categories = ref([])

const loadCategories = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.reader.categories.path
    })
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败', error)
    categories.value = ['玄幻', '都市', '穿越', '科幻', '仙侠', '历史', '言情', '悬疑']
  }
}
const selectedCategory = ref('')
const page = ref(1)
const size = ref(12)
const total = ref(0)
const loading = ref(false)
const hotLoading = ref(false)
const recentLoading = ref(false)
const loadingMore = ref(false)

const loadHotNovels = async () => {
  hotLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.reader.hot.path,
      params: { limit: 6 }
    })
    hotNovels.value = res.data
  } catch (error) {
    console.error('加载热门小说失败', error)
    ElMessage.error('加载热门小说失败，请稍后重试')
  } finally {
    hotLoading.value = false
  }
}

const loadRecentUpdates = async () => {
  recentLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.reader.recent.path,
      params: { limit: 10 }
    })
    recentUpdates.value = res.data
  } catch (error) {
    console.error('加载最近更新失败', error)
    ElMessage.error('加载最近更新失败，请稍后重试')
  } finally {
    recentLoading.value = false
  }
}

const loadNovels = async (append = false) => {
  if (append) {
    loadingMore.value = true
  } else {
    loading.value = true
  }
  try {
    const query = { page: page.value, size: size.value }
    if (selectedCategory.value) {
      query.category = selectedCategory.value
    }
    const res = await request({
      method: 'GET',
      url: API.novels.list.path,
      params: query
    })
    if (append) {
      novels.value = [...novels.value, ...res.data.records]
    } else {
      novels.value = res.data.records
    }
    total.value = res.data.total
  } catch (error) {
    console.error('加载小说列表失败', error)
    ElMessage.error('加载小说列表失败，请稍后重试')
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const selectCategory = (cat) => {
  selectedCategory.value = cat
  page.value = 1
  loadNovels()
}

const loadMore = () => {
  page.value++
  loadNovels(true)
}

const handlePageChange = (newPage) => {
  page.value = newPage
  loadNovels()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const goNovelDetail = (id) => router.push(`/novel/${id}`)

const goChapter = (item) => {
  if (item.latestChapterId) {
    router.push(`/novel/${item.novelId}/chapter/${item.latestChapterId}`)
  }
}

const formatTimeAgo = (time) => {
  if (!time) return ''
  const now = Date.now()
  const diff = now - new Date(time).getTime()
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return formatTime(time)
}

onMounted(() => {
  loadCategories()
  loadHotNovels()
  loadRecentUpdates()
  loadNovels()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: var(--color-bg-primary);
}

.hero-section {
  background: linear-gradient(180deg, var(--color-bg-secondary) 0%, var(--color-bg-primary) 100%);
  padding: var(--spacing-12) 0;
  overflow: hidden;
}

.hero-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 var(--spacing-6);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.hero-text {
  max-width: 500px;
}

.hero-title {
  font-family: var(--font-display);
  font-size: var(--font-size-5xl);
  font-weight: var(--font-weight-bold);
  color: var(--color-ink);
  line-height: 1.2;
  margin-bottom: var(--spacing-4);
  letter-spacing: var(--letter-spacing-tight);
}

.hero-desc {
  font-size: var(--font-size-lg);
  color: var(--color-text-secondary);
  line-height: var(--line-height-relaxed);
}

.hero-visual {
  position: relative;
  width: 100%;
  max-width: 700px;
  height: 280px;
  flex: 1;
}

.floating-book {
  position: absolute;
  color: var(--color-ink);
  animation: float 4s ease-in-out infinite;
}

.floating-book svg {
  width: 60px;
  height: 80px;
}

.book-1 {
  left: 0;
  top: 20px;
  animation-delay: 0s;
}

.book-2 {
  left: 80px;
  top: 0;
  animation-delay: 0.5s;
  color: var(--color-ink-light);
}

.book-3 {
  left: 160px;
  top: 40px;
  animation-delay: 1s;
  color: var(--color-bamboo);
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(2deg); }
}

.category-nav {
  position: sticky;
  top: 64px;
  z-index: var(--z-sticky);
  background: var(--color-bg-secondary);
  border-bottom: 1px solid var(--color-border-light);
}

.category-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 var(--spacing-6);
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
  height: 56px;
  overflow-x: auto;
}

.category-tab {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
  padding: var(--spacing-2) var(--spacing-4);
  border-radius: var(--radius);
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  white-space: nowrap;
  transition: all var(--transition-fast);
}

.category-tab:hover {
  color: var(--color-ink);
  background: var(--color-bg-hover);
}

.category-tab.active {
  color: var(--color-text-inverse);
  background: var(--color-ink);
}

.tab-icon {
  width: 16px;
  height: 16px;
}

.tab-icon svg {
  width: 100%;
  height: 100%;
}

.category-actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
  margin-left: auto;
  flex-shrink: 0;
}

.rank-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
  padding: var(--spacing-2) var(--spacing-3);
  border-radius: var(--radius);
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  transition: all var(--transition-fast);
}

.rank-btn svg {
  width: 14px;
  height: 14px;
}

.rank-btn:hover {
  color: var(--color-vermilion);
  background: rgba(200, 75, 49, 0.06);
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--spacing-8) var(--spacing-6);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--spacing-6);
}

.section-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  font-family: var(--font-display);
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text-primary);
}

.title-deco {
  width: 4px;
  height: 20px;
  background: var(--color-vermilion);
  border-radius: 2px;
}

.section-count {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
}

.featured-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-6);
  margin-bottom: var(--spacing-12);
}

.featured-card {
  position: relative;
  display: flex;
  gap: var(--spacing-4);
  padding: var(--spacing-4);
  background: var(--color-bg-secondary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border-light);
  cursor: pointer;
  transition: all var(--transition-normal);
  animation: fadeInUp var(--transition-normal) ease-out backwards;
}

.featured-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
  border-color: var(--color-border);
}

.card-rank {
  position: absolute;
  top: var(--spacing-3);
  left: var(--spacing-3);
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-xs);
  font-weight: var(--font-weight-bold);
  color: white;
  background: var(--color-bamboo);
  border-radius: var(--radius-sm);
}

.card-rank.rank-1 {
  background: linear-gradient(135deg, var(--color-gold) 0%, var(--color-gold-light) 100%);
}

.card-rank.rank-2 {
  background: linear-gradient(135deg, #9CA3AF 0%, #D1D5DB 100%);
}

.card-rank.rank-3 {
  background: linear-gradient(135deg, #B87333 0%, #D4A574 100%);
}

.card-cover {
  width: 90px;
  height: 120px;
  flex-shrink: 0;
}

.card-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.card-title {
  font-family: var(--font-display);
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-2);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-author {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-3);
}

.card-meta {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  margin-top: auto;
}

.meta-tag {
  padding: 2px 8px;
  font-size: var(--font-size-xs);
  color: var(--color-ink);
  background: var(--color-bg-tertiary);
  border-radius: var(--radius-sm);
}

.meta-count {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

.recent-section {
  margin-bottom: var(--spacing-12);
}

.recent-list {
  background: var(--color-bg-secondary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border-light);
  overflow: hidden;
}

.recent-item {
  display: flex;
  align-items: center;
  padding: var(--spacing-4) var(--spacing-5);
  border-bottom: 1px solid var(--color-border-light);
  cursor: pointer;
  transition: all var(--transition-fast);
  animation: fadeInUp var(--transition-normal) ease-out backwards;
}

.recent-item:last-child {
  border-bottom: none;
}

.recent-item:hover {
  background: var(--color-bg-hover);
}

.recent-indicator {
  width: 6px;
  height: 6px;
  background: var(--color-vermilion);
  border-radius: 50%;
  margin-right: var(--spacing-4);
  flex-shrink: 0;
}

.recent-content {
  flex: 1;
  display: flex;
  align-items: center;
  gap: var(--spacing-6);
  min-width: 0;
}

.recent-left {
  width: 140px;
  flex-shrink: 0;
}

.recent-category {
  display: inline-block;
  padding: 1px 6px;
  font-size: var(--font-size-xs);
  color: var(--color-bamboo);
  background: rgba(139, 154, 109, 0.1);
  border-radius: var(--radius-xs);
  margin-bottom: var(--spacing-1);
}

.recent-title {
  font-family: var(--font-display);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.recent-center {
  flex: 1;
  min-width: 0;
}

.chapter-title {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color var(--transition-fast);
}

.recent-item:hover .chapter-title {
  color: var(--color-vermilion);
}

.recent-right {
  width: 120px;
  flex-shrink: 0;
  text-align: right;
}

.recent-author {
  display: block;
  font-size: var(--font-size-xs);
  color: var(--color-text-tertiary);
  margin-bottom: 2px;
}

.recent-time {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

.novel-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-6);
}

.novel-card {
  background: var(--color-bg-secondary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border-light);
  overflow: hidden;
  cursor: pointer;
  transition: all var(--transition-normal);
  animation: fadeInUp var(--transition-normal) ease-out backwards;
}

.novel-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-xl);
  border-color: var(--color-border);
}

.novel-cover-wrapper {
  height: 140px;
  overflow: hidden;
}

.novel-info {
  padding: var(--spacing-4);
}

.novel-title {
  font-family: var(--font-display);
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-2);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.novel-author {
  display: flex;
  align-items: center;
  gap: var(--spacing-1);
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-2);
}

.author-icon {
  width: 12px;
  height: 12px;
}

.author-icon svg {
  width: 100%;
  height: 100%;
}

.novel-intro {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
  line-height: var(--line-height-normal);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: var(--spacing-3);
}

.novel-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.footer-tag {
  padding: 2px 6px;
  font-size: var(--font-size-xs);
  color: var(--color-ink);
  background: var(--color-bg-tertiary);
  border-radius: var(--radius-sm);
}

.footer-count {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: var(--spacing-8);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .hero-content {
    flex-direction: column;
    text-align: center;
  }

  .hero-text {
    max-width: 100%;
  }

  .hero-visual {
    max-width: 100%;
    margin-top: var(--spacing-6);
  }

  .featured-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .novel-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .hero-section {
    padding: var(--spacing-6) 0;
  }

  .hero-title {
    font-size: var(--font-size-3xl);
  }

  .hero-desc {
    font-size: var(--font-size-base);
  }

  .category-inner {
    flex-wrap: wrap;
    gap: var(--spacing-2);
  }

  .featured-grid {
    grid-template-columns: 1fr;
  }

  .novel-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: var(--spacing-4);
  }

  .recent-item {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-2);
  }

  .recent-center,
  .recent-right {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .novel-grid {
    grid-template-columns: 1fr;
  }

  .hero-title {
    font-size: var(--font-size-2xl);
  }
}

.load-more-btn {
  padding: var(--spacing-3) var(--spacing-8);
  font-size: var(--font-size-sm);
  color: var(--color-ink);
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-full);
  transition: all var(--transition-fast);
}

.load-more-btn:hover:not(:disabled) {
  background: var(--color-ink);
  color: var(--color-text-inverse);
  border-color: var(--color-ink);
}

.load-more-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.loading-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-6);
}

.skeleton-card {
  background: var(--color-bg-secondary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border-light);
  overflow: hidden;
}

.skeleton-cover {
  height: 140px;
  background: linear-gradient(90deg, var(--color-bg-tertiary) 25%, var(--color-bg-secondary) 50%, var(--color-bg-tertiary) 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
}

.skeleton-info {
  padding: var(--spacing-4);
}

.skeleton-title {
  height: 18px;
  background: linear-gradient(90deg, var(--color-bg-tertiary) 25%, var(--color-bg-secondary) 50%, var(--color-bg-tertiary) 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: var(--radius-sm);
  margin-bottom: var(--spacing-2);
}

.skeleton-meta {
  height: 14px;
  width: 60%;
  background: linear-gradient(90deg, var(--color-bg-tertiary) 25%, var(--color-bg-secondary) 50%, var(--color-bg-tertiary) 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: var(--radius-sm);
}

.empty-state {
  text-align: center;
  padding: var(--spacing-16) 0;
}

.empty-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto var(--spacing-4);
  color: var(--color-text-muted);
}

.empty-icon svg {
  width: 100%;
  height: 100%;
}

.empty-text {
  font-size: var(--font-size-base);
  color: var(--color-text-muted);
}

.footer {
  background: var(--color-ink);
  padding: var(--spacing-12) 0;
  margin-top: var(--spacing-16);
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 var(--spacing-6);
  text-align: center;
}

.footer-brand {
  margin-bottom: var(--spacing-4);
}

.brand-name {
  font-family: var(--font-display);
  font-size: var(--font-size-2xl);
  font-weight: var(--font-weight-bold);
  color: var(--color-paper);
  letter-spacing: var(--letter-spacing-wide);
}

.brand-tagline {
  display: block;
  font-size: var(--font-size-sm);
  color: var(--color-bamboo-light);
  margin-top: var(--spacing-1);
  letter-spacing: var(--letter-spacing-wider);
}

.footer-copy {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
}
</style>

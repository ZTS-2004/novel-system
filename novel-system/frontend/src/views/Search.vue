<template>
  <div class="search-container">
    <header class="header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/home')">
          <AppLogo title="墨韵" subtitle="书阁" />
        </div>

        <div class="search-box">
          <el-input v-model="keyword" placeholder="搜索小说、作者..." class="search-input" @keyup.enter="handleSearch">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" class="search-btn" @click="handleSearch">搜索</el-button>
        </div>

        <div class="header-actions">
          <el-button text class="nav-btn" @click="$router.push('/home')">
            <el-icon><HomeFilled /></el-icon>
            首页
          </el-button>
          <el-button text class="nav-btn" @click="$router.back()">
            <el-icon><Back /></el-icon>
            返回
          </el-button>
        </div>
      </div>
    </header>

    <main class="main-content">
      <section class="search-header">
        <div class="search-info">
          <h2 class="search-title">搜索结果</h2>
          <p class="search-keyword">
            关键词：
            <span class="keyword-text">"{{ keyword }}"</span>
            <span class="result-count">共 {{ total }} 部作品</span>
          </p>
        </div>
      </section>

      <div v-if="loading" class="loading-wrapper">
        <el-icon class="loading-icon">
          <Loading />
        </el-icon>
        <span>搜索中...</span>
      </div>

      <el-empty v-else-if="novels.length === 0" description="未找到相关小说" class="empty-state">
        <template #image>
          <div class="empty-icon">🔍</div>
        </template>
        <el-button type="primary" @click="$router.push('/home')">返回首页</el-button>
      </el-empty>

      <section v-else class="novel-list-section">
        <div class="novel-list">
          <div
            v-for="(novel, index) in novels"
            :key="novel.id"
            class="novel-item hover-lift"
            :style="{ animationDelay: `${index * 0.03}s` }"
            @click="goNovelDetail(novel.id)"
          >
            <div class="novel-info">
              <div class="novel-header">
                <span class="novel-category-tag">{{ novel.category }}</span>
                <h3 class="novel-title">
                  {{ novel.title }}
                </h3>
                <span :class="['novel-price-tag', { free: novel.price === 0 }]">
                  {{ novel.price > 0 ? novel.price + '书币' : '免费' }}
                </span>
              </div>
              <p class="novel-intro">
                {{ novel.intro || '暂无简介' }}
              </p>
              <div class="novel-meta">
                <span class="meta-item">
                  <el-icon><User /></el-icon>
                  {{ novel.authorName || '未知作者' }}
                </span>
                <span class="meta-item">
                  <el-icon><View /></el-icon>
                  {{ formatNumber(novel.readCount) }} 阅读
                </span>
              </div>
            </div>
          </div>
        </div>

        <div v-if="total > size" class="pagination-wrapper">
          <el-pagination
            v-model:current-page="page"
            :page-size="size"
            :total="total"
            layout="prev, pager, next"
            @current-change="handlePageChange"
          />
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
  import { ref, onMounted, watch } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import { Search, HomeFilled, Back, User, View, Loading } from '@element-plus/icons-vue'
  import { ElMessage } from 'element-plus'
  import request from '@/utils/request'
  import { API } from '@/utils/request'
  import AppLogo from '@/components/AppLogo.vue'

  const route = useRoute()
  const router = useRouter()

  const keyword = ref('')
  const novels = ref([])
  const page = ref(1)
  const size = ref(20)
  const total = ref(0)
  const loading = ref(false)
  
  // 防抖定时器
  let searchTimer = null

  const handleSearch = async () => {
    const trimmedKeyword = keyword.value.trim()

    if (!trimmedKeyword) {
      ElMessage.warning('请输入搜索关键词')
      return
    }

    // 清除之前的定时器
    if (searchTimer) {
      clearTimeout(searchTimer)
    }

    // 防抖处理：延迟300ms执行搜索
    searchTimer = setTimeout(() => {
      page.value = 1
      router.push({ path: '/search', query: { keyword: trimmedKeyword } })
      loadSearchResult()
    }, 300)
  }

  const loadSearchResult = async () => {
    const currentKeyword = keyword.value.trim()

    if (!currentKeyword) {
      novels.value = []
      total.value = 0
      return
    }

    loading.value = true
    try {
      const res = await request({
        method: 'GET',
        url: API.reader.search.path,
        params: { keyword: currentKeyword, page: page.value, size: size.value },
      })
      novels.value = res.data.records || []
      total.value = res.data.total || 0
    } catch (error) {
      console.error('搜索失败', error)
      ElMessage.error('搜索失败，请稍后重试')
    } finally {
      loading.value = false
    }
  }

  const handlePageChange = (newPage) => {
    page.value = newPage
    loadSearchResult()
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const goNovelDetail = (id) => {
    router.push(`/novel/${id}`)
  }

  const formatNumber = (num) => {
    if (!num) return '0'
    if (num >= 10000) return (num / 10000).toFixed(1) + '万'
    return num.toString()
  }

  watch(
    () => route.query.keyword,
    (newKeyword) => {
      if (newKeyword && newKeyword.trim()) {
        keyword.value = newKeyword.trim()
        loadSearchResult()
      } else {
        novels.value = []
        total.value = 0
      }
    },
    { immediate: true }
  )

  onMounted(() => {
    if (route.query.keyword) {
      keyword.value = route.query.keyword
      loadSearchResult()
    }
  })
</script>

<style scoped>
  .search-container {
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
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 20px;
    height: 56px;
    display: flex;
    align-items: center;
    gap: 24px;
  }

  .logo {
    display: flex;
    align-items: center;
    gap: 6px;
    cursor: pointer;
    flex-shrink: 0;
  }

  .logo-icon {
    font-size: 28px;
  }

  .logo-text {
    font-size: 18px;
    font-weight: 600;
    color: var(--primary-color);
  }

  .search-box {
    flex: 1;
    max-width: 500px;
    display: flex;
    gap: 8px;
  }

  .search-input {
    flex: 1;
  }

  .search-input :deep(.el-input__wrapper) {
    border-radius: 20px;
    background: var(--bg-secondary);
    box-shadow: none;
    border: 1px solid var(--border-color);
  }

  .search-input :deep(.el-input__wrapper:focus-within) {
    border-color: var(--primary-color);
  }

  .search-btn {
    border-radius: 20px;
    padding: 0 20px;
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 4px;
  }

  .nav-btn {
    color: var(--text-secondary);
    font-weight: 500;
    font-size: 13px;
    gap: 4px;
  }

  .nav-btn:hover {
    color: var(--primary-color);
  }

  .main-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 20px;
  }

  .search-header {
    margin-bottom: 20px;
  }

  .search-title {
    font-size: 20px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0 0 8px;
  }

  .search-keyword {
    font-size: 14px;
    color: var(--text-secondary);
    margin: 0;
  }

  .keyword-text {
    color: var(--primary-color);
    font-weight: 500;
  }

  .result-count {
    margin-left: 12px;
    color: var(--text-tertiary);
    font-size: 13px;
  }

  .loading-wrapper {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 80px 20px;
    color: var(--text-tertiary);
    gap: 12px;
  }

  .loading-icon {
    font-size: 32px;
    animation: rotate 1s linear infinite;
    color: var(--primary-color);
  }

  @keyframes rotate {
    from {
      transform: rotate(0deg);
    }
    to {
      transform: rotate(360deg);
    }
  }

  .empty-state {
    padding: 80px 20px;
  }

  .empty-icon {
    font-size: 64px;
    margin-bottom: 16px;
  }

  .novel-list-section {
    background: var(--bg-secondary);
    border-radius: 8px;
    padding: 16px;
    border: 1px solid var(--border-color);
  }

  .novel-list {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .novel-item {
    display: flex;
    align-items: flex-start;
    padding: 14px 12px;
    background: var(--bg-primary);
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s;
    border: 1px solid transparent;
  }

  .novel-item:hover {
    border-color: var(--primary-color);
    background: var(--bg-secondary);
  }

  .novel-info {
    flex: 1;
    min-width: 0;
  }

  .novel-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 6px;
    flex-wrap: wrap;
  }

  .novel-category-tag {
    font-size: 10px;
    color: var(--primary-color);
    background: var(--primary-50);
    padding: 2px 6px;
    border-radius: 2px;
    flex-shrink: 0;
  }

  .novel-title {
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0;
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .novel-price-tag {
    font-size: 11px;
    color: var(--warning-color);
    background: rgba(250, 173, 20, 0.1);
    padding: 2px 8px;
    border-radius: 10px;
    flex-shrink: 0;
  }

  .novel-price-tag.free {
    color: var(--success-color);
    background: rgba(82, 196, 26, 0.1);
  }

  .novel-intro {
    font-size: 13px;
    color: var(--text-tertiary);
    margin: 0 0 8px;
    line-height: 1.5;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }

  .novel-meta {
    display: flex;
    gap: 16px;
    font-size: 12px;
    color: var(--text-tertiary);
  }

  .meta-item {
    display: flex;
    align-items: center;
    gap: 4px;
  }

  .pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: 20px;
    padding-top: 16px;
    border-top: 1px solid var(--border-color);
  }

  @media (max-width: 768px) {
    .header-inner {
      flex-wrap: wrap;
      height: auto;
      padding: 12px 16px;
      gap: 12px;
    }

    .search-box {
      order: 3;
      width: 100%;
      max-width: none;
    }

    .novel-header {
      flex-direction: column;
      align-items: flex-start;
    }

    .novel-title {
      white-space: normal;
    }
  }

  @media (max-width: 767px) {
    .header {
      position: sticky;
      top: 0;
      z-index: 100;
    }

    .header-inner {
      padding: 10px 12px;
      gap: 10px;
    }

    .logo-text {
      display: none;
    }

    .search-box {
      order: 2;
      gap: 8px;
    }

    .search-input {
      flex: 1;
    }

    .search-btn span {
      display: none;
    }

    .main-content {
      padding: 12px;
    }

    .result-info {
      padding: 12px;
      margin-bottom: 12px;
    }

    .result-count {
      font-size: 13px;
    }

    .filter-tabs {
      padding: 0;
      margin-bottom: 12px;
      overflow-x: auto;
    }

    .filter-tab {
      padding: 8px 12px;
      font-size: 12px;
      white-space: nowrap;
    }

    .novel-card {
      padding: 12px;
      gap: 12px;
    }

    .novel-cover {
      width: 65px;
      height: 87px;
    }

    .novel-title {
      font-size: 14px;
      -webkit-line-clamp: 1;
    }

    .novel-intro {
      font-size: 12px;
      -webkit-line-clamp: 2;
    }

    .novel-meta {
      font-size: 11px;
      gap: 8px;
    }

    .novel-footer {
      margin-top: 8px;
      padding-top: 8px;
    }

    .price-tag {
      font-size: 14px;
    }

    .load-more {
      padding: 12px;
    }

    .no-more {
      padding: 12px;
      font-size: 12px;
    }
  }

  @media (max-width: 480px) {
    .novel-card {
      padding: 10px;
    }

    .novel-cover {
      width: 55px;
      height: 73px;
    }

    .novel-title {
      font-size: 13px;
    }

    .novel-intro {
      display: none;
    }
  }
</style>

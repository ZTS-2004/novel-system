<template>
  <div class="rank-container">
    <header class="header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/home')">
          <AppLogo title="墨韵" subtitle="书阁" />
          <span class="page-tag new">新书榜</span>
        </div>

        <div class="header-actions">
          <el-button text class="nav-btn" @click="$router.push('/home')">
            <el-icon><HomeFilled /></el-icon>
            首页
          </el-button>
          <el-button text class="nav-btn" @click="$router.push('/hot')">
            <el-icon><TrendCharts /></el-icon>
            热门榜
          </el-button>
        </div>
      </div>
    </header>

    <main class="main-content">
      <section class="hero-section">
        <div class="hero-icon">📚</div>
        <h1 class="hero-title">新书排行榜</h1>
        <p class="hero-subtitle">最新上架的精彩作品，发现更多好书</p>
      </section>

      <div v-if="loading" class="loading-wrapper">
        <el-icon class="loading-icon">
          <Loading />
        </el-icon>
        <span>加载中...</span>
      </div>

      <el-empty v-else-if="novels.length === 0" description="暂无数据" class="empty-state">
        <template #image>
          <div class="empty-icon">📖</div>
        </template>
      </el-empty>

      <template v-else>
        <section class="top-three-section">
          <div class="section-header">
            <h2 class="section-title">TOP 3 新书</h2>
          </div>
          <div class="top-three">
            <div
              v-for="(novel, index) in novels.slice(0, 3)"
              :key="novel.id"
              :class="['top-card', `rank-${index + 1}`]"
              @click="goDetail(novel.id)"
            >
              <div class="rank-badge">
                <span class="rank-icon">{{ index === 0 ? '🥇' : index === 1 ? '🥈' : '🥉' }}</span>
                <span class="rank-number">第{{ index + 1 }}名</span>
              </div>
              <div class="top-info">
                <h3 class="top-title">
                  {{ novel.title }}
                </h3>
                <p class="top-author">
                  <el-icon><User /></el-icon>
                  {{ novel.authorName || '未知作者' }}
                </p>
                <p class="top-intro">
                  {{ novel.intro || '暂无简介' }}
                </p>
                <div class="top-meta">
                  <el-tag size="small" class="category-tag">
                    {{ novel.category }}
                  </el-tag>
                  <span class="create-time">
                    <el-icon><Clock /></el-icon>
                    {{ formatDate(novel.createTime) }}
                  </span>
                  <span :class="['price-tag', { free: novel.price === 0 }]">
                    {{ novel.price > 0 ? novel.price + '书币' : '免费' }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </section>

        <section class="rank-list-section">
          <div class="section-header">
            <h2 class="section-title">完整榜单</h2>
            <span class="total-count">共 {{ novels.length }} 部作品</span>
          </div>
          <div class="rank-list">
            <div
              v-for="(novel, index) in novels.slice(3)"
              :key="novel.id"
              class="rank-item hover-lift"
              @click="goDetail(novel.id)"
            >
              <div class="item-rank">
                {{ index + 4 }}
              </div>
              <div class="item-info">
                <div class="item-header">
                  <h4 class="item-title">
                    {{ novel.title }}
                  </h4>
                  <el-tag size="small" class="category-tag">
                    {{ novel.category }}
                  </el-tag>
                </div>
                <p class="item-author">
                  {{ novel.authorName || '未知作者' }}
                </p>
                <p class="item-intro">
                  {{ novel.intro || '暂无简介' }}
                </p>
              </div>
              <div class="item-stats">
                <span class="stat-item">
                  <el-icon><Clock /></el-icon>
                  {{ formatDate(novel.createTime) }}
                </span>
                <span :class="['price-tag', { free: novel.price === 0 }]">
                  {{ novel.price > 0 ? novel.price + '书币' : '免费' }}
                </span>
              </div>
              <el-icon class="item-arrow">
                <ArrowRight />
              </el-icon>
            </div>
          </div>
        </section>
      </template>
    </main>
  </div>
</template>

<script setup>
  import { ref, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage } from 'element-plus'
  import { HomeFilled, TrendCharts, Clock, User, ArrowRight, Loading } from '@element-plus/icons-vue'
  import request from '@/utils/request'
  import { API } from '@/utils/request'
  import AppLogo from '@/components/AppLogo.vue'

  const router = useRouter()
  const novels = ref([])
  const loading = ref(true)

  const loadNewNovels = async () => {
    loading.value = true
    try {
      const res = await request({
        method: 'GET',
        url: API.reader.new.path,
        params: { limit: 50 },
      })
      novels.value = res.data || []
    } catch (error) {
      ElMessage.error('加载新书榜失败')
    } finally {
      loading.value = false
    }
  }

  const formatDate = (dateStr) => {
    if (!dateStr) return '未知'
    const date = new Date(dateStr)
    return `${date.getMonth() + 1}月${date.getDate()}日`
  }

  const goDetail = (id) => router.push(`/novel/${id}`)

  onMounted(() => loadNewNovels())
</script>

<style scoped>
  .rank-container {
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
    justify-content: space-between;
  }

  .logo {
    display: flex;
    align-items: center;
    gap: 6px;
    cursor: pointer;
  }

  .logo-icon {
    font-size: 28px;
  }

  .logo-text {
    font-size: 18px;
    font-weight: 600;
    color: var(--primary-color);
  }

  .page-tag.new {
    font-size: 11px;
    color: white;
    background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
    padding: 2px 8px;
    border-radius: 10px;
    margin-left: 4px;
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

  .hero-section {
    text-align: center;
    padding: 40px 20px;
    margin-bottom: 20px;
  }

  .hero-icon {
    font-size: 48px;
    margin-bottom: 12px;
  }

  .hero-title {
    font-size: 28px;
    font-weight: 700;
    color: var(--text-primary);
    margin: 0 0 8px;
  }

  .hero-subtitle {
    font-size: 14px;
    color: var(--text-tertiary);
    margin: 0;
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

  .top-three-section {
    margin-bottom: 20px;
  }

  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
  }

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0;
  }

  .total-count {
    font-size: 12px;
    color: var(--text-tertiary);
  }

  .top-three {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
  }

  .top-card {
    background: var(--bg-secondary);
    border-radius: 8px;
    padding: 16px;
    cursor: pointer;
    transition: all 0.2s;
    border: 1px solid var(--border-color);
    position: relative;
  }

  .top-card:hover {
    border-color: var(--primary-color);
    transform: translateY(-2px);
  }

  .top-card.rank-1 {
    background: linear-gradient(135deg, #e6f7ff 0%, #bae7ff 100%);
    border-color: #69c0ff;
  }

  .top-card.rank-2 {
    background: linear-gradient(135deg, #f6ffed 0%, #d9f7be 100%);
    border-color: #95de64;
  }

  .top-card.rank-3 {
    background: linear-gradient(135deg, #fffbe6 0%, #fff1b8 100%);
    border-color: #ffd666;
  }

  .rank-badge {
    display: flex;
    align-items: center;
    gap: 6px;
    margin-bottom: 12px;
  }

  .rank-icon {
    font-size: 24px;
  }

  .rank-number {
    font-size: 12px;
    color: var(--text-tertiary);
    font-weight: 500;
  }

  .top-info {
    min-height: 0;
  }

  .top-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0 0 6px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .top-author {
    font-size: 13px;
    color: var(--text-secondary);
    margin: 0 0 8px;
    display: flex;
    align-items: center;
    gap: 4px;
  }

  .top-intro {
    font-size: 12px;
    color: var(--text-tertiary);
    margin: 0 0 10px;
    line-height: 1.5;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }

  .top-meta {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-wrap: wrap;
  }

  .category-tag {
    background: var(--primary-50);
    color: var(--primary-color);
    border: none;
  }

  .create-time {
    font-size: 12px;
    color: var(--text-tertiary);
    display: flex;
    align-items: center;
    gap: 3px;
  }

  .price-tag {
    font-size: 11px;
    color: var(--warning-color);
    background: rgba(250, 173, 20, 0.1);
    padding: 2px 8px;
    border-radius: 10px;
  }

  .price-tag.free {
    color: var(--success-color);
    background: rgba(82, 196, 26, 0.1);
  }

  .rank-list-section {
    background: var(--bg-secondary);
    border-radius: 8px;
    padding: 16px;
    border: 1px solid var(--border-color);
  }

  .rank-list {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .rank-item {
    display: flex;
    align-items: center;
    padding: 12px;
    background: var(--bg-primary);
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s;
    border: 1px solid transparent;
  }

  .rank-item:hover {
    border-color: var(--primary-color);
    background: var(--bg-secondary);
  }

  .item-rank {
    width: 32px;
    height: 32px;
    border-radius: 6px;
    background: var(--bg-secondary);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    font-weight: 600;
    color: var(--text-tertiary);
    margin-right: 12px;
    flex-shrink: 0;
  }

  .item-info {
    flex: 1;
    min-width: 0;
  }

  .item-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 4px;
  }

  .item-title {
    font-size: 14px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .item-author {
    font-size: 12px;
    color: var(--text-secondary);
    margin: 0 0 4px;
  }

  .item-intro {
    font-size: 12px;
    color: var(--text-tertiary);
    margin: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .item-stats {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-right: 12px;
    flex-shrink: 0;
  }

  .stat-item {
    font-size: 12px;
    color: var(--text-tertiary);
    display: flex;
    align-items: center;
    gap: 4px;
  }

  .item-arrow {
    color: var(--text-tertiary);
    flex-shrink: 0;
  }

  @media (max-width: 768px) {
    .top-three {
      grid-template-columns: 1fr;
    }

    .top-card.rank-1,
    .top-card.rank-2,
    .top-card.rank-3 {
      background: var(--bg-secondary);
      border-color: var(--border-color);
    }

    .rank-item {
      flex-wrap: wrap;
    }

    .item-stats {
      width: 100%;
      margin-top: 8px;
      margin-right: 0;
      justify-content: flex-start;
    }

    .item-arrow {
      display: none;
    }
  }

  @media (max-width: 767px) {
    .rank-header {
      padding: 16px 12px;
    }

    .header-inner {
      padding: 0;
    }

    .logo-text {
      display: none;
    }

    .back-btn span {
      display: none;
    }

    .main-content {
      padding: 12px;
    }

    .rank-tabs {
      padding: 0 12px;
      margin-bottom: 12px;
    }

    .rank-tab {
      padding: 10px 14px;
      font-size: 13px;
    }

    .top-three {
      gap: 10px;
    }

    .top-card {
      padding: 14px;
    }

    .top-card .rank-badge {
      width: 28px;
      height: 28px;
      font-size: 14px;
    }

    .top-card .novel-cover {
      width: 70px;
      height: 95px;
    }

    .top-card .novel-title {
      font-size: 15px;
    }

    .rank-list {
      padding: 12px;
    }

    .rank-item {
      padding: 12px 0;
    }

    .rank-item .rank-number {
      width: 24px;
      font-size: 14px;
    }

    .rank-item .novel-cover {
      width: 55px;
      height: 73px;
    }

    .rank-item .novel-title {
      font-size: 13px;
    }

    .rank-item .novel-author {
      font-size: 11px;
    }

    .item-stats {
      font-size: 11px;
    }
  }
</style>

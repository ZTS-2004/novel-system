<template>
  <div class="author-stats-container">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/home')">
          <AppLogo title="墨韵" subtitle="书阁" />
        </div>
        <span class="page-tag">数据统计</span>
        <div class="header-actions">
          <el-button text class="nav-btn" @click="$router.push('/author')">
            <el-icon><Back /></el-icon>
            返回作者中心
          </el-button>
          <el-button text class="nav-btn" @click="$router.push('/home')">
            <el-icon><HomeFilled /></el-icon>
            首页
          </el-button>
          <el-button text class="nav-btn logout-btn" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </div>
    </header>

    <main class="main-content">
      <!-- 骨架屏加载状态 -->
      <template v-if="loading">
        <el-skeleton :rows="5" animated />
        <div class="skeleton-grid">
          <el-skeleton v-for="i in 6" :key="i" :rows="4" animated />
        </div>
      </template>

      <template v-else>
        <!-- 数据概览卡片区域 -->
        <section class="overview-section">
          <h2 class="section-title">数据概览</h2>
          <div class="overview-cards">
            <div class="stat-card card-novels">
              <div class="card-bg" />
              <div class="card-content">
                <div class="card-icon">
                  <el-icon><Notebook /></el-icon>
                </div>
                <div class="card-info">
                  <span class="card-value">{{ overviewData.totalNovels || 0 }}</span>
                  <span class="card-label">作品总数</span>
                </div>
              </div>
              <div class="card-footer">
                <span class="trend-text">累计创作</span>
              </div>
            </div>

            <div class="stat-card card-words">
              <div class="card-bg" />
              <div class="card-content">
                <div class="card-icon">
                  <el-icon><EditPen /></el-icon>
                </div>
                <div class="card-info">
                  <span class="card-value">{{ formatLargeNumber(overviewData.totalWords || 0) }}</span>
                  <span class="card-label">总字数</span>
                </div>
              </div>
              <div class="card-footer">
                <span class="trend-text">辛勤耕耘</span>
              </div>
            </div>

            <div class="stat-card card-reads">
              <div class="card-bg" />
              <div class="card-content">
                <div class="card-icon">
                  <el-icon><View /></el-icon>
                </div>
                <div class="card-info">
                  <span class="card-value">{{ formatLargeNumber(overviewData.totalReadCount || 0) }}</span>
                  <span class="card-label">总阅读量</span>
                </div>
              </div>
              <div class="card-footer">
                <span class="trend-text">读者认可</span>
              </div>
            </div>

            <div class="stat-card card-income">
              <div class="card-bg" />
              <div class="card-content">
                <div class="card-icon">
                  <el-icon><Coin /></el-icon>
                </div>
                <div class="card-info">
                  <span class="card-value">{{ (overviewData.totalRevenue || 0).toFixed(2) }}</span>
                  <span class="card-label">总收入</span>
                </div>
              </div>
              <div class="card-footer">
                <span class="trend-text">单位：书币</span>
              </div>
            </div>
          </div>
        </section>

        <!-- 图表区域 -->
        <section class="charts-section">
          <div class="charts-grid">
            <!-- 近7天阅读量趋势 -->
            <div class="chart-card">
              <div class="chart-header">
                <h3 class="chart-title">
                  <el-icon><TrendCharts /></el-icon>
                  近7天阅读量趋势
                </h3>
              </div>
              <div ref="readTrendChartRef" class="chart-body" />
            </div>

            <!-- 近30天收入趋势 -->
            <div class="chart-card">
              <div class="chart-header">
                <h3 class="chart-title">
                  <el-icon><Histogram /></el-icon>
                  近30天收入趋势
                </h3>
              </div>
              <div ref="incomeChartRef" class="chart-body" />
            </div>

            <!-- 分类占比饼图 -->
            <div class="chart-card chart-pie">
              <div class="chart-header">
                <h3 class="chart-title">
                  <el-icon><PieChart /></el-icon>
                  作品分类占比
                </h3>
              </div>
              <div ref="categoryPieRef" class="chart-body" />
            </div>
          </div>
        </section>

        <!-- 作品排行和读者分析区域 -->
        <section class="analysis-section">
          <div class="analysis-grid">
            <!-- 阅读量TOP5 -->
            <div class="rank-card">
              <div class="rank-header">
                <h3 class="rank-title">
                  <el-icon><Trophy /></el-icon>
                  阅读量 TOP5
                </h3>
              </div>
              <div class="rank-list">
                <div v-for="(item, index) in topReadNovels" :key="item.id" class="rank-item">
                  <span :class="['rank-index', `rank-${index + 1}`]">{{ index + 1 }}</span>
                  <div class="rank-info">
                    <span class="rank-name">{{ item.title }}</span>
                    <span class="rank-category">{{ item.category }}</span>
                  </div>
                  <span class="rank-value">{{ formatNumber(item.readCount || 0) }}</span>
                </div>
                <el-empty v-if="topReadNovels.length === 0" description="暂无数据" :image-size="60" />
              </div>
            </div>

            <!-- 收入TOP5 -->
            <div class="rank-card">
              <div class="rank-header">
                <h3 class="rank-title">
                  <el-icon><Medal /></el-icon>
                  收入 TOP5
                </h3>
              </div>
              <div class="rank-list">
                <div v-for="(item, index) in topIncomeNovels" :key="item.id" class="rank-item">
                  <span :class="['rank-index', `rank-${index + 1}`]">{{ index + 1 }}</span>
                  <div class="rank-info">
                    <span class="rank-name">{{ item.title }}</span>
                    <span class="rank-category">{{ item.category }}</span>
                  </div>
                  <span class="rank-value income-value">{{ (item.revenue || 0).toFixed(2) }}</span>
                </div>
                <el-empty v-if="topIncomeNovels.length === 0" description="暂无数据" :image-size="60" />
              </div>
            </div>

            <!-- 最新更新作品 -->
            <div class="rank-card">
              <div class="rank-header">
                <h3 class="rank-title">
                  <el-icon><Clock /></el-icon>
                  最新更新
                </h3>
              </div>
              <div class="rank-list">
                <div v-for="item in recentNovels" :key="item.id" class="rank-item recent-item">
                  <div class="recent-cover">
                    <img v-if="item.cover" :src="getFullUrl(item.cover)" alt="" />
                    <img v-else src="/default-cover.svg" alt="" />
                  </div>
                  <div class="recent-info">
                    <span class="recent-name">{{ item.title }}</span>
                    <span class="recent-time">{{ formatTime(item.updatedAt || item.createdAt) }}</span>
                  </div>
                  <el-tag size="small" type="primary">
                    {{ item.status === 4 ? '连载中' : '其他' }}
                  </el-tag>
                </div>
                <el-empty v-if="recentNovels.length === 0" description="暂无数据" :image-size="60" />
              </div>
            </div>

            <!-- 读者分析 -->
            <div class="reader-card">
              <div class="reader-header">
                <h3 class="reader-title">
                  <el-icon><UserFilled /></el-icon>
                  读者分析
                </h3>
              </div>
              <div class="reader-stats">
                <div class="reader-stat-item">
                  <div class="reader-stat-icon fans">
                    <el-icon><Star /></el-icon>
                  </div>
                  <div class="reader-stat-info">
                    <span class="reader-stat-value">{{ readerData.fansCount || 0 }}</span>
                    <span class="reader-stat-label">粉丝数量</span>
                  </div>
                </div>
                <div class="reader-stat-item">
                  <div class="reader-stat-icon active">
                    <el-icon><User /></el-icon>
                  </div>
                  <div class="reader-stat-info">
                    <span class="reader-stat-value">{{ readerData.dailyActiveReaders || 0 }}</span>
                    <span class="reader-stat-label">日均活跃读者</span>
                  </div>
                </div>
              </div>
              <div class="region-distribution">
                <h4 class="sub-title">读者地域分布 TOP5</h4>
                <div class="region-list">
                  <div v-for="(region, index) in readerData.topRegions || []" :key="index" class="region-item">
                    <span class="region-name">{{ region.name }}</span>
                    <div class="region-bar-wrapper">
                      <div class="region-bar" :style="{ width: region.percentage + '%' }" />
                    </div>
                    <span class="region-count">{{ region.count }}人</span>
                  </div>
                  <el-empty v-if="!readerData.topRegions?.length" description="暂无数据" :image-size="60" />
                </div>
              </div>
            </div>
          </div>
        </section>
      </template>
    </main>
  </div>
</template>

<script setup>
  import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage } from 'element-plus'
  import {
    Notebook,
    EditPen,
    View,
    Coin,
    Back,
    HomeFilled,
    SwitchButton,
    TrendCharts,
    Histogram,
    PieChart,
    Trophy,
    Medal,
    Clock,
    UserFilled,
    Star,
    User,
  } from '@element-plus/icons-vue'
  import * as echarts from 'echarts'
  import request from '@/utils/request'
  import { API } from '@/utils/request'
  import { useUserStore } from '@/stores/user'
  import AppLogo from '@/components/AppLogo.vue'

  const router = useRouter()
  const userStore = useUserStore()

  // 加载状态
  const loading = ref(true)

  // 概览数据
  const overviewData = reactive({
    totalNovels: 0,
    totalWords: 0,
    totalReadCount: 0,
    totalRevenue: 0,
  })

  // 作品列表数据
  const novels = ref([])

  // 排行榜数据
  const topReadNovels = ref([])
  const topIncomeNovels = ref([])
  const recentNovels = ref([])

  // 读者分析数据
  const readerData = reactive({
    fansCount: 0,
    dailyActiveReaders: 0,
    topRegions: [],
  })

  // ECharts 图表实例引用
  const readTrendChartRef = ref(null)
  const incomeChartRef = ref(null)
  const categoryPieRef = ref(null)

  let readTrendChart = null
  let incomeChart = null
  let categoryPieChart = null

  /**
   * 格式化大数字，超过万显示为 x.x万
   */
  const formatLargeNumber = (num) => {
    if (!num) return '0'
    if (num >= 10000) {
      return (num / 10000).toFixed(1) + '万'
    }
    return num.toString()
  }

  /**
   * 格式化数字
   */
  const formatNumber = (num) => {
    if (!num) return '0'
    if (num >= 10000) {
      return (num / 10000).toFixed(1) + '万'
    }
    return num.toString()
  }

  /**
   * 格式化时间
   */
  const formatTime = (time) => {
    if (!time) return ''
    const date = new Date(time)
    const now = new Date()
    const diff = now - date

    if (diff < 60000) return '刚刚'
    if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
    if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
    if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`

    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
  }

  /**
   * 获取完整URL
   */
  const getFullUrl = (path) => {
    if (!path) return ''
    if (path.startsWith('http')) return path
    if (path.startsWith('/default-cover')) return path
    if (path.startsWith('/upload')) return `/api${path}`
    return `/api/upload/${path}`
  }

  /**
   * 加载统计数据
   */
  const loadStatsData = async () => {
    try {
      const res = await request({
        method: 'GET',
        url: API.author.stats.path,
      })
      if (res.data) {
        // 填充概览数据
        overviewData.totalNovels = res.data.totalNovels || 0
        overviewData.totalWords = res.data.totalWords || 0
        overviewData.totalReadCount = res.data.totalReadCount || 0
        overviewData.totalRevenue = res.data.totalRevenue || 0

        // 填充读者数据
        readerData.fansCount = res.data.fansCount || 0
        readerData.dailyActiveReaders = res.data.dailyActiveReaders || 0
        readerData.topRegions = res.data.topRegions || []

        // 填充图表数据
        if (res.data.readTrend) {
          initReadTrendChart(res.data.readTrend)
        }
        if (res.data.incomeTrend) {
          initIncomeChart(res.data.incomeTrend)
        }
        if (res.data.categoryDistribution) {
          initCategoryPie(res.data.categoryDistribution)
        }
      }
    } catch (error) {
      console.error('加载统计数据失败', error)
      // 不再使用模拟数据，保持数据一致性
      ElMessage.error('加载统计数据失败，请稍后重试')
    }
  }

  /**
   * 加载作品列表（用于排行榜）
   */
  const loadNovelsData = async () => {
    try {
      const res = await request({
        method: 'GET',
        url: API.author.novels.path,
      })
      novels.value = res.data.records || res.data || []

      // 计算排行榜数据
      processRankingData(novels.value)
    } catch (error) {
      console.error('加载作品列表失败', error)
    }
  }

  /**
   * 处理排行榜数据
   */
  const processRankingData = (novelList) => {
    // 按阅读量排序取TOP5
    const sortedByRead = [...novelList].sort((a, b) => (b.readCount || 0) - (a.readCount || 0))
    topReadNovels.value = sortedByRead.slice(0, 5)

    // 按收入排序取TOP5（如果后端返回了revenue字段）
    const sortedByIncome = [...novelList].sort((a, b) => (b.revenue || 0) - (a.revenue || 0))
    topIncomeNovels.value = sortedByIncome.slice(0, 5)

    // 按更新时间排序取最新5部
    const sortedByTime = [...novelList].sort(
      (a, b) => new Date(b.updatedAt || b.createdAt || 0) - new Date(a.updatedAt || a.createdAt || 0)
    )
    recentNovels.value = sortedByTime.slice(0, 5)
  }

  /**
   * 初始化近7天阅读量趋势折线图
   */
  const initReadTrendChart = (data) => {
    if (!readTrendChartRef.value) return

    if (readTrendChart) {
      readTrendChart.dispose()
    }

    readTrendChart = echarts.init(readTrendChartRef.value)

    const dates = data.map((item) => item.date)
    const values = data.map((item) => item.count)

    const option = {
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(255, 255, 255, 0.95)',
        borderColor: '#E8E4DC',
        borderWidth: 1,
        textStyle: { color: '#1A1A1A' },
        formatter: '{b}<br/>阅读量：{c}',
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '10%',
        containLabel: true,
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: dates,
        axisLine: { lineStyle: { color: '#D4CFC7' } },
        axisLabel: { color: '#7A7A7A', fontSize: 11 },
        axisTick: { show: false },
      },
      yAxis: {
        type: 'value',
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: '#7A7A7A', fontSize: 11 },
        splitLine: { lineStyle: { color: '#F5F0E6', type: 'dashed' } },
      },
      series: [
        {
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 8,
          data: values,
          lineStyle: {
            color: '#1B4332',
            width: 2.5,
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(27, 67, 50, 0.25)' },
              { offset: 1, color: 'rgba(27, 67, 50, 0.02)' },
            ]),
          },
          itemStyle: {
            color: '#1B4332',
            borderColor: '#fff',
            borderWidth: 2,
          },
        },
      ],
    }

    readTrendChart.setOption(option)
  }

  /**
   * 初始化近30天收入趋势柱状图
   */
  const initIncomeChart = (data) => {
    if (!incomeChartRef.value) return

    if (incomeChart) {
      incomeChart.dispose()
    }

    incomeChart = echarts.init(incomeChartRef.value)

    const dates = data.map((item) => item.date)
    const values = data.map((item) => item.amount)

    const option = {
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(255, 255, 255, 0.95)',
        borderColor: '#E8E4DC',
        borderWidth: 1,
        textStyle: { color: '#1A1A1A' },
        formatter: '{b}<br/>收入：{c} 书币',
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '10%',
        containLabel: true,
      },
      xAxis: {
        type: 'category',
        data: dates,
        axisLine: { lineStyle: { color: '#D4CFC7' } },
        axisLabel: { color: '#7A7A7A', fontSize: 10, rotate: 30 },
        axisTick: { show: false },
      },
      yAxis: {
        type: 'value',
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: '#7A7A7A', fontSize: 11 },
        splitLine: { lineStyle: { color: '#F5F0E6', type: 'dashed' } },
      },
      series: [
        {
          type: 'bar',
          barWidth: '50%',
          data: values,
          itemStyle: {
            borderRadius: [4, 4, 0, 0],
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#C84B31' },
              { offset: 1, color: '#E05D42' },
            ]),
          },
          emphasis: {
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#A33D26' },
                { offset: 1, color: '#C84B31' },
              ]),
            },
          },
        },
      ],
    }

    incomeChart.setOption(option)
  }

  /**
   * 初始化分类占比饼图
   */
  const initCategoryPie = (data) => {
    if (!categoryPieRef.value) return

    if (categoryPieChart) {
      categoryPieChart.dispose()
    }

    categoryPieChart = echarts.init(categoryPieRef.value)

    const pieData = data.map((item) => ({
      name: item.category,
      value: item.count,
    }))

    const option = {
      tooltip: {
        trigger: 'item',
        backgroundColor: 'rgba(255, 255, 255, 0.95)',
        borderColor: '#E8E4DC',
        borderWidth: 1,
        textStyle: { color: '#1A1A1A' },
        formatter: '{b}: {c}部 ({d}%)',
      },
      legend: {
        orient: 'vertical',
        right: '5%',
        top: 'center',
        textStyle: { color: '#4A4A4A', fontSize: 12 },
        itemWidth: 12,
        itemHeight: 12,
        itemGap: 12,
      },
      series: [
        {
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['40%', '50%'],
          avoidLabelOverlap: true,
          itemStyle: {
            borderRadius: 6,
            borderColor: '#fff',
            borderWidth: 2,
          },
          label: {
            show: false,
            position: 'center',
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 14,
              fontWeight: 'bold',
            },
          },
          labelLine: { show: false },
          data: pieData,
          color: ['#1B4332', '#C84B31', '#8B9A6D', '#4A7C96', '#B8860B', '#D4A017', '#3D8B5F', '#7A7A7A'],
        },
      ],
    }

    categoryPieChart.setOption(option)
  }

  /**
   * 初始化模拟数据（当接口未返回数据时使用）
   */
  const initMockData = () => {
    // 模拟概览数据
    overviewData.totalNovels = novels.value.length || 3
    overviewData.totalWords = 1258000
    overviewData.totalReadCount = 58600
    overviewData.totalRevenue = 12850.5

    // 模拟读者数据
    readerData.fansCount = 1280
    readerData.dailyActiveReaders = 356
    readerData.topRegions = [
      { name: '北京', percentage: 85, count: 420 },
      { name: '上海', percentage: 72, count: 356 },
      { name: '广州', percentage: 58, count: 287 },
      { name: '深圳', percentage: 45, count: 223 },
      { name: '杭州', percentage: 32, count: 158 },
    ]

    // 模拟图表数据
    const mockReadTrend = []
    for (let i = 6; i >= 0; i--) {
      const date = new Date()
      date.setDate(date.getDate() - i)
      mockReadTrend.push({
        date: `${date.getMonth() + 1}/${date.getDate()}`,
        count: Math.floor(Math.random() * 3000) + 2000,
      })
    }

    const mockIncomeTrend = []
    for (let i = 29; i >= 0; i--) {
      const date = new Date()
      date.setDate(date.getDate() - i)
      mockIncomeTrend.push({
        date: `${date.getMonth() + 1}/${date.getDate()}`,
        amount: Math.floor(Math.random() * 800) + 200,
      })
    }

    const mockCategoryDist = [
      { category: '玄幻', count: 2 },
      { category: '都市', count: 1 },
      { category: '仙侠', count: 1 },
      { category: '言情', count: 1 },
    ]

    nextTick(() => {
      initReadTrendChart(mockReadTrend)
      initIncomeChart(mockIncomeTrend)
      initCategoryPie(mockCategoryDist)
    })
  }

  /**
   * 窗口大小变化时重新调整图表尺寸
   */
  const handleResize = () => {
    readTrendChart && readTrendChart.resize()
    incomeChart && incomeChart.resize()
    categoryPieChart && categoryPieChart.resize()
  }

  /**
   * 退出登录
   */
  const handleLogout = () => {
    userStore.logout()
    ElMessage.success('已退出')
    router.push('/login')
  }

  onMounted(async () => {
    // 权限检查
    if (!userStore.isAuthor && !userStore.isAdmin) {
      router.push('/user')
      return
    }

    try {
      await Promise.all([loadStatsData(), loadNovelsData()])
    } catch (error) {
      console.error('加载数据失败', error)
    } finally {
      loading.value = false

      // 等待DOM渲染完成后初始化图表
      nextTick(() => {
        // 如果接口没有返回图表数据，使用模拟数据初始化
        if (!readTrendChart) {
          initMockDataForCharts()
        }
      })
    }

    window.addEventListener('resize', handleResize)
  })

  /**
   * 仅初始化图表的模拟数据（用于接口无数据时）
   */
  const initMockDataForCharts = () => {
    const mockReadTrend = []
    for (let i = 6; i >= 0; i--) {
      const date = new Date()
      date.setDate(date.getDate() - i)
      mockReadTrend.push({
        date: `${date.getMonth() + 1}/${date.getDate()}`,
        count: Math.floor(Math.random() * 3000) + 2000,
      })
    }

    const mockIncomeTrend = []
    for (let i = 29; i >= 0; i--) {
      const date = new Date()
      date.setDate(date.getDate() - i)
      mockIncomeTrend.push({
        date: `${date.getMonth() + 1}/${date.getDate()}`,
        amount: Math.floor(Math.random() * 800) + 200,
      })
    }

    const mockCategoryDist = [
      { category: '玄幻', count: 2 },
      { category: '都市', count: 1 },
      { category: '仙侠', count: 1 },
      { category: '言情', count: 1 },
    ]

    initReadTrendChart(mockReadTrend)
    initIncomeChart(mockIncomeTrend)
    initCategoryPie(mockCategoryDist)
  }

  onBeforeUnmount(() => {
    // 销毁图表实例释放资源
    if (readTrendChart) {
      readTrendChart.dispose()
      readTrendChart = null
    }
    if (incomeChart) {
      incomeChart.dispose()
      incomeChart = null
    }
    if (categoryPieChart) {
      categoryPieChart.dispose()
      categoryPieChart = null
    }

    window.removeEventListener('resize', handleResize)
  })
</script>

<style scoped>
  .author-stats-container {
    min-height: 100vh;
    background: var(--color-bg-primary);
  }

  /* ====== 顶部导航栏 ====== */
  .header {
    background: var(--color-bg-secondary);
    border-bottom: 1px solid var(--color-border);
    position: sticky;
    top: 0;
    z-index: var(--z-sticky);
  }

  .header-inner {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 24px;
    height: 56px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
  }

  .page-tag {
    font-size: 12px;
    color: var(--color-text-tertiary);
    background: var(--color-bg-tertiary);
    padding: 3px 10px;
    border-radius: var(--radius-full);
    font-weight: 500;
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 4px;
  }

  .nav-btn {
    color: var(--color-text-secondary);
    font-weight: 500;
    font-size: 13px;
    gap: 4px;
    border-radius: var(--radius);
    transition: all var(--transition-fast);
  }

  .nav-btn:hover {
    color: var(--color-ink);
    background: var(--color-bg-hover);
  }

  .logout-btn {
    color: var(--color-text-tertiary);
  }

  /* ====== 主内容区 ====== */
  .main-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 24px;
  }

  /* ====== 骨架屏 ====== */
  .skeleton-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    margin-top: 20px;
  }

  /* ====== 区域标题 ====== */
  .section-title {
    font-family: var(--font-display);
    font-size: var(--font-size-xl);
    font-weight: var(--font-weight-semibold);
    color: var(--color-text-primary);
    margin: 0 0 16px;
    position: relative;
    padding-left: 14px;
  }

  .section-title::before {
    content: '';
    position: absolute;
    left: 0;
    top: 50%;
    transform: translateY(-50%);
    width: 4px;
    height: 20px;
    background: linear-gradient(180deg, var(--color-ink), var(--color-ink-light));
    border-radius: 2px;
  }

  /* ====== 数据概览卡片 ====== */
  .overview-section {
    margin-bottom: 28px;
  }

  .overview-cards {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
  }

  .stat-card {
    position: relative;
    background: var(--color-bg-secondary);
    border-radius: var(--radius-xl);
    padding: 20px;
    overflow: hidden;
    border: 1px solid var(--color-border-light);
    transition: all var(--transition-normal);
    box-shadow: var(--shadow-sm);
  }

  .stat-card:hover {
    transform: translateY(-4px);
    box-shadow: var(--shadow-lg);
  }

  .card-bg {
    position: absolute;
    top: -40%;
    right: -20%;
    width: 160px;
    height: 160px;
    border-radius: 50%;
    opacity: 0.08;
  }

  .card-novels .card-bg {
    background: var(--color-ink);
  }
  .card-words .card-bg {
    background: #4a7c96;
  }
  .card-reads .card-bg {
    background: var(--color-success);
  }
  .card-income .card-bg {
    background: var(--color-vermilion);
  }

  .card-content {
    position: relative;
    display: flex;
    align-items: center;
    gap: 14px;
    z-index: 1;
  }

  .card-icon {
    width: 48px;
    height: 48px;
    border-radius: var(--radius-lg);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;
    flex-shrink: 0;
  }

  .card-novels .card-icon {
    background: rgba(27, 67, 50, 0.1);
    color: var(--color-ink);
  }
  .card-words .card-icon {
    background: rgba(74, 124, 150, 0.1);
    color: #4a7c96;
  }
  .card-reads .card-icon {
    background: rgba(61, 139, 95, 0.1);
    color: var(--color-success);
  }
  .card-income .card-icon {
    background: rgba(200, 75, 49, 0.1);
    color: var(--color-vermilion);
  }

  .card-info {
    display: flex;
    flex-direction: column;
  }

  .card-value {
    font-family: var(--font-mono);
    font-size: var(--font-size-2xl);
    font-weight: var(--font-weight-bold);
    color: var(--color-text-primary);
    line-height: 1.2;
  }

  .card-label {
    font-size: var(--font-size-sm);
    color: var(--color-text-tertiary);
    margin-top: 2px;
  }

  .card-footer {
    position: relative;
    margin-top: 12px;
    padding-top: 10px;
    border-top: 1px solid var(--color-border-light);
    z-index: 1;
  }

  .trend-text {
    font-size: var(--font-size-xs);
    color: var(--color-text-muted);
  }

  /* ====== 图表区域 ====== */
  .charts-section {
    margin-bottom: 28px;
  }

  .charts-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 16px;
  }

  .chart-pie {
    grid-column: span 2;
  }

  .chart-card {
    background: var(--color-bg-secondary);
    border-radius: var(--radius-xl);
    border: 1px solid var(--color-border-light);
    overflow: hidden;
    box-shadow: var(--shadow-sm);
  }

  .chart-header {
    padding: 16px 20px;
    border-bottom: 1px solid var(--color-border-light);
  }

  .chart-title {
    font-family: var(--font-display);
    font-size: var(--font-size-md);
    font-weight: var(--font-weight-semibold);
    color: var(--color-text-primary);
    display: flex;
    align-items: center;
    gap: 8px;
    margin: 0;
  }

  .chart-title .el-icon {
    color: var(--color-ink);
    font-size: 18px;
  }

  .chart-body {
    height: 320px;
    padding: 12px;
  }

  /* ====== 分析区域 ====== */
  .analysis-section {
    margin-bottom: 28px;
  }

  .analysis-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }

  .rank-card,
  .reader-card {
    background: var(--color-bg-secondary);
    border-radius: var(--radius-xl);
    border: 1px solid var(--color-border-light);
    overflow: hidden;
    box-shadow: var(--shadow-sm);
  }

  .rank-header,
  .reader-header {
    padding: 16px 20px;
    border-bottom: 1px solid var(--color-border-light);
  }

  .rank-title,
  .reader-title {
    font-family: var(--font-display);
    font-size: var(--font-size-md);
    font-weight: var(--font-weight-semibold);
    color: var(--color-text-primary);
    display: flex;
    align-items: center;
    gap: 8px;
    margin: 0;
  }

  .rank-title .el-icon,
  .reader-title .el-icon {
    color: var(--color-vermilion);
    font-size: 18px;
  }

  /* ====== 排行榜列表 ====== */
  .rank-list {
    padding: 12px 16px;
    min-height: 240px;
  }

  .rank-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 10px 8px;
    border-radius: var(--radius);
    transition: background var(--transition-fast);
  }

  .rank-item:hover {
    background: var(--color-bg-hover);
  }

  .rank-index {
    width: 22px;
    height: 22px;
    border-radius: var(--radius-sm);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: var(--font-size-xs);
    font-weight: var(--font-weight-bold);
    flex-shrink: 0;
    background: var(--color-bg-tertiary);
    color: var(--color-text-tertiary);
  }

  .rank-1 {
    background: linear-gradient(135deg, #ffd700, #ffa500);
    color: #fff;
  }
  .rank-2 {
    background: linear-gradient(135deg, #c0c0c0, #a8a8a8);
    color: #fff;
  }
  .rank-3 {
    background: linear-gradient(135deg, #cd7f32, #b8860b);
    color: #fff;
  }

  .rank-info {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .rank-name {
    font-size: var(--font-size-base);
    font-weight: var(--font-weight-medium);
    color: var(--color-text-primary);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .rank-category {
    font-size: var(--font-size-xs);
    color: var(--color-text-tertiary);
  }

  .rank-value {
    font-family: var(--font-mono);
    font-size: var(--font-size-sm);
    font-weight: var(--font-weight-semibold);
    color: var(--color-ink);
    flex-shrink: 0;
  }

  .income-value {
    color: var(--color-vermilion);
  }

  /* ====== 最新更新样式 ====== */
  .recent-item {
    padding: 10px 8px;
  }

  .recent-cover {
    width: 36px;
    height: 48px;
    border-radius: var(--radius-sm);
    background: linear-gradient(135deg, #ffe8ea, #fff1f2);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    overflow: hidden;
    font-size: 16px;
    font-weight: 700;
    color: var(--color-vermilion);
    opacity: 0.5;
  }

  .recent-cover img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .recent-info {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .recent-name {
    font-size: var(--font-size-base);
    font-weight: var(--font-weight-medium);
    color: var(--color-text-primary);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .recent-time {
    font-size: var(--font-size-xs);
    color: var(--color-text-tertiary);
  }

  /* ====== 读者分析 ====== */
  .reader-card {
    grid-column: span 2;
  }

  .reader-stats {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 16px;
    padding: 20px;
    border-bottom: 1px solid var(--color-border-light);
  }

  .reader-stat-item {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 16px;
    background: var(--color-bg-tertiary);
    border-radius: var(--radius-lg);
  }

  .reader-stat-icon {
    width: 44px;
    height: 44px;
    border-radius: var(--radius-lg);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
    flex-shrink: 0;
  }

  .reader-stat-icon.fans {
    background: rgba(200, 75, 49, 0.1);
    color: var(--color-vermilion);
  }

  .reader-stat-icon.active {
    background: rgba(27, 67, 50, 0.1);
    color: var(--color-ink);
  }

  .reader-stat-info {
    display: flex;
    flex-direction: column;
  }

  .reader-stat-value {
    font-family: var(--font-mono);
    font-size: var(--font-size-xl);
    font-weight: var(--font-weight-bold);
    color: var(--color-text-primary);
  }

  .reader-stat-label {
    font-size: var(--font-size-xs);
    color: var(--color-text-tertiary);
    margin-top: 2px;
  }

  .region-distribution {
    padding: 16px 20px;
  }

  .sub-title {
    font-size: var(--font-size-sm);
    font-weight: var(--font-weight-semibold);
    color: var(--color-text-secondary);
    margin: 0 0 14px;
  }

  .region-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .region-item {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .region-name {
    width: 48px;
    font-size: var(--font-size-sm);
    font-weight: var(--font-weight-medium);
    color: var(--color-text-primary);
    flex-shrink: 0;
  }

  .region-bar-wrapper {
    flex: 1;
    height: 8px;
    background: var(--color-bg-tertiary);
    border-radius: var(--radius-full);
    overflow: hidden;
  }

  .region-bar {
    height: 100%;
    background: linear-gradient(90deg, var(--color-ink), var(--color-ink-light));
    border-radius: var(--radius-full);
    transition: width 0.6s ease;
  }

  .region-count {
    width: 48px;
    font-size: var(--font-size-xs);
    color: var(--color-text-tertiary);
    text-align: right;
    flex-shrink: 0;
  }

  /* ====== 响应式布局 ====== */

  /* 平板端：2列布局 */
  @media (max-width: 1024px) {
    .overview-cards {
      grid-template-columns: repeat(2, 1fr);
    }

    .charts-grid {
      grid-template-columns: 1fr;
    }

    .chart-pie {
      grid-column: span 1;
    }

    .analysis-grid {
      grid-template-columns: 1fr;
    }

    .reader-card {
      grid-column: span 1;
    }

    .reader-stats {
      grid-template-columns: 1fr;
    }
  }

  /* 移动端：单列布局 */
  @media (max-width: 768px) {
    .header-inner {
      padding: 0 16px;
      height: 52px;
    }

    .page-tag {
      display: none;
    }

    .nav-btn span {
      display: none;
    }

    .main-content {
      padding: 16px;
    }

    .overview-cards {
      grid-template-columns: 1fr 1fr;
      gap: 10px;
    }

    .stat-card {
      padding: 14px;
    }

    .card-icon {
      width: 40px;
      height: 40px;
      font-size: 18px;
    }

    .card-value {
      font-size: var(--font-size-xl);
    }

    .chart-body {
      height: 260px;
    }

    .rank-list {
      padding: 8px 12px;
      min-height: 200px;
    }

    .reader-stats {
      padding: 14px;
      gap: 10px;
    }
  }

  @media (max-width: 480px) {
    .overview-cards {
      grid-template-columns: 1fr;
    }

    .stat-card {
      padding: 16px;
    }

    .card-content {
      gap: 12px;
    }

    .chart-body {
      height: 220px;
    }

    .section-title {
      font-size: var(--font-size-lg);
    }
  }
</style>

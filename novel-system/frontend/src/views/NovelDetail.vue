<template>
  <div class="novel-detail-container">
    <AppHeader site-name="小说网站" :show-search="false" :show-nav-buttons="true" />

    <main class="main-content">
      <div v-if="loading" class="loading-wrapper">
        <el-skeleton :rows="10" animated />
      </div>

      <template v-else-if="novel">
        <div class="detail-wrapper">
          <!-- 左侧主要内容区域 -->
          <div class="main-section">
            <!-- 小说头部信息 -->
            <section class="novel-hero">
              <div class="hero-content">
                <div class="novel-cover">
                  <img v-if="novel.cover" :src="getFileUrl(novel.cover)" alt="" class="cover-img" />
                  <img v-else src="/default-cover.svg" alt="" class="cover-img" />
                  <div v-if="novel.price === 0" class="novel-badge">免费</div>
                  <div v-else-if="novel.price > 0 && novel.isPurchased" class="novel-badge purchased">已购买</div>
                  <div v-else class="novel-badge paid">{{ novel.price }}阅币</div>
                </div>

                <div class="novel-details">
                  <h1 class="novel-title">
                    {{ novel.title }}
                  </h1>

                  <div class="novel-tags">
                    <span class="tag status-tag">{{ novel.isCompleted === 1 ? '已完结' : '连载中' }}</span>
                    <span class="tag category-tag">{{ novel.category }}</span>
                  </div>

                  <div class="novel-info-row">
                    <span class="info-label">作者：</span>
                    <span class="info-value">{{ novel.authorName }}</span>
                  </div>

                  <div class="novel-info-row">
                    <span class="info-label">字数：</span>
                    <span class="info-value">
                      {{ novel.wordCount ? (novel.wordCount / 10000).toFixed(1) + ' 万字' : '0 万字' }}
                    </span>
                  </div>

                  <div class="novel-info-row">
                    <span class="info-label">最近更新：</span>
                    <span class="info-value">
                      第{{ novel.latestChapterOrder || 0 }}章 {{ novel.latestChapterTitle || '无' }}
                      {{ novel.updateTime ? formatTime(novel.updateTime) : '' }}
                    </span>
                  </div>

                  <div class="action-buttons">
                    <template v-if="!novel.isPurchased && novel.price > 0">
                      <el-button type="primary" size="large" class="primary-btn" @click="handlePurchase">
                        <el-icon><ShoppingCart /></el-icon>
                        立即购买
                      </el-button>
                    </template>
                    <template v-else>
                      <el-button type="primary" size="large" class="primary-btn" @click="startReading">
                        <el-icon><Reading /></el-icon>
                        开始阅读
                      </el-button>
                    </template>
                    <el-button
                      size="large"
                      :class="['favorite-btn', { 'is-favorited': isFavorite }]"
                      :disabled="favoriteLoading"
                      @click="handleFavorite"
                    >
                      <el-icon>
                        <Star v-if="!isFavorite" />
                        <StarFilled v-else />
                      </el-icon>
                      {{ isFavorite ? '已加书架' : '加入书架' }}
                    </el-button>
                    <el-button size="large" class="text-btn" type="warning" @click="openFeedbackDialog">
                      <el-icon><Warning /></el-icon>
                      举报
                    </el-button>
                  </div>
                </div>
              </div>
            </section>

            <!-- 作品简介 -->
            <section class="intro-section">
              <h2 class="section-title">作品简介</h2>
              <div class="intro-content">
                <p class="novel-intro">
                  {{ novel.intro || '暂无简介' }}
                </p>
              </div>
            </section>

            <!-- 章节目录 -->
            <section class="chapter-section">
              <div class="section-header">
                <h2 class="section-title">目录 · {{ novel.chapters?.length || 0 }}章</h2>
              </div>

              <div v-if="novel.chapters && novel.chapters.length > 0" class="chapter-list">
                <!-- 分卷展示 -->
                <div v-for="(volumeChapters, volumeIndex) in groupedChapters" :key="volumeIndex" class="volume-group">
                  <div v-if="volumeChapters.volumeName" class="volume-title">
                    {{ volumeChapters.volumeName }}（第{{ volumeChapters.startChapter }}-{{ volumeChapters.endChapter }}章）
                  </div>
                  <div class="chapter-grid">
                    <div
                      v-for="chapter in volumeChapters.chapters"
                      :key="chapter.id"
                      class="chapter-item"
                      :class="{ locked: !chapter.isFree && !isChapterPurchased(chapter.id) }"
                      @click="goChapter(chapter)"
                    >
                      <span class="chapter-title">第{{ chapter.chapterOrder }}章 {{ chapter.title }}</span>
                      <el-icon v-if="!chapter.isFree && !isChapterPurchased(chapter.id)" class="lock-icon">
                        <Lock />
                      </el-icon>
                      <el-tooltip
                        v-if="!chapter.isFree && !isChapterPurchased(chapter.id)"
                        content="该章节需付费解锁后阅读"
                        placement="top"
                        :enterable="false"
                      >
                        <span class="lock-hint" />
                      </el-tooltip>
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-else description="暂无章节" />
            </section>

            <!-- 评论区域 -->
            <section class="comment-section">
              <CommentSection :novel-id="novelId" />
            </section>
          </div>

          <!-- 右侧作者信息卡片 -->
          <aside class="sidebar-section">
            <div class="author-card">
              <div class="author-avatar">
                <el-avatar
                  :size="80"
                  :src="novel.authorAvatar ? getFileUrl(novel.authorAvatar) : ''"
                  :alt="novel.authorName"
                >
                  <span class="avatar-text">{{ novel.authorName?.charAt(0) || '作' }}</span>
                </el-avatar>
              </div>
              <div class="author-info">
                <div class="author-badge">
                  <el-icon><Edit /></el-icon>
                  <span>作者</span>
                </div>
                <div class="author-name">
                  {{ novel.authorName }}
                </div>
                <div class="author-desc">用心写出不一样的故事</div>
              </div>
            </div>
          </aside>
        </div>
      </template>

      <FeedbackDialog ref="feedbackDialogRef" />

      <el-dialog v-model="showChapterPurchaseDialog" title="购买小说" width="480px" :close-on-click-modal="false">
        <div v-if="selectedChapter" class="chapter-purchase-dialog">
          <div class="purchase-chapter-info">
            <p class="purchase-chapter-title">《{{ novel?.title }}》</p>
          </div>
          <div class="purchase-options">
            <div class="purchase-option selected">
              <div class="option-header">
                <span class="option-title">整本购买</span>
                <span class="option-badge">推荐</span>
              </div>
              <p class="option-desc">一次购买，解锁全书所有章节</p>
              <p class="option-price">{{ novel?.price }}阅币</p>
            </div>
          </div>
          <div class="purchase-balance">
            当前余额：
            <span class="balance-amount">{{ userBalance }}阅币</span>
          </div>
        </div>
        <template #footer>
          <el-button @click="showChapterPurchaseDialog = false">取消</el-button>
          <el-button type="primary" :loading="purchaseLoading" @click="confirmChapterPurchase">
            {{ purchaseButtonText }}
          </el-button>
        </template>
      </el-dialog>
    </main>
  </div>
</template>

<script setup>
  import { ref, computed, onMounted, onActivated } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import {
    User,
    ShoppingCart,
    Reading,
    Star,
    StarFilled,
    Edit,
    Warning,
    Lock,
    InfoFilled,
  } from '@element-plus/icons-vue'
  import request from '@/utils/request'
  import { API, formatTime, getFileUrl } from '@/utils/request'
  import { useUserStore } from '@/stores/user'
  import CommentSection from '@/components/CommentSection.vue'
  import FeedbackDialog from '@/components/FeedbackDialog.vue'
  import AppHeader from '@/components/AppHeader.vue'

  const route = useRoute()
  const router = useRouter()
  const userStore = useUserStore()

  const novelId = computed(() => {
    const id = route.params.id
    if (!id) return null
    const num = Number(id)
    return isNaN(num) ? null : num
  })

  const novel = ref(null)
  const loading = ref(true)
  const isFavorite = ref(false)
  const favoriteLoading = ref(false)
  const feedbackDialogRef = ref(null)
  const showChapterPurchaseDialog = ref(false)
  const selectedChapter = ref(null)
  const purchaseType = ref(1)
  const purchaseLoading = ref(false)
  const userBalance = ref(0)
  const chapterPrice = ref(10)
  const purchasedChapterIds = ref(new Set())
  const upgradePrice = ref(0)

  const openFeedbackDialog = () => {
    feedbackDialogRef.value?.open({
      type: 'NOVEL',
      targetId: novel.value.id,
      targetTitle: novel.value.title,
    })
  }

  // 按卷分组章节
  const groupedChapters = computed(() => {
    if (!novel.value?.chapters || novel.value.chapters.length === 0) return []

    const chapters = novel.value.chapters
    const hasVolumeName = chapters.some((c) => c.volumeName && c.volumeName.trim() !== '')

    if (hasVolumeName) {
      const volumeMap = new Map()
      chapters.forEach((ch) => {
        const volName = ch.volumeName || '未分卷'
        if (!volumeMap.has(volName)) {
          volumeMap.set(volName, [])
        }
        volumeMap.get(volName).push(ch)
      })

      const groups = []
      volumeMap.forEach((volumeChapters, volumeName) => {
        volumeChapters.sort((a, b) => (a.chapterOrder || 0) - (b.chapterOrder || 0))
        groups.push({
          volumeName,
          chapters: volumeChapters,
          startChapter: volumeChapters[0].chapterOrder,
          endChapter: volumeChapters[volumeChapters.length - 1].chapterOrder,
        })
      })
      return groups
    }

    const groups = []
    const pageSize = 100

    for (let i = 0; i < chapters.length; i += pageSize) {
      const end = Math.min(i + pageSize, chapters.length)
      const volumeChapters = chapters.slice(i, end)
      const volumeNum = Math.floor(i / pageSize) + 1
      const startChapter = chapters[i].chapterOrder
      const endChapter = chapters[end - 1].chapterOrder

      groups.push({
        volumeName: `第${volumeNum}卷`,
        chapters: volumeChapters,
        startChapter,
        endChapter,
      })
    }

    return groups
  })

  const loadNovelDetail = async () => {
    if (!novelId.value) {
      console.warn('novelId not ready, skip loading')
      return
    }
    loading.value = true
    try {
      console.log('开始加载小说详情，ID:', novelId.value)
      const res = await request({
        method: 'GET',
        url: API.novels.detail(novelId.value).path,
      })
      console.log('小说详情加载成功:', res.data)
      novel.value = res.data
    } catch (error) {
      console.error('加载小说详情失败:', error)
      if (error.message?.includes('小说已下架')) {
        ElMessage.error('该小说已下架')
      } else {
        ElMessage.error(error.message || '加载失败')
      }
    } finally {
      loading.value = false
    }

    if (userStore.isLoggedIn) {
      loadPurchasedChapters().catch((err) => {
        console.error('加载已购买章节失败:', err)
      })
      loadFavoriteStatus().catch((err) => {
        console.error('加载收藏状态失败:', err)
      })
    }
  }

  const loadFavoriteStatus = async () => {
    if (!userStore.isLoggedIn) return
    try {
      const res = await request({
        method: 'GET',
        url: API.favorites.check(novelId.value).path,
      })
      isFavorite.value = res.data
    } catch (error) {
      if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
        return
      }
      console.error('加载收藏状态失败', error)
    }
  }

  const handleFavorite = async () => {
    if (!userStore.isLoggedIn) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }

    if (favoriteLoading.value) return
    favoriteLoading.value = true

    try {
      if (isFavorite.value) {
        await request({
          method: 'DELETE',
          url: API.favorites.remove(novelId.value).path,
        })
        isFavorite.value = false
        ElMessage.success('已移出书架')
      } else {
        await request({
          method: 'POST',
          url: API.favorites.add(novelId.value).path,
        })
        isFavorite.value = true
        ElMessage.success('已加入书架')
      }
    } catch (error) {
      if (isFavorite.value) {
        ElMessage.error('移出书架失败，请重试')
      } else {
        ElMessage.error('加入书架失败，请重试')
      }
    } finally {
      favoriteLoading.value = false
    }
  }

  const handlePurchase = async () => {
    if (!userStore.isLoggedIn) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }

    try {
      const res = await request({
        method: 'GET',
        url: API.wallet.balance.path,
      })
      userBalance.value = res.data || 0
    } catch (error) {
      userBalance.value = 0
    }

    const price = novel.value.price

    if (userBalance.value < price) {
      sessionStorage.setItem('pendingPurchaseNovelId', novelId.value)
      sessionStorage.setItem('pendingPurchaseType', 'novel')
      sessionStorage.setItem('redirectAfterRecharge', router.currentRoute.value.fullPath)

      ElMessageBox.confirm(
        `您的余额不足！\n当前余额：${userBalance.value}阅币\n所需金额：${price}阅币\n\n是否前往充值？`,
        '余额不足',
        {
          confirmButtonText: '前往充值',
          cancelButtonText: '取消',
          type: 'warning',
        }
      )
        .then(() => {
          router.push('/user')
        })
        .catch(() => {})
      return
    }

    purchaseType.value = 1
    chapterPrice.value = calculateChapterPrice(novel.value.price)
    await loadWholeBookDiscountPrice()
    showChapterPurchaseDialog.value = true
  }

  const wholeBookDiscountPrice = ref(0)

  const purchaseButtonText = computed(() => {
    if (purchaseLoading.value) return '处理中...'
    const price = upgradePrice.value > 0 ? upgradePrice.value : chapterPrice.value
    if (price <= 0) return '免费'
    return `确认购买 (${price}阅币)`
  })

  const loadWholeBookDiscountPrice = async () => {
    try {
      const res = await request({
        method: 'GET',
        url: '/api/pricing/whole-book-price',
        params: { novelId: novelId.value },
      })
      if (res.code === 200) {
        wholeBookDiscountPrice.value = res.data?.discountPrice || 0
        upgradePrice.value = res.data?.upgradePrice || res.data?.discountPrice || 0
      }
    } catch (error) {
      console.error('获取整本折扣价格失败', error)
      wholeBookDiscountPrice.value = novel.value?.price || 0
      upgradePrice.value = novel.value?.price || 0
    }
  }

  const confirmFullNovelPurchase = async () => {
    await loadWholeBookDiscountPrice()
    const price = wholeBookDiscountPrice.value
    if (userBalance.value < price) {
      sessionStorage.setItem('pendingPurchaseNovelId', novelId.value)
      sessionStorage.setItem('pendingPurchaseType', 'novel')
      sessionStorage.setItem('redirectAfterRecharge', router.currentRoute.value.fullPath)
      ElMessageBox.confirm(
        `您的余额不足，当前余额：${userBalance.value}阅币，所需：${price}阅币。是否前往充值？`,
        '余额不足',
        {
          confirmButtonText: '前往充值',
          cancelButtonText: '取消',
          type: 'warning',
        }
      )
        .then(() => {
          router.push('/user')
        })
        .catch(() => {})
      return
    }

    try {
      await ElMessageBox.confirm(`确认购买《${novel.value.title}》吗？价格：${price}阅币`, '购买确认', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      })

      purchaseLoading.value = true
      await request({
        method: 'POST',
        url: API.purchases.create.path,
        data: {
          novelId: novelId.value,
          chapterId: null,
          purchaseType: 1,
        },
      })
      ElMessage.success('购买成功')
      novel.value.isPurchased = true
      await loadPurchasedChapters()
      await loadUserBalance()
    } catch (error) {
      if (error !== 'cancel') {
        if (error.message?.includes('已购买过该章节') || error.message?.includes('已购买过该小说')) {
          novel.value.isPurchased = true
          await loadPurchasedChapters()
        }
        ElMessage.error(error.message || '购买失败')
      }
    } finally {
      purchaseLoading.value = false
    }
  }

  const showChapterSelectionDialog = async () => {
    const chapters = novel.value?.chapters?.filter((c) => !c.isFree && !isChapterPurchased(c.id)) || []
    if (chapters.length === 0) {
      ElMessage.warning('您已购买所有付费章节，或暂无付费章节')
      return
    }

    selectedChapter.value = chapters[0]
    chapterPrice.value = calculateChapterPrice(novel.value.price)
    await loadWholeBookDiscountPrice()
    showChapterPurchaseDialog.value = true
  }

  const startReading = () => {
    if (!novel.value?.chapters || novel.value.chapters.length === 0) {
      ElMessage.warning('暂无章节')
      return
    }

    const firstChapter = novel.value.chapters[0]
    router.push(`/novel/${novelId.value}/chapter/${firstChapter.id}`)
  }

  const goChapter = async (chapter) => {
    if (!chapter.isFree && !isChapterPurchased(chapter.id)) {
      if (!userStore.isLoggedIn) {
        ElMessage.warning('请先登录')
        router.push('/login')
        return
      }
      selectedChapter.value = chapter
      chapterPrice.value = chapter.price ? Number(chapter.price) : calculateChapterPrice(novel.value?.price)
      await loadWholeBookDiscountPrice()
      showChapterPurchaseDialog.value = true
      return
    }
    router.push(`/novel/${novelId.value}/chapter/${chapter.id}`)
  }

  const isChapterPurchased = (chapterId) => {
    if (novel.value?.isPurchased) return true
    return purchasedChapterIds.value.has(chapterId)
  }

  const calculateChapterPrice = (novelPrice) => {
    if (novel.value?.chapters && novel.value.chapters.length > 0) {
      const firstPaidChapter = novel.value.chapters.find((c) => !c.isFree)
      if (firstPaidChapter && firstPaidChapter.price) {
        return Number(firstPaidChapter.price)
      }
    }
    return 10
  }

  const loadUserBalance = async () => {
    try {
      const res = await request({
        method: 'GET',
        url: API.wallet.balance.path,
      })
      userBalance.value = res.data
    } catch (error) {
      if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
        userBalance.value = 0
        return
      }
      console.error('加载用户余额失败', error)
    }
  }

  const loadPurchasedChapters = async () => {
    if (!userStore.isLoggedIn || !novelId.value) return
    if (!novel.value) return
    try {
      const chapterIdsRes = await request({
        method: 'GET',
        url: API.purchases.chapterIds(novelId.value).path,
      })
      if (chapterIdsRes.data && Array.isArray(chapterIdsRes.data)) {
        purchasedChapterIds.value = new Set(chapterIdsRes.data)
      }
    } catch (error) {
      if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
        return
      }
      console.error('加载已购买章节失败', error)
    }
  }

  const confirmChapterPurchase = async () => {
    if (!selectedChapter.value) return
    purchaseLoading.value = true
    try {
      await loadUserBalance()
      const price = upgradePrice.value > 0 ? upgradePrice.value : chapterPrice.value

      if (userBalance.value < price) {
        sessionStorage.setItem('pendingPurchaseNovelId', novelId.value)
        sessionStorage.setItem('pendingPurchaseType', 'novel')
        sessionStorage.setItem('redirectAfterRecharge', router.currentRoute.value.fullPath)
        ElMessageBox.confirm(
          `您的余额不足，当前余额：${userBalance.value}阅币，所需：${price}阅币。是否前往充值？`,
          '余额不足',
          {
            confirmButtonText: '前往充值',
            cancelButtonText: '取消',
            type: 'warning',
          }
        )
          .then(() => {
            router.push('/user')
          })
          .catch(() => {})
        return
      }

      await ElMessageBox.confirm(`确认购买《${novel.value.title}》整本小说吗？价格：${price}阅币`, '购买确认', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      })

      await request({
        method: 'POST',
        url: API.purchases.create.path,
        data: {
          novelId: novelId.value,
          chapterId: null,
          purchaseType: 1,
        },
      })

      showChapterPurchaseDialog.value = false

      novel.value.isPurchased = true
      await loadNovelDetail()
      await loadPurchasedChapters()
      await loadUserBalance()

      ElMessageBox.alert(
        `恭喜！您已成功购买《${novel.value.title}》整本小说！\n\n您已解锁全书所有章节，可以开始畅读了！`,
        '购买成功',
        {
          confirmButtonText: '开始阅读',
          type: 'success',
          callback: () => {
            if (novel.value?.chapters && novel.value.chapters.length > 0) {
              const firstChapter = novel.value.chapters[0]
              router.push(`/novel/${novelId.value}/chapter/${firstChapter.id}`)
            }
          },
        }
      )
    } catch (error) {
      if (error !== 'cancel') {
        const isFull = purchaseType.value === 1
        if (error.message?.includes('已购买过该章节') || error.message?.includes('已购买过该小说')) {
          if (isFull) {
            novel.value.isPurchased = true
          }
          await loadNovelDetail()
          await loadPurchasedChapters()
        }
        ElMessage.error(error.message || '购买失败')
      }
    } finally {
      purchaseLoading.value = false
    }
  }

  onMounted(async () => {
    await loadNovelDetail()
    if (userStore.isLoggedIn) {
      loadUserBalance()
      loadPurchasedChapters()
    }
    if (route.query.action === 'purchase') {
      setTimeout(() => {
        showChapterSelectionDialog()
      }, 500)
    }
  })

  onActivated(() => {
    if (userStore.isLoggedIn && novelId.value) {
      loadPurchasedChapters()
    }
  })
</script>

<style scoped>
  .novel-detail-container {
    min-height: 100vh;
    background: #f5f5f5;
  }

  .main-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 20px;
  }

  .loading-wrapper {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
  }

  .detail-wrapper {
    display: grid;
    grid-template-columns: 1fr 300px;
    gap: 20px;
  }

  .main-section {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  /* 小说头部区域 */
  .novel-hero {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
  }

  .hero-content {
    display: flex;
    gap: 24px;
  }

  .novel-cover {
    width: 180px;
    height: 240px;
    flex-shrink: 0;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    position: relative;
  }

  .cover-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .cover-placeholder {
    width: 100%;
    height: 100%;
    background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .cover-text {
    font-size: 72px;
    font-weight: 700;
    color: white;
    text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  }

  .novel-badge {
    position: absolute;
    top: 0;
    right: 0;
    background: #67c23a;
    color: white;
    padding: 4px 12px;
    font-size: 12px;
    border-radius: 0 8px 0 8px;
  }

  .novel-badge.paid {
    background: #e6a23c;
  }

  .novel-badge.purchased {
    background: #909399;
  }

  .novel-details {
    flex: 1;
    display: flex;
    flex-direction: column;
  }

  .novel-title {
    font-size: 28px;
    font-weight: 700;
    color: #333;
    margin: 0 0 16px 0;
    line-height: 1.4;
  }

  .novel-tags {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
    margin-bottom: 16px;
  }

  .tag {
    padding: 4px 10px;
    border-radius: 4px;
    font-size: 12px;
    font-weight: 500;
  }

  .status-tag {
    background: #fff3e0;
    color: #ff9800;
  }

  .category-tag {
    background: #e3f2fd;
    color: #2196f3;
  }

  .type-tag {
    background: #f3e5f5;
    color: #9c27b0;
  }

  .novel-info-row {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
    font-size: 14px;
  }

  .info-label {
    color: #999;
    min-width: 70px;
  }

  .info-value {
    color: #666;
  }

  .action-buttons {
    display: flex;
    gap: 12px;
    margin-top: 24px;
  }

  .primary-btn {
    background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
    border: none;
    color: white;
    padding: 12px 32px;
    font-size: 16px;
    border-radius: 8px;
  }

  .primary-btn:hover {
    opacity: 0.9;
    transform: translateY(-2px);
  }

  .secondary-btn {
    background: #f5f5f5;
    border: 1px solid #e0e0e0;
    color: #666;
    padding: 12px 24px;
    font-size: 14px;
    border-radius: 8px;
  }

  .secondary-btn:hover {
    background: #e0e0e0;
  }

  .favorite-btn {
    background: #f5f5f5;
    border: 1px solid #e0e0e0;
    color: #666;
    padding: 12px 24px;
    font-size: 14px;
    border-radius: 8px;
    transition: all 0.3s ease;
  }

  .favorite-btn:hover:not(:disabled) {
    background: #fff3e0;
    border-color: #ff9800;
    color: #ff9800;
  }

  .favorite-btn.is-favorited {
    background: linear-gradient(135deg, #fff8e1 0%, #ffecb3 100%);
    border-color: #ffc107;
    color: #ff8f00;
  }

  .favorite-btn.is-favorited:hover:not(:disabled) {
    background: linear-gradient(135deg, #ffecb3 0%, #ffe082 100%);
    border-color: #ff8f00;
    color: #e65100;
  }

  .favorite-btn:disabled {
    opacity: 0.6;
    cursor: not-allowed;
  }

  .text-btn {
    background: transparent;
    border: 1px solid #e0e0e0;
    color: #666;
    padding: 12px 24px;
    font-size: 14px;
    border-radius: 8px;
  }

  .text-btn:hover {
    border-color: #ff6b6b;
    color: #ff6b6b;
  }

  /* 作品简介 */
  .intro-section {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
  }

  .section-title {
    font-size: 20px;
    font-weight: 600;
    color: #333;
    margin: 0 0 16px 0;
    padding-bottom: 12px;
    border-bottom: 1px solid #f0f0f0;
  }

  .intro-content {
    background: #fafafa;
    border-radius: 8px;
    padding: 20px;
  }

  .novel-intro {
    color: #666;
    line-height: 2;
    margin: 0;
    font-size: 15px;
    text-align: justify;
  }

  /* 章节目录 */
  .chapter-section {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
  }

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
  }

  .chapter-count {
    color: #999;
    font-size: 14px;
  }

  .chapter-list {
    display: flex;
    flex-direction: column;
    gap: 24px;
  }

  .volume-group {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .volume-title {
    font-size: 16px;
    font-weight: 600;
    color: #666;
    padding-bottom: 8px;
    border-bottom: 1px solid #f0f0f0;
  }

  .chapter-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
  }

  .chapter-item {
    display: flex;
    align-items: center;
    padding: 12px 16px;
    background: #fafafa;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s;
  }

  .chapter-item:hover {
    background: #f0f0f0;
    transform: translateX(4px);
  }

  .chapter-title {
    color: #666;
    font-size: 14px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  /* 右侧作者卡片 */
  .sidebar-section {
    position: sticky;
    top: 20px;
    height: fit-content;
  }

  .author-card {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .author-avatar {
    width: 80px;
    height: 80px;
    margin-bottom: 16px;
  }

  .avatar-placeholder {
    width: 100%;
    height: 100%;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .avatar-text {
    font-size: 36px;
    font-weight: 700;
    color: white;
  }

  .author-info {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  .author-badge {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    background: #fff3e0;
    color: #ff9800;
    padding: 4px 12px;
    border-radius: 12px;
    font-size: 12px;
    font-weight: 500;
    align-self: center;
  }

  .author-name {
    font-size: 18px;
    font-weight: 600;
    color: #333;
  }

  .author-desc {
    font-size: 13px;
    color: #999;
  }

  /* 响应式设计 */
  @media (max-width: 900px) {
    .detail-wrapper {
      grid-template-columns: 1fr;
    }

    .sidebar-section {
      position: static;
    }

    .hero-content {
      flex-direction: column;
      align-items: center;
      text-align: center;
    }

    .novel-cover {
      width: 160px;
      height: 220px;
    }

    .novel-tags {
      justify-content: center;
    }

    .novel-info-row {
      justify-content: center;
    }

    .action-buttons {
      justify-content: center;
    }

    .chapter-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }

  @media (max-width: 640px) {
    .main-content {
      padding: 12px;
    }

    .novel-hero,
    .intro-section,
    .chapter-section {
      padding: 16px;
    }

    .novel-cover {
      width: 140px;
      height: 190px;
    }

    .novel-title {
      font-size: 22px;
    }

    .action-buttons {
      flex-direction: column;
      width: 100%;
    }

    .primary-btn,
    .secondary-btn,
    .text-btn {
      width: 100%;
    }

    .chapter-grid {
      grid-template-columns: 1fr;
    }
  }

  .ticket-count {
    color: #ff6b6b;
    font-weight: 600;
  }

  .vote-dialog-content {
    padding: 16px 0;
  }

  .vote-info {
    text-align: center;
    margin-bottom: 24px;
  }

  .vote-novel-title {
    font-size: 18px;
    font-weight: 600;
    color: #333;
    margin: 0 0 12px 0;
  }

  .vote-current-tickets,
  .vote-remaining {
    font-size: 14px;
    color: #666;
    margin: 8px 0;
  }

  .vote-current-tickets .highlight,
  .vote-remaining .highlight {
    color: #ff6b6b;
    font-weight: 600;
    font-size: 16px;
  }

  .vote-count-selector {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 16px;
    margin-bottom: 16px;
  }

  .vote-count-selector span {
    font-size: 14px;
    color: #666;
  }

  .vote-tip {
    font-size: 12px;
    color: #999;
    text-align: center;
    margin: 0;
  }

  /* 锁定章节样式 */
  .chapter-item {
    position: relative;
  }

  .chapter-item.locked {
    background: #f5f5f5;
    cursor: pointer;
  }

  .chapter-item.locked .chapter-title {
    color: #999;
    padding-right: 24px;
  }

  .lock-icon {
    position: absolute;
    right: 12px;
    top: 50%;
    transform: translateY(-50%);
    color: #e6a23c;
    font-size: 14px;
  }

  .lock-hint {
    position: absolute;
    right: 0;
    top: 0;
    width: 30px;
    height: 100%;
    cursor: pointer;
  }

  /* 章节购买弹窗样式 */
  .chapter-purchase-dialog {
    padding: 8px 0;
  }

  .purchase-chapter-info {
    text-align: center;
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid #f0f0f0;
  }

  .purchase-chapter-title {
    font-size: 16px;
    color: #333;
    margin: 0 0 8px 0;
  }

  .purchase-chapter-name {
    font-size: 14px;
    color: #666;
    margin: 0;
  }

  .purchase-options {
    display: flex;
    gap: 16px;
    margin-bottom: 20px;
  }

  .purchase-option {
    flex: 1;
    padding: 16px;
    border: 2px solid #e0e0e0;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.2s;
  }

  .purchase-option:hover {
    border-color: #ff6b6b;
  }

  .purchase-option.selected {
    border-color: #ff6b6b;
    background: #fff5f5;
  }

  .option-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 8px;
  }

  .option-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
  }

  .option-badge {
    font-size: 10px;
    background: #ff6b6b;
    color: white;
    padding: 2px 6px;
    border-radius: 4px;
  }

  .option-desc {
    font-size: 12px;
    color: #999;
    margin: 0 0 8px 0;
  }

  .option-price {
    font-size: 18px;
    font-weight: 600;
    color: #ff6b6b;
    margin: 0;
  }

  .purchase-balance {
    text-align: center;
    font-size: 14px;
    color: #666;
  }

  .balance-amount {
    color: #67c23a;
    font-weight: 600;
  }

  .upgrade-tip {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 12px 16px;
    background: #f0f9ff;
    border-radius: 8px;
    color: #409eff;
    font-size: 13px;
    margin-top: 16px;
  }

  .upgrade-price-info {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }

  .original-price {
    font-size: 12px;
    color: #999;
    text-decoration: line-through;
  }

  .upgrade-text {
    font-size: 12px;
    color: #666;
  }

  .final-price {
    font-size: 20px;
    font-weight: 700;
    color: #ff6b6b;
  }
</style>

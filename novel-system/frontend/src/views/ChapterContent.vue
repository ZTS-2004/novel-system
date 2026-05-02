<template>
  <div class="reader-container" :class="readerTheme" @click="handleContentClick">
    <div class="bg-decoration">
      <div class="bg-gradient" />
      <div class="bg-circle bg-circle-1" />
      <div class="bg-circle bg-circle-2" />
      <div class="bg-pattern" />
      <div class="bg-noise" />
    </div>

    <transition name="header-fade">
      <header v-show="showControls" class="reader-header glass-effect-strong">
        <div class="reading-progress-bar">
          <div class="reading-progress-fill" :style="{ width: displayProgress + '%' }" />
        </div>
        <div class="header-inner">
          <div class="header-left">
            <button class="back-btn" @click.stop="router.push('/home')">
              <el-icon><ArrowLeft /></el-icon>
              <span>返回</span>
            </button>
            <div class="novel-info">
              <span class="novel-title">{{ chapter?.novelTitle }}</span>
              <span class="chapter-title">{{ chapter?.title }}</span>
            </div>
          </div>
          <div class="header-right">
            <button class="header-btn" @click.stop="showBookmarks = true">
              <el-icon><BookmarkIcon /></el-icon>
            </button>
            <button class="header-btn" @click.stop="showNotes = true">
              <el-icon><Edit /></el-icon>
            </button>
            <button class="header-btn" @click.stop="showSearch = true">
              <el-icon><Search /></el-icon>
            </button>
            <button class="header-btn" @click.stop="showSettings = true">
              <el-icon><Setting /></el-icon>
            </button>
            <button class="header-btn" @click.stop="showCatalog = true">
              <el-icon><Menu /></el-icon>
            </button>
            <button class="header-btn" @click.stop="openFeedbackDialog">
              <el-icon><Warning /></el-icon>
            </button>
          </div>
        </div>
      </header>
    </transition>

    <main ref="contentRef" class="reader-main">
      <article class="chapter-article glass-effect" :style="contentStyle">
        <div class="chapter-header">
          <h1 class="chapter-heading">
            {{ chapter?.title }}
          </h1>
          <div class="chapter-divider">
            <span class="divider-dot" />
            <span class="divider-line" />
            <span class="divider-dot" />
          </div>
        </div>
        <div class="chapter-content" v-html="formattedContent" />
        <div v-if="chapter?.canRead === false" class="chapter-paywall">
          <div class="paywall-overlay">
            <div class="paywall-content">
              <div class="paywall-icon">🔒</div>
              <h3 class="paywall-title">
                {{ chapter.needLogin ? '登录后阅读' : '付费章节' }}
              </h3>
              <p v-if="chapter.needLogin" class="paywall-desc">登录后可阅读付费章节</p>
              <p v-else class="paywall-desc">此章节需要购买后方可阅读</p>
              <div class="paywall-price-info">
                <div v-if="chapter.remainingPrice !== null && chapter.remainingPrice !== undefined" class="price-row">
                  <span class="price-label">整本购买：</span>
                  <span class="price-value">{{ chapter.remainingPrice }}阅币</span>
                  <span v-if="chapter.novelPrice && chapter.remainingPrice < chapter.novelPrice" class="original-price">
                    (原价{{ chapter.novelPrice }}阅币，已购{{
                      (chapter.novelPrice - chapter.remainingPrice).toFixed(0)
                    }}阅币)
                  </span>
                </div>
                <div v-else-if="chapter.novelPrice" class="price-row">
                  <span class="price-label">整本购买：</span>
                  <span class="price-value">{{ chapter.novelPrice }}阅币</span>
                </div>
                <div v-if="chapter.chapterPrice" class="price-row">
                  <span class="price-label">单章购买：</span>
                  <span class="price-value">{{ chapter.chapterPrice }}阅币</span>
                </div>
              </div>
              <p v-if="!chapter.needLogin" class="paywall-hint">购买后可阅读全书所有章节</p>
              <div class="paywall-actions">
                <el-button v-if="chapter.needLogin" type="primary" size="large" @click="goLogin">立即登录</el-button>
                <el-button v-else type="primary" size="large" @click="goPurchase">立即购买</el-button>
                <el-button size="large" @click="goBack">返回上一页</el-button>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="chapter-end">
          <div class="end-decoration">
            <div class="end-line" />
            <div class="end-icon">📖</div>
            <div class="end-line" />
          </div>
          <span class="end-text">本章完</span>
        </div>
      </article>
    </main>

    <transition name="nav-fade">
      <nav v-show="showControls" class="reader-nav glass-effect-strong">
        <div class="nav-inner">
          <div class="nav-progress">
            <div class="progress-info">
              <span class="progress-label">阅读进度</span>
              <span class="progress-text">{{ currentProgress }}%</span>
            </div>
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: currentProgress + '%' }" />
              <div class="progress-glow" :style="{ width: currentProgress + '%' }" />
            </div>
          </div>
          <div class="nav-buttons">
            <button class="nav-btn" :disabled="!hasPrev" @click.stop="prevChapter">
              <el-icon><ArrowLeft /></el-icon>
              <span>上一章</span>
            </button>
            <button class="nav-btn catalog-btn" @click.stop="showCatalog = true">
              <el-icon><Menu /></el-icon>
              <span>目录</span>
            </button>
            <button class="nav-btn" :disabled="!hasNext" @click.stop="nextChapter">
              <span>下一章</span>
              <el-icon><ArrowRight /></el-icon>
            </button>
          </div>
        </div>
      </nav>
    </transition>

    <el-drawer v-model="showSettings" direction="rtl" :size="320" :with-header="false" class="settings-drawer">
      <div class="settings-panel">
        <div class="settings-header">
          <h3>阅读设置</h3>
          <button class="close-btn" @click="showSettings = false">
            <el-icon><Close /></el-icon>
          </button>
        </div>

        <div class="settings-section">
          <div class="section-title">主题模式</div>
          <div class="theme-options">
            <button
              v-for="theme in themes"
              :key="theme.value"
              :class="['theme-btn', { active: readerTheme === theme.value }]"
              :style="{ background: theme.bg, color: theme.color }"
              @click="readerTheme = theme.value"
            >
              <span class="theme-icon">{{ theme.icon }}</span>
              <span class="theme-name">{{ theme.label }}</span>
            </button>
          </div>
        </div>

        <div class="settings-section">
          <div class="section-title">字体大小</div>
          <div class="slider-control">
            <button class="slider-btn" @click="fontSize = Math.max(12, fontSize - 2)">
              <el-icon><Minus /></el-icon>
            </button>
            <div class="slider-track">
              <el-slider v-model="fontSize" :min="12" :max="32" :step="2" :show-tooltip="false" />
            </div>
            <button class="slider-btn" @click="fontSize = Math.min(32, fontSize + 2)">
              <el-icon><Plus /></el-icon>
            </button>
            <span class="slider-value">{{ fontSize }}px</span>
          </div>
        </div>

        <div class="settings-section">
          <div class="section-title">行间距</div>
          <div class="slider-control">
            <button class="slider-btn" @click="lineHeight = Math.max(1.5, lineHeight - 0.25)">
              <el-icon><Minus /></el-icon>
            </button>
            <div class="slider-track">
              <el-slider v-model="lineHeight" :min="1.5" :max="3" :step="0.25" :show-tooltip="false" />
            </div>
            <button class="slider-btn" @click="lineHeight = Math.min(3, lineHeight + 0.25)">
              <el-icon><Plus /></el-icon>
            </button>
            <span class="slider-value">{{ lineHeight }}</span>
          </div>
        </div>

        <div class="settings-section">
          <div class="section-title">页面宽度</div>
          <div class="width-options">
            <button
              v-for="width in pageWidths"
              :key="width.value"
              :class="['width-btn', { active: pageWidth === width.value }]"
              @click="pageWidth = width.value"
            >
              {{ width.label }}
            </button>
          </div>
        </div>

        <div class="settings-section">
          <div class="section-title">页面缩放</div>
          <div class="slider-control">
            <button class="slider-btn" @click="zoom = Math.max(0.8, zoom - 0.1)">
              <el-icon><Minus /></el-icon>
            </button>
            <div class="slider-track">
              <el-slider v-model="zoom" :min="0.8" :max="1.5" :step="0.1" :show-tooltip="false" />
            </div>
            <button class="slider-btn" @click="zoom = Math.min(1.5, zoom + 0.1)">
              <el-icon><Plus /></el-icon>
            </button>
            <span class="slider-value">{{ (zoom * 100).toFixed(0) }}%</span>
          </div>
        </div>

        <div class="settings-section">
          <div class="section-title">离线阅读</div>
          <div class="offline-options">
            <button class="offline-btn" @click="downloadChapter">
              <el-icon><Download /></el-icon>
              <span>下载当前章节</span>
            </button>
            <button class="offline-btn" :disabled="chapters.length === 0" @click="downloadAllChapters">
              <el-icon><Download /></el-icon>
              <span>下载全部章节</span>
            </button>
          </div>
        </div>
      </div>
    </el-drawer>

    <el-drawer v-model="showCatalog" direction="rtl" :size="360" :with-header="false" class="catalog-drawer">
      <div class="catalog-panel">
        <div class="catalog-header">
          <h3>章节目录</h3>
          <span class="chapter-count">共 {{ chapters.length }} 章</span>
          <button class="close-btn" @click="showCatalog = false">
            <el-icon><Close /></el-icon>
          </button>
        </div>
        <div class="catalog-list">
          <div
            v-for="(ch, index) in chapters"
            :key="ch.id"
            :class="['catalog-item', { active: ch.id === chapter?.id, locked: !ch.isPurchased && ch.price > 0 }]"
            @click="goToChapter(ch)"
          >
            <div class="item-index">
              {{ index + 1 }}
            </div>
            <div class="item-content">
              <span class="item-title">{{ ch.title }}</span>
              <el-tag v-if="ch.status === 0" size="small" type="warning">待审核</el-tag>
              <el-icon v-if="!ch.isPurchased && ch.price > 0" class="lock-icon">
                <Lock />
              </el-icon>
            </div>
            <el-icon v-if="ch.id === chapter?.id" class="current-icon">
              <Check />
            </el-icon>
          </div>
        </div>
      </div>
    </el-drawer>

    <el-drawer v-model="showBookmarks" direction="rtl" :size="360" :with-header="false" class="bookmarks-drawer">
      <div class="bookmarks-panel">
        <div class="bookmarks-header">
          <h3>我的书签</h3>
          <span class="bookmarks-count">{{ bookmarks.length }} 个书签</span>
          <button class="close-btn" @click="showBookmarks = false">
            <el-icon><Close /></el-icon>
          </button>
        </div>
        <div class="bookmarks-list">
          <div
            v-for="(bookmark, index) in bookmarks"
            :key="index"
            class="bookmark-item"
            @click="goToBookmark(bookmark)"
          >
            <div class="bookmark-info">
              <span class="bookmark-title">{{ bookmark.chapterTitle }}</span>
              <span class="bookmark-progress">{{ bookmark.progress }}%</span>
            </div>
            <button class="delete-btn" @click.stop="deleteBookmark(index)">
              <el-icon><Close /></el-icon>
            </button>
          </div>
        </div>
        <div class="add-bookmark-btn-wrapper">
          <button class="add-bookmark-btn" @click="addBookmark">
            <el-icon><Plus /></el-icon>
            <span>添加当前位置到书签</span>
          </button>
        </div>
      </div>
    </el-drawer>

    <el-drawer v-model="showNotes" direction="rtl" :size="360" :with-header="false" class="notes-drawer">
      <div class="notes-panel">
        <div class="notes-header">
          <h3>我的笔记</h3>
          <span class="notes-count">{{ notes.length }} 条笔记</span>
          <button class="close-btn" @click="showNotes = false">
            <el-icon><Close /></el-icon>
          </button>
        </div>
        <div class="notes-list">
          <div v-for="(note, index) in notes" :key="index" class="note-item" @click="goToNote(note)">
            <div class="note-info">
              <span class="note-title">{{ note.title }}</span>
              <span class="note-content">{{ note.content }}</span>
            </div>
            <button class="delete-btn" @click.stop="deleteNote(index)">
              <el-icon><Close /></el-icon>
            </button>
          </div>
        </div>
        <div class="add-note-btn-wrapper">
          <button class="add-note-btn" @click="addNote">
            <el-icon><Plus /></el-icon>
            <span>添加新笔记</span>
          </button>
        </div>
      </div>
    </el-drawer>

    <el-drawer v-model="showSearch" direction="rtl" :size="360" :with-header="false" class="search-drawer">
      <div class="search-panel">
        <div class="search-header">
          <h3>章节内搜索</h3>
          <button class="close-btn" @click="showSearch = false">
            <el-icon><Close /></el-icon>
          </button>
        </div>
        <div class="search-input-wrapper">
          <el-input v-model="searchKeyword" placeholder="输入关键词搜索" @keyup.enter="handleSearch">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <button class="search-btn" @click="handleSearch">
            <el-icon><Search /></el-icon>
          </button>
        </div>
        <div class="search-results">
          <div
            v-for="(result, index) in searchResults"
            :key="index"
            class="search-result-item"
            @click="goToSearchResult(result)"
          >
            <span class="result-text" v-html="result.text" />
            <span class="result-position">{{ result.position }}%</span>
          </div>
        </div>
      </div>
    </el-drawer>

    <FeedbackDialog ref="feedbackDialogRef" />

    <el-dialog v-model="showPurchaseDialog" title="购买小说" width="420px" :close-on-click-modal="false">
      <div v-if="chapter" class="chapter-purchase-dialog">
        <div class="purchase-chapter-info">
          <p class="purchase-chapter-title">《{{ chapter.novelTitle }}》</p>
        </div>
        <div class="purchase-options">
          <div class="purchase-option selected">
            <div class="option-header">
              <span class="option-title">整本购买</span>
              <span class="option-badge">推荐</span>
            </div>
            <p class="option-desc">一次购买，解锁全书所有章节</p>
            <p class="option-price">
              {{
                chapter.remainingPrice !== null && chapter.remainingPrice !== undefined
                  ? chapter.remainingPrice
                  : chapter.novelPrice
              }}阅币
            </p>
          </div>
        </div>
        <div class="purchase-balance">
          当前余额：
          <span class="balance-amount">{{ userBalance }}阅币</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="showPurchaseDialog = false">取消</el-button>
        <el-button type="primary" :loading="purchaseLoading" @click="confirmPurchase">
          {{ purchaseButtonText }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
  import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import {
    ArrowLeft,
    ArrowRight,
    Setting,
    Menu,
    Close,
    Minus,
    Plus,
    Check,
    Lock,
    Star as BookmarkIcon,
    Edit,
    Search,
    Download,
    Warning,
  } from '@element-plus/icons-vue'
  import request from '@/utils/request'
  import { API } from '@/utils/request'
  import { useUserStore } from '@/stores/user'
  import FeedbackDialog from '@/components/FeedbackDialog.vue'

  const route = useRoute()
  const router = useRouter()
  const userStore = useUserStore()

  const chapter = ref(null)
  const chapters = ref([])
  const contentRef = ref(null)
  const showSettings = ref(false)
  const showCatalog = ref(false)
  const showBookmarks = ref(false)
  const showNotes = ref(false)
  const showSearch = ref(false)
  const showPurchaseDialog = ref(false)
  const purchaseType = ref(2)
  const purchaseLoading = ref(false)
  const userBalance = ref(0)
  const showControls = ref(true)
  const feedbackDialogRef = ref(null)

  const openFeedbackDialog = () => {
    feedbackDialogRef.value?.open({
      type: 'CHAPTER',
      targetId: chapter.value?.id,
      targetTitle: chapter.value?.novelTitle + ' - ' + chapter.value?.title,
    })
  }

  const fontSize = ref(18)
  const lineHeight = ref(2)
  const readerTheme = ref('light')
  const pageWidth = ref('medium')
  const zoom = ref(1.0)
  const currentProgress = ref(0)
  const displayProgress = ref(0)
  let saveProgressTimeout = null
  let progressAnimationFrame = null

  const bookmarks = ref([])
  const notes = ref([])
  const searchKeyword = ref('')
  const searchResults = ref([])

  const themes = [
    { value: 'light', label: '白天', icon: '☀️', bg: '#ffffff', color: '#333333' },
    { value: 'sepia', label: '护眼', icon: '🌿', bg: '#f5f0e6', color: '#5c4b37' },
    { value: 'night', label: '夜间', icon: '🌙', bg: '#1a1a1a', color: '#cccccc' },
    { value: 'green', label: '绿色', icon: '🍃', bg: '#cce8cf', color: '#2d5a30' },
  ]

  const pageWidths = [
    { value: 'narrow', label: '窄' },
    { value: 'medium', label: '中' },
    { value: 'wide', label: '宽' },
  ]

  const contentStyle = computed(() => {
    const widthMap = { narrow: '600px', medium: '720px', wide: '900px' }
    return {
      fontSize: fontSize.value + 'px',
      lineHeight: lineHeight.value,
      maxWidth: widthMap[pageWidth.value],
    }
  })

  const formattedContent = computed(() => {
    if (!chapter.value?.content) return ''

    let content = chapter.value.content

    content = content.replace(/\!\[(.*?)\]\((.*?)\)/g, '<img src="$2" alt="$1" class="chapter-image" />')
    content = content.replace(/\[audio\]\((.*?)\)/g, '<audio src="$1" controls class="chapter-audio"></audio>')
    content = content.replace(/\[video\]\((.*?)\)/g, '<video src="$1" controls class="chapter-video"></video>')

    const segments = []

    const titleRegex = /「([^」]+)」/g
    let lastIndex = 0
    let match

    while ((match = titleRegex.exec(content)) !== null) {
      if (match.index > lastIndex) {
        const textBefore = content.slice(lastIndex, match.index).trim()
        if (textBefore) {
          splitAndPush(textBefore, segments)
        }
      }
      segments.push(`<h3 class="section-heading">「${match[1]}」</h3>`)
      lastIndex = match.index + match[0].length
    }

    if (lastIndex < content.length) {
      const textAfter = content.slice(lastIndex).trim()
      if (textAfter) {
        splitAndPush(textAfter, segments)
      }
    }

    if (segments.length === 0) {
      splitAndPush(content, segments)
    }

    return segments.join('')
  })

  function splitAndPush(text, segments) {
    const lines = text.split('\n').filter((l) => l.trim())
    for (const line of lines) {
      const trimmed = line.trim()
      if (!trimmed) continue

      if (trimmed.startsWith('【') && trimmed.endsWith('】')) {
        segments.push(`<h3 class="section-heading">${trimmed}</h3>`)
      } else if (trimmed.startsWith('·') || /^[\d、．、]/.test(trimmed)) {
        segments.push(`<li class="info-item">${trimmed}</li>`)
      } else if (/^[\"\"''""''《》【】()（）]/.test(trimmed)) {
        segments.push(`<p class="dialog-line">${trimmed}</p>`)
      } else {
        segments.push(`<p class="content-paragraph">${trimmed}</p>`)
      }
    }
  }

  const purchaseButtonText = computed(() => {
    if (purchaseLoading.value) return '处理中...'
    const price =
      chapter.value?.remainingPrice !== null && chapter.value?.remainingPrice !== undefined
        ? chapter.value.remainingPrice
        : chapter.value?.novelPrice
    if (price <= 0) return '免费'
    return `确认购买 (${price}阅币)`
  })

  const hasPrev = computed(() => {
    if (!chapters.value.length || !chapter.value) return false
    const currentIndex = chapters.value.findIndex((c) => c.id === chapter.value.id)
    return currentIndex > 0
  })

  const hasNext = computed(() => {
    if (!chapters.value.length || !chapter.value) return false
    const currentIndex = chapters.value.findIndex((c) => c.id === chapter.value.id)
    return currentIndex < chapters.value.length - 1
  })

  const loadChapterContent = async () => {
    try {
      const novelId = Number(route.params.novelId)
      const chapterId = Number(route.params.chapterId)
      if (!novelId || !chapterId) {
        ElMessage.error('参数错误')
        return
      }

      const res = await request({
        method: 'GET',
        url: API.chapters.content(novelId, chapterId).path,
      })
      chapter.value = res.data
      loadChapters(res.data.novelId)
      loadReadingProgress()
      nextTick(() => {
        bindScrollEvent()
      })
    } catch (error) {
      if (error.code === 4007 || error.code === 4008) {
        ElMessage.warning({ message: error.message || '请先购买小说', duration: 2000 })
        setTimeout(() => {
          router.push(`/novel/${route.params.novelId}`)
        }, 1500)
      } else {
        ElMessage.error(error.message || '加载章节内容失败')
      }
    }
  }

  const loadReadingProgress = async () => {
    if (!userStore.isLoggedIn) {
      currentProgress.value = 0
      return
    }
    try {
      const novelId = Number(route.params.novelId)
      const res = await request({
        method: 'GET',
        url: API.reader.historyProgress(novelId).path,
      })
      if (res.data && res.data.chapterId === Number(route.params.chapterId)) {
        currentProgress.value = res.data.progress || 0
      } else {
        currentProgress.value = 0
      }
    } catch (error) {
      currentProgress.value = 0
    }
  }

  const loadChapters = async (novelId) => {
    try {
      const res = await request({
        method: 'GET',
        url: API.chapters.list(novelId).path,
      })
      chapters.value = res.data.list.filter((c) => c.status === 1)
    } catch (error) {
      console.error('加载章节列表失败', error)
    }
  }

  const saveProgress = async (progress) => {
    if (!userStore.isLoggedIn || !chapter.value) return
    try {
      const currentIndex = chapters.value.findIndex((c) => c.id === chapter.value.id)
      await request({
        method: 'POST',
        url: API.reader.saveHistory.path,
        data: {
          novelId: chapter.value.novelId,
          chapterId: chapter.value.id,
          chapterOrder: currentIndex + 1,
          progress: Math.round(progress),
        },
      })
    } catch (error) {
      console.error('保存阅读进度失败', error)
    }
  }

  const handleKeydown = (event) => {
    if (contentRef.value) {
      const scrollTop = contentRef.value.scrollTop
      const clientHeight = contentRef.value.clientHeight
      const scrollHeight = contentRef.value.scrollHeight

      switch (event.key) {
        case 'PageUp':
        case 'ArrowUp':
          event.preventDefault()
          contentRef.value.scrollTop = Math.max(0, scrollTop - clientHeight * 0.8)
          break
        case 'PageDown':
        case 'ArrowDown':
          event.preventDefault()
          contentRef.value.scrollTop = Math.min(scrollHeight - clientHeight, scrollTop + clientHeight * 0.8)
          break
      }
    }
  }

  const handleContentClick = () => {
    showControls.value = !showControls.value
  }

  const handleScroll = () => {
    if (!contentRef.value) {
      console.log('contentRef为空')
      return
    }
    const { scrollTop, scrollHeight, clientHeight } = contentRef.value
    const scrollableHeight = scrollHeight - clientHeight
    console.log('滚动调试:', { scrollTop, scrollHeight, clientHeight, scrollableHeight })
    if (scrollableHeight <= 0) {
      console.log('不可滚动高度 <= 0')
      currentProgress.value = scrollTop > 0 ? 100 : 0
      displayProgress.value = currentProgress.value
      return
    }
    const targetProgress = (scrollTop / scrollableHeight) * 100
    console.log('目标进度:', targetProgress)
    currentProgress.value = Math.min(100, Math.max(0, Math.round(targetProgress)))
    animateProgress(targetProgress)
  }

  const animateProgress = (target) => {
    if (progressAnimationFrame) cancelAnimationFrame(progressAnimationFrame)
    const animate = () => {
      const diff = target - displayProgress.value
      if (Math.abs(diff) < 0.1) {
        displayProgress.value = target
        return
      }
      displayProgress.value += diff * 0.15
      progressAnimationFrame = requestAnimationFrame(animate)
    }
    animate()
    saveProgressWithDelay()
  }

  const saveProgressWithDelay = () => {
    if (!userStore.isLoggedIn || !chapter.value) return
    if (saveProgressTimeout) clearTimeout(saveProgressTimeout)
    saveProgressTimeout = setTimeout(() => {
      saveProgress(currentProgress.value)
    }, 2000)
  }

  const prevChapter = async () => {
    if (!hasPrev.value) return
    const currentIndex = chapters.value.findIndex((c) => c.id === chapter.value.id)
    const prevCh = chapters.value[currentIndex - 1]
    if (prevCh) {
      if (!prevCh.isFree && !prevCh.isPurchased) {
        ElMessage.warning('该章节需购买，正在跳转...')
        setTimeout(() => {
          router.push(`/novel/${route.params.novelId}?action=purchase`)
        }, 500)
        return
      }
      router.push(`/novel/${route.params.novelId}/chapter/${prevCh.id}`)
    }
  }

  const nextChapter = async () => {
    if (!hasNext.value) return
    const currentIndex = chapters.value.findIndex((c) => c.id === chapter.value.id)
    const nextCh = chapters.value[currentIndex + 1]
    if (nextCh) {
      if (!nextCh.isFree && !nextCh.isPurchased) {
        ElMessage.warning('该章节需购买，正在跳转...')
        setTimeout(() => {
          router.push(`/novel/${route.params.novelId}?action=purchase`)
        }, 500)
        return
      }
      router.push(`/novel/${route.params.novelId}/chapter/${nextCh.id}`)
    }
  }

  const goToChapter = (ch) => {
    if (!ch.isFree && !ch.isPurchased) {
      ElMessage.warning('该章节需购买，正在跳转...')
      showCatalog.value = false
      setTimeout(() => {
        router.push(`/novel/${route.params.novelId}?action=purchase`)
      }, 500)
      return
    }
    showCatalog.value = false
    router.push(`/novel/${route.params.novelId}/chapter/${ch.id}`)
  }

  const goPurchase = async () => {
    if (!userStore.isLoggedIn) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }
    const canContinue = await checkLoginAndLoadBalance()
    if (canContinue) {
      showPurchaseDialog.value = true
    }
  }

  const goLogin = () => {
    router.push('/login')
  }

  const goBack = () => {
    router.back()
  }

  const loadUserBalance = async () => {
    try {
      const res = await request({
        method: 'GET',
        url: API.wallet.balance.path,
        _silent: true,
      })
      userBalance.value = res.data || 0
      return true
    } catch (error) {
      console.error('获取用户余额失败', error)
      userBalance.value = 0
      return false
    }
  }

  const checkLoginAndLoadBalance = async () => {
    if (!userStore.isLoggedIn) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return false
    }
    await loadUserBalance()
    return true
  }

  const confirmPurchase = async () => {
    if (!chapter.value) return
    purchaseLoading.value = true
    try {
      const hasBalance = await loadUserBalance()
      if (!hasBalance) {
        ElMessage.warning('请先登录')
        router.push('/login')
        return
      }
      const price =
        chapter.value.remainingPrice !== null && chapter.value.remainingPrice !== undefined
          ? chapter.value.remainingPrice
          : chapter.value.novelPrice

      if (userBalance.value < price) {
        sessionStorage.setItem('pendingPurchaseNovelId', chapter.value.novelId)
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

      await ElMessageBox.confirm(`确认购买《${chapter.value.novelTitle}》整本小说吗？价格：${price}阅币`, '购买确认', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      })

      await request({
        method: 'POST',
        url: API.purchases.create.path,
        data: {
          novelId: chapter.value.novelId,
          chapterId: null,
          purchaseType: 1,
        },
      })

      ElMessage.success('购买成功')
      showPurchaseDialog.value = false
      await loadChapterContent()
      await loadChapters(chapter.value.novelId)
      await loadUserBalance()
    } catch (error) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '购买失败')
      }
    } finally {
      purchaseLoading.value = false
    }
  }

  const loadSettings = () => {
    const saved = localStorage.getItem('readerSettings')
    if (saved) {
      const settings = JSON.parse(saved)
      fontSize.value = settings.fontSize || 18
      lineHeight.value = settings.lineHeight || 2
      readerTheme.value = settings.readerTheme || 'light'
      pageWidth.value = settings.pageWidth || 'medium'
      zoom.value = settings.zoom || 1.0
    }

    const savedBookmarks = localStorage.getItem('readerBookmarks')
    if (savedBookmarks) {
      bookmarks.value = JSON.parse(savedBookmarks)
    }

    const savedNotes = localStorage.getItem('readerNotes')
    if (savedNotes) {
      notes.value = JSON.parse(savedNotes)
    }
  }

  const saveSettings = () => {
    localStorage.setItem(
      'readerSettings',
      JSON.stringify({
        fontSize: fontSize.value,
        lineHeight: lineHeight.value,
        readerTheme: readerTheme.value,
        pageWidth: pageWidth.value,
        zoom: zoom.value,
      })
    )
  }

  const saveBookmarks = () => {
    localStorage.setItem('readerBookmarks', JSON.stringify(bookmarks.value))
  }

  const saveNotes = () => {
    localStorage.setItem('readerNotes', JSON.stringify(notes.value))
  }

  const addBookmark = () => {
    const bookmark = {
      chapterId: chapter.value.id,
      chapterTitle: chapter.value.title,
      progress: currentProgress.value,
      timestamp: Date.now(),
    }
    bookmarks.value.push(bookmark)
    saveBookmarks()
    ElMessage.success('书签已添加')
  }

  const deleteBookmark = (index) => {
    bookmarks.value.splice(index, 1)
    saveBookmarks()
    ElMessage.success('书签已删除')
  }

  const goToBookmark = (bookmark) => {
    showBookmarks.value = false
    // 跳转到书签位置
    if (contentRef.value) {
      const scrollHeight = contentRef.value.scrollHeight - contentRef.value.clientHeight
      const scrollTop = (bookmark.progress / 100) * scrollHeight
      contentRef.value.scrollTop = scrollTop
    }
  }

  const addNote = () => {
    const note = {
      chapterId: chapter.value.id,
      chapterTitle: chapter.value.title,
      title: '新笔记',
      content: '',
      progress: currentProgress.value,
      timestamp: Date.now(),
    }
    notes.value.push(note)
    saveNotes()
    ElMessage.success('笔记已添加')
  }

  const deleteNote = (index) => {
    notes.value.splice(index, 1)
    saveNotes()
    ElMessage.success('笔记已删除')
  }

  const goToNote = (note) => {
    showNotes.value = false
    // 跳转到笔记位置
    if (contentRef.value) {
      const scrollHeight = contentRef.value.scrollHeight - contentRef.value.clientHeight
      const scrollTop = (note.progress / 100) * scrollHeight
      contentRef.value.scrollTop = scrollTop
    }
  }

  const handleSearch = () => {
    if (!searchKeyword.value.trim()) return

    const rawContent = chapter.value.content
    const keyword = searchKeyword.value
    const results = []

    const plainText = rawContent.replace(/<[^>]*>/g, '').replace(/&nbsp;/g, ' ')
    const paragraphs = plainText.split('\n').filter((p) => p.trim())

    paragraphs.forEach((paragraph, index) => {
      if (paragraph.includes(keyword)) {
        const keywordIndex = paragraph.indexOf(keyword)
        const start = Math.max(0, keywordIndex - 20)
        const end = Math.min(paragraph.length, keywordIndex + keyword.length + 20)
        const text = paragraph
          .substring(start, end)
          .replace(new RegExp(keyword.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'), 'g'), `<span class="highlight">${keyword}</span>`)
        const position = (index / paragraphs.length) * 100

        results.push({
          text: text,
          position: Math.round(position),
        })
      }
    })

    searchResults.value = results
    if (results.length === 0) {
      ElMessage.info('未找到匹配内容')
    }
  }

  const goToSearchResult = (result) => {
    showSearch.value = false
    // 跳转到搜索结果位置
    if (contentRef.value) {
      const scrollHeight = contentRef.value.scrollHeight - contentRef.value.clientHeight
      const scrollTop = (result.position / 100) * scrollHeight
      contentRef.value.scrollTop = scrollTop
    }
  }

  const offlineDB = (() => {
    let db = null
    const DB_NAME = 'novelOfflineDB'
    const STORE_NAME = 'chapters'
    const VERSION = 1

    const init = () => {
      return new Promise((resolve, reject) => {
        if (db) {
          resolve(db)
          return
        }
        const request = indexedDB.open(DB_NAME, VERSION)
        request.onupgradeneeded = (e) => {
          const database = e.target.result
          if (!database.objectStoreNames.contains(STORE_NAME)) {
            database.createObjectStore(STORE_NAME, { keyPath: 'chapterId' })
          }
        }
        request.onsuccess = (e) => {
          db = e.target.result
          resolve(db)
        }
        request.onerror = (e) => {
          reject(e.target.error)
        }
      })
    }

    const save = async (data) => {
      const database = await init()
      return new Promise((resolve, reject) => {
        const tx = database.transaction(STORE_NAME, 'readwrite')
        const store = tx.objectStore(STORE_NAME)
        store.put(data)
        tx.oncomplete = () => resolve()
        tx.onerror = (e) => reject(e.target.error)
      })
    }

    const saveBatch = async (dataArray) => {
      const database = await init()
      return new Promise((resolve, reject) => {
        const tx = database.transaction(STORE_NAME, 'readwrite')
        const store = tx.objectStore(STORE_NAME)
        dataArray.forEach((data) => store.put(data))
        tx.oncomplete = () => resolve()
        tx.onerror = (e) => reject(e.target.error)
      })
    }

    return { save, saveBatch }
  })()

  const downloadChapter = async () => {
    try {
      const novelId = Number(route.params.novelId)
      const chapterId = Number(route.params.chapterId)
      const res = await request({
        method: 'GET',
        url: API.chapters.content(novelId, chapterId).path,
      })

      const chapterData = res.data
      const offlineData = {
        chapterId: chapterData.id,
        chapterTitle: chapterData.title,
        novelTitle: chapterData.novelTitle,
        novelId: chapterData.novelId,
        content: chapterData.content,
        timestamp: Date.now(),
      }

      await offlineDB.save(offlineData)
      ElMessage.success('章节已下载')
    } catch (error) {
      ElMessage.error('下载失败')
    }
  }

  const downloadAllChapters = async () => {
    try {
      const novelId = Number(route.params.novelId)
      const res = await request({
        method: 'GET',
        url: API.chapters.list(novelId).path,
      })

      const chaptersList = res.data.list
      const downloadPromises = chaptersList.map(async (ch) => {
        const chapterRes = await request({
          method: 'GET',
          url: API.chapters.content(novelId, ch.id).path,
        })

        const chapterData = chapterRes.data
        return {
          chapterId: chapterData.id,
          chapterTitle: chapterData.title,
          novelTitle: chapterData.novelTitle,
          novelId: chapterData.novelId,
          content: chapterData.content,
          timestamp: Date.now(),
        }
      })

      const offlineDataList = await Promise.all(downloadPromises)
      await offlineDB.saveBatch(offlineDataList)
      ElMessage.success('全部章节已下载')
    } catch (error) {
      ElMessage.error('下载失败')
    }
  }

  watch([fontSize, lineHeight, readerTheme, pageWidth, zoom], () => {
    saveSettings()
  })

  let saveInterval = null
  let hideControlsTimeout = null

  const handleBeforeUnload = () => {
    if (currentProgress.value > 0 && userStore.isLoggedIn && chapter.value) {
      const currentIndex = chapters.value.findIndex((c) => c.id === chapter.value?.id)
      const payload = {
        novelId: chapter.value.novelId,
        chapterId: chapter.value.id,
        chapterOrder: currentIndex + 1 || chapter.value.chapterOrder || 0,
        progress: Math.round(currentProgress.value),
      }

      try {
        navigator.sendBeacon(
          `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8088'}${API.reader.saveHistory.path}`,
          new Blob([JSON.stringify(payload)], { type: 'application/json' })
        )
      } catch (e) {
        console.warn('sendBeacon failed', e)
      }
    }
  }

  const handleVisibilityChange = () => {
    if (document.hidden && currentProgress.value > 0) {
      saveProgress(currentProgress.value)
    }
  }

  onMounted(async () => {
    loadSettings()
    await nextTick()
    loadChapterContent()

    if (sessionStorage.getItem('pendingPurchaseNovelId')) {
      const redirectPath = sessionStorage.getItem('redirectAfterRecharge')
      sessionStorage.removeItem('pendingPurchaseNovelId')
      sessionStorage.removeItem('pendingPurchaseChapterId')
      sessionStorage.removeItem('pendingPurchaseType')
      sessionStorage.removeItem('redirectAfterRecharge')
      if (redirectPath && redirectPath.includes('action=purchase')) {
        setTimeout(() => {
          showPurchaseDialog.value = true
        }, 300)
      }
    }

    saveInterval = setInterval(() => {
      if (currentProgress.value > 0) {
        saveProgress(currentProgress.value)
      }
    }, 30000)

    window.addEventListener('keydown', handleKeydown)
    window.addEventListener('resize', handleResize)
    window.addEventListener('beforeunload', handleBeforeUnload)
    document.addEventListener('visibilitychange', handleVisibilityChange)
  })

  const bindScrollEvent = () => {
    if (contentRef.value) {
      contentRef.value.removeEventListener('scroll', handleScroll)
      contentRef.value.addEventListener('scroll', handleScroll)
      console.log('滚动事件已绑定到 contentRef')
    } else {
      console.log('contentRef 为空，无法绑定滚动事件')
    }
    window.addEventListener('scroll', handleWindowScroll, { passive: true })
    console.log('滚动事件已绑定到 window')
  }

  const handleWindowScroll = () => {
    if (!contentRef.value) return
    const rect = contentRef.value.getBoundingClientRect()
    const windowHeight = window.innerHeight
    const elementTop = rect.top
    const elementHeight = rect.height
    const scrollableTop = Math.max(0, -elementTop)
    const scrollableHeight = Math.max(0, elementHeight - windowHeight + (elementTop > 0 ? elementTop : 0))
    console.log('window滚动调试:', { rect, windowHeight, scrollableTop, scrollableHeight })
    if (scrollableHeight <= 0) return
    const progress = Math.min(100, Math.max(0, (scrollableTop / scrollableHeight) * 100))
    currentProgress.value = Math.round(progress)
    animateProgress(progress)
  }

  const handleResize = () => {
    if (contentRef.value) {
      const { scrollHeight, clientHeight } = contentRef.value
      const scrollableHeight = scrollHeight - clientHeight
      if (scrollableHeight > 0) {
        const currentScrollTop = contentRef.value.scrollTop
        const targetProgress = (currentScrollTop / scrollableHeight) * 100
        displayProgress.value = Math.min(100, Math.max(0, targetProgress))
      }
    }
  }

  onUnmounted(() => {
    if (saveInterval) clearInterval(saveInterval)
    if (hideControlsTimeout) clearTimeout(hideControlsTimeout)
    if (saveProgressTimeout) clearTimeout(saveProgressTimeout)
    if (progressAnimationFrame) cancelAnimationFrame(progressAnimationFrame)

    saveProgress(currentProgress.value)

    window.removeEventListener('keydown', handleKeydown)
    window.removeEventListener('resize', handleResize)
    window.removeEventListener('scroll', handleWindowScroll)
    window.removeEventListener('beforeunload', handleBeforeUnload)
    document.removeEventListener('visibilitychange', handleVisibilityChange)

    if (contentRef.value) {
      contentRef.value.removeEventListener('scroll', handleScroll)
    }
  })

  watch(
    () => route.params.chapterId,
    async () => {
      if (route.params.chapterId) {
        if (contentRef.value) {
          contentRef.value.scrollTop = 0
        }
        displayProgress.value = 0
        currentProgress.value = 0
        await nextTick()
        loadChapterContent()
      }
    }
  )
</script>

<style scoped>
  .reader-container {
    min-height: 100vh;
    display: flex;
    flex-direction: column;
    transition:
      background 0.5s ease,
      color 0.3s ease;
    padding-top: 56px;
    padding-bottom: 80px;
  }

  .reader-container.light {
    background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
    color: #1e293b;
  }

  .reader-container.sepia {
    background: linear-gradient(135deg, #f5f0e6 0%, #ebe4d6 100%);
    color: #5c4b37;
  }

  .reader-container.night {
    background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%);
    color: #cbd5e1;
  }

  .reader-container.green {
    background: linear-gradient(135deg, #cce8cf 0%, #b8d8bb 100%);
    color: #2d5a30;
  }

  .bg-decoration {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    pointer-events: none;
    z-index: 0;
    overflow: hidden;
  }

  .bg-gradient {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 50vh;
    background: radial-gradient(ellipse 80% 50% at 50% -20%, rgba(99, 102, 241, 0.08), transparent);
  }

  .bg-circle {
    position: absolute;
    border-radius: 50%;
    filter: blur(80px);
    opacity: 0.2;
  }

  .bg-circle-1 {
    width: 400px;
    height: 400px;
    background: var(--primary-color);
    top: -100px;
    right: -100px;
  }

  .bg-circle-2 {
    width: 300px;
    height: 300px;
    background: #8b5cf6;
    bottom: 20%;
    left: -100px;
  }

  .bg-pattern {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-image: radial-gradient(circle at 1px 1px, currentColor 0.5px, transparent 0);
    background-size: 40px 40px;
    opacity: 0.03;
  }

  .bg-noise {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='noise'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.9' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23noise)'/%3E%3C/svg%3E");
    opacity: 0.02;
  }

  .reader-header {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    z-index: 100;
    padding: 0 20px;
  }

  .reading-progress-bar {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 3px;
    background: rgba(0, 0, 0, 0.1);
    z-index: 101;
  }

  .reading-progress-fill {
    height: 100%;
    background: linear-gradient(90deg, var(--primary-color), #8b5cf6);
    border-radius: 0 2px 2px 0;
    transition: width 0.1s ease-out;
    position: relative;
  }

  .reading-progress-fill::after {
    content: '';
    position: absolute;
    right: 0;
    top: 50%;
    transform: translateY(-50%);
    width: 8px;
    height: 8px;
    background: var(--primary-color);
    border-radius: 50%;
    box-shadow: 0 0 8px var(--primary-color);
    opacity: 0.8;
  }

  .reader-header .header-inner {
    max-width: 1200px;
    margin: 0 auto;
    height: 56px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .back-btn {
    display: flex;
    align-items: center;
    gap: 4px;
    padding: 8px 12px;
    border: none;
    background: rgba(255, 255, 255, 0.8);
    border-radius: 8px;
    cursor: pointer;
    font-size: 14px;
    color: inherit;
    transition: all 0.2s;
  }

  .back-btn:hover {
    background: rgba(255, 255, 255, 0.95);
    transform: translateX(-2px);
  }

  .novel-info {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .novel-title {
    font-size: 14px;
    font-weight: 600;
    color: inherit;
  }

  .chapter-title {
    font-size: 12px;
    opacity: 0.7;
  }

  .header-right {
    display: flex;
    gap: 8px;
  }

  .header-btn {
    width: 40px;
    height: 40px;
    border: none;
    background: rgba(255, 255, 255, 0.8);
    border-radius: 10px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
    color: inherit;
    transition: all 0.2s;
  }

  .header-btn:hover {
    background: rgba(255, 255, 255, 0.95);
    transform: scale(1.05);
  }

  .reader-main {
    flex: 1;
    overflow-y: auto;
    padding: 24px 16px 100px;
    box-sizing: border-box;
    width: 100%;
    height: 0;
    min-height: 300px;
  }

  .chapter-article {
    background: rgba(255, 255, 255, 0.85);
    backdrop-filter: blur(20px);
    border-radius: 12px;
    padding: 32px 40px;
    box-shadow: 0 4px 24px rgba(0, 0, 0, 0.08);
    width: 100%;
    margin: 0 auto;
  }

  .chapter-header {
    text-align: center;
    margin-bottom: 32px;
  }

  .chapter-heading {
    font-size: 24px;
    font-weight: 700;
    margin: 0 0 16px;
    color: inherit;
  }

  .chapter-divider {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12px;
  }

  .divider-dot {
    width: 6px;
    height: 6px;
    background: var(--primary-color);
    border-radius: 50%;
  }

  .divider-line {
    width: 60px;
    height: 1px;
    background: linear-gradient(90deg, transparent, currentColor, transparent);
    opacity: 0.3;
  }

  .chapter-content {
    text-align: justify;
  }

  .chapter-content :deep(p) {
    text-indent: 2em;
    margin: 0 0 1em;
    line-height: inherit;
  }

  .chapter-content :deep(.chapter-image) {
    max-width: 100%;
    height: auto;
    display: block;
    margin: 1em auto;
    border-radius: 8px;
  }

  .chapter-content :deep(.chapter-audio) {
    width: 100%;
    margin: 1em 0;
  }

  .chapter-content :deep(.chapter-video) {
    max-width: 100%;
    height: auto;
    display: block;
    margin: 1em auto;
    border-radius: 8px;
  }

  .chapter-content :deep(.section-heading) {
    font-size: 1.1em;
    font-weight: bold;
    color: var(--theme-color, #d45a5a);
    margin: 1.5em 0 0.8em;
    padding: 0.3em 0;
    border-left: 3px solid var(--theme-color, #d45a5a);
    padding-left: 0.8em;
  }

  .chapter-content :deep(.info-item) {
    margin: 0.3em 0;
    padding-left: 1em;
    line-height: inherit;
  }

  .chapter-content :deep(.dialog-line) {
    margin: 0.8em 0;
    padding: 0.3em 0;
    line-height: inherit;
  }

  .chapter-content :deep(.content-paragraph) {
    text-indent: 2em;
    margin: 0 0 1em;
    line-height: inherit;
  }

  .chapter-end {
    text-align: center;
    margin-top: 48px;
    padding-top: 32px;
  }

  .end-decoration {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 16px;
    margin-bottom: 12px;
  }

  .end-line {
    width: 80px;
    height: 1px;
    background: linear-gradient(90deg, transparent, currentColor, transparent);
    opacity: 0.3;
  }

  .end-icon {
    font-size: 20px;
  }

  .end-text {
    font-size: 14px;
    opacity: 0.5;
  }

  .reader-nav {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    z-index: 100;
    padding: 0 20px;
  }

  .reader-nav .nav-inner {
    max-width: 800px;
    margin: 0 auto;
    padding: 16px;
  }

  .nav-progress {
    margin-bottom: 12px;
  }

  .progress-info {
    display: flex;
    justify-content: space-between;
    margin-bottom: 6px;
    font-size: 12px;
  }

  .progress-label {
    opacity: 0.7;
  }

  .progress-text {
    font-weight: 600;
  }

  .progress-bar {
    height: 4px;
    background: rgba(0, 0, 0, 0.1);
    border-radius: 2px;
    overflow: hidden;
    position: relative;
  }

  .progress-fill {
    height: 100%;
    background: var(--primary-color);
    border-radius: 2px;
    transition: width 0.3s;
  }

  .progress-glow {
    position: absolute;
    top: 0;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.4), transparent);
    animation: progressGlow 2s infinite;
  }

  @keyframes progressGlow {
    0% {
      transform: translateX(-100%);
    }
    100% {
      transform: translateX(100%);
    }
  }

  .nav-buttons {
    display: flex;
    gap: 12px;
  }

  .nav-btn {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    padding: 12px;
    border: none;
    background: rgba(255, 255, 255, 0.9);
    border-radius: 10px;
    cursor: pointer;
    font-size: 14px;
    color: inherit;
    transition: all 0.2s;
  }

  .nav-btn:hover:not(:disabled) {
    background: rgba(255, 255, 255, 1);
    transform: translateY(-2px);
  }

  .nav-btn:disabled {
    opacity: 0.4;
    cursor: not-allowed;
  }

  .catalog-btn {
    background: var(--primary-color);
    color: white;
  }

  .catalog-btn:hover {
    background: var(--primary-dark);
  }

  .settings-panel,
  .catalog-panel {
    padding: 20px;
  }

  .settings-header,
  .catalog-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 24px;
  }

  .settings-header h3,
  .catalog-header h3 {
    font-size: 18px;
    font-weight: 600;
    margin: 0;
  }

  .chapter-count {
    font-size: 12px;
    color: var(--text-tertiary);
    margin-left: 8px;
  }

  .close-btn {
    width: 32px;
    height: 32px;
    border: none;
    background: var(--bg-primary);
    border-radius: 8px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .settings-section {
    margin-bottom: 24px;
  }

  .section-title {
    font-size: 14px;
    font-weight: 500;
    margin-bottom: 12px;
    color: var(--text-secondary);
  }

  .theme-options {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 8px;
  }

  .theme-btn {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
    padding: 12px 8px;
    border: 2px solid transparent;
    border-radius: 10px;
    cursor: pointer;
    transition: all 0.2s;
  }

  .theme-btn.active {
    border-color: var(--primary-color);
  }

  .theme-icon {
    font-size: 20px;
  }

  .theme-name {
    font-size: 11px;
  }

  .slider-control {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .slider-btn {
    width: 32px;
    height: 32px;
    border: none;
    background: var(--bg-primary);
    border-radius: 8px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .slider-track {
    flex: 1;
  }

  .slider-value {
    font-size: 12px;
    color: var(--text-tertiary);
    min-width: 40px;
    text-align: right;
  }

  .width-options {
    display: flex;
    gap: 8px;
  }

  .width-btn {
    flex: 1;
    padding: 10px;
    border: 1px solid var(--border-color);
    background: var(--bg-primary);
    border-radius: 8px;
    cursor: pointer;
    font-size: 13px;
    transition: all 0.2s;
  }

  .width-btn.active {
    border-color: var(--primary-color);
    background: var(--primary-50);
    color: var(--primary-color);
  }

  .catalog-list {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }

  .catalog-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.2s;
  }

  .catalog-item:hover {
    background: var(--bg-primary);
  }

  .catalog-item.active {
    background: var(--primary-50);
  }

  .catalog-item.locked {
    opacity: 0.6;
  }

  .item-index {
    width: 28px;
    height: 28px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: var(--bg-primary);
    border-radius: 6px;
    font-size: 12px;
    color: var(--text-tertiary);
  }

  .item-content {
    flex: 1;
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .item-title {
    font-size: 14px;
  }

  .lock-icon {
    font-size: 14px;
    color: var(--warning-color);
  }

  .current-icon {
    font-size: 16px;
    color: var(--primary-color);
  }

  .glass-effect {
    background: rgba(255, 255, 255, 0.6);
    backdrop-filter: blur(12px);
  }

  .glass-effect-strong {
    background: rgba(255, 255, 255, 0.85);
    backdrop-filter: blur(20px);
    border-top: 1px solid rgba(255, 255, 255, 0.2);
    border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  }

  .chapter-purchase-dialog {
    padding: 8px 0;
  }

  .purchase-chapter-info {
    text-align: center;
    margin-bottom: 20px;
  }

  .purchase-chapter-title {
    font-size: 16px;
    color: var(--text-primary);
    margin-bottom: 4px;
  }

  .purchase-chapter-name {
    font-size: 14px;
    color: var(--text-secondary);
  }

  .purchase-options {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-bottom: 20px;
  }

  .purchase-option {
    border: 2px solid var(--border-color);
    border-radius: 12px;
    padding: 16px;
    cursor: pointer;
    transition: all 0.2s;
    background: var(--bg-primary);
  }

  .purchase-option:hover {
    border-color: var(--primary-color);
    background: var(--primary-50);
  }

  .purchase-option.selected {
    border-color: var(--primary-color);
    background: var(--primary-50);
  }

  .option-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 6px;
  }

  .option-title {
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
  }

  .option-badge {
    font-size: 11px;
    padding: 2px 8px;
    background: var(--primary-color);
    color: #fff;
    border-radius: 10px;
  }

  .option-desc {
    font-size: 13px;
    color: var(--text-secondary);
    margin-bottom: 6px;
  }

  .option-price {
    font-size: 18px;
    font-weight: 600;
    color: var(--primary-color);
  }

  .purchase-balance {
    text-align: center;
    padding: 12px;
    background: var(--bg-secondary);
    border-radius: 8px;
    font-size: 14px;
    color: var(--text-secondary);
  }

  .balance-amount {
    font-weight: 600;
    color: var(--primary-color);
  }

  .header-fade-enter-active,
  .header-fade-leave-active,
  .nav-fade-enter-active,
  .nav-fade-leave-active {
    transition: all 0.3s ease;
  }

  .header-fade-enter-from,
  .header-fade-leave-to,
  .nav-fade-enter-from,
  .nav-fade-leave-to {
    opacity: 0;
    transform: translateY(-20px);
  }

  .nav-fade-enter-from,
  .nav-fade-leave-to {
    transform: translateY(20px);
  }

  @media (max-width: 768px) {
    .reading-progress-bar {
      height: 2px;
    }

    .reading-progress-fill::after {
      width: 6px;
      height: 6px;
    }

    .reader-main {
      top: 52px;
      bottom: 70px;
      padding: 12px 16px;
    }

    .chapter-article {
      padding: 24px 16px;
      border-radius: 12px;
    }

    .chapter-heading {
      font-size: 20px;
    }

    .chapter-content :deep(p) {
      font-size: inherit;
    }

    .reader-header {
      height: 52px;
    }

    .header-inner {
      padding: 0 12px;
    }

    .novel-info {
      display: none;
    }

    .header-right {
      gap: 8px;
    }

    .header-btn {
      width: 36px;
      height: 36px;
    }

    .reader-nav {
      padding: 0 12px;
    }

    .nav-inner {
      padding: 12px !important;
    }

    .nav-btn span {
      display: none;
    }

    .nav-btn {
      padding: 10px;
      font-size: 12px;
    }

    .catalog-btn span {
      display: inline;
    }

    .progress-label {
      display: none;
    }
  }

  @media (max-width: 480px) {
    .reader-main {
      padding: 8px 12px;
    }

    .chapter-article {
      padding: 20px 12px;
      border-radius: 10px;
    }

    .chapter-heading {
      font-size: 18px;
    }

    .chapter-divider {
      gap: 8px;
    }

    .divider-line {
      width: 40px;
    }

    .nav-buttons {
      gap: 8px;
    }

    .nav-btn {
      padding: 8px;
      font-size: 11px;
    }

    .el-icon {
      font-size: 16px;
    }
  }

  @media (min-width: 1400px) {
    .chapter-article {
      max-width: 900px;
    }

    .reader-main {
      padding: 30px 60px;
    }
  }

  @media (min-width: 1920px) {
    .chapter-article {
      max-width: 1000px;
    }

    .reader-main {
      padding: 40px 80px;
    }
  }

  .chapter-paywall {
    position: relative;
    min-height: 300px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-top: 40px;
  }

  .paywall-overlay {
    background: linear-gradient(to bottom, transparent 0%, var(--bg-primary) 100%);
    padding: 60px 40px;
    text-align: center;
    width: 100%;
  }

  .paywall-icon {
    font-size: 64px;
    margin-bottom: 16px;
  }

  .paywall-title {
    font-size: 24px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0 0 12px 0;
  }

  .paywall-desc {
    font-size: 16px;
    color: var(--text-secondary);
    margin: 0 0 8px 0;
  }

  .paywall-hint {
    font-size: 14px;
    color: var(--text-tertiary);
    margin: 0 0 24px 0;
  }

  .paywall-actions {
    display: flex;
    gap: 16px;
    justify-content: center;
  }

  .paywall-price-info {
    margin: 16px 0;
    padding: 12px 24px;
    background: rgba(0, 0, 0, 0.05);
    border-radius: 8px;
    display: inline-block;
  }

  .price-row {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    margin: 4px 0;
  }

  .price-label {
    font-size: 14px;
    color: #666;
  }

  .price-value {
    font-size: 16px;
    font-weight: 600;
    color: #ff6b6b;
  }
</style>

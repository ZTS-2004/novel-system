<template>
  <div class="author-center-container">
    <header class="header">
      <div class="header-inner">
        <div
          class="logo"
          @click="$router.push('/home')"
        >
          <AppLogo
            title="墨韵"
            subtitle="书阁"
          />
        </div>
        <span class="page-tag">作者中心</span>
        <div class="header-actions">
          <el-badge
            :value="unreadNotificationCount"
            :hidden="unreadNotificationCount === 0"
            :max="99"
          >
            <el-button
              text
              class="nav-btn"
              @click="goToNotifications"
            >
              <el-icon><Bell /></el-icon>
              通知
            </el-button>
          </el-badge>
          <el-button
            text
            class="nav-btn"
            @click="$router.push('/home')"
          >
            <el-icon><HomeFilled /></el-icon>
            首页
          </el-button>
          <el-button
            text
            class="nav-btn"
            @click="$router.push('/user')"
          >
            <el-icon><User /></el-icon>
            个人中心
          </el-button>
          <el-button
            v-if="userStore.isAdmin"
            text
            class="nav-btn"
            @click="goToAdmin"
          >
            <el-icon><Setting /></el-icon>
            管理后台
          </el-button>
          <el-button
            text
            class="nav-btn logout-btn"
            @click="handleLogout"
          >
            <el-icon><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </div>
    </header>

    <main class="main-content">
      <section class="welcome-section">
        <div class="welcome-content">
          <h1 class="welcome-title">
            欢迎，{{ userStore.user?.penName || userStore.user?.username }}
          </h1>
          <p class="welcome-desc">
            用文字构建你的世界，让故事触动人心
          </p>
        </div>
        <el-button
          type="primary"
          class="create-btn"
          @click="openNovelDialog()"
        >
          <el-icon><Plus /></el-icon>
          发布新作品
        </el-button>
      </section>

      <section class="nav-section">
        <h2 class="section-title">
          作者功能
        </h2>
        <div class="nav-grid">
          <div
            class="nav-card"
            @click="$router.push('/author')"
          >
            <div class="nav-icon novels">
              <el-icon><Notebook /></el-icon>
            </div>
            <div class="nav-info">
              <span class="nav-title">我的作品</span>
              <span class="nav-desc">管理小说、发布新书</span>
            </div>
            <el-icon class="nav-arrow">
              <ArrowRight />
            </el-icon>
          </div>
          <div
            class="nav-card"
            @click="$router.push('/author/stats')"
          >
            <div class="nav-icon stats">
              <el-icon><DataLine /></el-icon>
            </div>
            <div class="nav-info">
              <span class="nav-title">数据统计</span>
              <span class="nav-desc">阅读量、收藏量分析</span>
            </div>
            <el-icon class="nav-arrow">
              <ArrowRight />
            </el-icon>
          </div>
          <div
            class="nav-card"
            @click="$router.push('/author/income')"
          >
            <div class="nav-icon income">
              <el-icon><Coin /></el-icon>
            </div>
            <div class="nav-info">
              <span class="nav-title">收益管理</span>
              <span class="nav-desc">收益明细、提现记录</span>
            </div>
            <el-icon class="nav-arrow">
              <ArrowRight />
            </el-icon>
          </div>
          <div
            class="nav-card"
            @click="$router.push('/user/feedback')"
          >
            <div class="nav-icon feedback">
              <el-icon><ChatDotRound /></el-icon>
            </div>
            <div class="nav-info">
              <span class="nav-title">意见反馈</span>
              <span class="nav-desc">提交问题、查看回复</span>
            </div>
            <el-icon class="nav-arrow">
              <ArrowRight />
            </el-icon>
          </div>
        </div>
      </section>

      <section class="stats-section">
        <div class="stat-card">
          <div class="stat-icon novels">
            <el-icon><Notebook /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.totalNovels }}</span>
            <span class="stat-label">作品总数</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon chapters">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.totalChapters }}</span>
            <span class="stat-label">章节总数</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon reads">
            <el-icon><View /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ formatNumber(stats.totalReads) }}</span>
            <span class="stat-label">累计阅读</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon income">
            <el-icon><Coin /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.totalIncome }}</span>
            <span class="stat-label">累计收益</span>
          </div>
        </div>
      </section>

      <section class="content-section">
        <div class="section-header">
          <h2 class="section-title">
            我的作品
          </h2>
          <span class="novel-count">共 {{ novels.length }} 部</span>
        </div>

        <div
          v-if="loading"
          class="loading-state"
        >
          <el-icon class="loading-icon">
            <Loading />
          </el-icon>
          <span>加载中...</span>
        </div>

        <el-empty
          v-else-if="novels.length === 0"
          description="还没有发布任何作品"
        >
          <el-button
            type="primary"
            @click="openNovelDialog()"
          >
            发布第一部作品
          </el-button>
        </el-empty>

        <div
          v-else
          class="novel-list"
        >
          <div
            v-for="novel in novels"
            :key="novel.id"
            class="novel-item"
          >
            <div class="novel-cover">
              <img
                v-if="novel.cover"
                :src="getFullUrl(novel.cover)"
                class="cover-img"
              >
              <img
                v-else
                src="/default-cover.svg"
                class="cover-img"
              >
              <span :class="['status-badge', `status-${novel.status}`]">
                {{ getStatusText(novel.status) }}
              </span>
            </div>
            <div class="novel-info">
              <div class="novel-header">
                <h3 class="novel-title">
                  {{ novel.title }}
                </h3>
                <span class="novel-category">{{ novel.category }}</span>
              </div>
              <p class="novel-intro">
                {{ novel.intro || '暂无简介' }}
              </p>
              <div
                v-if="novel.status === 2 && novel.reviewReason"
                class="novel-reject-reason"
              >
                <el-icon><Warning /></el-icon>
                驳回理由：{{ novel.reviewReason }}
              </div>
              <div class="novel-stats">
                <span><el-icon><View /></el-icon> {{ formatNumber(novel.readCount) }}</span>
                <span>{{ novel.price > 0 ? novel.price + '书币' : '免费' }}</span>
              </div>
            </div>
            <div class="novel-actions">
              <el-button
                type="primary"
                size="small"
                @click="openChapterManager(novel)"
              >
                <el-icon><Setting /></el-icon>
                章节管理
              </el-button>
              <el-button
                size="small"
                @click="editNovel(novel)"
              >
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button
                v-if="novel.status === 1 || novel.status === 3"
                type="success"
                size="small"
                @click="handleShelve(novel)"
              >
                <el-icon><Top /></el-icon>
                申请上架
              </el-button>
              <el-button
                v-if="novel.status === 4"
                type="warning"
                size="small"
                @click="handleUnshelve(novel)"
              >
                <el-icon><Bottom /></el-icon>
                下架
              </el-button>
              <el-button
                type="danger"
                size="small"
                text
                @click="deleteNovel(novel)"
              >
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </section>
    </main>

    <el-dialog
      v-model="showNovelDialog"
      :title="editingNovel ? '编辑小说' : '发布新小说'"
      width="560px"
    >
      <el-form
        ref="novelFormRef"
        :model="novelForm"
        :rules="novelRules"
        label-position="top"
      >
        <el-form-item
          label="封面图片"
          prop="cover"
        >
          <CoverUpload
            v-model="novelForm.cover"
            placeholder="上传封面"
            :required="!editingNovel"
          />
        </el-form-item>
        <el-form-item
          label="小说标题"
          prop="title"
        >
          <el-input
            v-model="novelForm.title"
            placeholder="请输入小说标题"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item
          label="分类"
          prop="category"
        >
          <el-select
            v-model="novelForm.category"
            placeholder="请选择分类"
            style="width: 100%"
          >
            <el-option
              v-for="cat in categories"
              :key="cat"
              :label="cat"
              :value="cat"
            />
          </el-select>
        </el-form-item>
        <el-form-item
          label="简介"
          prop="intro"
        >
          <el-input
            v-model="novelForm.intro"
            type="textarea"
            :rows="4"
            placeholder="请输入小说简介"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item
          v-if="editingNovel"
          label="价格（书币）"
          prop="price"
        >
          <el-input-number
            v-model="novelForm.price"
            :min="0"
            :max="999"
          />
          <span class="price-hint">0 表示免费，转付费后需设置价格 > 0</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showNovelDialog = false">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="submitLoading"
          @click="handleSubmitNovel"
        >
          {{ editingNovel ? '保存修改' : '发布作品' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showChapterDialog"
      title="章节管理"
      width="640px"
    >
      <div class="chapter-manager">
        <div class="chapter-header">
          <div class="header-info">
            <h3>{{ currentNovel?.title }}</h3>
            <span class="chapter-count">共 {{ chapters.length }} 章</span>
          </div>
          <el-button
            type="primary"
            @click="openAddChapter"
          >
            <el-icon><Plus /></el-icon>
            添加章节
          </el-button>
        </div>
        
        <el-empty
          v-if="chapters.length === 0"
          description="还没有添加章节"
        >
          <el-button
            type="primary"
            @click="openAddChapter"
          >
            添加第一章
          </el-button>
        </el-empty>
        
        <div
          v-else
          class="chapter-list"
        >
          <div
            v-for="chapter in chapters"
            :key="chapter.id"
            class="chapter-item"
          >
            <span class="chapter-order">第{{ chapter.chapterOrder }}章</span>
            <span class="chapter-title">{{ chapter.title }}</span>
            <el-tag
              v-if="chapter.status === 0"
              type="warning"
              size="small"
            >
              待审核
            </el-tag>
            <el-tag
              v-else-if="chapter.status === 1"
              type="success"
              size="small"
            >
              已通过
            </el-tag>
            <el-tag
              v-else-if="chapter.status === 2"
              type="danger"
              size="small"
            >
              已拒绝
            </el-tag>
            <span
              v-if="chapter.status === 2 && chapter.reviewReason"
              class="chapter-reject-reason"
            >驳回: {{ chapter.reviewReason }}</span>
            <span class="chapter-words">{{ chapter.content?.length || 0 }}字</span>
            <span
              v-if="chapter.isFree === true"
              class="chapter-price"
            >免费</span>
            <span
              v-else-if="chapter.isVip === true"
              class="chapter-price"
            >VIP专属</span>
            <span
              v-else
              class="chapter-price"
            >{{ chapter.price || 0 }}币</span>
            <div class="chapter-actions">
              <el-button
                text
                type="primary"
                size="small"
                @click="editChapter(chapter)"
              >
                编辑
              </el-button>
              <el-button
                text
                type="danger"
                size="small"
                @click="deleteChapter(chapter)"
              >
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      v-model="showAddChapterDialog"
      :title="editingChapter ? '编辑章节' : '添加章节'"
      width="560px"
    >
      <el-form
        ref="chapterFormRef"
        :model="chapterForm"
        :rules="chapterRules"
        label-position="top"
      >
        <el-form-item
          label="章节标题"
          prop="title"
        >
          <el-input
            v-model="chapterForm.title"
            placeholder="请输入章节标题"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        <el-form-item
          label="章节内容"
          prop="content"
        >
          <el-input
            v-model="chapterForm.content"
            type="textarea"
            :rows="14"
            placeholder="请输入章节内容"
          />
          <div class="ai-writing-btn">
            <el-button
              type="primary"
              size="small"
              @click="openAiCreationPanel"
            >
              <el-icon><MagicStick /></el-icon>
              AI 帮写
            </el-button>
            <el-button
              type="primary"
              size="small"
              @click="openAiWriting"
            >
              <el-icon><Star /></el-icon>
              AI 扩写
            </el-button>
            <el-button
              v-if="showRevertButton"
              type="warning"
              size="small"
              @click="revertChapterContent"
            >
              <el-icon><RefreshLeft /></el-icon>
              撤回到扩写前
            </el-button>
          </div>
        </el-form-item>
        <div class="word-count">
          已输入 {{ chapterForm.content?.length || 0 }} 字
        </div>
        <el-form-item
          label="定价设置"
          class="pricing-setting"
        >
          <el-space wrap>
            <el-form-item label="是否免费">
              <el-switch
                v-model="chapterForm.isFree"
                :active-value="1"
                :inactive-value="0"
                active-text="免费"
                inactive-text="付费"
              />
            </el-form-item>
            <el-form-item label="VIP专属">
              <el-switch
                v-model="chapterForm.isVip"
                :active-value="1"
                :inactive-value="0"
                active-text="是"
                inactive-text="否"
              />
            </el-form-item>
            <el-form-item
              v-if="chapterForm.isFree === 0"
              label="自定义价格"
            >
              <el-input-number
                v-model="chapterForm.price"
                :min="0"
                :max="999"
                placeholder="留空按规则计算"
                style="width: 120px"
              />
              <span class="price-unit">书币/章</span>
            </el-form-item>
          </el-space>
          <div
            v-if="chapterForm.isFree === 0 && !chapterForm.price"
            class="pricing-hint"
          >
            默认价格 = 小说价格 × 10%，最低10币，最高50币
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddChapterDialog = false">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="chapterLoading"
          @click="handleSubmitChapter"
        >
          {{ editingChapter ? '保存修改' : '添加章节' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="aiWritingDialogVisible"
      title="AI写作助手"
      width="600px"
    >
      <el-form
        :model="aiWritingForm"
        label-position="top"
      >
        <el-form-item label="原文本">
          <el-input 
            v-model="aiWritingForm.originalText" 
            type="textarea" 
            :rows="5" 
            placeholder="请输入需要扩写的原文本（至少10个字符）" 
          />
        </el-form-item>
        <el-form-item label="扩写长度">
          <el-slider 
            v-model="aiWritingForm.maxLength" 
            :min="100" 
            :max="2000" 
            :step="100" 
            show-stops 
            :marks="{ 500: '500字', 1000: '1000字', 1500: '1500字', 2000: '2000字' }"
          />
        </el-form-item>
        <el-form-item label="扩写风格">
          <el-select
            v-model="aiWritingForm.style"
            style="width: 100%"
          >
            <el-option
              label="玄幻小说"
              value="玄幻"
            />
            <el-option
              label="都市小说"
              value="都市"
            />
            <el-option
              label="穿越小说"
              value="穿越"
            />
            <el-option
              label="科幻小说"
              value="科幻"
            />
            <el-option
              label="仙侠小说"
              value="仙侠"
            />
            <el-option
              label="言情小说"
              value="言情"
            />
            <el-option
              label="悬疑小说"
              value="悬疑"
            />
            <el-option
              label="历史小说"
              value="历史"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="aiWritingDialogVisible = false">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="aiWritingLoading"
          @click="handleAiExpand"
        >
          <el-icon><Star /></el-icon>
          智能扩写
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showAiResultDialog"
      title="扩写结果预览"
      width="600px"
    >
      <el-alert 
        v-if="aiWritingResult" 
        type="success" 
        title="扩写成功" 
        description="请预览扩写结果，确认后可应用到章节内容中"
      />
      <el-form
        label-position="top"
        style="margin-top: 16px"
      >
        <el-form-item label="扩写内容">
          <el-input 
            v-model="aiWritingResult" 
            type="textarea" 
            :rows="10" 
            readonly 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="closeAiResultDialog">
          关闭
        </el-button>
        <el-button
          type="primary"
          @click="applyAiResult"
        >
          应用到章节
        </el-button>
      </template>
    </el-dialog>

    <!-- AI 创作面板对话框 -->
    <el-dialog
      v-model="aiCreationPanelVisible"
      title="AI 创作助手"
      width="900px"
      destroy-on-close
    >
      <AiCreationPanel
        @apply-expand="handleApplyExpand"
        @apply-polish="handleApplyPolish"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { HomeFilled, User, SwitchButton, Plus, Notebook, Document, View, Coin, Setting, Delete, Edit, Loading, Star, RefreshLeft, Top, Bottom, MagicStick, ArrowRight, DataLine, ChatDotRound, Bell, Warning } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { API } from '@/utils/request'
import { useUserStore } from '@/stores/user'
import AppLogo from '@/components/AppLogo.vue'
import CoverUpload from '@/components/CoverUpload.vue'
import AiCreationPanel from '@/components/AiCreationPanel.vue'

const router = useRouter()
const userStore = useUserStore()

const novels = ref([])
const chapters = ref([])
const loading = ref(false)
const showNovelDialog = ref(false)
const showChapterDialog = ref(false)
const showAddChapterDialog = ref(false)
const submitLoading = ref(false)
const chapterLoading = ref(false)
const editingNovel = ref(null)
const editingChapter = ref(null)
const currentNovel = ref(null)
const novelFormRef = ref(null)
const chapterFormRef = ref(null)

const stats = reactive({ totalNovels: 0, totalChapters: 0, totalReads: 0, totalIncome: 0 })
const unreadNotificationCount = ref(0)

const loadUnreadCount = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.notification.unreadCount.path
    })
    unreadNotificationCount.value = res.data || 0
  } catch (error) {
    console.error('加载未读通知数失败', error)
  }
}

const goToNotifications = () => {
  router.push('/notifications')
}
const categories = ['玄幻', '都市', '穿越', '科幻', '仙侠', '历史', '言情', '悬疑']
const novelForm = reactive({ title: '', cover: '', category: '', price: 0, intro: '' })
const chapterForm = reactive({ title: '', content: '', price: null, isFree: 0, isVip: 0 })
const aiWritingDialogVisible = ref(false)
const aiWritingForm = reactive({ 
  originalText: '', 
  maxLength: 500, 
  style: '玄幻'
})
const aiWritingResult = ref('')
const aiWritingLoading = ref(false)
const showAiResultDialog = ref(false)
const previousChapterContent = ref('')
const showRevertButton = ref(false)

// AI 创作面板相关
const aiCreationPanelVisible = ref(false)

const novelRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  cover: [{ required: true, message: '请上传封面图片', trigger: 'change' }],
  intro: [{ required: true, message: '请输入简介', trigger: 'blur' }]
}

const chapterRules = {
  title: [{ required: true, message: '请输入章节标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入章节内容', trigger: 'blur' }]
}

const loadNovels = async () => {
  loading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.author.novels.path
    })
    novels.value = res.data.records || res.data
    stats.totalNovels = novels.value.length
    stats.totalReads = novels.value.reduce((sum, n) => sum + (n.readCount || 0), 0)
    await loadStats()
  } catch (error) {
    console.error('加载作品失败', error)
  } finally {
    loading.value = false
  }
}

const loadStats = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.author.stats.path
    })
    if (res.data) {
      stats.totalReads = res.data.totalReadCount || 0
      stats.totalIncome = res.data.totalRevenue ? res.data.totalRevenue.toFixed(2) : '0.00'
      stats.totalChapters = res.data.totalChapters || 0
    }
  } catch (error) {
    console.error('加载统计数据失败', error)
    ElMessage.error('加载统计数据失败')
  }
}

const openNovelDialog = (novel = null) => {
  editingNovel.value = novel
  if (novel) {
    novelForm.title = novel.title
    novelForm.cover = novel.cover || ''
    novelForm.category = novel.category
    novelForm.price = novel.price
    novelForm.intro = novel.intro
  } else {
    novelForm.title = ''
    novelForm.cover = ''
    novelForm.category = ''
    novelForm.price = 0
    novelForm.intro = ''
  }
  showNovelDialog.value = true
}

const editNovel = (novel) => openNovelDialog(novel)

const handleSubmitNovel = async () => {
  if (!novelFormRef.value) return
  try {
    await novelFormRef.value.validate()
    submitLoading.value = true
    if (editingNovel.value) {
      await request({
        method: 'PUT',
        url: API.author.updateNovel(editingNovel.value.id).path,
        data: novelForm
      })
      ElMessage.success('更新成功')
    } else {
      await request({
        method: 'POST',
        url: API.author.createNovel.path,
        data: novelForm
      })
      ElMessage.success('发布成功，等待审核')
    }
    showNovelDialog.value = false
    loadNovels()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  } finally {
    submitLoading.value = false
  }
}

const deleteNovel = async (novel) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除《${novel.title}》吗？\n\n此操作将同时删除该小说的所有章节、评论和阅读记录，且不可恢复！`,
      '⚠️ 危险操作',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        dangerouslyUseHTMLString: false
      }
    )
    
    await request({
      method: 'DELETE',
      url: API.author.deleteNovel(novel.id).path
    })
    ElMessage.success('删除成功')
    loadNovels()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '删除失败')
  }
}

const handleShelve = async (novel) => {
  try {
    await ElMessageBox.confirm('确定提交上架申请吗？申请将提交给管理员终审', '确认操作', { type: 'warning' })
    await request({
      method: 'PUT',
      url: API.author.shelveNovel(novel.id).path
    })
    ElMessage.success('上架申请已提交，请等待管理员审核')
    loadNovels()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '上架失败')
  }
}

const handleUnshelve = async (novel) => {
  try {
    await ElMessageBox.confirm('确定下架该小说吗？', '确认操作', { type: 'warning' })
    await request({
      method: 'PUT',
      url: API.author.unshelveNovel(novel.id).path
    })
    ElMessage.success('下架成功')
    loadNovels()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '下架失败')
  }
}

const openChapterManager = async (novel) => {
  currentNovel.value = novel
  try {
    const res = await request({
      method: 'GET',
      url: API.author.chapters(novel.id).path
    })
    chapters.value = res.data
    stats.totalChapters = chapters.value.length
  } catch (error) {
    console.error('加载章节失败', error)
    ElMessage.error('加载章节失败')
  }
  showChapterDialog.value = true
}

const openAddChapter = () => {
  editingChapter.value = null
  chapterForm.title = ''
  chapterForm.content = ''
  chapterForm.price = null
  chapterForm.isFree = 0
  chapterForm.isVip = 0
  showAddChapterDialog.value = true
}

const editChapter = (chapter) => {
  editingChapter.value = chapter
  chapterForm.title = chapter.title
  chapterForm.content = chapter.content
  chapterForm.price = chapter.price || null
  chapterForm.isFree = chapter.isFree ? 1 : 0
  chapterForm.isVip = chapter.isVip ? 1 : 0
  showAddChapterDialog.value = true
}

const handleSubmitChapter = async () => {
  if (!chapterFormRef.value) return
  try {
    await chapterFormRef.value.validate()
    chapterLoading.value = true
    if (editingChapter.value) {
      await request({
        method: 'PUT',
        url: API.author.updateChapter(editingChapter.value.id).path,
        data: chapterForm
      })
      ElMessage.success('章节更新成功')
    } else {
      await request({
        method: 'POST',
        url: API.author.createChapter(currentNovel.value.id).path,
        data: { ...chapterForm, novelId: currentNovel.value.id }
      })
      ElMessage.success('章节添加成功')
    }
    showAddChapterDialog.value = false
    const res = await request({
      method: 'GET',
      url: API.author.chapters(currentNovel.value.id).path
    })
    chapters.value = res.data
  } catch (error) {
    if (error !== 'cancel') {
      console.error('章节操作失败', error)
      ElMessage.error(error.message || '操作失败')
    }
  } finally {
    chapterLoading.value = false
  }
}

const deleteChapter = async (chapter) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除"第${chapter.chapterOrder}章 ${chapter.title}"吗？\n\n删除后该章节内容将无法恢复！`,
      '确认删除',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await request({
      method: 'DELETE',
      url: API.author.deleteChapter(chapter.id).path
    })
    ElMessage.success('章节删除成功')
    chapters.value = chapters.value.filter(c => c.id !== chapter.id)
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '删除失败')
  }
}

const openAiWriting = () => {
  previousChapterContent.value = chapterForm.content
  showRevertButton.value = false
  aiWritingForm.originalText = chapterForm.content
  aiWritingResult.value = ''
  aiWritingDialogVisible.value = true
}

const openAiCreationPanel = () => {
  aiCreationPanelVisible.value = true
}

const handleApplyExpand = (content) => {
  if (content) {
    chapterForm.content = content
    showRevertButton.value = true
    ElMessage.success('已应用 AI 扩写内容')
  }
}

const handleApplyPolish = (content) => {
  if (content) {
    chapterForm.content = content
    ElMessage.success('已应用 AI 润色内容')
  }
}

const handleAiExpand = async () => {
  if (!aiWritingForm.originalText || aiWritingForm.originalText.trim().length < 10) {
    ElMessage.warning('请输入至少10个字符的文本进行扩写')
    return
  }
  
  aiWritingLoading.value = true
  try {
    const res = await request({
      method: 'POST',
      url: API.ai.expand.path,
      data: {
        originalText: aiWritingForm.originalText,
        maxLength: aiWritingForm.maxLength,
        style: aiWritingForm.style
      }
    })
    
    if (res.data) {
      aiWritingResult.value = res.data
      showAiResultDialog.value = true
      ElMessage.success('扩写成功')
    }
  } catch (error) {
    ElMessage.error(error.message || 'AI扩写失败')
  } finally {
    aiWritingLoading.value = false
  }
}

const applyAiResult = () => {
  if (aiWritingResult.value) {
    chapterForm.content = aiWritingResult.value
    showAiResultDialog.value = false
    aiWritingResult.value = ''
    showRevertButton.value = true
    ElMessage.success('已应用扩写内容')
  }
}

const closeAiResultDialog = () => {
  showAiResultDialog.value = false
  aiWritingResult.value = ''
}

const revertChapterContent = () => {
  chapterForm.content = previousChapterContent.value
  showRevertButton.value = false
  ElMessage.success('已撤回到扩写前的版本')
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出')
  router.push('/login')
}

const goToAdmin = () => {
  console.log('点击管理后台按钮', { isAdmin: userStore.isAdmin, user: userStore.user })
  if (!userStore.isAdmin) {
    ElMessage.warning('您没有管理员权限')
    return
  }
  router.push('/admin/dashboard')
}

const getStatusText = (status) => {
  const texts = { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已下架', 4: '已上架' }
  return texts[status] || '未知'
}

const getFullUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  if (path.startsWith('/default-cover')) return path
  if (path.startsWith('/upload')) return `/api${path}`
  return `/api/upload/${path}`
}

const formatNumber = (num) => {
  if (!num) return '0'
  if (num >= 10000) return (num / 10000).toFixed(1) + '万'
  return num.toString()
}

onMounted(() => {
  if (!userStore.isAuthor && !userStore.isAdmin) {
    router.push('/user')
    return
  }
  loadNovels()
  loadUnreadCount()
})
</script>

<style scoped>
.author-center-container {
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
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 20px;
  height: 52px;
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
  font-size: 24px;
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: var(--primary-color);
}

.page-tag {
  font-size: 11px;
  color: var(--text-tertiary);
  background: var(--bg-primary);
  padding: 2px 8px;
  border-radius: 4px;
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

.logout-btn {
  color: var(--text-tertiary);
}

.main-content {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.nav-section {
  margin-bottom: 16px;
}

.nav-section .section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 12px;
}

.nav-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.nav-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.nav-card:hover {
  border-color: var(--primary-color);
  box-shadow: 0 2px 8px rgba(255, 77, 79, 0.1);
}

.nav-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.nav-icon.novels {
  background: rgba(255, 77, 79, 0.1);
  color: var(--primary-color);
}

.nav-icon.stats {
  background: rgba(24, 144, 255, 0.1);
  color: var(--info-color);
}

.nav-icon.income {
  background: rgba(250, 173, 20, 0.1);
  color: var(--warning-color);
}

.nav-icon.feedback {
  background: rgba(82, 196, 26, 0.1);
  color: var(--success-color);
}

.nav-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.nav-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.nav-desc {
  font-size: 12px;
  color: var(--text-tertiary);
}

.nav-arrow {
  font-size: 16px;
  color: var(--text-tertiary);
}

.welcome-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #FF4D4F 0%, #FF7A45 100%);
  border-radius: 8px;
  color: white;
}

.welcome-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 4px;
}

.welcome-desc {
  font-size: 13px;
  opacity: 0.9;
  margin: 0;
}

.create-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
  font-size: 13px;
}

.create-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.stats-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
  margin-bottom: 16px;
}

.stat-card {
  background: var(--bg-secondary);
  border-radius: 8px;
  padding: 14px;
  display: flex;
  align-items: center;
  gap: 10px;
  border: 1px solid var(--border-color);
}

.stat-icon {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.stat-icon.novels {
  background: rgba(255, 77, 79, 0.1);
  color: var(--primary-color);
}

.stat-icon.chapters {
  background: rgba(24, 144, 255, 0.1);
  color: var(--info-color);
}

.stat-icon.reads {
  background: rgba(82, 196, 26, 0.1);
  color: var(--success-color);
}

.stat-icon.income {
  background: rgba(250, 173, 20, 0.1);
  color: var(--warning-color);
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.stat-label {
  font-size: 11px;
  color: var(--text-tertiary);
}

.content-section {
  background: var(--bg-secondary);
  border-radius: 8px;
  padding: 16px;
  border: 1px solid var(--border-color);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--border-color);
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.novel-count {
  font-size: 12px;
  color: var(--text-tertiary);
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px;
  color: var(--text-tertiary);
  gap: 10px;
}

.loading-icon {
  font-size: 28px;
  animation: rotate 1s linear infinite;
  color: var(--primary-color);
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.novel-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.novel-item {
  display: flex;
  gap: 14px;
  padding: 14px;
  background: var(--bg-primary);
  border-radius: 6px;
  border: 1px solid transparent;
  transition: all 0.2s;
}

.novel-item:hover {
  border-color: var(--primary-color);
}

.novel-cover {
  position: relative;
  width: 64px;
  height: 88px;
  border-radius: 4px;
  background: linear-gradient(135deg, #FFE8EA, #FFF1F2);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.cover-text {
  font-size: 24px;
  font-weight: 700;
  color: var(--primary-color);
  opacity: 0.4;
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 4px;
}

.status-badge {
  position: absolute;
  top: 3px;
  right: 3px;
  font-size: 9px;
  padding: 1px 5px;
  border-radius: 2px;
  color: white;
}

.status-badge.status-0 { background: var(--text-tertiary); }
.status-badge.status-1 { background: var(--warning-color); }
.status-badge.status-2 { background: var(--success-color); }
.status-badge.status-3 { background: var(--danger-color); }
.status-badge.status-4 { background: var(--primary-color); }

.novel-info {
  flex: 1;
  min-width: 0;
}

.novel-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.novel-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.novel-category {
  font-size: 10px;
  color: var(--primary-color);
  background: var(--primary-50);
  padding: 1px 5px;
  border-radius: 2px;
}

.novel-intro {
  font-size: 12px;
  color: var(--text-tertiary);
  margin: 0 0 6px;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.novel-stats {
  display: flex;
  gap: 14px;
  font-size: 11px;
  color: var(--text-tertiary);
}

.novel-stats span {
  display: flex;
  align-items: center;
  gap: 3px;
}

.novel-actions {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
}

.price-hint {
  font-size: 11px;
  color: var(--text-tertiary);
  margin-left: 10px;
}

.chapter-manager {
  min-height: 280px;
}

.chapter-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--border-color);
}

.chapter-header h3 {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.chapter-count {
  font-size: 11px;
  color: var(--text-tertiary);
  margin-left: 8px;
}

.chapter-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  max-height: 360px;
  overflow-y: auto;
}

.chapter-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  background: var(--bg-primary);
  border-radius: 6px;
  border: 1px solid var(--border-color);
}

.chapter-order {
  font-size: 12px;
  color: var(--text-tertiary);
  margin-right: 8px;
  white-space: nowrap;
}

.chapter-title {
  flex: 1;
  font-size: 13px;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chapter-words {
  font-size: 11px;
  color: var(--text-tertiary);
  margin-right: 10px;
}

.chapter-actions {
  display: flex;
  gap: 4px;
}

.word-count {
  font-size: 11px;
  color: var(--text-tertiary);
  text-align: right;
  margin-top: 6px;
}

.ai-writing-btn {
  margin-top: 8px;
  display: flex;
  justify-content: flex-start;
}

@media (max-width: 768px) {
  .stats-section {
    grid-template-columns: repeat(2, 1fr);
  }

  .novel-item {
    flex-direction: column;
  }

  .novel-cover {
    width: 80px;
    height: 110px;
    margin: 0 auto;
  }

  .novel-actions {
    width: 100%;
    justify-content: flex-end;
    margin-top: 10px;
  }
}

@media (max-width: 767px) {
  .header-inner {
    padding: 0 12px;
    height: 48px;
  }
  
  .logo-text {
    display: none;
  }
  
  .page-tag {
    display: none;
  }
  
  .nav-btn span {
    display: none;
  }
  
  .main-content {
    padding: 12px;
  }
  
  .welcome-section {
    flex-direction: column;
    text-align: center;
    gap: 12px;
    padding: 16px;
  }
  
  .welcome-title {
    font-size: 16px;
  }
  
  .welcome-desc {
    font-size: 12px;
  }
  
  .stats-section {
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;
  }
  
  .stat-card {
    padding: 10px;
    flex-direction: column;
    text-align: center;
    gap: 6px;
  }
  
  .stat-icon {
    width: 32px;
    height: 32px;
    font-size: 16px;
  }
  
  .stat-value {
    font-size: 16px;
  }
  
  .content-section {
    padding: 12px;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .novel-item {
    padding: 12px;
  }
  
  .novel-cover {
    width: 60px;
    height: 80px;
  }
  
  .novel-info {
    gap: 4px;
  }
  
  .novel-title {
    font-size: 14px;
  }
  
  .novel-intro {
    display: none;
  }
  
  .novel-meta {
    flex-wrap: wrap;
    gap: 6px;
  }
  
  .novel-actions {
    flex-wrap: wrap;
    gap: 6px;
  }
  
  .novel-actions .el-button {
    font-size: 12px;
    padding: 4px 10px;
  }
  
  .chapter-item {
    padding: 8px 10px;
    flex-wrap: wrap;
    gap: 6px;
  }
  
  .chapter-words {
    display: none;
  }
  
  .chapter-actions {
    width: 100%;
    justify-content: flex-end;
    margin-top: 4px;
  }
}

@media (max-width: 480px) {
  .stats-section {
    grid-template-columns: 1fr 1fr;
  }
  
  .novel-item {
    padding: 10px;
  }
  
  .novel-cover {
    width: 50px;
    height: 68px;
  }
  
  .novel-actions .el-button {
    font-size: 11px;
    padding: 3px 8px;
  }
}
</style>

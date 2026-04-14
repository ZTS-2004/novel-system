<template>
  <div class="news-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Bell /></el-icon>
        公告/资讯管理
      </h2>
      <p class="page-desc">
        管理系统公告和资讯内容，支持发布、编辑、上下线和轮播设置
      </p>
    </div>

    <!-- 统计卡片 -->
    <el-row
      :gutter="20"
      class="stats-row"
    >
      <el-col
        :xs="24"
        :sm="12"
        :md="6"
      >
        <el-card
          shadow="hover"
          class="stat-card"
        >
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">
                {{ stats.totalNews || 0 }}
              </div>
              <div class="stat-label">
                总资讯数
              </div>
            </div>
            <div class="stat-icon total">
              <el-icon><Document /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col
        :xs="24"
        :sm="12"
        :md="6"
      >
        <el-card
          shadow="hover"
          class="stat-card"
        >
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">
                {{ stats.onlineCount || 0 }}
              </div>
              <div class="stat-label">
                已上线
              </div>
            </div>
            <div class="stat-icon online">
              <el-icon><CircleCheck /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col
        :xs="24"
        :sm="12"
        :md="6"
      >
        <el-card
          shadow="hover"
          class="stat-card"
        >
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">
                {{ stats.carouselCount || 0 }}
              </div>
              <div class="stat-label">
                轮播资讯
              </div>
            </div>
            <div class="stat-icon carousel">
              <el-icon><PictureRounded /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col
        :xs="24"
        :sm="12"
        :md="6"
      >
        <el-card
          shadow="hover"
          class="stat-card"
        >
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">
                {{ stats.todayNew || 0 }}
              </div>
              <div class="stat-label">
                今日新增
              </div>
            </div>
            <div class="stat-icon today">
              <el-icon><Calendar /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索和筛选区域 -->
    <el-card
      shadow="never"
      class="filter-card"
    >
      <div class="filter-container">
        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchQuery"
            placeholder="搜索资讯标题"
            clearable
            prefix-icon="Search"
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          />
        </div>

        <!-- 状态筛选 -->
        <div class="filter-item">
          <el-select
            v-model="filters.status"
            placeholder="状态筛选"
            clearable
            @change="handleFilterChange"
          >
            <el-option
              label="全部状态"
              value=""
            />
            <el-option
              label="已上线"
              value="1"
            />
            <el-option
              label="已下线"
              value="0"
            />
          </el-select>
        </div>

        <!-- 轮播筛选 -->
        <div class="filter-item">
          <el-select
            v-model="filters.isCarousel"
            placeholder="轮播筛选"
            clearable
            @change="handleFilterChange"
          >
            <el-option
              label="全部"
              value=""
            />
            <el-option
              label="是轮播"
              value="1"
            />
            <el-option
              label="非轮播"
              value="0"
            />
          </el-select>
        </div>

        <!-- 分类筛选 -->
        <div class="filter-item">
          <el-select
            v-model="filters.category"
            placeholder="分类筛选"
            clearable
            @change="handleFilterChange"
          >
            <el-option
              label="全部分类"
              value=""
            />
            <el-option
              v-for="cat in categoryOptions"
              :key="cat.value"
              :label="cat.label"
              :value="cat.value"
            />
          </el-select>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button
            type="primary"
            icon="Search"
            @click="handleSearch"
          >
            搜索
          </el-button>
          <el-button
            icon="Refresh"
            @click="resetFilters"
          >
            重置
          </el-button>
          <el-button
            type="success"
            icon="Plus"
            @click="showCreateDialog"
          >
            新建资讯
          </el-button>
          <el-dropdown
            :disabled="selectedIds.length === 0"
            trigger="click"
            @command="handleBatchCommand"
          >
            <el-button
              type="warning"
              :disabled="selectedIds.length === 0"
            >
              批量操作 ({{ selectedIds.length }})
              <el-icon class="el-icon--right">
                <ArrowDown />
              </el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="batchOnline">
                  批量上线
                </el-dropdown-item>
                <el-dropdown-item command="batchOffline">
                  批量下线
                </el-dropdown-item>
                <el-dropdown-item command="batchSetCarousel">
                  设为轮播
                </el-dropdown-item>
                <el-dropdown-item command="batchUnsetCarousel">
                  取消轮播
                </el-dropdown-item>
                <el-dropdown-item
                  command="batchDelete"
                  divided
                >
                  批量删除
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-card>

    <!-- 资讯列表表格 -->
    <el-card
      shadow="never"
      class="table-card"
    >
      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="newsList"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <!-- 多选列 -->
        <el-table-column
          type="selection"
          width="50"
          align="center"
        />

        <!-- ID列 -->
        <el-table-column
          prop="id"
          label="ID"
          width="80"
          align="center"
        />

        <!-- 标题列 -->
        <el-table-column
          prop="title"
          label="标题"
          min-width="200"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <el-text
              type="primary"
              style="cursor: pointer"
              @click="showDetailDialog(row)"
            >
              {{ row.title }}
            </el-text>
          </template>
        </el-table-column>

        <!-- 分类列 -->
        <el-table-column
          prop="category"
          label="分类"
          width="120"
          align="center"
        >
          <template #default="{ row }">
            <el-tag
              :type="getCategoryTagType(row.category)"
              size="small"
            >
              {{ getCategoryLabel(row.category) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 封面图列 -->
        <el-table-column
          label="封面图"
          width="100"
          align="center"
        >
          <template #default="{ row }">
            <el-image
              v-if="row.coverImage"
              :src="getCoverImageUrl(row.coverImage)"
              :preview-src-list="[getCoverImageUrl(row.coverImage)]"
              style="width: 60px; height: 40px; border-radius: 4px"
              fit="cover"
              preview-teleported
            />
            <span
              v-else
              class="no-image"
            >无封面</span>
          </template>
        </el-table-column>

        <!-- 状态列 -->
        <el-table-column
          prop="status"
          label="状态"
          width="100"
          align="center"
        >
          <template #default="{ row }">
            <el-tag
              :type="row.status === 1 ? 'success' : 'info'"
              effect="dark"
            >
              {{ row.status === 1 ? '已上线' : '已下线' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 是否轮播列 -->
        <el-table-column
          prop="isCarousel"
          label="轮播"
          width="80"
          align="center"
        >
          <template #default="{ row }">
            <el-switch
              :model-value="row.isCarousel === 1"
              active-color="#13ce66"
              inactive-color="#ff4949"
              @change="(val) => toggleCarousel(row, val)"
            />
          </template>
        </el-table-column>

        <!-- 发布时间列 -->
        <el-table-column
          prop="createdAt"
          label="发布时间"
          width="170"
          align="center"
        >
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>

        <!-- 操作列 -->
        <el-table-column
          label="操作"
          width="280"
          align="center"
          fixed="right"
        >
          <template #default="{ row }">
            <div class="action-group">
              <el-tooltip
                content="查看详情"
                placement="top"
              >
                <el-button
                  type="primary"
                  link
                  size="small"
                  icon="View"
                  @click="showDetailDialog(row)"
                />
              </el-tooltip>
              <el-tooltip
                content="编辑"
                placement="top"
              >
                <el-button
                  type="primary"
                  link
                  size="small"
                  icon="Edit"
                  @click="showEditDialog(row)"
                />
              </el-tooltip>
              <el-tooltip
                :content="row.status === 1 ? '下线' : '上线'"
                placement="top"
              >
                <el-button
                  :type="row.status === 1 ? 'warning' : 'success'"
                  link
                  size="small"
                  :icon="row.status === 1 ? 'VideoPause': 'VideoPlay'"
                  @click="toggleStatus(row)"
                />
              </el-tooltip>
              <el-tooltip
                content="删除"
                placement="top"
              >
                <el-button
                  type="danger"
                  link
                  size="small"
                  icon="Delete"
                  @click="handleDelete(row)"
                />
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[15, 30, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 创建/编辑资讯弹窗 -->
    <el-dialog
      v-model="formVisible"
      :title="isEditing ? '编辑资讯' : '创建资讯'"
      width="800px"
      destroy-on-close
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        label-position="right"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item
              label="标题"
              prop="title"
            >
              <el-input
                v-model="formData.title"
                placeholder="请输入资讯标题"
                maxlength="100"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item
              label="分类"
              prop="category"
            >
              <el-select
                v-model="formData.category"
                placeholder="请选择分类"
                style="width: 100%"
              >
                <el-option
                  v-for="cat in categoryOptions"
                  :key="cat.value"
                  :label="cat.label"
                  :value="cat.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否轮播">
              <el-switch
                v-model="formData.isCarousel"
                active-text="是"
                inactive-text="否"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item
              label="摘要"
              prop="summary"
            >
              <el-input
                v-model="formData.summary"
                type="textarea"
                :rows="3"
                placeholder="请输入摘要信息（200字以内）"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="封面图">
              <div class="cover-upload-area">
                <el-upload
                  class="cover-uploader"
                  action="/api/admin/upload"
                  :show-file-list="false"
                  :on-success="handleCoverSuccess"
                  :on-error="handleCoverError"
                  :before-upload="beforeCoverUpload"
                  :headers="{ Authorization: userStore.token }"
                  accept="image/*"
                >
                  <img
                    v-if="formData.coverImage"
                    :src="getCoverImageUrl(formData.coverImage)"
                    class="cover-preview"
                  >
                  <el-icon
                    v-else
                    class="cover-uploader-icon"
                  >
                    <Plus />
                  </el-icon>
                </el-upload>
                <div class="upload-tip">
                  <p>建议尺寸：750 x 400 像素</p>
                  <p>支持 JPG、PNG 格式，大小不超过 2MB</p>
                </div>
              </div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item
              label="内容"
              prop="content"
            >
              <el-input
                v-model="formData.content"
                type="textarea"
                :rows="10"
                placeholder="请输入资讯内容（支持HTML标签）"
                maxlength="10000"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row
          v-if="formData.content"
          :gutter="20"
        >
          <el-col :span="24">
            <el-form-item label="内容预览">
              <div class="content-preview">
                <div v-html="formData.content" />
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <el-button @click="formVisible = false">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="submitLoading"
          @click="submitForm"
        >
          {{ isEditing ? '保存修改' : '创建资讯' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 资讯详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="资讯详情"
      width="700px"
      destroy-on-close
    >
      <div
        v-if="currentNews"
        class="news-detail"
      >
        <div class="detail-header">
          <h3>{{ currentNews.title }}</h3>
          <div class="detail-meta">
            <el-tag
              :type="getCategoryTagType(currentNews.category)"
              size="small"
            >
              {{ getCategoryLabel(currentNews.category) }}
            </el-tag>
            <el-tag
              :type="currentNews.status === 1 ? 'success' : 'info'"
              effect="dark"
              size="small"
            >
              {{ currentNews.status === 1 ? '已上线' : '已下线' }}
            </el-tag>
            <el-tag
              v-if="currentNews.isCarousel === 1"
              type="warning"
              effect="dark"
              size="small"
            >
              轮播
            </el-tag>
          </div>
        </div>

        <el-divider />

        <div
          v-if="currentNews.coverImage"
          class="detail-cover"
        >
          <el-image
            :src="getCoverImageUrl(currentNews.coverImage)"
            fit="contain"
            style="max-width: 100%; max-height: 300px; border-radius: 8px"
            preview-teleported
          />
        </div>

        <div
          v-if="currentNews.summary"
          class="detail-summary"
        >
          <h4>摘要</h4>
          <p>{{ currentNews.summary }}</p>
        </div>

        <div class="detail-content">
          <h4>正文内容</h4>
          <div
            class="content-body"
            v-html="currentNews.content"
          />
        </div>

        <el-divider />

        <el-descriptions
          :column="2"
          border
          size="small"
        >
          <el-descriptions-item label="发布时间">
            {{ formatDateTime(currentNews.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="更新时间">
            {{ formatDateTime(currentNews.updatedAt) || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="浏览次数">
            {{ currentNews.viewCount || 0 }} 次
          </el-descriptions-item>
          <el-descriptions-item label="ID">
            {{ currentNews.id }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">
          关闭
        </el-button>
        <el-button
          type="primary"
          @click="showEditDialog(currentNews); detailVisible = false"
        >
          编辑资讯
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Bell,
  Document,
  CircleCheck,
  PictureRounded,
  Calendar,
  Search,
  Plus,
  ArrowDown,
  View,
  Edit,
  Delete,
  VideoPlay,
  VideoPause,
  Refresh
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// ==================== 响应式数据 ====================
const loading = ref(false)
const submitLoading = ref(false)
const newsList = ref([])
const tableRef = ref(null)
const selectedIds = ref([])

// 搜索和筛选
const searchQuery = ref('')
const filters = reactive({
  status: '',
  isCarousel: '',
  category: ''
})

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 15,
  total: 0
})

// 统计数据
const stats = reactive({
  totalNews: 0,
  onlineCount: 0,
  carouselCount: 0,
  todayNew: 0
})

// 表单相关
const formVisible = ref(false)
const detailVisible = ref(false)
const formRef = ref(null)
const isEditing = ref(false)
const currentNews = ref(null)

// 表单数据
const formData = reactive({
  id: null,
  title: '',
  summary: '',
  content: '',
  category: '',
  coverImage: '',
  isCarousel: false,
  status: 1
})

// 表单校验规则
const formRules = {
  title: [
    { required: true, message: '请输入资讯标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  summary: [
    { required: true, message: '请输入摘要', trigger: 'blur' },
    { max: 200, message: '摘要不能超过200个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' }
  ]
}

// ==================== 配置选项 ====================
// 分类选项
const categoryOptions = [
  { value: 'ANNOUNCEMENT', label: '系统公告', tagType: 'danger' },
  { value: 'NEWS', label: '新闻资讯', tagType: '' },
  { value: 'ACTIVITY', label: '活动通知', tagType: 'warning' },
  { value: 'MAINTENANCE', label: '维护通知', tagType: 'info' },
  { value: 'OTHER', label: '其他', tagType: '' }
]

// ==================== 工具函数 ====================
/**
 * 获取分类标签类型
 */
const getCategoryTagType = (category) => {
  const catOption = categoryOptions.find(item => item.value === category)
  return catOption ? catOption.tagType : 'info'
}

/**
 * 获取分类标签文本
 */
const getCategoryLabel = (category) => {
  const catOption = categoryOptions.find(item => item.value === category)
  return catOption ? catOption.label : category || '未分类'
}

/**
 * 获取封面图片URL
 */
const getCoverImageUrl = (imagePath) => {
  if (!imagePath) return ''
  if (imagePath.startsWith('http')) return imagePath
  return `/upload${imagePath.startsWith('/') ? '' : '/'}${imagePath}`
}

/**
 * 格式化日期时间
 */
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// ==================== 数据加载 ====================

/**
 * 加载资讯列表
 */
const loadNewsList = async () => {
  loading.value = true
  try {
    // 构建查询参数
    const params = {
      page: pagination.currentPage,
      size: pagination.pageSize,
      keyword: searchQuery.value.trim(),
      status: filters.status !== '' ? parseInt(filters.status) : undefined,
      isCarousel: filters.isCarousel !== '' ? parseInt(filters.isCarousel) : undefined,
      category: filters.category || undefined
    }

    // 移除空值参数
    Object.keys(params).forEach(key => {
      if (params[key] === undefined || params[key] === '') {
        delete params[key]
      }
    })

    const res = await request.get('/admin/news', { params })

    if (res.code === 200 && res.data) {
      // 处理分页响应数据
      newsList.value = res.data.records || res.data.list || res.data.content || []
      pagination.total = res.data.total || 0

      // 更新统计数据
      if (res.data.stats) {
        Object.assign(stats, res.data.stats)
      }
    }
  } catch (error) {
    console.error('加载资讯列表失败:', error)
    ElMessage.error('加载资讯列表失败')
  } finally {
    loading.value = false
  }
}

/**
 * 加载统计数据
 */
const loadStats = async () => {
  try {
    const res = await request.get('/admin/stats', {
      params: { type: 'news' }
    })
    if (res.code === 200 && res.data) {
      stats.totalNews = res.data.totalNews || 0
      stats.onlineCount = res.data.onlineCount || 0
      stats.carouselCount = res.data.carouselCount || 0
      stats.todayNew = res.data.todayNewNews || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// ==================== 事件处理 ====================

/**
 * 搜索操作
 */
const handleSearch = () => {
  pagination.currentPage = 1
  loadNewsList()
}

/**
 * 筛选条件变化
 */
const handleFilterChange = () => {
  pagination.currentPage = 1
  loadNewsList()
}

/**
 * 重置筛选条件
 */
const resetFilters = () => {
  searchQuery.value = ''
  filters.status = ''
  filters.isCarousel = ''
  filters.category = ''
  pagination.currentPage = 1
  loadNewsList()
}

/**
 * 多选变化
 */
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

/**
 * 分页大小变化
 */
const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.currentPage = 1
  loadNewsList()
}

/**
 * 当前页变化
 */
const handleCurrentChange = (page) => {
  pagination.currentPage = page
  loadNewsList()
}

// ==================== 资讯操作 ====================

/**
 * 显示创建对话框
 */
const showCreateDialog = () => {
  isEditing.value = false
  resetForm()
  formVisible.value = true
}

/**
 * 显示编辑对话框
 */
const showEditDialog = (news) => {
  isEditing.value = true
  Object.assign(formData, {
    id: news.id,
    title: news.title,
    summary: news.summary || '',
    content: news.content || '',
    category: news.category,
    coverImage: news.coverImage || '',
    isCarousel: news.isCarousel === 1,
    status: news.status
  })
  formVisible.value = true
}

/**
 * 显示详情对话框
 */
const showDetailDialog = (news) => {
  currentNews.value = news
  detailVisible.value = true
}

/**
 * 重置表单
 */
const resetForm = () => {
  formData.id = null
  formData.title = ''
  formData.summary = ''
  formData.content = ''
  formData.category = ''
  formData.coverImage = ''
  formData.isCarousel = false
  formData.status = 1
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

/**
 * 提交表单（创建或编辑）
 */
const submitForm = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch (error) {
    ElMessage.warning('请完善表单信息')
    return
  }

  submitLoading.value = true
  try {
    const data = {
      title: formData.title.trim(),
      summary: formData.summary.trim(),
      content: formData.content.trim(),
      category: formData.category,
      coverImage: formData.coverImage,
      isCarousel: formData.isCarousel ? 1 : 0,
      status: formData.status
    }

    let res
    if (isEditing.value) {
      // 编辑模式
      res = await request.put(`/admin/news/${formData.id}`, data)
    } else {
      // 创建模式
      res = await request.post('/admin/news', data)
    }

    if (res.code === 200 || res.code === 201) {
      ElMessage.success(isEditing.value ? '更新成功' : '创建成功')
      formVisible.value = false
      loadNewsList()
      loadStats()
    }
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error(isEditing.value ? '更新失败，请稍后重试' : '创建失败，请稍后重试')
  } finally {
    submitLoading.value = false
  }
}

/**
 * 切换状态（上线/下线）
 */
const toggleStatus = async (news) => {
  const newStatus = news.status === 1 ? 0 : 1
  const actionText = newStatus === 1 ? '上线' : '下线'

  try {
    await ElMessageBox.confirm(
      `确定要${actionText}资讯「${news.title}」吗？`,
      `${actionText}确认`,
      {
        confirmButtonText: `确认${actionText}`,
        cancelButtonText: '取消',
        type: 'warning',
        distinguishCancelAndClose: true
      }
    )

    const res = await request.put(`/admin/news/${news.id}/status`, {
      status: newStatus
    })

    if (res.code === 200 || res.code === 204) {
      ElMessage.success(`已成功${actionText}`)
      news.status = newStatus
      loadStats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${actionText}失败:`, error)
      ElMessage.error(`${actionText}失败`)
    }
  }
}

/**
 * 切换轮播设置
 */
const toggleCarousel = async (news, value) => {
  const actionText = value ? '设为轮播' : '取消轮播'

  try {
    const res = await request.put(`/admin/news/${news.id}/carousel`, {
      isCarousel: value ? 1 : 0
    })

    if (res.code === 200 || res.code === 204) {
      ElMessage.success(actionText + '成功')
      news.isCarousel = value ? 1 : 0
      loadStats()
    }
  } catch (error) {
    console.error(`${actionText}失败:`, error)
    ElMessage.error(`${actionText}失败`)
    // 回滚UI状态
    news.isCarousel = value ? 0 : 1
  }
}

/**
 * 删除单个资讯
 */
const handleDelete = async (news) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除资讯「${news.title}」吗？<br/><strong style="color: red;">此操作不可恢复！</strong>`,
      '删除资讯',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'error',
        dangerouslyUseHTMLString: true,
        distinguishCancelAndClose: true
      }
    )

    const res = await request.delete(`/admin/news/${news.id}`)

    if (res.code === 200 || res.code === 204) {
      ElMessage.success('删除成功')
      loadNewsList()
      loadStats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除资讯失败:', error)
      ElMessage.error('删除资讯失败')
    }
  }
}

/**
 * 处理批量操作命令
 */
const handleBatchCommand = async (command) => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要操作的资讯')
    return
  }

  switch (command) {
    case 'batchOnline':
      await batchOperation('status', { ids: selectedIds.value, status: 1 }, '批量上线')
      break
    case 'batchOffline':
      await batchOperation('status', { ids: selectedIds.value, status: 0 }, '批量下线')
      break
    case 'batchSetCarousel':
      await batchOperation('carousel', { ids: selectedIds.value, isCarousel: 1 }, '批量设为轮播')
      break
    case 'batchUnsetCarousel':
      await batchOperation('carousel', { ids: selectedIds.value, isCarousel: 0 }, '批量取消轮播')
      break
    case 'batchDelete':
      await batchOperation('delete', { ids: selectedIds.value }, '批量删除')
      break
  }
}

/**
 * 批量操作通用方法
 */
const batchOperation = async (type, data, actionName) => {
  let confirmMsg = ''
  let apiEndpoint = ''

  switch (type) {
    case 'status':
      confirmMsg = `确定要${actionName}选中的 ${selectedIds.value.length} 条资讯吗？`
      apiEndpoint = '/admin/news/batch-status'
      break
    case 'carousel':
      confirmMsg = `确定要${actionName}选中的 ${selectedIds.value.length} 条资讯吗？`
      apiEndpoint = '/admin/news/batch-carousel'
      break
    case 'delete':
      confirmMsg = `确定要${actionName}选中的 ${selectedIds.value.length} 条资讯吗？<br/><strong style="color: red;">此操作不可恢复！</strong>`
      apiEndpoint = '/admin/news/batch-delete'
      break
  }

  try {
    await ElMessageBox.confirm(
      confirmMsg,
      actionName,
      {
        confirmButtonText: '确认操作',
        cancelButtonText: '取消',
        type: type === 'delete' ? 'error' : 'warning',
        dangerouslyUseHTMLString: true
      }
    )

    const res = await request.post(apiEndpoint, data)

    if (res.code === 200 || res.code === 204) {
      ElMessage.success(`${actionName}成功`)
      selectedIds.value = []
      loadNewsList()
      loadStats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${actionName}失败:`, error)
      ElMessage.error(`${actionName}失败`)
    }
  }
}

/**
 * 封面上传成功回调
 */
const handleCoverSuccess = (response) => {
  if (response.code === 200 && response.data) {
    formData.coverImage = response.data.url || response.data
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

/**
 * 封面上传失败回调
 */
const handleCoverError = (err) => {
  console.error('上传失败', err)
  ElMessage.error('上传失败，请重试')
}

/**
 * 封面上传前校验
 */
const beforeCoverUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

// ==================== 生命周期 ====================

onMounted(() => {
  loadNewsList()
  loadStats()
})
</script>

<style scoped>
/* ==================== 页面布局 ==================== */
.news-management {
  padding: 20px;
  max-width: 1600px;
  margin: 0 auto;
}

/* ==================== 页面标题 ==================== */
.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.page-title .el-icon {
  font-size: 28px;
  color: #409EFF;
}

.page-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

/* ==================== 统计卡片 ==================== */
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  margin-bottom: 16px;
  transition: transform 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
}

.stat-icon.total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.online {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-icon.carousel {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-icon.today {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

/* ==================== 筛选区域 ==================== */
.filter-card {
  margin-bottom: 20px;
}

.filter-container {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.search-box {
  flex: 1;
  min-width: 240px;
  max-width: 360px;
}

.filter-item {
  min-width: 150px;
}

.action-buttons {
  display: flex;
  gap: 8px;
  margin-left: auto;
}

/* ==================== 表格区域 ==================== */
.table-card {
  margin-bottom: 20px;
}

.no-image {
  color: #909399;
  font-size: 12px;
}

.action-group {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 4px;
}

/* ==================== 分页 ==================== */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 20px;
}

/* ==================== 表单样式 ==================== */
.cover-upload-area {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.cover-uploader {
  width: 180px;
  height: 120px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}

.cover-uploader:hover {
  border-color: #409EFF;
}

.cover-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 118px;
  text-align: center;
  line-height: 118px;
}

.upload-tip {
  flex: 1;
  padding-top: 8px;
}

.upload-tip p {
  margin: 0 0 4px 0;
  font-size: 12px;
  color: #909399;
}

.content-preview {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 16px;
  min-height: 100px;
  max-height: 300px;
  overflow-y: auto;
  background-color: #fafafa;
}

/* ==================== 详情弹窗 ==================== */
.news-detail {
  padding: 10px 0;
}

.detail-header h3 {
  margin: 0 0 12px 0;
  font-size: 20px;
  color: #303133;
}

.detail-meta {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.detail-cover {
  margin-bottom: 20px;
  text-align: center;
}

.detail-summary {
  margin-bottom: 20px;
}

.detail-summary h4,
.detail-content h4 {
  font-size: 14px;
  color: #606266;
  margin: 0 0 8px 0;
  padding-left: 8px;
  border-left: 3px solid #409EFF;
}

.detail-summary p {
  margin: 0;
  color: #606266;
  line-height: 1.6;
}

.content-body {
  color: #303133;
  line-height: 1.8;
  word-break: break-all;
}

.content-body img {
  max-width: 100%;
  height: auto;
}

/* ==================== 响应式设计 ==================== */
@media screen and (max-width: 1200px) {
  .stats-row .el-col {
    margin-bottom: 12px;
  }
}

@media screen and (max-width: 768px) {
  .news-management {
    padding: 12px;
  }

  .page-title {
    font-size: 20px;
  }

  .stat-value {
    font-size: 26px;
  }

  .stat-icon {
    width: 48px;
    height: 48px;
    font-size: 22px;
  }

  .filter-container {
    flex-direction: column;
  }

  .search-box {
    width: 100%;
    max-width: none;
  }

  .filter-item {
    width: 100%;
  }

  .action-buttons {
    width: 100%;
    margin-left: 0;
    justify-content: flex-start;
  }

  .cover-upload-area {
    flex-direction: column;
  }

  .el-table .el-table__cell {
    padding: 8px 4px;
  }
}
</style>

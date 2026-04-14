<template>
  <div class="feedback-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><ChatDotRound /></el-icon>
        反馈处理
      </h2>
      <p class="page-desc">
        管理用户反馈，及时响应并解决问题，提升用户体验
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
        :md="8"
      >
        <el-card
          shadow="hover"
          class="stat-card"
        >
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">
                {{ stats.pendingCount || 0 }}
              </div>
              <div class="stat-label">
                待处理
              </div>
            </div>
            <div class="stat-icon pending">
              <el-icon><Clock /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col
        :xs="24"
        :sm="12"
        :md="8"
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
      <el-col
        :xs="24"
        :sm="12"
        :md="8"
      >
        <el-card
          shadow="hover"
          class="stat-card"
        >
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">
                {{ stats.avgHandleTime || '-' }}
              </div>
              <div class="stat-label">
                平均处理时长
              </div>
            </div>
            <div class="stat-icon avg-time">
              <el-icon><Timer /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 统计图表 -->
    <el-row
      :gutter="20"
      class="chart-row"
    >
      <el-col
        :xs="24"
        :lg="12"
      >
        <el-card
          shadow="hover"
          class="chart-card"
        >
          <template #header>
            <div class="card-header">
              <span>反馈类型分布</span>
            </div>
          </template>
          <div
            ref="typeChartRef"
            class="chart-container"
          />
        </el-card>
      </el-col>
      <el-col
        :xs="24"
        :lg="12"
      >
        <el-card
          shadow="hover"
          class="chart-card"
        >
          <template #header>
            <div class="card-header">
              <span>处理状态分布</span>
            </div>
          </template>
          <div
            ref="statusChartRef"
            class="chart-container"
          />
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
            placeholder="搜索标题/用户名"
            clearable
            prefix-icon="Search"
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          />
        </div>

        <!-- 类型筛选 -->
        <div class="filter-item">
          <el-select
            v-model="filters.type"
            placeholder="反馈类型"
            clearable
            @change="handleFilterChange"
          >
            <el-option
              label="全部类型"
              value=""
            />
            <el-option
              v-for="type in typeOptions"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            />
          </el-select>
        </div>

        <!-- 优先级筛选 -->
        <div class="filter-item">
          <el-select
            v-model="filters.priority"
            placeholder="优先级"
            clearable
            @change="handleFilterChange"
          >
            <el-option
              label="全部优先级"
              value=""
            />
            <el-option
              label="高优先级"
              value="HIGH"
            />
            <el-option
              label="中优先级"
              value="MEDIUM"
            />
            <el-option
              label="低优先级"
              value="LOW"
            />
          </el-select>
        </div>

        <!-- 状态筛选 -->
        <div class="filter-item">
          <el-select
            v-model="filters.status"
            placeholder="处理状态"
            clearable
            @change="handleFilterChange"
          >
            <el-option
              label="全部状态"
              value=""
            />
            <el-option
              v-for="status in statusOptions"
              :key="status.value"
              :label="status.label"
              :value="status.value"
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
            type="danger"
            icon="Delete"
            :disabled="selectedIds.length === 0"
            @click="handleBatchDelete"
          >
            批量删除 ({{ selectedIds.length }})
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 反馈列表表格 -->
    <el-card
      shadow="never"
      class="table-card"
    >
      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="feedbackList"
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

        <!-- 用户列 -->
        <el-table-column
          label="用户"
          width="130"
          align="center"
        >
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar
                :size="32"
                :src="getUserAvatar(row.userAvatar)"
                :icon="UserFilled"
              />
              <span class="username">{{ row.username || '未知用户' }}</span>
            </div>
          </template>
        </el-table-column>

        <!-- 类型列 -->
        <el-table-column
          prop="type"
          label="类型"
          width="100"
          align="center"
        >
          <template #default="{ row }">
            <el-tag
              :type="getTypeTagType(row.type)"
              effect="dark"
              size="small"
            >
              {{ getTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 标题列 -->
        <el-table-column
          prop="title"
          label="标题"
          min-width="180"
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

        <!-- 优先级列 -->
        <el-table-column
          prop="priority"
          label="优先级"
          width="100"
          align="center"
        >
          <template #default="{ row }">
            <el-tag
              :type="getPriorityTagType(row.priority)"
              size="small"
            >
              {{ getPriorityLabel(row.priority) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 状态列 -->
        <el-table-column
          prop="status"
          label="状态"
          width="110"
          align="center"
        >
          <template #default="{ row }">
            <el-tag
              :type="getStatusTagType(row.status)"
              effect="dark"
              size="small"
            >
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 提交时间列 -->
        <el-table-column
          prop="createdAt"
          label="提交时间"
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
          width="240"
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
                v-if="row.status !== 'CLOSED' && row.status !== 'RESOLVED'"
                content="处理反馈"
                placement="top"
              >
                <el-button
                  type="success"
                  link
                  size="small"
                  icon="EditPen"
                  @click="showHandleDialog(row)"
                />
              </el-tooltip>
              <el-tooltip
                v-if="row.status !== 'CLOSED'"
                content="关闭反馈"
                placement="top"
              >
                <el-button
                  type="warning"
                  link
                  size="small"
                  icon="CircleClose"
                  @click="handleCloseFeedback(row)"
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

    <!-- 反馈详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="反馈详情"
      width="750px"
      destroy-on-close
    >
      <div
        v-if="currentFeedback"
        class="feedback-detail"
      >
        <!-- 基本信息 -->
        <div class="detail-header">
          <h3>{{ currentFeedback.title }}</h3>
          <div class="detail-meta">
            <el-tag
              :type="getTypeTagType(currentFeedback.type)"
              effect="dark"
              size="small"
            >
              {{ getTypeLabel(currentFeedback.type) }}
            </el-tag>
            <el-tag
              :type="getPriorityTagType(currentFeedback.priority)"
              size="small"
            >
              {{ getPriorityLabel(currentFeedback.priority) }}
            </el-tag>
            <el-tag
              :type="getStatusTagType(currentFeedback.status)"
              effect="dark"
              size="small"
            >
              {{ getStatusLabel(currentFeedback.status) }}
            </el-tag>
          </div>
        </div>

        <el-divider />

        <!-- 用户信息 -->
        <el-descriptions
          :column="2"
          border
          size="small"
          class="detail-descriptions"
        >
          <el-descriptions-item label="提交用户">
            <div class="user-cell-inline">
              <el-avatar
                :size="28"
                :src="getUserAvatar(currentFeedback.userAvatar)"
                :icon="UserFilled"
              />
              <span>{{ currentFeedback.username || '未知用户' }}</span>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="联系方式">
            {{ currentFeedback.contact || '未提供' }}
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">
            {{ formatDateTime(currentFeedback.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="最后更新">
            {{ formatDateTime(currentFeedback.updatedAt) || '-' }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 反馈内容 -->
        <div class="detail-section">
          <h4>反馈内容</h4>
          <div class="content-body">
            {{ currentFeedback.content }}
          </div>
        </div>

        <!-- 截图展示 -->
        <div
          v-if="currentFeedback.images && currentFeedback.images.length > 0"
          class="detail-section"
        >
          <h4>相关截图</h4>
          <div class="image-list">
            <el-image
              v-for="(img, index) in parseImages(currentFeedback.images)"
              :key="index"
              :src="getImageUrl(img)"
              :preview-src-list="[getImageUrl(img)]"
              fit="cover"
              class="feedback-image"
              preview-teleported
            />
          </div>
        </div>

        <!-- 处理记录 -->
        <div
          v-if="currentFeedback.handleResult || currentFeedback.handleStatus"
          class="detail-section"
        >
          <el-divider />
          <h4>处理记录</h4>
          <el-descriptions
            :column="1"
            border
            size="small"
          >
            <el-descriptions-item
              v-if="currentFeedback.handleResult"
              label="处理结果"
            >
              {{ currentFeedback.handleResult }}
            </el-descriptions-item>
            <el-descriptions-item
              v-if="currentFeedback.handledAt"
              label="处理时间"
            >
              {{ formatDateTime(currentFeedback.handledAt) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">
          关闭
        </el-button>
        <el-button
          v-if="currentFeedback && currentFeedback.status !== 'CLOSED' && currentFeedback.status !== 'RESOLVED'"
          type="success"
          @click="showHandleDialog(currentFeedback); detailVisible = false"
        >
          处理反馈
        </el-button>
      </template>
    </el-dialog>

    <!-- 处理反馈弹窗 -->
    <el-dialog
      v-model="handleVisible"
      title="处理反馈"
      width="600px"
      destroy-on-close
    >
      <div
        v-if="currentHandleFeedback"
        class="handle-form"
      >
        <el-alert
          :title="`正在处理反馈「${currentHandleFeedback.title}」`"
          type="info"
          show-icon
          :closable="false"
          style="margin-bottom: 20px"
        />

        <el-form
          ref="handleFormRef"
          :model="handleForm"
          :rules="handleFormRules"
          label-width="100px"
          label-position="right"
        >
          <el-form-item label="当前状态">
            <el-tag
              :type="getStatusTagType(currentHandleFeedback.status)"
              effect="dark"
            >
              {{ getStatusLabel(currentHandleFeedback.status) }}
            </el-tag>
          </el-form-item>

          <el-form-item
            label="处理状态"
            prop="status"
          >
            <el-select
              v-model="handleForm.status"
              placeholder="请选择处理状态"
              style="width: 100%"
            >
              <el-option
                label="处理中"
                value="PROCESSING"
              />
              <el-option
                label="已解决"
                value="RESOLVED"
              />
              <el-option
                label="已关闭"
                value="CLOSED"
              />
            </el-select>
          </el-form-item>

          <el-form-item
            label="处理结果"
            prop="result"
          >
            <el-input
              v-model="handleForm.result"
              type="textarea"
              :rows="5"
              placeholder="请输入处理结果或回复（必填）"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="handleVisible = false">
          取消
        </el-button>
        <el-button
          type="success"
          :loading="submitLoading"
          @click="confirmHandle"
        >
          确认处理
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ChatDotRound,
  Clock,
  Calendar,
  Timer,
  Search,
  UserFilled,
  View,
  EditPen,
  CircleClose,
  Delete,
  Refresh
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

// ==================== 响应式数据 ====================
const loading = ref(false)
const submitLoading = ref(false)
const feedbackList = ref([])
const tableRef = ref(null)
const selectedIds = ref([])

// 图表相关
const typeChartRef = ref(null)
const statusChartRef = ref(null)
let typeChart = null
let statusChart = null

// 搜索和筛选
const searchQuery = ref('')
const filters = reactive({
  type: '',
  priority: '',
  status: ''
})

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 15,
  total: 0
})

// 统计数据
const stats = reactive({
  pendingCount: 0,
  todayNew: 0,
  avgHandleTime: '-'
})

// 弹窗控制
const detailVisible = ref(false)
const handleVisible = ref(false)
const handleFormRef = ref(null)
const currentFeedback = ref(null)
const currentHandleFeedback = ref(null)

// 处理表单
const handleForm = reactive({
  status: '',
  result: ''
})

// 表单校验规则
const handleFormRules = {
  status: [
    { required: true, message: '请选择处理状态', trigger: 'change' }
  ],
  result: [
    { required: true, message: '请输入处理结果', trigger: 'blur' },
    { max: 500, message: '处理结果不能超过500个字符', trigger: 'blur' }
  ]
}

// ==================== 配置选项 ====================
// 反馈类型选项
const typeOptions = [
  { value: 'BUG', label: 'Bug反馈', color: '#F56C6C', tagType: 'danger' },
  { value: 'SUGGESTION', label: '功能建议', color: '#409EFF', tagType: '' },
  { value: 'COMPLAINT', label: '投诉', color: '#E6A23C', tagType: 'warning' },
  { value: 'OTHER', label: '其他', color: '#909399', tagType: 'info' }
]

// 优先级选项
const priorityOptions = [
  { value: 'HIGH', label: '高', color: '#F56C6C', tagType: 'danger' },
  { value: 'MEDIUM', label: '中', color: '#E6A23C', tagType: 'warning' },
  { value: 'LOW', label: '低', color: '#67C23A', tagType: 'success' }
]

// 状态选项
const statusOptions = [
  { value: 'PENDING', label: '待处理', color: '#909399', tagType: 'info' },
  { value: 'PROCESSING', label: '处理中', color: '#409EFF', tagType: '' },
  { value: 'RESOLVED', label: '已解决', color: '#67C23A', tagType: 'success' },
  { value: 'CLOSED', label: '已关闭', color: '#909399', tagType: 'info' }
]

// ==================== 工具函数 ====================
/**
 * 获取类型标签类型
 */
const getTypeTagType = (type) => {
  const typeOption = typeOptions.find(item => item.value === type)
  return typeOption ? typeOption.tagType : 'info'
}

/**
 * 获取类型标签文本
 */
const getTypeLabel = (type) => {
  const typeOption = typeOptions.find(item => item.value === type)
  return typeOption ? typeOption.label : type || '未知'
}

/**
 * 获取优先级标签类型
 */
const getPriorityTagType = (priority) => {
  const priorityMap = {
    HIGH: 'danger',
    MEDIUM: 'warning',
    LOW: 'success'
  }
  return priorityMap[priority] || 'info'
}

/**
 * 获取优先级标签文本
 */
const getPriorityLabel = (priority) => {
  const priorityOption = priorityOptions.find(item => item.value === priority)
  return priorityOption ? priorityOption.label : priority || '-'
}

/**
 * 获取状态标签类型
 */
const getStatusTagType = (status) => {
  const statusOption = statusOptions.find(item => item.value === status)
  return statusOption ? statusOption.tagType : 'info'
}

/**
 * 获取状态标签文本
 */
const getStatusLabel = (status) => {
  const statusOption = statusOptions.find(item => item.value === status)
  return statusOption ? statusOption.label : status || '未知'
}

/**
 * 获取用户头像URL
 */
const getUserAvatar = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/upload')) return `/api${avatar}`
  const normalizedPath = avatar.startsWith('/') ? avatar.slice(1) : avatar
  return `/api/upload/${normalizedPath}`
}

/**
 * 获取图片URL
 */
const getImageUrl = (imagePath) => {
  if (!imagePath) return ''
  if (imagePath.startsWith('http')) return imagePath
  if (imagePath.startsWith('/upload')) return `/api${imagePath}`
  const normalizedPath = imagePath.startsWith('/') ? imagePath.slice(1) : imagePath
  return `/api/upload/${normalizedPath}`
}

/**
 * 解析图片列表
 */
const parseImages = (images) => {
  if (!images) return []
  if (typeof images === 'string') {
    try {
      return JSON.parse(images)
    } catch (e) {
      return images.split(',').map(img => img.trim()).filter(img => img)
    }
  }
  return images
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

/**
 * 格式化时长（秒转为小时）
 */
const formatDuration = (seconds) => {
  if (!seconds || seconds <= 0) return '-'
  const hours = Math.floor(seconds / 3600)
  if (hours < 1) {
    return Math.floor(seconds / 60) + '分钟'
  }
  return hours + '小时'
}

// ==================== 数据加载 ====================

/**
 * 加载反馈列表
 */
const loadFeedbackList = async () => {
  loading.value = true
  try {
    // 构建查询参数
    const params = {
      page: pagination.currentPage,
      size: pagination.pageSize,
      keyword: searchQuery.value.trim(),
      type: filters.type || undefined,
      priority: filters.priority || undefined,
      status: filters.status || undefined
    }

    // 移除空值参数
    Object.keys(params).forEach(key => {
      if (params[key] === undefined || params[key] === '') {
        delete params[key]
      }
    })

    const res = await request.get('/admin/feedbacks', { params })

    if (res.code === 200 && res.data) {
      // 处理分页响应数据
      feedbackList.value = res.data.records || res.data.list || res.data.content || []
      pagination.total = res.data.total || 0

      // 更新统计数据
      if (res.data.stats) {
        Object.assign(stats, res.data.stats)
        if (res.data.stats.avgHandleTime) {
          stats.avgHandleTime = formatDuration(res.data.stats.avgHandleTime)
        }
      }

      // 更新图表数据
      updateCharts()
    }
  } catch (error) {
    console.error('加载反馈列表失败:', error)
    ElMessage.error('加载反馈列表失败')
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
      params: { type: 'feedback' }
    })
    if (res.code === 200 && res.data) {
      stats.pendingCount = res.data.pendingCount || 0
      stats.todayNew = res.data.todayNewFeedbacks || 0
      stats.avgHandleTime = formatDuration(res.data.avgHandleTime)
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// ==================== 图表相关 ====================

/**
 * 初始化图表
 */
const initCharts = () => {
  nextTick(() => {
    // 类型分布饼图
    if (typeChartRef.value) {
      typeChart = echarts.init(typeChartRef.value)
      updateTypeChart()
    }

    // 状态分布饼图
    if (statusChartRef.value) {
      statusChart = echarts.init(statusChartRef.value)
      updateStatusChart()
    }
  })
}

/**
 * 更新所有图表
 */
const updateCharts = () => {
  updateTypeChart()
  updateStatusChart()
}

/**
 * 更新类型分布饼图
 */
const updateTypeChart = () => {
  if (!typeChart) return

  const data = typeOptions.map(type => ({
    name: type.label,
    value: feedbackList.value.filter(f => f.type === type.value).length
  })).filter(item => item.value > 0)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center'
    },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['40%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: data
    }],
    color: ['#F56C6C', '#409EFF', '#E6A23C', '#909399']
  }

  typeChart.setOption(option)
}

/**
 * 更新状态分布饼图
 */
const updateStatusChart = () => {
  if (!statusChart) return

  const data = statusOptions.map(status => ({
    name: status.label,
    value: feedbackList.value.filter(f => f.status === status.value).length
  })).filter(item => item.value > 0)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center'
    },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['40%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: data
    }],
    color: ['#909399', '#409EFF', '#67C23A', '#C0CCDA']
  }

  statusChart.setOption(option)
}

/**
 * 响应窗口大小变化
 */
const handleResize = () => {
  typeChart?.resize()
  statusChart?.resize()
}

// ==================== 事件处理 ====================

/**
 * 搜索操作
 */
const handleSearch = () => {
  pagination.currentPage = 1
  loadFeedbackList()
}

/**
 * 筛选条件变化
 */
const handleFilterChange = () => {
  pagination.currentPage = 1
  loadFeedbackList()
}

/**
 * 重置筛选条件
 */
const resetFilters = () => {
  searchQuery.value = ''
  filters.type = ''
  filters.priority = ''
  filters.status = ''
  pagination.currentPage = 1
  loadFeedbackList()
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
  loadFeedbackList()
}

/**
 * 当前页变化
 */
const handleCurrentChange = (page) => {
  pagination.currentPage = page
  loadFeedbackList()
}

// ==================== 反馈操作 ====================

/**
 * 显示详情对话框
 */
const showDetailDialog = (feedback) => {
  currentFeedback.value = feedback
  detailVisible.value = true
}

/**
 * 显示处理对话框
 */
const showHandleDialog = (feedback) => {
  currentHandleFeedback.value = feedback
  handleForm.status = ''
  handleForm.result = ''
  handleVisible.value = true
}

/**
 * 确认处理反馈
 */
const confirmHandle = async () => {
  if (!handleFormRef.value) return

  try {
    await handleFormRef.value.validate()
  } catch (error) {
    ElMessage.warning('请完善表单信息')
    return
  }

  submitLoading.value = true
  try {
    const res = await request.post(`/admin/feedbacks/${currentHandleFeedback.value.id}/handle`, {
      status: handleForm.status,
      result: handleForm.result.trim()
    })

    if (res.code === 200 || res.code === 204) {
      ElMessage.success('处理成功')
      handleVisible.value = false
      loadFeedbackList()
      loadStats()
    }
  } catch (error) {
    console.error('处理反馈失败:', error)
    ElMessage.error('处理失败，请稍后重试')
  } finally {
    submitLoading.value = false
  }
}

/**
 * 关闭反馈
 */
const handleCloseFeedback = async (feedback) => {
  try {
    await ElMessageBox.confirm(
      `确定要关闭反馈「${feedback.title}」吗？<br/><strong style="color: orange;">关闭后将无法再次处理！</strong>`,
      '关闭反馈',
      {
        confirmButtonText: '确认关闭',
        cancelButtonText: '取消',
        type: 'warning',
        dangerouslyUseHTMLString: true,
        distinguishCancelAndClose: true
      }
    )

    const res = await request.post(`/admin/feedbacks/${feedback.id}/handle`, {
      status: 'CLOSED',
      result: '管理员手动关闭'
    })

    if (res.code === 200 || res.code === 204) {
      ElMessage.success('已关闭该反馈')
      loadFeedbackList()
      loadStats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('关闭反馈失败:', error)
      ElMessage.error('关闭反馈失败')
    }
  }
}

/**
 * 删除单个反馈
 */
const handleDelete = async (feedback) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除反馈「${feedback.title}」吗？<br/><strong style="color: red;">此操作不可恢复！</strong>`,
      '删除反馈',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'error',
        dangerouslyUseHTMLString: true,
        distinguishCancelAndClose: true
      }
    )

    const res = await request.delete(`/admin/feedbacks/${feedback.id}`)

    if (res.code === 200 || res.code === 204) {
      ElMessage.success('删除成功')
      loadFeedbackList()
      loadStats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除反馈失败:', error)
      ElMessage.error('删除反馈失败')
    }
  }
}

/**
 * 批量删除反馈
 */
const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要删除的反馈')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedIds.value.length} 条反馈吗？<br/><strong style="color: red;">此操作不可恢复！</strong>`,
      '批量删除反馈',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'error',
        dangerouslyUseHTMLString: true
      }
    )

    const res = await request.delete('/admin/feedbacks', {
      data: { ids: selectedIds.value }
    })

    if (res.code === 200 || res.code === 204) {
      ElMessage.success(`成功删除 ${selectedIds.value.length} 条反馈`)
      selectedIds.value = []
      loadFeedbackList()
      loadStats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// ==================== 生命周期 ====================

onMounted(() => {
  loadFeedbackList()
  loadStats()
  initCharts()

  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  // 销毁图表实例
  typeChart?.dispose()
  statusChart?.dispose()

  // 移除监听器
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
/* ==================== 页面布局 ==================== */
.feedback-management {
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

.stat-icon.pending {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.today {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.avg-time {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

/* ==================== 图表区域 ==================== */
.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  margin-bottom: 16px;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.chart-container {
  width: 100%;
  height: 300px;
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

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-cell-inline {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.username {
  font-size: 13px;
  color: #303133;
  font-weight: 500;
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

/* ==================== 详情弹窗 ==================== */
.feedback-detail {
  padding: 10px 0;
}

.detail-header h3 {
  margin: 0 0 12px 0;
  font-size: 18px;
  color: #303133;
}

.detail-meta {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.detail-descriptions {
  margin-bottom: 20px;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section h4 {
  font-size: 14px;
  color: #606266;
  margin: 0 0 12px 0;
  padding-left: 8px;
  border-left: 3px solid #409EFF;
}

.content-body {
  color: #303133;
  line-height: 1.8;
  word-break: break-all;
  background-color: #fafafa;
  padding: 12px 16px;
  border-radius: 4px;
  min-height: 60px;
}

.image-list {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.feedback-image {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.feedback-image:hover {
  transform: scale(1.05);
}

/* ==================== 处理表单 ==================== */
.handle-form {
  padding: 10px 0;
}

/* ==================== 响应式设计 ==================== */
@media screen and (max-width: 1200px) {
  .stats-row .el-col {
    margin-bottom: 12px;
  }

  .chart-row .el-col {
    margin-bottom: 16px;
  }
}

@media screen and (max-width: 768px) {
  .feedback-management {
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

  .chart-container {
    height: 250px;
  }

  .image-list {
    flex-direction: column;
  }

  .feedback-image {
    width: 100%;
    max-width: 300px;
    height: auto;
    aspect-ratio: 1;
  }

  .el-table .el-table__cell {
    padding: 8px 4px;
  }
}
</style>

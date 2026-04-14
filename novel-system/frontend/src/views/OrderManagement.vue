<template>
  <div class="order-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><ShoppingCart /></el-icon>
        订单管理
      </h2>
      <p class="page-desc">
        管理平台所有购买订单，支持查看、退款、删除等操作
      </p>
    </div>

    <!-- 订单统计卡片 -->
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
                {{ stats.todayOrderCount || 0 }}
              </div>
              <div class="stat-label">
                今日订单数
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
        :md="6"
      >
        <el-card
          shadow="hover"
          class="stat-card"
        >
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">
                ¥{{ (stats.todayIncome || 0).toFixed(2) }}
              </div>
              <div class="stat-label">
                今日收入
              </div>
            </div>
            <div class="stat-icon income">
              <el-icon><Wallet /></el-icon>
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
                ¥{{ (stats.monthIncome || 0).toFixed(2) }}
              </div>
              <div class="stat-label">
                本月收入
              </div>
            </div>
            <div class="stat-icon month">
              <el-icon><TrendCharts /></el-icon>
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
                {{ orderList.length }}
              </div>
              <div class="stat-label">
                当前页订单
              </div>
            </div>
            <div class="stat-icon total">
              <el-icon><List /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 订单状态分布 -->
    <el-row
      :gutter="20"
      class="status-distribution-row"
    >
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>订单状态分布</span>
            </div>
          </template>
          <div class="status-distribution">
            <div
              v-for="item in statusDistribution"
              :key="item.value"
              class="status-item"
            >
              <div class="status-info">
                <el-tag
                  :type="item.tagType"
                  effect="dark"
                >
                  {{ item.label }}
                </el-tag>
                <span class="status-count">{{ item.count }} 单</span>
              </div>
              <el-progress
                :percentage="getStatusPercentage(item.count)"
                :color="item.color"
                :stroke-width="10"
                style="width: 200px"
              />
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
            placeholder="搜索订单号/用户名/小说名"
            clearable
            prefix-icon="Search"
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          />
        </div>

        <!-- 订单状态筛选 -->
        <div class="filter-item">
          <el-select
            v-model="filters.status"
            placeholder="订单状态"
            clearable
            @change="handleFilterChange"
          >
            <el-option
              label="全部状态"
              value=""
            />
            <el-option
              label="待支付"
              value="PENDING"
            />
            <el-option
              label="已支付"
              value="PAID"
            />
            <el-option
              label="已取消"
              value="CANCELLED"
            />
            <el-option
              label="已退款"
              value="REFUNDED"
            />
          </el-select>
        </div>

        <!-- 支付方式筛选 -->
        <div class="filter-item">
          <el-select
            v-model="filters.paymentMethod"
            placeholder="支付方式"
            clearable
            @change="handleFilterChange"
          >
            <el-option
              label="全部方式"
              value=""
            />
            <el-option
              label="余额支付"
              value="BALANCE"
            />
            <el-option
              label="支付宝"
              value="ALIPAY"
            />
            <el-option
              label="微信支付"
              value="WECHAT"
            />
          </el-select>
        </div>

        <!-- 时间范围选择 -->
        <div class="filter-item">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            @change="handleDateChange"
          />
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

    <!-- 订单列表表格 -->
    <el-card
      shadow="never"
      class="table-card"
    >
      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="orderList"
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

        <!-- 订单号列 -->
        <el-table-column
          prop="orderNo"
          label="订单号"
          min-width="200"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <el-text
              type="primary"
              style="cursor: pointer"
              @click="showOrderDetail(row)"
            >
              {{ row.orderNo }}
            </el-text>
          </template>
        </el-table-column>

        <!-- 用户信息列 -->
        <el-table-column
          label="用户"
          width="150"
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

        <!-- 小说/章节信息列 -->
        <el-table-column
          label="小说/章节"
          min-width="180"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <div class="novel-info">
              <el-text type="primary">
                {{ row.novelTitle || '-' }}
              </el-text>
              <el-text
                v-if="row.chapterTitle"
                type="info"
                size="small"
              >
                - {{ row.chapterTitle }}
              </el-text>
            </div>
          </template>
        </el-table-column>

        <!-- 金额列 -->
        <el-table-column
          prop="amount"
          label="金额"
          width="100"
          align="center"
        >
          <template #default="{ row }">
            <span class="amount">¥{{ (row.amount || 0).toFixed(2) }}</span>
          </template>
        </el-table-column>

        <!-- 支付方式列 -->
        <el-table-column
          prop="paymentMethod"
          label="支付方式"
          width="110"
          align="center"
        >
          <template #default="{ row }">
            <el-tag
              :type="getPaymentMethodTagType(row.paymentMethod)"
              size="small"
            >
              {{ getPaymentMethodLabel(row.paymentMethod) }}
            </el-tag>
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
              :type="getStatusTagType(row.status)"
              effect="dark"
            >
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 时间列 -->
        <el-table-column
          prop="createdAt"
          label="创建时间"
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
          width="220"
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
                  @click="showOrderDetail(row)"
                />
              </el-tooltip>
              <el-tooltip
                v-if="row.status === 'PAID'"
                content="退款"
                placement="top"
              >
                <el-button
                  type="warning"
                  link
                  size="small"
                  icon="RefreshLeft"
                  @click="handleRefund(row)"
                />
              </el-tooltip>
              <el-tooltip
                content="删除订单"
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

    <!-- 订单详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="订单详情"
      width="650px"
      destroy-on-close
    >
      <div
        v-if="currentOrder"
        class="order-detail"
      >
        <el-descriptions
          :column="2"
          border
        >
          <el-descriptions-item
            label="订单号"
            :span="2"
          >
            <el-text
              type="primary"
              tag="b"
            >
              {{ currentOrder.orderNo }}
            </el-text>
          </el-descriptions-item>
          <el-descriptions-item label="用户名">
            {{ currentOrder.username || '未知用户' }}
          </el-descriptions-item>
          <el-descriptions-item label="手机号">
            {{ currentOrder.userPhone || '-' }}
          </el-descriptions-item>
          <el-descriptions-item
            label="小说名称"
            :span="2"
          >
            <el-text type="primary">
              {{ currentOrder.novelTitle || '-' }}
            </el-text>
          </el-descriptions-item>
          <el-descriptions-item
            v-if="currentOrder.chapterTitle"
            label="章节名称"
            :span="2"
          >
            {{ currentOrder.chapterTitle }}
          </el-descriptions-item>
          <el-descriptions-item label="订单金额">
            <span class="amount-large">¥{{ (currentOrder.amount || 0).toFixed(2) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="支付方式">
            <el-tag
              :type="getPaymentMethodTagType(currentOrder.paymentMethod)"
              size="small"
            >
              {{ getPaymentMethodLabel(currentOrder.paymentMethod) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag
              :type="getStatusTagType(currentOrder.status)"
              effect="dark"
            >
              {{ getStatusLabel(currentOrder.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDateTime(currentOrder.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item
            v-if="currentOrder.paidAt"
            label="支付时间"
            :span="2"
          >
            {{ formatDateTime(currentOrder.paidAt) }}
          </el-descriptions-item>
          <el-descriptions-item
            v-if="currentOrder.refundReason"
            label="退款原因"
            :span="2"
          >
            <el-text type="warning">
              {{ currentOrder.refundReason }}
            </el-text>
          </el-descriptions-item>
          <el-descriptions-item
            v-if="currentOrder.remark"
            label="备注"
            :span="2"
          >
            {{ currentOrder.remark }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">
          关闭
        </el-button>
        <el-button
          v-if="currentOrder && currentOrder.status === 'PAID'"
          type="warning"
          @click="handleRefund(currentOrder); detailVisible = false"
        >
          退款处理
        </el-button>
      </template>
    </el-dialog>

    <!-- 退款弹窗 -->
    <el-dialog
      v-model="refundVisible"
      title="订单退款"
      width="500px"
      destroy-on-close
    >
      <div
        v-if="currentRefundOrder"
        class="refund-form"
      >
        <el-alert
          title="退款操作不可逆，请谨慎操作！"
          type="warning"
          show-icon
          :closable="false"
          style="margin-bottom: 20px"
        />

        <el-descriptions
          :column="1"
          border
          style="margin-bottom: 20px"
        >
          <el-descriptions-item label="订单号">
            {{ currentRefundOrder.orderNo }}
          </el-descriptions-item>
          <el-descriptions-item label="用户">
            {{ currentRefundOrder.username }}
          </el-descriptions-item>
          <el-descriptions-item label="金额">
            <span class="amount-large">¥{{ (currentRefundOrder.amount || 0).toFixed(2) }}</span>
          </el-descriptions-item>
        </el-descriptions>

        <el-form
          :model="refundForm"
          label-width="80px"
        >
          <el-form-item
            label="退款原因"
            required
          >
            <el-input
              v-model="refundForm.reason"
              type="textarea"
              :rows="4"
              placeholder="请输入退款原因（必填）"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="refundVisible = false">
          取消
        </el-button>
        <el-button
          type="warning"
          :loading="submitLoading"
          :disabled="!refundForm.reason?.trim()"
          @click="confirmRefund"
        >
          确认退款
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ShoppingCart,
  Calendar,
  Wallet,
  TrendCharts,
  List,
  UserFilled,
  Search,
  View,
  Delete,
  RefreshLeft,
  Refresh
} from '@element-plus/icons-vue'
import request from '@/utils/request'

// ==================== 响应式数据 ====================
const loading = ref(false)
const submitLoading = ref(false)
const orderList = ref([])
const tableRef = ref(null)
const selectedIds = ref([])

// 搜索和筛选
const searchQuery = ref('')
const filters = reactive({
  status: '',
  paymentMethod: ''
})
const dateRange = ref([])

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 15,
  total: 0
})

// 统计数据
const stats = reactive({
  todayOrderCount: 0,
  todayIncome: 0,
  monthIncome: 0
})

// 弹窗控制
const detailVisible = ref(false)
const refundVisible = ref(false)
const currentOrder = ref(null)
const currentRefundOrder = ref(null)
const refundForm = reactive({
  reason: ''
})

// ==================== 状态配置 ====================
const statusOptions = [
  { value: 'PENDING', label: '待支付', color: '#E6A23C', tagType: 'warning' },
  { value: 'PAID', label: '已支付', color: '#67C23A', tagType: 'success' },
  { value: 'CANCELLED', label: '已取消', color: '#909399', tagType: 'info' },
  { value: 'REFUNDED', label: '已退款', color: '#F56C6C', tagType: 'danger' }
]

// 支付方式配置
const paymentMethodOptions = [
  { value: 'BALANCE', label: '余额支付' },
  { value: 'ALIPAY', label: '支付宝' },
  { value: 'WECHAT', label: '微信支付' }
]

// 订单状态分布计算属性
const statusDistribution = computed(() => {
  const distribution = statusOptions.map(status => ({
    ...status,
    count: orderList.value.filter(order => order.status === status.value).length
  }))
  return distribution
})

// 获取状态占比
const getStatusPercentage = (count) => {
  if (!orderList.value.length) return 0
  return Math.round((count / orderList.value.length) * 100)
}

// ==================== 工具函数 ====================
// 获取状态标签类型
const getStatusTagType = (status) => {
  const statusOption = statusOptions.find(item => item.value === status)
  return statusOption ? statusOption.tagType : 'info'
}

// 获取状态标签文本
const getStatusLabel = (status) => {
  const statusOption = statusOptions.find(item => item.value === status)
  return statusOption ? statusOption.label : status
}

// 获取支付方式标签类型
const getPaymentMethodTagType = (method) => {
  const methodMap = {
    BALANCE: '',
    ALIPAY: 'success',
    WECHAT: 'success'
  }
  return methodMap[method] || 'info'
}

// 获取支付方式标签文本
const getPaymentMethodLabel = (method) => {
  const methodOption = paymentMethodOptions.find(item => item.value === method)
  return methodOption ? methodOption.label : method || '-'
}

// 获取用户头像URL
const getUserAvatar = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/uploads')) return avatar.replace('/uploads', '/api/upload')
  if (avatar.startsWith('/upload')) return `/api${avatar}`
  const normalizedPath = avatar.startsWith('/') ? avatar.slice(1) : avatar
  return `/api/upload/${normalizedPath}`
}

// 格式化日期时间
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
 * 加载订单列表
 */
const loadOrderList = async () => {
  loading.value = true
  try {
    // 构建查询参数
    const params = {
      page: pagination.currentPage,
      size: pagination.pageSize,
      keyword: searchQuery.value.trim(),
      status: filters.status || undefined,
      paymentMethod: filters.paymentMethod || undefined
    }

    // 处理时间范围
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }

    // 移除空值参数
    Object.keys(params).forEach(key => {
      if (params[key] === undefined || params[key] === '') {
        delete params[key]
      }
    })

    // 根据是否有搜索关键词选择接口
    let res
    if (params.keyword) {
      res = await request.get('/admin/purchases/search', { params })
    } else {
      res = await request.get('/admin/purchases', { params })
    }

    if (res.code === 200 && res.data) {
      // 处理分页响应数据
      orderList.value = res.data.records || res.data.list || res.data.content || []
      pagination.total = res.data.total || 0

      // 更新统计数据
      if (res.data.stats) {
        Object.assign(stats, res.data.stats)
      }
    }
  } catch (error) {
    console.error('加载订单列表失败:', error)
    ElMessage.error('加载订单列表失败')
  } finally {
    loading.value = false
  }
}

/**
 * 加载订单统计数据
 */
const loadStats = async () => {
  try {
    const res = await request.get('/admin/stats', {
      params: { type: 'order' }
    })
    if (res.code === 200 && res.data) {
      stats.todayOrderCount = res.data.todayOrderCount || 0
      stats.todayIncome = res.data.todayIncome || 0
      stats.monthIncome = res.data.monthIncome || 0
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
  loadOrderList()
}

/**
 * 筛选条件变化
 */
const handleFilterChange = () => {
  pagination.currentPage = 1
  loadOrderList()
}

/**
 * 时间范围变化
 */
const handleDateChange = () => {
  pagination.currentPage = 1
  loadOrderList()
}

/**
 * 重置筛选条件
 */
const resetFilters = () => {
  searchQuery.value = ''
  filters.status = ''
  filters.paymentMethod = ''
  dateRange.value = []
  pagination.currentPage = 1
  loadOrderList()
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
  loadOrderList()
}

/**
 * 当前页变化
 */
const handleCurrentChange = (page) => {
  pagination.currentPage = page
  loadOrderList()
}

// ==================== 订单操作 ====================

/**
 * 显示订单详情
 */
const showOrderDetail = (order) => {
  currentOrder.value = order
  detailVisible.value = true
}

/**
 * 处理退款操作 - 显示退款弹窗
 */
const handleRefund = (order) => {
  currentRefundOrder.value = order
  refundForm.reason = ''
  refundVisible.value = true
}

/**
 * 确认退款
 */
const confirmRefund = async () => {
  if (!refundForm.reason?.trim()) {
    ElMessage.warning('请输入退款原因')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要为订单「${currentRefundOrder.value.orderNo}」退款 ¥${(currentRefundOrder.value.amount || 0).toFixed(2)} 吗？`,
      '确认退款',
      {
        confirmButtonText: '确认退款',
        cancelButtonText: '取消',
        type: 'warning',
        distinguishCancelAndClose: true
      }
    )

    submitLoading.value = true
    const res = await request.post(`/admin/purchases/${currentRefundOrder.value.id}/refund`, {
      reason: refundForm.reason.trim()
    })

    if (res.code === 200 || res.code === 204) {
      ElMessage.success('退款成功')
      refundVisible.value = false
      loadOrderList()
      loadStats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('退款失败:', error)
      ElMessage.error('退款失败，请稍后重试')
    }
  } finally {
    submitLoading.value = false
  }
}

/**
 * 删除单个订单
 */
const handleDelete = async (order) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除订单「${order.orderNo}」吗？<br/><strong style="color: red;">此操作不可恢复！</strong>`,
      '删除订单',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'error',
        dangerouslyUseHTMLString: true,
        distinguishCancelAndClose: true
      }
    )

    const res = await request.delete(`/admin/orders/${order.id}`)

    if (res.code === 200 || res.code === 204) {
      ElMessage.success('删除成功')
      loadOrderList()
      loadStats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除订单失败:', error)
      ElMessage.error('删除订单失败')
    }
  }
}

/**
 * 批量删除订单
 */
const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要删除的订单')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedIds.value.length} 个订单吗？<br/><strong style="color: red;">此操作不可恢复！</strong>`,
      '批量删除订单',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'error',
        dangerouslyUseHTMLString: true
      }
    )

    const res = await request.delete('/admin/orders', {
      data: { ids: selectedIds.value }
    })

    if (res.code === 200 || res.code === 204) {
      ElMessage.success(`成功删除 ${selectedIds.value.length} 个订单`)
      selectedIds.value = []
      loadOrderList()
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
  loadOrderList()
  loadStats()
})
</script>

<style scoped>
/* ==================== 页面布局 ==================== */
.order-management {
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

.stat-icon.today {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.income {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.month {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.total {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

/* ==================== 状态分布 ==================== */
.status-distribution-row {
  margin-bottom: 20px;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.status-distribution {
  display: flex;
  gap: 40px;
  flex-wrap: wrap;
}

.status-item {
  flex: 1;
  min-width: 250px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.status-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.status-count {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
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
  min-width: 260px;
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

.username {
  font-size: 13px;
  color: #303133;
  font-weight: 500;
}

.novel-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.amount {
  font-weight: 600;
  color: #F56C6C;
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

/* ==================== 订单详情弹窗 ==================== */
.order-detail {
  padding: 10px 0;
}

.amount-large {
  font-size: 18px;
  font-weight: 700;
  color: #F56C6C;
}

/* ==================== 退款表单 ==================== */
.refund-form {
  padding: 10px 0;
}

/* ==================== 响应式设计 ==================== */
@media screen and (max-width: 1200px) {
  .stats-row .el-col {
    margin-bottom: 12px;
  }

  .status-distribution {
    gap: 20px;
  }

  .status-item {
    min-width: 200px;
  }
}

@media screen and (max-width: 768px) {
  .order-management {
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

  .status-distribution {
    flex-direction: column;
  }

  .status-item {
    width: 100%;
  }

  .el-table .el-table__cell {
    padding: 8px 4px;
  }
}
</style>

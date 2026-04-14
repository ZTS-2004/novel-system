<template>
  <div class="financial-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><Money /></el-icon>
        财务管理
      </h2>
      <p class="page-desc">
        平台财务数据总览、充值记录管理、提现审核与财务报表
      </p>
    </div>

    <!-- 财务概览卡片 -->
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
                ¥{{ formatMoney(stats.totalIncome) }}
              </div>
              <div class="stat-label">
                总收入
              </div>
            </div>
            <div class="stat-icon total">
              <el-icon><Coin /></el-icon>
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
                ¥{{ formatMoney(stats.todayIncome) }}
              </div>
              <div class="stat-label">
                今日收入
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
                ¥{{ formatMoney(stats.monthIncome) }}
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
                ¥{{ formatMoney(stats.pendingSettlement) }}
              </div>
              <div class="stat-label">
                待结算金额
              </div>
            </div>
            <div class="stat-icon pending">
              <el-icon><Clock /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第二行财务概览 -->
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
                ¥{{ formatMoney(stats.withdrawnAmount) }}
              </div>
              <div class="stat-label">
                已提现金额
              </div>
            </div>
            <div class="stat-icon withdrawn">
              <el-icon><Postcard /></el-icon>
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
                ¥{{ formatMoney(stats.totalRecharge) }}
              </div>
              <div class="stat-label">
                充值总额
              </div>
            </div>
            <div class="stat-icon recharge">
              <el-icon><Wallet /></el-icon>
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
                ¥{{ formatMoney(stats.totalRefund) }}
              </div>
              <div class="stat-label">
                退款总额
              </div>
            </div>
            <div class="stat-icon refund">
              <el-icon><RefreshLeft /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主内容区 - Tabs切换 -->
    <el-tabs
      v-model="activeTab"
      type="border-card"
      class="main-tabs"
    >
      <!-- 充值记录 Tab -->
      <el-tab-pane name="recharge">
        <template #label>
          <span class="tab-label">
            充值记录
            <el-badge
              :value="rechargeList.length"
              :max="999"
              class="tab-badge"
            />
          </span>
        </template>

        <!-- 筛选栏 -->
        <div class="filter-bar">
          <div class="filter-left">
            <el-input
              v-model="rechargeSearchQuery"
              placeholder="搜索订单号/用户名"
              clearable
              prefix-icon="Search"
              style="width: 260px"
              @clear="loadRechargeList"
              @keyup.enter="loadRechargeList"
            />
            <el-select
              v-model="rechargeFilters.status"
              placeholder="状态筛选"
              clearable
              style="width: 140px"
              @change="loadRechargeList"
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
                label="已失败"
                value="FAILED"
              />
              <el-option
                label="已退款"
                value="REFUNDED"
              />
            </el-select>
            <el-select
              v-model="rechargeFilters.paymentMethod"
              placeholder="支付方式"
              clearable
              style="width: 130px"
              @change="loadRechargeList"
            >
              <el-option
                label="全部方式"
                value=""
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
            <el-date-picker
              v-model="rechargeDateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 260px"
              @change="loadRechargeList"
            />
          </div>
          <div class="filter-right">
            <el-button
              type="primary"
              icon="Search"
              @click="loadRechargeList"
            >
              查询
            </el-button>
            <el-button
              icon="Refresh"
              @click="resetRechargeFilters"
            >
              重置
            </el-button>
          </div>
        </div>

        <!-- 充值记录表格 -->
        <el-table
          v-loading="rechargeLoading"
          :data="rechargeList"
          border
          stripe
          style="margin-top: 16px"
        >
          <el-table-column
            prop="orderNo"
            label="订单号"
            min-width="200"
            show-overflow-tooltip
          >
            <template #default="{ row }">
              <el-text type="primary">
                {{ row.orderNo }}
              </el-text>
            </template>
          </el-table-column>
          <el-table-column
            label="用户"
            width="140"
            align="center"
          >
            <template #default="{ row }">
              {{ row.username || '未知用户' }}
            </template>
          </el-table-column>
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
          <el-table-column
            prop="status"
            label="状态"
            width="100"
            align="center"
          >
            <template #default="{ row }">
              <el-tag
                :type="getRechargeStatusTagType(row.status)"
                effect="dark"
              >
                {{ getRechargeStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            prop="createdAt"
            label="时间"
            width="170"
            align="center"
          >
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column
            label="操作"
            width="120"
            align="center"
            fixed="right"
          >
            <template #default="{ row }">
              <el-button
                v-if="row.status === 'PAID'"
                type="warning"
                link
                size="small"
                icon="RefreshLeft"
                @click="handleRechargeRefund(row)"
              >
                退款
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="rechargePagination.currentPage"
            v-model:page-size="rechargePagination.pageSize"
            :page-sizes="[15, 30, 50]"
            :total="rechargePagination.total"
            layout="total, sizes, prev, pager, next"
            background
            @size-change="handleRechargeSizeChange"
            @current-change="handleRechargeCurrentChange"
          />
        </div>
      </el-tab-pane>

      <!-- 提现审核 Tab -->
      <el-tab-pane name="withdrawal">
        <template #label>
          <span class="tab-label">
            提现审核
            <el-badge
              :value="withdrawalStats.pendingCount"
              :hidden="!withdrawalStats.pendingCount"
              :max="99"
              class="tab-badge"
            />
          </span>
        </template>

        <!-- 提现统计卡片 -->
        <el-row
          :gutter="16"
          class="withdrawal-stats-row"
        >
          <el-col :span="8">
            <div class="withdrawal-stat-item pending-stat">
              <div class="stat-num">
                {{ withdrawalStats.pendingCount || 0 }}
              </div>
              <div class="stat-text">
                待审核
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="withdrawal-stat-item approved-stat">
              <div class="stat-num">
                {{ withdrawalStats.approvedCount || 0 }}
              </div>
              <div class="stat-text">
                已通过
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="withdrawal-stat-item rejected-stat">
              <div class="stat-num">
                {{ withdrawalStats.rejectedCount || 0 }}
              </div>
              <div class="stat-text">
                已驳回
              </div>
            </div>
          </el-col>
        </el-row>

        <!-- 筛选栏 -->
        <div class="filter-bar">
          <div class="filter-left">
            <el-input
              v-model="withdrawalSearchQuery"
              placeholder="搜索申请人/手机号"
              clearable
              prefix-icon="Search"
              style="width: 240px"
              @clear="loadWithdrawalList"
              @keyup.enter="loadWithdrawalList"
            />
            <el-select
              v-model="withdrawalFilters.status"
              placeholder="审核状态"
              clearable
              style="width: 140px"
              @change="loadWithdrawalList"
            >
              <el-option
                label="全部状态"
                value=""
              />
              <el-option
                label="待审核"
                value="PENDING"
              />
              <el-option
                label="已通过"
                value="APPROVED"
              />
              <el-option
                label="已驳回"
                value="REJECTED"
              />
            </el-select>
          </div>
          <div class="filter-right">
            <el-button
              type="primary"
              icon="Search"
              @click="loadWithdrawalList"
            >
              查询
            </el-button>
            <el-button
              icon="Refresh"
              @click="resetWithdrawalFilters"
            >
              重置
            </el-button>
          </div>
        </div>

        <!-- 提现申请表格 -->
        <el-table
          v-loading="withdrawalLoading"
          :data="withdrawalList"
          border
          stripe
          style="margin-top: 16px"
        >
          <el-table-column
            label="申请人"
            width="140"
            align="center"
          >
            <template #default="{ row }">
              <div class="user-cell">
                <el-avatar
                  :size="32"
                  :src="getUserAvatar(row.avatar)"
                  :icon="UserFilled"
                />
                <span>{{ row.username || '未知用户' }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column
            prop="amount"
            label="提现金额"
            width="110"
            align="center"
          >
            <template #default="{ row }">
              <span class="amount">¥{{ (row.amount || 0).toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column
            prop="bankName"
            label="银行/账户"
            min-width="150"
            show-overflow-tooltip
          >
            <template #default="{ row }">
              {{ row.bankName || '-' }} / {{ row.accountNo ? maskAccountNo(row.accountNo) : '-' }}
            </template>
          </el-table-column>
          <el-table-column
            prop="status"
            label="状态"
            width="100"
            align="center"
          >
            <template #default="{ row }">
              <el-tag
                :type="getWithdrawalStatusTagType(row.status)"
                effect="dark"
              >
                {{ getWithdrawalStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            prop="createdAt"
            label="申请时间"
            width="170"
            align="center"
          >
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column
            label="操作"
            width="200"
            align="center"
            fixed="right"
          >
            <template #default="{ row }">
              <template v-if="row.status === 'PENDING'">
                <el-button
                  type="success"
                  link
                  size="small"
                  icon="Select"
                  @click="handleApproveWithdrawal(row)"
                >
                  通过
                </el-button>
                <el-button
                  type="danger"
                  link
                  size="small"
                  icon="CloseBold"
                  @click="showRejectDialog(row)"
                >
                  驳回
                </el-button>
              </template>
              <el-text
                v-else
                type="info"
                size="small"
              >
                -
              </el-text>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="withdrawalPagination.currentPage"
            v-model:page-size="withdrawalPagination.pageSize"
            :page-sizes="[15, 30, 50]"
            :total="withdrawalPagination.total"
            layout="total, sizes, prev, pager, next"
            background
            @size-change="handleWithdrawalSizeChange"
            @current-change="handleWithdrawalCurrentChange"
          />
        </div>
      </el-tab-pane>

      <!-- 财务报表 Tab -->
      <el-tab-pane name="report">
        <template #label>
          <span class="tab-label">
            财务报表
          </span>
        </template>

        <div class="chart-container">
          <el-row :gutter="20">
            <!-- 月度收支趋势图 -->
            <el-col :span="24">
              <el-card
                shadow="hover"
                class="chart-card"
              >
                <template #header>
                  <div class="card-header">
                    <span>月度收支趋势</span>
                    <el-radio-group
                      v-model="trendRange"
                      size="small"
                      @change="loadTrendChart"
                    >
                      <el-radio-button label="6">
                        近6个月
                      </el-radio-button>
                      <el-radio-button label="12">
                        近12个月
                      </el-radio-button>
                    </el-radio-group>
                  </div>
                </template>
                <div
                  ref="trendChartRef"
                  class="chart-box"
                />
              </el-card>
            </el-col>
          </el-row>

          <el-row
            :gutter="20"
            style="margin-top: 20px"
          >
            <!-- 支付方式占比饼图 -->
            <el-col :span="12">
              <el-card
                shadow="hover"
                class="chart-card"
              >
                <template #header>
                  <div class="card-header">
                    <span>支付方式占比</span>
                  </div>
                </template>
                <div
                  ref="pieChartRef"
                  class="chart-box"
                />
              </el-card>
            </el-col>

            <!-- 收支对比柱状图 -->
            <el-col :span="12">
              <el-card
                shadow="hover"
                class="chart-card"
              >
                <template #header>
                  <div class="card-header">
                    <span>收支对比</span>
                  </div>
                </template>
                <div
                  ref="barChartRef"
                  class="chart-box"
                />
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 驳回原因弹窗 -->
    <el-dialog
      v-model="rejectVisible"
      title="驳回提现申请"
      width="480px"
      destroy-on-close
    >
      <div
        v-if="currentRejectWithdrawal"
        class="reject-form"
      >
        <el-alert
          title="驳回后需重新提交申请，请谨慎操作！"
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
          <el-descriptions-item label="申请人">
            {{ currentRejectWithdrawal.username }}
          </el-descriptions-item>
          <el-descriptions-item label="提现金额">
            <span class="amount-large">¥{{ (currentRejectWithdrawal.amount || 0).toFixed(2) }}</span>
          </el-descriptions-item>
        </el-descriptions>

        <el-form
          :model="rejectForm"
          label-width="80px"
        >
          <el-form-item
            label="驳回原因"
            required
          >
            <el-input
              v-model="rejectForm.reason"
              type="textarea"
              :rows="4"
              placeholder="请输入驳回原因（必填）"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="rejectVisible = false">
          取消
        </el-button>
        <el-button
          type="danger"
          :loading="submitLoading"
          :disabled="!rejectForm.reason?.trim()"
          @click="confirmReject"
        >
          确认驳回
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Money,
  Coin,
  Calendar,
  TrendCharts,
  Clock,
  Postcard,
  Wallet,
  RefreshLeft,
  UserFilled,
  Search,
  Select,
  CloseBold
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

// ==================== 响应式数据 ====================
const activeTab = ref('recharge')

// 统计数据
const stats = reactive({
  totalIncome: 0,
  todayIncome: 0,
  monthIncome: 0,
  pendingSettlement: 0,
  withdrawnAmount: 0,
  totalRecharge: 0,
  totalRefund: 0
})

// 充值记录相关
const rechargeLoading = ref(false)
const rechargeList = ref([])
const rechargeSearchQuery = ref('')
const rechargeFilters = reactive({
  status: '',
  paymentMethod: ''
})
const rechargeDateRange = ref([])
const rechargePagination = reactive({
  currentPage: 1,
  pageSize: 15,
  total: 0
})

// 提现审核相关
const withdrawalLoading = ref(false)
const withdrawalList = ref([])
const withdrawalSearchQuery = ref('')
const withdrawalFilters = reactive({
  status: ''
})
const withdrawalPagination = reactive({
  currentPage: 1,
  pageSize: 15,
  total: 0
})
const withdrawalStats = reactive({
  pendingCount: 0,
  approvedCount: 0,
  rejectedCount: 0
})

// 弹窗控制
const rejectVisible = ref(false)
const submitLoading = ref(false)
const currentRejectWithdrawal = ref(null)
const rejectForm = reactive({
  reason: ''
})

// 图表相关
const trendChartRef = ref(null)
const pieChartRef = ref(null)
const barChartRef = ref(null)
let trendChartInstance = null
let pieChartInstance = null
let barChartInstance = null
const trendRange = ref('12')

// ==================== 工具函数 ====================
/**
 * 格式化金额显示
 */
const formatMoney = (num) => {
  if (!num && num !== 0) return '0.00'
  return Number(num).toFixed(2)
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
 * 遮蔽账号中间部分
 */
const maskAccountNo = (accountNo) => {
  if (!accountNo || accountNo.length <= 8) return accountNo
  const start = accountNo.substring(0, 4)
  const end = accountNo.substring(accountNo.length - 4)
  const middle = '*'.repeat(Math.min(accountNo.length - 8, 10))
  return start + middle + end
}

/**
 * 获取支付方式标签类型
 */
const getPaymentMethodTagType = (method) => {
  const methodMap = {
    ALIPAY: 'success',
    WECHAT: 'success',
    BALANCE: ''
  }
  return methodMap[method] || 'info'
}

/**
 * 获取支付方式标签文本
 */
const getPaymentMethodLabel = (method) => {
  const methodMap = {
    ALIPAY: '支付宝',
    WECHAT: '微信支付',
    BALANCE: '余额支付'
  }
  return methodMap[method] || method || '-'
}

/**
 * 获取充值状态标签类型
 */
const getRechargeStatusTagType = (status) => {
  const statusMap = {
    PENDING: 'warning',
    PAID: 'success',
    FAILED: 'danger',
    REFUNDED: 'info'
  }
  return statusMap[status] || 'info'
}

/**
 * 获取充值状态标签文本
 */
const getRechargeStatusLabel = (status) => {
  const statusMap = {
    PENDING: '待支付',
    PAID: '已支付',
    FAILED: '已失败',
    REFUNDED: '已退款'
  }
  return statusMap[status] || status
}

/**
 * 获取提现状态标签类型
 */
const getWithdrawalStatusTagType = (status) => {
  const statusMap = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger'
  }
  return statusMap[status] || 'info'
}

/**
 * 获取提现状态标签文本
 */
const getWithdrawalStatusLabel = (status) => {
  const statusMap = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回'
  }
  return statusMap[status] || status
}

// ==================== 数据加载 ====================

/**
 * 加载财务统计数据
 */
const loadFinanceStats = async () => {
  try {
    const res = await request.get('/admin/stats', {
      params: { type: 'finance' }
    })
    if (res.code === 200 && res.data) {
      stats.totalIncome = res.data.totalIncome || 0
      stats.todayIncome = res.data.todayIncome || 0
      stats.monthIncome = res.data.monthIncome || 0
      stats.pendingSettlement = res.data.pendingSettlement || 0
      stats.withdrawnAmount = res.data.withdrawnAmount || 0
      stats.totalRecharge = res.data.totalRecharge || 0
      stats.totalRefund = res.data.totalRefund || 0
    }
  } catch (error) {
    console.error('加载财务统计失败:', error)
    ElMessage.error('加载财务统计数据失败')
  }
}

/**
 * 加载充值记录列表
 */
const loadRechargeList = async () => {
  rechargeLoading.value = true
  try {
    const params = {
      page: rechargePagination.currentPage,
      size: rechargePagination.pageSize,
      keyword: rechargeSearchQuery.value.trim(),
      status: rechargeFilters.status || undefined,
      paymentMethod: rechargeFilters.paymentMethod || undefined
    }

    // 处理时间范围
    if (rechargeDateRange.value && rechargeDateRange.value.length === 2) {
      params.startDate = rechargeDateRange.value[0]
      params.endDate = rechargeDateRange.value[1]
    }

    // 移除空值参数
    Object.keys(params).forEach(key => {
      if (params[key] === undefined || params[key] === '') {
        delete params[key]
      }
    })

    const res = await request.get('/admin/recharges', { params })

    if (res.code === 200 && res.data) {
      rechargeList.value = res.data.records || res.data.list || res.data.content || []
      rechargePagination.total = res.data.total || 0

      // 更新统计
      if (res.data.stats) {
        stats.totalRecharge = res.data.stats.totalRecharge || stats.totalRecharge
      }
    }
  } catch (error) {
    console.error('加载充值记录失败:', error)
    ElMessage.error('加载充值记录失败')
  } finally {
    rechargeLoading.value = false
  }
}

/**
 * 重置充值筛选条件
 */
const resetRechargeFilters = () => {
  rechargeSearchQuery.value = ''
  rechargeFilters.status = ''
  rechargeFilters.paymentMethod = ''
  rechargeDateRange.value = []
  rechargePagination.currentPage = 1
  loadRechargeList()
}

/**
 * 加载提现申请列表
 */
const loadWithdrawalList = async () => {
  withdrawalLoading.value = true
  try {
    const params = {
      page: withdrawalPagination.currentPage,
      size: withdrawalPagination.pageSize,
      keyword: withdrawalSearchQuery.value.trim(),
      status: withdrawalFilters.status || undefined
    }

    Object.keys(params).forEach(key => {
      if (params[key] === undefined || params[key] === '') {
        delete params[key]
      }
    })

    const res = await request.get('/admin/withdrawals', { params })

    if (res.code === 200 && res.data) {
      withdrawalList.value = res.data.records || res.data.list || res.data.content || []
      withdrawalPagination.total = res.data.total || 0

      // 更新提现统计
      if (res.data.stats) {
        withdrawalStats.pendingCount = res.data.stats.pendingCount || 0
        withdrawalStats.approvedCount = res.data.stats.approvedCount || 0
        withdrawalStats.rejectedCount = res.data.stats.rejectedCount || 0
      }
    }
  } catch (error) {
    console.error('加载提现列表失败:', error)
    ElMessage.error('加载提现列表失败')
  } finally {
    withdrawalLoading.value = false
  }
}

/**
 * 重置提现筛选条件
 */
const resetWithdrawalFilters = () => {
  withdrawalSearchQuery.value = ''
  withdrawalFilters.status = ''
  withdrawalPagination.currentPage = 1
  loadWithdrawalList()
}

// ==================== 分页事件处理 ====================

/**
 * 充值分页大小变化
 */
const handleRechargeSizeChange = (size) => {
  rechargePagination.pageSize = size
  rechargePagination.currentPage = 1
  loadRechargeList()
}

/**
 * 充值当前页变化
 */
const handleRechargeCurrentChange = (page) => {
  rechargePagination.currentPage = page
  loadRechargeList()
}

/**
 * 提现分页大小变化
 */
const handleWithdrawalSizeChange = (size) => {
  withdrawalPagination.pageSize = size
  withdrawalPagination.currentPage = 1
  loadWithdrawalList()
}

/**
 * 提现当前页变化
 */
const handleWithdrawalCurrentChange = (page) => {
  withdrawalPagination.currentPage = page
  loadWithdrawalList()
}

// ==================== 操作处理 ====================

/**
 * 处理充值退款
 */
const handleRechargeRefund = async (record) => {
  try {
    await ElMessageBox.confirm(
      `确定要为充值订单「${record.orderNo}」退款 ¥${(record.amount || 0).toFixed(2)} 吗？`,
      '确认退款',
      {
        confirmButtonText: '确认退款',
        cancelButtonText: '取消',
        type: 'warning',
        distinguishCancelAndClose: true
      }
    )

    submitLoading.value = true
    const res = await request.post(`/admin/recharges/${record.id}/refund`)

    if (res.code === 200 || res.code === 204) {
      ElMessage.success('退款成功')
      loadRechargeList()
      loadFinanceStats()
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
 * 显示驳回弹窗
 */
const showRejectDialog = (withdrawal) => {
  currentRejectWithdrawal.value = withdrawal
  rejectForm.reason = ''
  rejectVisible.value = true
}

/**
 * 确认驳回提现
 */
const confirmReject = async () => {
  if (!rejectForm.reason?.trim()) {
    ElMessage.warning('请输入驳回原因')
    return
  }

  try {
    submitLoading.value = true
    const res = await request.patch(`/admin/withdrawals/${currentRejectWithdrawal.value.id}`, {
      status: 'REJECTED',
      reason: rejectForm.reason.trim()
    })

    if (res.code === 200 || res.code === 204) {
      ElMessage.success('已驳回该提现申请')
      rejectVisible.value = false
      loadWithdrawalList()
      loadFinanceStats()
    }
  } catch (error) {
    console.error('驳回失败:', error)
    ElMessage.error('驳回失败，请稍后重试')
  } finally {
    submitLoading.value = false
  }
}

/**
 * 通过提现申请
 */
const handleApproveWithdrawal = async (withdrawal) => {
  try {
    await ElMessageBox.confirm(
      `确定要通过「${withdrawal.username}」的提现申请 ¥${(withdrawal.amount || 0).toFixed(2)} 吗？`,
      '确认通过',
      {
        confirmButtonText: '确认通过',
        cancelButtonText: '取消',
        type: 'success',
        distinguishCancelAndClose: true
      }
    )

    submitLoading.value = true
    const res = await request.patch(`/admin/withdrawals/${withdrawal.id}`, {
      status: 'APPROVED'
    })

    if (res.code === 200 || res.code === 204) {
      ElMessage.success('已通过提现申请')
      loadWithdrawalList()
      loadFinanceStats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审批失败:', error)
      ElMessage.error('审批失败，请稍后重试')
    }
  } finally {
    submitLoading.value = false
  }
}

// ==================== ECharts 图表 ====================

/**
 * 初始化趋势图表
 */
const initTrendChart = async () => {
  await nextTick()
  if (!trendChartRef.value) return

  trendChartInstance = echarts.init(trendChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['收入', '支出'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '12%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: [],
      axisLabel: {
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      name: '金额（元）'
    },
    series: [
      {
        name: '收入',
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        lineStyle: { color: '#409EFF', width: 3 },
        itemStyle: { color: '#409EFF' },
        data: []
      },
      {
        name: '支出',
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 108, 108, 0.3)' },
            { offset: 1, color: 'rgba(245, 108, 108, 0.05)' }
          ])
        },
        lineStyle: { color: '#F56C6C', width: 3 },
        itemStyle: { color: '#F56C6C' },
        data: []
      }
    ]
  }

  trendChartInstance.setOption(option)
  loadTrendChartData()
}

/**
 * 加载趋势图数据
 */
const loadTrendChartData = async () => {
  try {
    const months = parseInt(trendRange.value)
    const res = await request.get('/admin/stats/trend', {
      params: { months }
    })

    if (res.code === 200 && res.data) {
      const monthsData = res.data.months || []
      const incomeData = res.data.income || []
      const expenseData = res.data.expense || []

      trendChartInstance.setOption({
        xAxis: { data: monthsData },
        series: [
          { data: incomeData },
          { data: expenseData }
        ]
      })
    }
  } catch (error) {
    console.error('加载趋势数据失败:', error)
    // 使用模拟数据
    const months = parseInt(trendRange.value)
    const now = new Date()
    const monthsArr = []
    const incomeArr = []
    const expenseArr = []

    for (let i = months - 1; i >= 0; i--) {
      const d = new Date(now.getFullYear(), now.getMonth() - i, 1)
      monthsArr.push(`${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`)
      incomeArr.push((Math.random() * 50000 + 10000).toFixed(2))
      expenseArr.push((Math.random() * 30000 + 5000).toFixed(2))
    }

    trendChartInstance.setOption({
      xAxis: { data: monthsArr },
      series: [
        { data: incomeArr },
        { data: expenseArr }
      ]
    })
  }
}

/**
 * 加载趋势图（供外部调用）
 */
const loadTrendChart = () => {
  loadTrendChartData()
}

/**
 * 初始化饼图
 */
const initPieChart = async () => {
  await nextTick()
  if (!pieChartRef.value) return

  pieChartInstance = echarts.init(pieChartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: ¥{c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center'
    },
    series: [
      {
        name: '支付方式',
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
            fontSize: 18,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: 0, name: '余额支付', itemStyle: { color: '#909399' } },
          { value: 0, name: '支付宝', itemStyle: { color: '#1677FF' } },
          { value: 0, name: '微信支付', itemStyle: { color: '#07C160' } }
        ]
      }
    ]
  }

  pieChartInstance.setOption(option)
  loadPieChartData()
}

/**
 * 加载饼图数据
 */
const loadPieChartData = async () => {
  try {
    const res = await request.get('/admin/stats/payment-distribution')

    if (res.code === 200 && res.data) {
      pieChartInstance.setOption({
        series: [{
          data: [
            { value: res.data.balance || 0, name: '余额支付' },
            { value: res.data.alipay || 0, name: '支付宝' },
            { value: res.data.wechat || 0, name: '微信支付' }
          ]
        }]
      })
    }
  } catch (error) {
    console.error('加载支付分布数据失败:', error)
    // 使用模拟数据
    pieChartInstance.setOption({
      series: [{
        data: [
          { value: Math.floor(Math.random() * 30000 + 10000), name: '余额支付' },
          { value: Math.floor(Math.random() * 50000 + 20000), name: '支付宝' },
          { value: Math.floor(Math.random() * 40000 + 15000), name: '微信支付' }
        ]
      }]
    })
  }
}

/**
 * 初始化柱状图
 */
const initBarChart = async () => {
  await nextTick()
  if (!barChartRef.value) return

  barChartInstance = echarts.init(barChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['充值收入', '提现支出', '退款'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: {
      type: 'value',
      name: '金额（元）'
    },
    series: [
      {
        name: '充值收入',
        type: 'bar',
        stack: 'total',
        itemStyle: { color: '#67C23A' },
        data: [0, 0, 0, 0, 0, 0]
      },
      {
        name: '提现支出',
        type: 'bar',
        stack: 'total',
        itemStyle: { color: '#E6A23C' },
        data: [0, 0, 0, 0, 0, 0]
      },
      {
        name: '退款',
        type: 'bar',
        stack: 'total',
        itemStyle: { color: '#F56C6C' },
        data: [0, 0, 0, 0, 0, 0]
      }
    ]
  }

  barChartInstance.setOption(option)
  loadBarChartData()
}

/**
 * 加载柱状图数据
 */
const loadBarChartData = async () => {
  try {
    const res = await request.get('/admin/stats/comparison')

    if (res.code === 200 && res.data) {
      barChartInstance.setOption({
        xAxis: { data: res.data.months || [] },
        series: [
          { data: res.data.recharge || [] },
          { data: res.data.withdrawal || [] },
          { data: res.data.refund || [] }
        ]
      })
    }
  } catch (error) {
    console.error('加载对比数据失败:', error)
    // 使用模拟数据
    barChartInstance.setOption({
      series: [
        { data: Array.from({ length: 6 }, () => (Math.random() * 50000 + 10000).toFixed(2)) },
        { data: Array.from({ length: 6 }, () => (Math.random() * 20000 + 5000).toFixed(2)) },
        { data: Array.from({ length: 6 }, () => (Math.random() * 5000 + 500).toFixed(2)) }
      ]
    })
  }
}

/**
 * 监听Tab切换，初始化对应图表
 */
watch(activeTab, async (newVal) => {
  if (newVal === 'report') {
    await nextTick()
    setTimeout(() => {
      initTrendChart()
      initPieChart()
      initBarChart()
    }, 100)
  }
})

/**
 * 窗口大小变化时重新渲染图表
 */
const handleResize = () => {
  trendChartInstance?.resize()
  pieChartInstance?.resize()
  barChartInstance?.resize()
}

// ==================== 生命周期 ====================

onMounted(() => {
  loadFinanceStats()
  loadRechargeList()
  loadWithdrawalList()

  window.addEventListener('resize', handleResize)
})
</script>

<style scoped>
/* ==================== 页面布局 ==================== */
.financial-management {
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
  color: #E6A23C;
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
  font-size: 28px;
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
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  color: white;
}

.stat-icon.total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.today {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.month {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.pending {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-icon.withdrawn {
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
}

.stat-icon.recharge {
  background: linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%);
}

.stat-icon.refund {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

/* ==================== Tabs ==================== */
.main-tabs {
  margin-bottom: 20px;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 8px;
}

.tab-badge {
  margin-left: 4px;
}

/* ==================== 筛选区域 ==================== */
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #ebeef5;
}

.filter-left {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
  flex: 1;
}

.filter-right {
  display: flex;
  gap: 8px;
}

/* ==================== 表格样式 ==================== */
.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: center;
}

.amount {
  font-weight: 600;
  color: #E6A23C;
}

.amount-large {
  font-size: 18px;
  font-weight: 700;
  color: #F56C6C;
}

.action-group {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 4px;
}

/* ==================== 提现统计 ==================== */
.withdrawal-stats-row {
  margin: 16px 0;
}

.withdrawal-stat-item {
  text-align: center;
  padding: 20px;
  border-radius: 8px;
  color: white;
}

.withdrawal-stat-item .stat-num {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 4px;
}

.withdrawal-stat-item .stat-text {
  font-size: 14px;
  opacity: 0.9;
}

.pending-stat {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.approved-stat {
  background: linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%);
}

.rejected-stat {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

/* ==================== 分页 ==================== */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 20px;
}

/* ==================== 图表区域 ==================== */
.chart-container {
  padding: 10px 0;
}

.chart-card {
  margin-bottom: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.chart-box {
  width: 100%;
  height: 380px;
}

/* ==================== 驳回表单 ==================== */
.reject-form {
  padding: 10px 0;
}

/* ==================== 响应式设计 ==================== */
@media screen and (max-width: 1200px) {
  .stats-row .el-col {
    margin-bottom: 12px;
  }

  .chart-box {
    height: 320px;
  }
}

@media screen and (max-width: 768px) {
  .financial-management {
    padding: 12px;
  }

  .page-title {
    font-size: 20px;
  }

  .stat-value {
    font-size: 22px;
  }

  .stat-icon {
    width: 44px;
    height: 44px;
    font-size: 20px;
  }

  .filter-bar {
    flex-direction: column;
  }

  .filter-left {
    width: 100%;
    flex-direction: column;
  }

  .filter-left > * {
    width: 100% !important;
  }

  .filter-right {
    width: 100%;
    justify-content: flex-start;
  }

  .chart-box {
    height: 280px;
  }

  .withdrawal-stats-row .el-col {
    margin-bottom: 12px;
  }

  .el-table .el-table__cell {
    padding: 8px 4px;
  }
}
</style>

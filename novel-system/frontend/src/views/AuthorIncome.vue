<template>
  <div class="author-income-container">
    <!-- 顶部导航栏 -->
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
        <span class="page-tag">收益管理</span>
        <div class="header-actions">
          <el-button
            text
            class="nav-btn"
            @click="$router.push('/author')"
          >
            <el-icon><Notebook /></el-icon>
            作者中心
          </el-button>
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
      <!-- 收益概览卡片 -->
      <section class="overview-section">
        <div class="section-header">
          <h2 class="section-title">
            收益概览
          </h2>
          <el-button
            :icon="Refresh"
            size="small"
            circle
            @click="loadIncomeStats"
          />
        </div>
        <div class="stats-grid">
          <div class="stat-card total-card">
            <div class="stat-icon total">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ formatMoney(incomeStats.totalIncome) }}</span>
              <span class="stat-label">总收入</span>
            </div>
            <span class="stat-hint">可提现 + 冻结金额</span>
          </div>
          <div class="stat-card month-card">
            <div class="stat-icon month">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ formatMoney(incomeStats.monthIncome) }}</span>
              <span class="stat-label">本月收入</span>
            </div>
          </div>
          <div class="stat-card pending-card">
            <div class="stat-icon pending">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ formatMoney(incomeStats.pendingAmount) }}</span>
              <span class="stat-label">待结算金额</span>
            </div>
          </div>
          <div class="stat-card withdrawn-card">
            <div class="stat-icon withdrawn">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ formatMoney(incomeStats.withdrawnAmount) }}</span>
              <span class="stat-label">累计已提现</span>
            </div>
          </div>
        </div>

        <!-- 可用余额与快捷操作 -->
        <div class="balance-bar">
          <div class="balance-left">
            <span class="balance-label">可用余额：</span>
            <span class="balance-amount">{{ formatMoney(incomeStats.availableBalance) }}</span>
          </div>
          <div class="balance-right">
            <el-button
              type="primary"
              @click="openWithdrawDialog"
            >
              <el-icon><CreditCard /></el-icon>
              申请提现
            </el-button>
          </div>
        </div>
      </section>

      <!-- Tab 切换：收益明细 / 提现管理 / 收益报表 -->
      <el-tabs
        v-model="activeTab"
        class="income-tabs"
        @tab-change="handleTabChange"
      >
        <!-- Tab 1：收益明细 -->
        <el-tab-pane
          label="收益明细"
          name="records"
        >
          <div class="tab-content">
            <!-- 筛选条件 -->
            <div class="filter-bar">
              <el-date-picker
                v-model="recordFilter.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                size="default"
                style="width: 260px"
                @change="handleRecordSearch"
              />
              <el-select
                v-model="recordFilter.type"
                placeholder="收益类型"
                clearable
                style="width: 140px"
                @change="handleRecordSearch"
              >
                <el-option
                  label="订阅收入"
                  value="SUBSCRIPTION"
                />
                <el-option
                  label="打赏收入"
                  value="TIP"
                />
                <el-option
                  label="月票收入"
                  value="MONTHLY_TICKET"
                />
              </el-select>
              <el-select
                v-model="recordFilter.status"
                placeholder="状态"
                clearable
                style="width: 120px"
                @change="handleRecordSearch"
              >
                <el-option
                  label="待结算"
                  value="PENDING"
                />
                <el-option
                  label="已完成"
                  value="COMPLETED"
                />
              </el-select>
            </div>

            <!-- 收益记录列表 -->
            <div class="records-list">
              <el-table
                v-loading="recordsLoading"
                :data="incomeRecords"
                stripe
                style="width: 100%"
              >
                <el-table-column
                  prop="novelTitle"
                  label="作品名称"
                  min-width="140"
                  show-overflow-tooltip
                />
                <el-table-column
                  prop="chapterTitle"
                  label="章节名"
                  min-width="140"
                  show-overflow-tooltip
                >
                  <template #default="{ row }">
                    {{ row.chapterTitle || '-' }}
                  </template>
                </el-table-column>
                <el-table-column
                  prop="readerName"
                  label="读者昵称"
                  min-width="110"
                  show-overflow-tooltip
                />
                <el-table-column
                  prop="type"
                  label="类型"
                  width="100"
                >
                  <template #default="{ row }">
                    <el-tag
                      :type="getRecordTypeTagType(row.type)"
                      size="small"
                    >
                      {{ getRecordTypeText(row.type) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column
                  prop="amount"
                  label="金额"
                  width="120"
                  align="right"
                >
                  <template #default="{ row }">
                    <span class="amount-text income">+{{ formatMoney(row.amount) }}</span>
                  </template>
                </el-table-column>
                <el-table-column
                  prop="createTime"
                  label="时间"
                  width="170"
                />
                <el-table-column
                  prop="status"
                  label="状态"
                  width="90"
                >
                  <template #default="{ row }">
                    <el-tag
                      :type="getStatusTagType(row.status)"
                      size="small"
                    >
                      {{ getStatusText(row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
              <div
                v-if="recordPagination.total > 0"
                class="pagination-wrap"
              >
                <el-pagination
                  v-model:current-page="recordPagination.current"
                  v-model:page-size="recordPagination.size"
                  :total="recordPagination.total"
                  :page-sizes="[10, 20, 50]"
                  layout="total, sizes, prev, pager, next"
                  background
                  @current-change="loadIncomeRecords"
                  @size-change="loadIncomeRecords"
                />
              </div>
              <el-empty
                v-else-if="!recordsLoading"
                description="暂无收益记录"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- Tab 2：提现管理 -->
        <el-tab-pane
          label="提现管理"
          name="withdrawals"
        >
          <div class="tab-content">
            <!-- 提现规则说明 -->
            <el-alert
              title="提现规则"
              type="info"
              :closable="false"
              show-icon
              class="withdraw-rules-alert"
            >
              <template #default>
                <ul class="rules-list">
                  <li>最低提现金额：<strong>￥100.00</strong></li>
                  <li>手续费：<strong>1%</strong></li>
                  <li>到账时间：<strong>1-3 个工作日</strong></li>
                  <li>每日最多申请 <strong>3</strong> 次提现</li>
                </ul>
              </template>
            </el-alert>

            <!-- 提现历史统计 -->
            <div class="withdraw-stats-row">
              <div class="withdraw-stat-item">
                <span class="ws-label">累计提现次数</span>
                <span class="ws-value">{{ withdrawalStats.totalCount || 0 }} 次</span>
              </div>
              <div class="withdraw-stat-item">
                <span class="ws-label">累计提现金额</span>
                <span class="ws-value">{{ formatMoney(withdrawalStats.totalAmount || 0) }}</span>
              </div>
              <div class="withdraw-stat-item">
                <span class="ws-label">审核中</span>
                <span class="ws-value warning">{{ withdrawalStats.pendingCount || 0 }} 笔</span>
              </div>
              <div class="withdraw-stat-item">
                <span class="ws-label">已到账</span>
                <span class="ws-value success">{{ withdrawalStats.completedCount || 0 }} 笔</span>
              </div>
            </div>

            <!-- 提现记录列表 -->
            <div class="withdrawal-list">
              <h3 class="sub-title">
                提现记录
              </h3>
              <el-table
                v-loading="withdrawalsLoading"
                :data="withdrawalRecords"
                stripe
                style="width: 100%"
              >
                <el-table-column
                  prop="orderNo"
                  label="订单号"
                  min-width="180"
                  show-overflow-tooltip
                />
                <el-table-column
                  prop="amount"
                  label="提现金额"
                  width="130"
                  align="right"
                >
                  <template #default="{ row }">
                    <span class="amount-text withdraw">{{ formatMoney(row.amount) }}</span>
                  </template>
                </el-table-column>
                <el-table-column
                  prop="fee"
                  label="手续费"
                  width="100"
                  align="right"
                >
                  <template #default="{ row }">
                    -{{ formatMoney(row.fee || 0) }}
                  </template>
                </el-table-column>
                <el-table-column
                  prop="realAmount"
                  label="实际到账"
                  width="130"
                  align="right"
                >
                  <template #default="{ row }">
                    <span class="amount-text">{{ formatMoney(row.realAmount || (row.amount - (row.fee || 0))) }}</span>
                  </template>
                </el-table-column>
                <el-table-column
                  prop="bankCard"
                  label="银行卡尾号"
                  width="120"
                >
                  <template #default="{ row }">
                    ****{{ row.bankCardLast4 || '****' }}
                  </template>
                </el-table-column>
                <el-table-column
                  prop="status"
                  label="状态"
                  width="100"
                >
                  <template #default="{ row }">
                    <el-tag
                      :type="getWithdrawStatusTagType(row.status)"
                      size="small"
                    >
                      {{ getWithdrawStatusText(row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column
                  prop="createTime"
                  label="申请时间"
                  width="170"
                />
                <el-table-column
                  label="操作"
                  width="80"
                  fixed="right"
                >
                  <template #default="{ row }">
                    <el-button
                      v-if="row.status === 'REJECTED' && row.rejectReason"
                      text
                      type="danger"
                      size="small"
                      @click="showRejectReason(row)"
                    >
                      原因
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <div
                v-if="withdrawalPagination.total > 0"
                class="pagination-wrap"
              >
                <el-pagination
                  v-model:current-page="withdrawalPagination.current"
                  v-model:page-size="withdrawalPagination.size"
                  :total="withdrawalPagination.total"
                  :page-sizes="[10, 20, 50]"
                  layout="total, sizes, prev, pager, next"
                  background
                  @current-change="loadWithdrawalRecords"
                  @size-change="loadWithdrawalRecords"
                />
              </div>
              <el-empty
                v-else-if="!withdrawalsLoading"
                description="暂无提现记录"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- Tab 3：收益报表 -->
        <el-tab-pane
          label="收益报表"
          name="report"
        >
          <div class="tab-content">
            <div class="report-grid">
              <!-- 月度收益柱状图 -->
              <div class="chart-card">
                <h3 class="sub-title">
                  近6个月收益趋势
                </h3>
                <div
                  ref="monthlyChartRef"
                  class="chart-container"
                />
              </div>
              <!-- 收入构成饼图 -->
              <div class="chart-card">
                <h3 class="sub-title">
                  收入构成分析
                </h3>
                <div
                  ref="pieChartRef"
                  class="chart-container"
                />
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </main>

    <!-- 申请提现弹窗 -->
    <el-dialog
      v-model="showWithdrawDialog"
      title="申请提现"
      width="520px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="withdrawFormRef"
        :model="withdrawForm"
        :rules="withdrawRules"
        label-position="top"
      >
        <el-form-item label="可用余额">
          <div class="available-balance-display">
            <span class="big-balance">{{ formatMoney(incomeStats.availableBalance) }}</span>
            <span class="balance-unit">元</span>
          </div>
        </el-form-item>
        <el-form-item
          label="提现金额"
          prop="amount"
        >
          <el-input-number
            v-model="withdrawForm.amount"
            :min="100"
            :max="Number(incomeStats.availableBalance) || 999999"
            :precision="2"
            :step="100"
            controls-position="right"
            style="width: 100%"
            placeholder="请输入提现金额"
          />
          <div class="form-tip">
            最低提现 ￥100，手续费 1%
          </div>
        </el-form-item>
        <el-form-item
          label="真实姓名"
          prop="realName"
        >
          <el-input
            v-model="withdrawForm.realName"
            placeholder="请输入与银行卡一致的真实姓名"
            maxlength="20"
          />
        </el-form-item>
        <el-form-item
          label="开户银行"
          prop="bankName"
        >
          <el-input
            v-model="withdrawForm.bankName"
            placeholder="如：中国工商银行"
            maxlength="30"
          />
        </el-form-item>
        <el-form-item
          label="银行卡号"
          prop="bankCard"
        >
          <el-input
            v-model="withdrawForm.bankCard"
            placeholder="请输入银行卡号"
            maxlength="25"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showWithdrawDialog = false">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="withdrawLoading"
          @click="handleSubmitWithdraw"
        >
          确认提交
        </el-button>
      </template>
    </el-dialog>

    <!-- 驳回原因弹窗 -->
    <el-dialog
      v-model="showRejectDialog"
      title="驳回原因"
      width="420px"
    >
      <p class="reject-reason-text">
        {{ currentRejectReason }}
      </p>
      <template #footer>
        <el-button @click="showRejectDialog = false">
          知道了
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  HomeFilled,
  Notebook,
  SwitchButton,
  Wallet,
  Calendar,
  Clock,
  Money,
  CreditCard,
  Refresh
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import request from '@/utils/request'
import { API } from '@/utils/request'
import { useUserStore } from '@/stores/user'
import AppLogo from '@/components/AppLogo.vue'

const router = useRouter()
const userStore = useUserStore()

/* ==================== 数据定义 ==================== */

// 收益统计数据
const incomeStats = reactive({
  totalIncome: 0,         // 总收入
  monthIncome: 0,         // 本月收入
  pendingAmount: 0,       // 待结算金额
  withdrawnAmount: 0,     // 累计已提现
  availableBalance: 0     // 可用余额
})

// 当前激活的 Tab
const activeTab = ref('records')

// ---------- 收益明细 ----------
const recordsLoading = ref(false)
const incomeRecords = ref([])
const recordFilter = reactive({
  dateRange: null,
  type: '',
  status: ''
})
const recordPagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// ---------- 提现管理 ----------
const withdrawalsLoading = ref(false)
const withdrawalRecords = ref([])
const withdrawalStats = reactive({
  totalCount: 0,
  totalAmount: 0,
  pendingCount: 0,
  completedCount: 0
})
const withdrawalPagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// ---------- 提现弹窗 ----------
const showWithdrawDialog = ref(false)
const withdrawLoading = ref(false)
const withdrawFormRef = ref(null)
const withdrawForm = reactive({
  amount: null,
  realName: '',
  bankName: '',
  bankCard: ''
})
const withdrawRules = {
  amount: [
    { required: true, message: '请输入提现金额', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (!value || value < 100) {
          callback(new Error('最低提现金额为 100 元'))
        } else if (value > Number(incomeStats.availableBalance)) {
          callback(new Error('提现金额不能超过可用余额'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度 2-20 个字符', trigger: 'blur' }
  ],
  bankName: [
    { required: true, message: '请输入开户银行', trigger: 'blur' },
    { min: 2, max: 30, message: '请正确填写开户银行', trigger: 'blur' }
  ],
  bankCard: [
    { required: true, message: '请输入银行卡号', trigger: 'blur' },
    {
      pattern: /^[0-9]{16,25}$/,
      message: '银行卡号格式不正确（16-25 位数字）',
      trigger: 'blur'
    }
  ]
}

// ---------- 驳回原因 ----------
const showRejectDialog = ref(false)
const currentRejectReason = ref('')

// ---------- ECharts 图表实例 ----------
let monthlyChartInstance = null
let pieChartInstance = null
const monthlyChartRef = ref(null)
const pieChartRef = ref(null)

/* ==================== API 调用方法 ==================== */

/** 加载收益统计 */
const loadIncomeStats = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.author.income?.stats?.path || '/authors/income/stats'
    })
    if (res.data) {
      Object.assign(incomeStats, res.data)
    }
  } catch (error) {
    console.error('加载收益统计失败', error)
    // 接口不存在时使用模拟数据，方便前端调试展示
    Object.assign(incomeStats, {
      totalIncome: 12856.50,
      monthIncome: 2380.00,
      pendingAmount: 680.30,
      withdrawnAmount: 8576.20,
      availableBalance: 3600.00
    })
  }
}

/** 加载收益明细列表 */
const loadIncomeRecords = async () => {
  recordsLoading.value = true
  try {
    const params = {
      page: recordPagination.current,
      size: recordPagination.size
    }
    if (recordFilter.dateRange && recordFilter.dateRange.length === 2) {
      params.startDate = recordFilter.dateRange[0]
      params.endDate = recordFilter.dateRange[1]
    }
    if (recordFilter.type) params.type = recordFilter.type
    if (recordFilter.status) params.status = recordFilter.status

    const res = await request({
      method: 'GET',
      url: API.author.income?.records?.path || '/authors/income/records',
      params
    })
    const data = res.data
    if (data) {
      incomeRecords.value = data.records || data.list || []
      recordPagination.total = data.total || 0
    }
  } catch (error) {
    console.error('加载收益明细失败', error)
    // 使用模拟数据便于调试
    incomeRecords.value = generateMockRecords()
    recordPagination.total = 36
  } finally {
    recordsLoading.value = false
  }
}

/** 加载提现记录 */
const loadWithdrawalRecords = async () => {
  withdrawalsLoading.value = true
  try {
    const params = {
      page: withdrawalPagination.current,
      size: withdrawalPagination.size
    }
    const res = await request({
      method: 'GET',
      url: API.author.income?.withdrawals?.path || '/authors/me/income/withdrawals',
      params
    })
    const data = res.data
    if (data) {
      withdrawalRecords.value = data.records || data.list || []
      withdrawalPagination.total = data.total || 0
    }
  } catch (error) {
    console.error('加载提现记录失败', error)
    withdrawalRecords.value = generateMockWithdrawals()
    withdrawalPagination.total = 8
  } finally {
    withdrawalsLoading.value = false
  }
}

/** 加载提现统计 */
const loadWithdrawalStats = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.author.income?.withdrawalStats?.path || '/authors/me/income/withdrawals/stats'
    })
    if (res.data) {
      Object.assign(withdrawalStats, res.data)
    }
  } catch (error) {
    console.error('加载提现统计失败', error)
    Object.assign(withdrawalStats, {
      totalCount: 12,
      totalAmount: 8576.20,
      pendingCount: 1,
      completedCount: 9
    })
  }
}

/** 提交提现申请 */
const handleSubmitWithdraw = async () => {
  if (!withdrawFormRef.value) return
  try {
    await withdrawFormRef.value.validate()
    withdrawLoading.value = true

    const fee = Math.round(withdrawForm.amount * 0.01 * 100) / 100
    await request({
      method: 'POST',
      url: API.author.income?.withdraw?.path || '/authors/income/withdraw',
      data: {
        amount: withdrawForm.amount,
        realName: withdrawForm.realName,
        bankName: withdrawForm.bankName,
        bankCard: withdrawForm.bankCard,
        fee
      }
    })

    ElMessage.success('提现申请已提交，请等待审核')
    showWithdrawDialog.value = false
    resetWithdrawForm()
    loadIncomeStats()
    if (activeTab.value === 'withdrawals') {
      loadWithdrawalRecords()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '提交失败，请重试')
    }
  } finally {
    withdrawLoading.value = false
  }
}

/* ==================== 辅助方法 ==================== */

/** 打开提现弹窗 */
const openWithdrawDialog = () => {
  resetWithdrawForm()
  showWithdrawDialog.value = true
}

/** 重置提现表单 */
const resetWithdrawForm = () => {
  withdrawForm.amount = null
  withdrawForm.realName = ''
  withdrawForm.bankName = ''
  withdrawForm.bankCard = ''
  withdrawFormRef.value?.resetFields()
}

/** Tab 切换时加载数据 */
const handleTabChange = (tab) => {
  if (tab === 'records') {
    loadIncomeRecords()
  } else if (tab === 'withdrawals') {
    loadWithdrawalRecords()
    loadWithdrawalStats()
  } else if (tab === 'report') {
    nextTick(() => initCharts())
  }
}

/** 筛选条件变化时重新查询 */
const handleRecordSearch = () => {
  recordPagination.current = 1
  loadIncomeRecords()
}

/** 显示驳回原因 */
const showRejectReason = (row) => {
  currentRejectReason.value = row.rejectReason || '未提供驳回原因'
  showRejectDialog.value = true
}

/** 格式化金额（千分位） */
const formatMoney = (val) => {
  const num = Number(val) || 0
  return num.toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

/** 收益类型 -> 文本 */
const getRecordTypeText = (type) => {
  const map = {
    SUBSCRIPTION: '订阅',
    TIP: '打赏',
    MONTHLY_TICKET: '月票'
  }
  return map[type] || type || '-'
}

/** 收益类型 -> tag 类型 */
const getRecordTypeTagType = (type) => {
  const map = {
    SUBSCRIPTION: '',
    TIP: 'danger',
    MONTHLY_TICKET: 'warning'
  }
  return map[type] || 'info'
}

/** 收益状态 -> 文本 */
const getStatusText = (status) => {
  const map = {
    PENDING: '待结算',
    COMPLETED: '已完成',
    FAILED: '失败'
  }
  return map[status] || status || '-'
}

/** 收益状态 -> tag 颜色 */
const getStatusTagType = (status) => {
  const map = {
    PENDING: 'warning',   // 橙色 - 待处理
    COMPLETED: 'success', // 绿色 - 已完成
    FAILED: 'danger'      // 红色 - 失败
  }
  return map[status] || 'info'
}

/** 提现状态 -> 文本 */
const getWithdrawStatusText = (status) => {
  const map = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回',
    PAID: '已到账'
  }
  return map[status] || status || '-'
}

/** 提现状态 -> tag 颜色 */
const getWithdrawStatusTagType = (status) => {
  const map = {
    PENDING: 'warning',   // 橙色 - 待处理
    APPROVED: '',         // 默认 - 已通过
    REJECTED: 'danger',   // 红色 - 已拒绝
    PAID: 'success'       // 绿色 - 已到账
  }
  return map[status] || 'info'
}

/** 退出登录 */
const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出')
  router.push('/login')
}

/* ==================== ECharts 图表 ==================== */

/** 初始化图表 */
const initCharts = () => {
  initMonthlyChart()
  initPieChart()
}

/** 月度收益趋势图 */
const initMonthlyChart = () => {
  if (!monthlyChartRef.value) return
  if (monthlyChartInstance) {
    monthlyChartInstance.dispose()
  }

  monthlyChartInstance = echarts.init(monthlyChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br/>收入：￥{c}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '12%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['6月前', '5月前', '4月前', '3月前', '2月前', '本月'],
      axisLine: { lineStyle: { color: '#D4CFC7' } },
      axisLabel: { color: '#7A7A7A', fontSize: 11 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: '#7A7A7A', fontSize: 11 },
      splitLine: { lineStyle: { color: '#F0EBE3', type: 'dashed' } }
    },
    series: [{
      type: 'bar',
      barWidth: '40%',
      data: [1680, 2150, 1890, 2420, 2080, 2380],
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#2D5A47' },
          { offset: 1, color: '#8B9A6D' }
        ])
      },
      emphasis: {
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#1B4332' },
            { offset: 1, color: '#A8B892' }
          ])
        }
      }
    }]
  }

  monthlyChartInstance.setOption(option)
}

/** 收入构成饼图 */
const initPieChart = () => {
  if (!pieChartRef.value) return
  if (pieChartInstance) {
    pieChartInstance.dispose()
  }

  pieChartInstance = echarts.init(pieChartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}：￥{c} ({d}%)'
    },
    legend: {
      bottom: '2%',
      left: 'center',
      textStyle: { color: '#7A7A7A', fontSize: 11 },
      itemWidth: 14,
      itemHeight: 14,
      itemGap: 16
    },
    series: [{
      type: 'pie',
      radius: ['42%', '68%'],
      center: ['50%', '46%'],
      avoidLabelOverlap: true,
      itemStyle: {
        borderRadius: 6,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: {
          show: true,
          fontSize: 13,
          fontWeight: 'bold',
          color: '#1A1A1A'
        }
      },
      data: [
        { value: 8620, name: '订阅收入', itemStyle: { color: '#1B4332' } },
        { value: 2850, name: '打赏收入', itemStyle: { color: '#C84B31' } },
        { value: 1386, name: '月票收入', itemStyle: { color: '#D4A017' } }
      ]
    }]
  }

  pieChartInstance.setOption(option)
}

/** 监听窗口大小变化重绘图表 */
const handleResize = () => {
  monthlyChartInstance?.resize()
  pieChartInstance?.resize()
}

/* ==================== 模拟数据（接口不可用时用于调试） ==================== */

const generateMockRecords = () => {
  const types = ['SUBSCRIPTION', 'TIP', 'MONTHLY_TICKET']
  const novels = ['斗破苍穹', '凡人修仙传', '完美世界', '遮天', '武动乾坤']
  const chapters = ['第一章 初入江湖', '第二章 奇遇', '第三章 突破', '第四章 大战', '第五章 归来']
  const readers = ['书虫小明', '夜读人', '追更党', '小说迷', '墨香客']

  return Array.from({ length: 10 }, (_, i) => ({
    id: i + 1,
    novelTitle: novels[i % novels.length],
    chapterTitle: chapters[i % chapters.length],
    readerName: readers[i % readers.length],
    type: types[i % types.length],
    amount: (Math.random() * 200 + 10).toFixed(2),
    createTime: `2026-${String(4 - Math.floor(i / 10)).padStart(2, '0')}-${String((i % 28) + 1).padStart(2, '0')} ${String(10 + (i % 10)).padStart(2, '0')}:${String(i * 3 % 60).padStart(2, '0')}:00`,
    status: i % 4 === 0 ? 'PENDING' : 'COMPLETED'
  }))
}

const generateMockWithdrawals = () => {
  const statuses = ['PAID', 'PENDING', 'REJECTED', 'APPROVED', 'PAID', 'PAID', 'PAID', 'REJECTED']
  const reasons = ['', '', '银行卡信息有误，请核实后重新申请', '', '', '', '', '开户行信息不完整']

  return Array.from({ length: 8 }, (_, i) => ({
    id: i + 1,
    orderNo: `WD${Date.now().toString().slice(-8)}${String(i + 1).padStart(4, '0')}`,
    amount: (Math.random() * 3000 + 100).toFixed(2),
    fee: (Math.random() * 30 + 1).toFixed(2),
    realAmount: 0,
    bankCardLast4: String(Math.floor(Math.random() * 9000 + 1000)),
    status: statuses[i],
    createTime: `2026-${String(4 - Math.floor(i / 4)).padStart(2, '0')}-${String((i % 28) + 1).padStart(2, '0')} 14:${String(i * 5 % 60).padStart(2, '0')}:00`,
    rejectReason: reasons[i]
  }))
}

/* ==================== 生命周期 ==================== */

onMounted(async () => {
  // 权限校验
  if (!userStore.isAuthor && !userStore.isAdmin) {
    router.push('/user')
    return
  }

  await Promise.all([
    loadIncomeStats(),
    loadIncomeRecords(),
    loadWithdrawalRecords()
  ])

  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  monthlyChartInstance?.dispose()
  pieChartInstance?.dispose()
})
</script>

<style scoped>
.author-income-container {
  min-height: 100vh;
  background: var(--color-bg-primary);
}

/* ========== 顶部导航 ========== */
.header {
  background: var(--color-bg-secondary);
  border-bottom: 1px solid var(--color-border);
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

.page-tag {
  font-size: 11px;
  color: var(--color-text-tertiary);
  background: var(--color-bg-primary);
  padding: 2px 8px;
  border-radius: 4px;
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
}

.nav-btn:hover {
  color: var(--color-ink);
}

.logout-btn {
  color: var(--color-text-tertiary);
}

.main-content {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

/* ========== 收益概览 ========== */
.overview-section {
  margin-bottom: 18px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
  margin-bottom: 12px;
}

.stat-card {
  background: var(--color-bg-secondary);
  border-radius: 8px;
  padding: 14px;
  display: flex;
  align-items: center;
  gap: 10px;
  border: 1px solid var(--color-border-light);
  position: relative;
}

.stat-icon {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.stat-icon.total {
  background: rgba(27, 67, 50, 0.08);
  color: var(--color-ink);
}
.stat-icon.month {
  background: rgba(139, 154, 109, 0.15);
  color: var(--color-bamboo);
}
.stat-icon.pending {
  background: rgba(212, 160, 23, 0.12);
  color: var(--color-warning);
}
.stat-icon.withdrawn {
  background: rgba(74, 124, 150, 0.1);
  color: var(--color-info);
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  font-variant-numeric: tabular-nums;
}

.stat-label {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

.stat-hint {
  position: absolute;
  bottom: 6px;
  right: 10px;
  font-size: 9px;
  color: var(--color-text-muted);
}

/* 余额条 */
.balance-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, var(--color-ink), var(--color-ink-light));
  border-radius: 8px;
  padding: 14px 20px;
  color: white;
}

.balance-left {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.balance-label {
  font-size: 13px;
  opacity: 0.85;
}

.balance-amount {
  font-size: 22px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

/* ========== Tabs ========== */
.income-tabs {
  --el-tabs-header-height: 44px;
}

.income-tabs :deep(.el-tabs__header) {
  background: var(--color-bg-secondary);
  border-radius: 8px 8px 0 0;
  border: 1px solid var(--color-border-light);
  border-bottom: none;
  padding: 0 16px;
}

.income-tabs :deep(.el-tabs__item) {
  height: 44px;
  line-height: 44px;
  font-weight: 500;
  font-size: 13px;
  color: var(--color-text-secondary);
  padding: 0 20px;
}

.income-tabs :deep(.el-tabs__item.is-active) {
  color: var(--color-ink);
  font-weight: 600;
}

.income-tabs :deep(.el-tabs__active-bar) {
  height: 3px;
  background: var(--color-ink);
  border-radius: 2px;
}

.tab-content {
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border-light);
  border-top: none;
  border-radius: 0 0 8px 8px;
  padding: 16px;
}

/* ========== 筛选栏 ========== */
.filter-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

/* ========== 表格样式 ========== */
.records-list,
.withdrawal-list {
  min-height: 200px;
}

.sub-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 12px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 14px;
}

.amount-text {
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}
.amount-text.income {
  color: var(--color-success);
}
.amount-text.withdraw {
  color: var(--color-vermilion);
}

/* ========== 提现管理 ========== */
.withdraw-rules-alert {
  margin-bottom: 14px;
  border-radius: 6px;
}

.rules-list {
  margin: 6px 0 0;
  padding-left: 18px;
  list-style: disc;
}

.rules-list li {
  font-size: 12px;
  line-height: 1.8;
  color: var(--color-text-secondary);
}

.rules-list strong {
  color: var(--color-ink);
}

.withdraw-stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
  margin-bottom: 18px;
}

.withdraw-stat-item {
  background: var(--color-bg-tertiary);
  border-radius: 6px;
  padding: 12px 14px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.ws-label {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

.ws-value {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  font-variant-numeric: tabular-nums;
}
.ws-value.warning {
  color: var(--color-warning);
}
.ws-value.success {
  color: var(--color-success);
}

/* ========== 提现弹窗 ========== */
.available-balance-display {
  display: flex;
  align-items: baseline;
  gap: 4px;
  padding: 10px 14px;
  background: var(--color-bg-tertiary);
  border-radius: 6px;
}

.big-balance {
  font-size: 26px;
  font-weight: 700;
  color: var(--color-ink);
  font-variant-numeric: tabular-nums;
}

.balance-unit {
  font-size: 13px;
  color: var(--color-text-tertiary);
}

.form-tip {
  font-size: 11px;
  color: var(--color-text-muted);
  margin-top: 4px;
}

.reject-reason-text {
  font-size: 13px;
  line-height: 1.7;
  color: var(--color-text-secondary);
  white-space: pre-line;
}

/* ========== 报表图表 ========== */
.report-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.chart-card {
  background: var(--color-bg-tertiary);
  border-radius: 8px;
  padding: 16px;
  border: 1px solid var(--color-border-light);
}

.chart-container {
  width: 100%;
  height: 320px;
}

/* ========== 响应式 ========== */
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .stat-card {
    padding: 10px;
  }

  .stat-hint {
    display: none;
  }

  .balance-bar {
    flex-direction: column;
    gap: 10px;
    text-align: center;
  }

  .withdraw-stats-row {
    grid-template-columns: repeat(2, 1fr);
  }

  .report-grid {
    grid-template-columns: 1fr;
  }

  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-bar .el-select,
  .filter-bar .el-date-picker {
    width: 100% !important;
  }
}

@media (max-width: 480px) {
  .stats-grid {
    grid-template-columns: 1fr 1fr;
    gap: 8px;
  }

  .stat-icon {
    width: 32px;
    height: 32px;
    font-size: 16px;
  }

  .stat-value {
    font-size: 15px;
  }

  .main-content {
    padding: 12px;
  }

  .chart-container {
    height: 260px;
  }
}
</style>

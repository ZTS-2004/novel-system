<template>
  <div class="recharge-container">
    <!-- 页面头部导航 -->
    <header class="recharge-header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/home')">
          <AppLogo title="墨韵" subtitle="书阁" />
        </div>
        <div class="header-actions">
          <el-button text class="nav-btn" @click="$router.push('/home')">
            <el-icon><HomeFilled /></el-icon>
            首页
          </el-button>
          <el-button text class="nav-btn" @click="$router.push('/user')">
            <el-icon><User /></el-icon>
            个人中心
          </el-button>
          <el-button text class="nav-btn vip-nav" @click="$router.push('/user/vip')">
            <el-icon><Star /></el-icon>
            VIP
          </el-button>
          <NotificationBell />
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="recharge-main">
      <!-- 余额展示卡片 -->
      <section class="balance-section">
        <div class="balance-card">
          <div class="balance-info">
            <span class="balance-label">我的书币余额</span>
            <div class="balance-value-row">
              <span class="balance-value">{{ balance }}</span>
              <span class="balance-unit">书币</span>
            </div>
            <div v-if="balanceDetail" class="balance-detail">
              <span class="detail-item">充值: {{ balanceDetail.rechargeBalance || 0 }}</span>
              <span class="detail-divider">|</span>
              <span class="detail-item">赠送: {{ balanceDetail.giftBalance || 0 }}</span>
            </div>
          </div>
          <div class="balance-icon">
            <el-icon :size="48">
              <Wallet />
            </el-icon>
          </div>
        </div>
      </section>

      <!-- 充值套餐选择 -->
      <section class="package-section">
        <h2 class="section-title">选择充值金额</h2>
        <div class="package-grid">
          <div
            v-for="pkg in rechargePackages"
            :key="pkg.amount"
            :class="['package-card', { selected: selectedPackage === pkg.amount, recommended: pkg.recommended }]"
            @click="selectPackage(pkg.amount)"
          >
            <div v-if="pkg.recommended" class="recommend-tag">推荐</div>
            <div class="package-price">
              <span class="price-symbol">&yen;</span>
              <span class="price-value">{{ pkg.price }}</span>
            </div>
            <div class="package-coins">
              <span class="coins-value">{{ pkg.amount }}</span>
              <span class="coins-unit">书币</span>
            </div>
            <div v-if="pkg.bonus > 0" class="package-bonus">+{{ pkg.bonus }} 赠送</div>
            <div v-else class="package-no-bonus">无赠送</div>
          </div>
        </div>

        <!-- 自定义金额输入 -->
        <div class="custom-amount-section">
          <div class="custom-amount-header">
            <span class="custom-label">自定义金额</span>
            <span class="custom-hint">最低 &yen;6 起</span>
          </div>
          <div class="custom-amount-input">
            <el-input
              v-model="customAmount"
              type="number"
              placeholder="请输入自定义金额"
              :min="6"
              @input="handleCustomInput"
            >
              <template #prefix>
                <span class="input-prefix">&yen;</span>
              </template>
              <template #append>
                <span class="input-suffix">元</span>
              </template>
            </el-input>
            <div v-if="customAmount && customAmount >= 6" class="amount-preview">
              预计获得：
              <strong>{{ Math.floor(customAmount * 10) }}</strong>
              书币
            </div>
          </div>
        </div>
      </section>

      <!-- 支付方式选择 -->
      <section class="payment-section">
        <h2 class="section-title">选择支付方式</h2>
        <div class="payment-options">
          <div :class="['payment-option', { selected: paymentMethod === 'alipay' }]" @click="paymentMethod = 'alipay'">
            <div class="payment-icon alipay">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path
                  d="M19.5 3h-15A1.5 1.5 0 003 4.5v15A1.5 1.5 0 004.5 21h15a1.5 1.5 0 001.5-1.5v-15A1.5 1.5 0 0019.5 3zm-6.75 11.25c-2.49 0-4.5-2.01-4.5-4.5s2.01-4.5 4.5-4.5 4.5 2.01 4.5 4.5-2.01 4.5-4.5 4.5z"
                />
              </svg>
            </div>
            <span class="payment-name">支付宝</span>
            <el-icon v-if="paymentMethod === 'alipay'" class="check-icon">
              <Check />
            </el-icon>
          </div>
          <div :class="['payment-option', { selected: paymentMethod === 'wechat' }]" @click="paymentMethod = 'wechat'">
            <div class="payment-icon wechat">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path
                  d="M8.691 2.188C3.891 2.188 0 5.476 0 9.53c0 2.212 1.17 4.203 3.002 5.55a.59.59 0 01.213.665l-.39 1.48c-.019.07-.048.141-.048.213 0 .163.13.295.29.295a.32.32 0 00.167-.054l1.903-1.114a.864.864 0 01.717-.098 10.16 10.16 0 002.837.403c.276 0 .543-.027.811-.05-.857-2.578.157-4.972 1.932-6.446 1.703-1.415 3.882-1.98 5.853-1.838-.576-3.583-4.196-6.348-8.596-6.348zM5.785 5.991c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 01-1.162 1.178A1.17 1.17 0 014.623 7.17c0-.651.52-1.18 1.162-1.18zm5.813 0c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 01-1.162 1.178 1.17 1.17 0 01-1.162-1.178c0-.651.52-1.18 1.162-1.18zm5.34 2.867c-1.797-.052-3.746.512-5.28 1.786-1.72 1.428-2.687 3.72-1.78 6.22.942 2.453 3.666 4.229 6.884 4.229.826 0 1.622-.12 2.361-.336a.722.722 0 01.598.082l1.584.926a.272.272 0 00.14.047c.134 0 .24-.111.24-.247 0-.06-.023-.118-.038-.177l-.327-1.233a.582.582 0 01-.023-.156.49.49 0 01.201-.398C23.024 18.48 24 16.82 24 14.98c0-3.21-2.931-5.837-7.062-6.122zm-2.036 2.84c.535 0 .969.44.969.982a.976.976 0 01-.969.983.976.976 0 01-.969-.983c0-.542.434-.982.97-.982zm4.072 0c.535 0 .969.44.969.982a.976.976 0 01-.97.983.976.976 0 01-.968-.983c0-.542.434-.982.969-.982z"
                />
              </svg>
            </div>
            <span class="payment-name">微信支付</span>
            <el-icon v-if="paymentMethod === 'wechat'" class="check-icon">
              <Check />
            </el-icon>
          </div>
        </div>
      </section>

      <!-- 充值按钮 -->
      <section class="action-section">
        <div class="order-summary">
          <span class="summary-label">订单金额：</span>
          <span class="summary-price">&yen;{{ currentPrice }}</span>
          <span class="summary-coins">= {{ currentCoins }} 书币</span>
          <span v-if="currentBonus > 0" class="summary-bonus">+{{ currentBonus }} 赠送</span>
        </div>
        <el-button
          type="primary"
          size="large"
          class="recharge-submit-btn"
          :loading="recharging"
          :disabled="!canRecharge"
          @click="handleRecharge"
        >
          <template v-if="recharging">处理中...</template>
          <template v-else>立即充值</template>
        </el-button>
        <p class="recharge-tips">
          <el-icon><InfoFilled /></el-icon>
          充值即表示您同意《用户服务协议》，充值金额不可退款
        </p>
      </section>

      <!-- 充值记录列表 -->
      <section class="history-section">
        <div class="history-header">
          <h2 class="section-title">最近充值记录</h2>
          <el-button text type="primary" size="small" @click="$router.push('/user')">查看全部</el-button>
        </div>

        <div v-loading="historyLoading" class="history-content">
          <div v-if="!historyLoading && rechargeHistory.length === 0" class="empty-state">
            <el-empty description="暂无充值记录">
              <el-button type="primary" @click="scrollToPackages">去充值</el-button>
            </el-empty>
          </div>
          <div v-else class="history-list">
            <div v-for="record in rechargeHistory" :key="record.id" class="history-item">
              <div class="history-left">
                <div class="history-icon" :class="getStatusClass(record.status)">
                  <el-icon v-if="record.status === 1">
                    <SuccessFilled />
                  </el-icon>
                  <el-icon v-else-if="record.status === 0">
                    <Loading />
                  </el-icon>
                  <el-icon v-else>
                    <CircleCloseFilled />
                  </el-icon>
                </div>
                <div class="history-info">
                  <div class="history-amount">
                    +{{ record.amount }} 书币
                    <span v-if="record.bonus" class="history-bonus">(+{{ record.bonus }} 赠送)</span>
                  </div>
                  <div class="history-time">
                    {{ formatTime(record.createTime) }}
                  </div>
                </div>
              </div>
              <div class="history-right">
                <el-tag :type="getStatusLabelType(record.status)" size="small" effect="light" round>
                  {{ getStatusText(record.status) }}
                </el-tag>
                <span class="history-order-no">{{ record.orderNo?.slice(-8) || '-' }}</span>
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>

    <!-- 充值结果弹窗 -->
    <el-dialog
      v-model="showResultDialog"
      :title="rechargeResult.success ? '充值成功' : '充值失败'"
      width="400px"
      class="result-dialog"
      :close-on-click-modal="false"
      :show-close="true"
    >
      <div class="result-content">
        <div :class="['result-icon', rechargeResult.success ? 'success' : 'fail']">
          <el-icon v-if="rechargeResult.success" :size="48">
            <CircleCheckFilled />
          </el-icon>
          <el-icon v-else :size="48">
            <CircleCloseFilled />
          </el-icon>
        </div>
        <h3 class="result-title">
          {{ rechargeResult.success ? '恭喜！充值成功' : '抱歉，充值失败' }}
        </h3>
        <div v-if="rechargeResult.success" class="result-detail">
          <p>充值金额：&yen;{{ rechargeResult.price }} 元</p>
          <p>获得书币：+{{ rechargeResult.coins }} 书币</p>
          <p v-if="rechargeResult.bonus > 0" class="bonus-text">赠送书币：+{{ rechargeResult.bonus }} 书币</p>
          <p class="new-balance">
            当前余额：
            <strong>{{ rechargeResult.newBalance }}</strong>
            书币
          </p>
        </div>
        <div v-else class="result-detail fail-detail">
          <p>{{ rechargeResult.message || '支付过程中出现问题，请稍后重试' }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="showResultDialog = false">
          {{ rechargeResult.success ? '完成' : '关闭' }}
        </el-button>
        <el-button v-if="rechargeResult.success" type="primary" @click="goToContinue">继续充值</el-button>
        <el-button v-else type="primary" @click="retryRecharge">重新尝试</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
  import { ref, reactive, computed, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import {
    HomeFilled,
    User,
    Wallet,
    Check,
    InfoFilled,
    SuccessFilled,
    CircleCloseFilled,
    CircleCheckFilled,
    Loading,
  } from '@element-plus/icons-vue'
  import request, { API } from '@/utils/request'
  import { useUserStore } from '@/stores/user'
  import AppLogo from '@/components/AppLogo.vue'
  import NotificationBell from '@/components/NotificationBell.vue'

  const router = useRouter()
  const userStore = useUserStore()

  // ==================== 数据定义 ====================

  // 余额相关
  const balance = ref(0)
  const balanceDetail = ref(null)

  // 充值套餐配置 - 按照需求文档定义
  const rechargePackages = ref([
    { price: 6, amount: 60, bonus: 0, recommended: false },
    { price: 10, amount: 100, bonus: 0, recommended: false },
    { price: 30, amount: 330, bonus: 30, recommended: true },
    { price: 50, amount: 600, bonus: 100, recommended: false },
    { price: 100, amount: 1300, bonus: 300, recommended: false },
    { price: 200, amount: 2800, bonus: 800, recommended: true },
  ])

  // 选中的套餐金额（书币数）
  const selectedPackage = ref(100) // 默认选中100书币

  // 自定义金额
  const customAmount = ref('')

  // 支付方式
  const paymentMethod = ref('alipay')

  // 充值状态
  const recharging = ref(false)

  // 充值记录
  const rechargeHistory = ref([])
  const historyLoading = ref(false)

  // 充值结果弹窗
  const showResultDialog = ref(false)
  const rechargeResult = reactive({
    success: false,
    price: 0,
    coins: 0,
    bonus: 0,
    newBalance: 0,
    message: '',
  })

  // ==================== 计算属性 ====================

  /**
   * 当前选中的价格（元）
   * 如果选择了自定义金额则使用自定义金额，否则根据选中的套餐计算价格
   */
  const currentPrice = computed(() => {
    if (customAmount.value && Number(customAmount.value) >= 6) {
      return Number(customAmount.value)
    }
    const pkg = rechargePackages.value.find((p) => p.amount === selectedPackage.value)
    return pkg ? pkg.price : 0
  })

  /**
   * 当前可获得的书币数量
   */
  const currentCoins = computed(() => {
    if (customAmount.value && Number(customAmount.value) >= 6) {
      return Math.floor(Number(customAmount.value) * 10)
    }
    return selectedPackage.value || 0
  })

  /**
   * 当前可获得的赠送书币数量
   */
  const currentBonus = computed(() => {
    // 自定义金额不赠送
    if (customAmount.value && Number(customAmount.value) >= 6) {
      return 0
    }
    const pkg = rechargePackages.value.find((p) => p.amount === selectedPackage.value)
    return pkg ? pkg.bonus : 0
  })

  /**
   * 是否可以执行充值操作
   */
  const canRecharge = computed(() => {
    const amount = customAmount.value ? Number(customAmount.value) : 0
    return amount >= 6 || selectedPackage.value > 0
  })

  // ==================== 方法 ====================

  /**
   * 选择充值套餐
   * @param {number} amount - 套餐对应的书币数量
   */
  const selectPackage = (amount) => {
    selectedPackage.value = amount
    customAmount.value = '' // 清空自定义金额
  }

  /**
   * 处理自定义金额输入
   * 当输入自定义金额时，取消套餐选择
   */
  const handleCustomInput = (value) => {
    if (value && Number(value) >= 6) {
      selectedPackage.value = 0 // 取消套餐选择
    }
    // 限制最小值为6
    if (value && Number(value) < 6) {
      customAmount.value = ''
      ElMessage.warning('最低充值金额为6元')
    }
  }

  /**
   * 加载钱包余额
   * 调用 API: GET /users/me/wallet/balance 或 /users/me/wallet/balance/detail
   */
  const loadBalance = async () => {
    try {
      // 优先使用 detail 接口获取详细信息
      const res = await request({
        method: 'GET',
        url: API.wallet.balanceDetail.path,
      })
      if (res.data) {
        balance.value = res.data.totalBalance || 0
        balanceDetail.value = {
          rechargeBalance: res.data.rechargeBalance || 0,
          giftBalance: res.data.giftBalance || 0,
        }
      }
    } catch (error) {
      console.error('加载余额失败', error)
      ElMessage.error('加载余额失败，请刷新页面重试')
      // 如果 detail 接口失败，尝试使用基础接口
      try {
        const basicRes = await request({
          method: 'GET',
          url: API.wallet.balance.path,
        })
        balance.value = basicRes.data || 0
      } catch (e) {
        console.error('加载基础余额也失败', e)
        ElMessage.error('加载余额失败')
      }
    }
  }

  /**
   * 加载充值记录
   * 调用 API: GET /users/me/wallet/recharges
   */
  const loadRechargeHistory = async () => {
    historyLoading.value = true
    try {
      const res = await request({
        method: 'GET',
        url: API.wallet.rechargeHistory.path,
        params: {
          page: 1,
          size: 10, // 最近10条记录
        },
      })
      // 处理返回数据格式
      if (res.data) {
        rechargeHistory.value = res.data.records || res.data || []
      }
    } catch (error) {
      console.error('加载充值记录失败', error)
      // 不显示错误提示，避免影响用户体验
    } finally {
      historyLoading.value = false
    }
  }

  /**
   * 执行充值操作
   * 调用 API: POST /users/me/wallet/recharge
   */
  const handleRecharge = async () => {
    // 参数校验
    let finalAmount = currentCoins.value
    let finalPrice = currentPrice.value

    if (!finalAmount || finalAmount <= 0) {
      ElMessage.warning('请选择或输入有效的充值金额')
      return
    }

    // 确认充值
    try {
      await ElMessageBox.confirm(
        `确认充值 ${finalPrice} 元，获得 ${finalAmount} 书币${currentBonus.value > 0 ? `（含${currentBonus.value}赠送）` : ''}？`,
        '确认充值',
        {
          confirmButtonText: '确认支付',
          cancelButtonText: '再想想',
          type: 'info',
          distinguishCancelAndClose: true,
        }
      )
    } catch {
      // 用户取消充值
      return
    }

    recharging.value = true

    try {
      // 调用后端充值接口
      const res = await request({
        method: 'POST',
        url: API.wallet.recharge.path,
        data: {
          amount: finalAmount,
          paymentMethod: paymentMethod.value, // 传递支付方式
          price: finalPrice, // 传递实际支付的金额
        },
      })

      // 充值成功
      rechargeResult.success = true
      rechargeResult.price = finalPrice
      rechargeResult.coins = finalAmount
      rechargeResult.bonus = currentBonus.value
      rechargeResult.newBalance = (balance.value || 0) + finalAmount + currentBonus.value
      rechargeResult.message = ''

      showResultDialog.value = true

      // 刷新余额和记录
      await loadBalance()
      await loadRechargeHistory()

      ElMessage.success(`充值成功！已获得 ${finalAmount} 书币`)
    } catch (error) {
      // 充值失败
      console.error('充值失败', error)
      rechargeResult.success = false
      rechargeResult.message = error.message || '充值失败，请稍后重试'

      showResultDialog.value = true

      ElMessage.error(error.message || '充值失败，请稍后重试')
    } finally {
      recharging.value = false
    }
  }

  /**
   * 格式化时间显示
   * @param {string|Date} time - 时间字符串或日期对象
   * @returns {string} 格式化后的时间字符串
   */
  const formatTime = (time) => {
    if (!time) return '-'
    const date = new Date(time)
    const now = new Date()
    const diff = now - date

    // 小于1分钟
    if (diff < 60000) return '刚刚'
    // 小于1小时
    if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
    // 小于24小时
    if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
    // 小于7天
    if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`

    // 显示完整日期
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
  }

  /**
   * 获取状态对应的CSS类名
   * @param {number} status - 状态码：0-处理中，1-成功，2-失败
   * @returns {string} CSS类名
   */
  const getStatusClass = (status) => {
    const map = {
      0: 'processing',
      1: 'success',
      2: 'fail',
    }
    return map[status] || 'processing'
  }

  /**
   * 获取状态文本
   * @param {number} status - 状态码
   * @returns {string} 状态文本
   */
  const getStatusText = (status) => {
    const map = {
      0: '处理中',
      1: '已完成',
      2: '已失败',
    }
    return map[status] || '未知'
  }

  /**
   * 获取状态标签类型（Element Plus Tag 组件的type属性）
   * @param {number} status - 状态码
   * @returns {string} 标签类型
   */
  const getStatusLabelType = (status) => {
    const map = {
      0: 'warning',
      1: 'success',
      2: 'danger',
    }
    return map[status] || 'info'
  }

  /**
   * 滚动到套餐选择区域
   */
  const scrollToPackages = () => {
    const packageSection = document.querySelector('.package-section')
    if (packageSection) {
      packageSection.scrollIntoView({ behavior: 'smooth', block: 'start' })
    }
  }

  /**
   * 成功弹窗中点击"继续充值"，重置表单
   */
  const goToContinue = () => {
    showResultDialog.value = false
    selectedPackage.value = 100 // 重置为默认选项
    customAmount.value = ''
    scrollToPackages()
  }

  /**
   * 失败弹窗中点击"重新尝试"
   */
  const retryRecharge = () => {
    showResultDialog.value = false
    handleRecharge()
  }

  // ==================== 生命周期钩子 ====================

  onMounted(async () => {
    // 检查登录状态
    const token = localStorage.getItem('token')
    if (!token) {
      ElMessage.warning('请先登录后再进行充值')
      router.push('/login')
      return
    }

    // 并行加载数据
    await Promise.all([loadBalance(), loadRechargeHistory()])
  })
</script>

<style scoped>
  /* ==================== 容器布局 ==================== */

  .recharge-container {
    min-height: 100vh;
    background: var(--bg-primary);
  }

  /* ==================== 头部导航 ==================== */

  .recharge-header {
    background: var(--bg-header);
    border-bottom: 1px solid var(--border-color);
    position: sticky;
    top: 0;
    z-index: 100;
  }

  .header-inner {
    max-width: 900px;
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
    gap: 4px;
    cursor: pointer;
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
    color: var(--color-ink);
  }

  /* ==================== 主内容区 ==================== */

  .recharge-main {
    max-width: 800px;
    margin: 0 auto;
    padding: 20px;
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  /* ==================== 余额卡片 ==================== */

  .balance-section {
    animation: fadeInUp 0.4s ease-out;
  }

  .balance-card {
    background: linear-gradient(135deg, var(--color-ink), var(--color-ink-light));
    border-radius: var(--radius-xl);
    padding: 28px 32px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    color: white;
    box-shadow: var(--shadow-lg);
    position: relative;
    overflow: hidden;
  }

  /* 装饰性背景图案 */
  .balance-card::before {
    content: '';
    position: absolute;
    top: -50%;
    right: -20%;
    width: 200px;
    height: 200px;
    background: rgba(255, 255, 255, 0.05);
    border-radius: 50%;
  }

  .balance-card::after {
    content: '';
    position: absolute;
    bottom: -30%;
    right: 10%;
    width: 150px;
    height: 150px;
    background: rgba(255, 255, 255, 0.03);
    border-radius: 50%;
  }

  .balance-info {
    position: relative;
    z-index: 1;
  }

  .balance-label {
    font-size: 14px;
    opacity: 0.85;
    display: block;
    margin-bottom: 8px;
  }

  .balance-value-row {
    display: flex;
    align-items: baseline;
    gap: 6px;
  }

  .balance-value {
    font-size: 40px;
    font-weight: 700;
    line-height: 1;
    letter-spacing: -1px;
  }

  .balance-unit {
    font-size: 16px;
    opacity: 0.85;
  }

  .balance-detail {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 10px;
    font-size: 12px;
    opacity: 0.75;
  }

  .detail-divider {
    opacity: 0.5;
  }

  .balance-icon {
    position: relative;
    z-index: 1;
    opacity: 0.2;
  }

  /* ==================== 套餐选择区域 ==================== */

  .package-section {
    background: var(--bg-secondary);
    border-radius: var(--radius-xl);
    padding: 24px;
    border: 1px solid var(--border-color);
    box-shadow: var(--shadow-sm);
    animation: fadeInUp 0.4s ease-out 0.1s both;
  }

  .section-title {
    font-family: var(--font-display);
    font-size: 18px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0 0 20px;
    padding-bottom: 12px;
    border-bottom: 2px solid var(--border-color-light);
  }

  /* 套餐网格布局 */
  .package-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
    margin-bottom: 24px;
  }

  /* 套餐卡片 */
  .package-card {
    position: relative;
    background: var(--bg-primary);
    border: 2px solid var(--border-color);
    border-radius: var(--radius-lg);
    padding: 20px 16px;
    text-align: center;
    cursor: pointer;
    transition: all 0.25s ease;
    overflow: hidden;
  }

  .package-card:hover {
    border-color: var(--color-bamboo);
    transform: translateY(-2px);
    box-shadow: var(--shadow-md);
  }

  .package-card.selected {
    border-color: var(--color-ink);
    background: linear-gradient(135deg, rgba(27, 67, 50, 0.04), rgba(139, 154, 109, 0.08));
    box-shadow:
      0 0 0 3px rgba(27, 67, 50, 0.1),
      var(--shadow-md);
  }

  .package-card.recommended {
    border-color: var(--color-vermilion);
  }

  .package-card.recommended.selected {
    border-color: var(--color-vermilion-dark);
    box-shadow:
      0 0 0 3px rgba(200, 75, 49, 0.1),
      var(--shadow-md);
  }

  /* 推荐标签 */
  .recommend-tag {
    position: absolute;
    top: 0;
    right: 0;
    background: var(--color-vermilion);
    color: white;
    font-size: 10px;
    font-weight: 600;
    padding: 3px 10px;
    border-radius: 0 var(--radius-lg) 0 var(--radius-sm);
  }

  /* 价格样式 */
  .package-price {
    display: flex;
    align-items: baseline;
    justify-content: center;
    gap: 2px;
    margin-bottom: 6px;
  }

  .price-symbol {
    font-size: 16px;
    font-weight: 600;
    color: var(--color-vermilion);
  }

  .price-value {
    font-size: 26px;
    font-weight: 700;
    color: var(--text-primary);
    line-height: 1;
  }

  /* 书币数量 */
  .package-coins {
    display: flex;
    align-items: baseline;
    justify-content: center;
    gap: 3px;
    margin-bottom: 8px;
  }

  .coins-value {
    font-size: 18px;
    font-weight: 600;
    color: var(--color-ink);
  }

  .coins-unit {
    font-size: 12px;
    color: var(--text-secondary);
  }

  /* 赠送信息 */
  .package-bonus {
    font-size: 12px;
    color: var(--color-success);
    font-weight: 500;
    background: rgba(61, 139, 95, 0.08);
    padding: 3px 10px;
    border-radius: var(--radius-full);
    display: inline-block;
  }

  .package-no-bonus {
    font-size: 11px;
    color: var(--text-muted);
  }

  /* ==================== 自定义金额区域 ==================== */

  .custom-amount-section {
    padding-top: 20px;
    border-top: 1px dashed var(--border-color);
  }

  .custom-amount-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
  }

  .custom-label {
    font-size: 14px;
    font-weight: 500;
    color: var(--text-primary);
  }

  .custom-hint {
    font-size: 12px;
    color: var(--text-tertiary);
  }

  .custom-amount-input {
    max-width: 320px;
  }

  .custom-amount-input :deep(.el-input__wrapper) {
    border-radius: var(--radius-lg);
  }

  .input-prefix {
    color: var(--color-vermilion);
    font-weight: 600;
    font-size: 16px;
  }

  .input-suffix {
    color: var(--text-secondary);
  }

  .amount-preview {
    margin-top: 8px;
    font-size: 13px;
    color: var(--color-ink);
    padding: 8px 12px;
    background: var(--primary-50);
    border-radius: var(--radius);
  }

  .amount-preview strong {
    font-weight: 700;
    color: var(--color-vermilion);
  }

  /* ==================== 支付方式选择 ==================== */

  .payment-section {
    background: var(--bg-secondary);
    border-radius: var(--radius-xl);
    padding: 24px;
    border: 1px solid var(--border-color);
    box-shadow: var(--shadow-sm);
    animation: fadeInUp 0.4s ease-out 0.2s both;
  }

  .payment-options {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    max-width: 500px;
  }

  .payment-option {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px 20px;
    border: 2px solid var(--border-color);
    border-radius: var(--radius-lg);
    cursor: pointer;
    transition: all 0.25s ease;
    background: var(--bg-primary);
  }

  .payment-option:hover {
    border-color: var(--color-bamboo);
    background: var(--bg-hover);
  }

  .payment-option.selected {
    border-color: var(--color-ink);
    background: var(--primary-50);
    box-shadow: 0 0 0 3px rgba(27, 67, 50, 0.08);
  }

  .payment-icon {
    width: 40px;
    height: 40px;
    border-radius: var(--radius);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .payment-icon svg {
    width: 24px;
    height: 24px;
  }

  .payment-icon.alipay {
    background: linear-gradient(135deg, #1677ff, #0958d9);
    color: white;
  }

  .payment-icon.wechat {
    background: linear-gradient(135deg, #07c160, #06ad56);
    color: white;
  }

  .payment-name {
    font-size: 15px;
    font-weight: 500;
    color: var(--text-primary);
    flex: 1;
  }

  .check-icon {
    color: var(--color-ink);
    font-size: 18px;
  }

  /* ==================== 操作按钮区域 ==================== */

  .action-section {
    background: var(--bg-secondary);
    border-radius: var(--radius-xl);
    padding: 24px;
    border: 1px solid var(--border-color);
    box-shadow: var(--shadow-sm);
    animation: fadeInUp 0.4s ease-out 0.3s both;
  }

  .order-summary {
    text-align: center;
    margin-bottom: 20px;
    font-size: 15px;
    color: var(--text-secondary);
  }

  .summary-price {
    font-size: 28px;
    font-weight: 700;
    color: var(--color-vermilion);
    margin: 0 6px;
  }

  .summary-coins {
    color: var(--color-ink);
    font-weight: 500;
  }

  .summary-bonus {
    color: var(--color-success);
    font-weight: 500;
    font-size: 13px;
    margin-left: 6px;
  }

  .recharge-submit-btn {
    width: 100%;
    height: 48px !important;
    font-size: 17px !important;
    font-weight: 600 !important;
    border-radius: var(--radius-lg) !important;
    letter-spacing: 2px;
  }

  .recharge-submit-btn:not(:disabled):hover {
    transform: translateY(-1px);
    box-shadow: var(--shadow-glow);
  }

  .recharge-tips {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 4px;
    margin-top: 12px;
    font-size: 12px;
    color: var(--text-tertiary);
  }

  /* ==================== 充值记录区域 ==================== */

  .history-section {
    background: var(--bg-secondary);
    border-radius: var(--radius-xl);
    padding: 24px;
    border: 1px solid var(--border-color);
    box-shadow: var(--shadow-sm);
    animation: fadeInUp 0.4s ease-out 0.4s both;
  }

  .history-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
  }

  .history-header .section-title {
    margin-bottom: 0;
    padding-bottom: 0;
    border-bottom: none;
  }

  .history-content {
    min-height: 120px;
  }

  .empty-state {
    padding: 20px 0;
  }

  .history-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .history-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 14px 16px;
    background: var(--bg-primary);
    border-radius: var(--radius);
    border: 1px solid transparent;
    transition: all 0.2s ease;
  }

  .history-item:hover {
    border-color: var(--border-color);
    box-shadow: var(--shadow-xs);
  }

  .history-left {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .history-icon {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    font-size: 18px;
  }

  .history-icon.processing {
    background: #fff7e6;
    color: #fa8c16;
  }

  .history-icon.success {
    background: #f0f9eb;
    color: var(--color-success);
  }

  .history-icon.fail {
    background: #fef0f0;
    color: var(--color-danger);
  }

  .history-info {
    display: flex;
    flex-direction: column;
    gap: 3px;
  }

  .history-amount {
    font-size: 14px;
    font-weight: 600;
    color: var(--text-primary);
  }

  .history-bonus {
    font-size: 12px;
    font-weight: normal;
    color: var(--color-success);
    margin-left: 4px;
  }

  .history-time {
    font-size: 12px;
    color: var(--text-tertiary);
  }

  .history-right {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 4px;
  }

  .history-order-no {
    font-size: 11px;
    color: var(--text-muted);
    font-family: var(--font-mono);
  }

  /* ==================== 结果弹窗 ==================== */

  .result-dialog :deep(.el-dialog__body) {
    padding: 30px 20px;
  }

  .result-content {
    text-align: center;
  }

  .result-icon {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 20px;
  }

  .result-icon.success {
    background: linear-gradient(135deg, #f0f9eb, #d4edda);
    color: var(--color-success);
  }

  .result-icon.fail {
    background: linear-gradient(135deg, #fef0f0, #fce4e4);
    color: var(--color-danger);
  }

  .result-title {
    font-size: 20px;
    font-weight: 600;
    margin-bottom: 16px;
    color: var(--text-primary);
  }

  .result-detail {
    background: var(--bg-tertiary);
    border-radius: var(--radius);
    padding: 16px 20px;
    text-align: left;
    font-size: 14px;
    color: var(--text-secondary);
    line-height: 1.8;
  }

  .result-detail p {
    margin: 0;
  }

  .result-detail .bonus-text {
    color: var(--color-success);
    font-weight: 500;
  }

  .new-balance {
    margin-top: 8px !important;
    padding-top: 8px;
    border-top: 1px dashed var(--border-color);
    font-size: 15px !important;
  }

  .new-balance strong {
    font-size: 20px;
    color: var(--color-ink);
    font-weight: 700;
  }

  .fail-detail {
    text-align: center;
    color: var(--text-tertiary);
  }

  /* ==================== 响应式设计 ==================== */

  @media (max-width: 768px) {
    .recharge-main {
      padding: 12px;
      gap: 14px;
    }

    /* 套餐网格改为2列 */
    .package-grid {
      grid-template-columns: repeat(2, 1fr);
      gap: 10px;
    }

    .package-card {
      padding: 16px 12px;
    }

    .price-value {
      font-size: 22px;
    }

    .coins-value {
      font-size: 16px;
    }

    /* 余额卡片调整 */
    .balance-card {
      padding: 20px 24px;
    }

    .balance-value {
      font-size: 32px;
    }

    /* 支付方式单列 */
    .payment-options {
      grid-template-columns: 1fr;
    }

    /* 各区域内边距减小 */
    .package-section,
    .payment-section,
    .action-section,
    .history-section {
      padding: 16px;
    }

    .section-title {
      font-size: 16px;
    }

    /* 订单摘要调整 */
    .summary-price {
      font-size: 24px;
    }

    /* 充值记录调整 */
    .history-item {
      padding: 12px;
      flex-direction: column;
      align-items: flex-start;
      gap: 10px;
    }

    .history-right {
      flex-direction: row;
      align-items: center;
      width: 100%;
      justify-content: space-between;
    }
  }

  @media (max-width: 480px) {
    .header-inner {
      padding: 0 12px;
    }

    /* 套餐保持2列但更紧凑 */
    .package-grid {
      gap: 8px;
    }

    .package-card {
      padding: 14px 10px;
    }

    .price-value {
      font-size: 20px;
    }

    .coins-value {
      font-size: 14px;
    }

    .package-bonus {
      font-size: 11px;
      padding: 2px 8px;
    }

    /* 余额卡片进一步压缩 */
    .balance-card {
      padding: 18px 20px;
    }

    .balance-value {
      font-size: 28px;
    }

    .balance-label {
      font-size: 13px;
    }

    /* 自定义金额全宽 */
    .custom-amount-input {
      max-width: 100%;
    }

    /* 充值按钮高度调整 */
    .recharge-submit-btn {
      height: 44px !important;
      font-size: 16px !important;
    }

    /* 结果弹窗调整 */
    .result-icon {
      width: 64px;
      height: 64px;
    }

    .result-icon :deep(.el-icon) {
      font-size: 36px !important;
    }

    .result-title {
      font-size: 18px;
    }

    .result-detail {
      padding: 12px 16px;
      font-size: 13px;
    }
  }

  /* ==================== 动画效果 ==================== */

  @keyframes fadeInUp {
    from {
      opacity: 0;
      transform: translateY(16px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }
</style>

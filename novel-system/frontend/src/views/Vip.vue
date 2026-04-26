<template>
  <div class="vip-container">
    <header class="vip-header">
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
        <div class="header-actions">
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
          <NotificationBell />
        </div>
      </div>
    </header>

    <main class="vip-main">
      <section class="vip-status-section">
        <div class="vip-status-card">
          <div class="vip-badge">
            <el-icon
              v-if="isVip"
              color="#ffd700"
              :size="48"
            >
              <StarFilled />
            </el-icon>
            <el-icon
              v-else
              :size="48"
            >
              <Star />
            </el-icon>
          </div>
          <div class="vip-info">
            <h2 class="vip-title">
              {{ isVip ? 'VIP会员' : '普通用户' }}
            </h2>
            <p
              v-if="isVip && vipInfo"
              class="vip-expire"
            >
              到期时间：{{ formatDate(vipInfo.endTime) }}
            </p>
            <p
              v-else
              class="vip-desc"
            >
              开通VIP会员，享受购书8折优惠
            </p>
          </div>
          <div
            v-if="isVip"
            class="vip-active-tag"
          >
            已开通
          </div>
        </div>
      </section>

      <section class="benefits-section">
        <h2 class="section-title">
          VIP会员权益
        </h2>
        <div class="benefits-grid">
          <div class="benefit-card">
            <div class="benefit-icon">
              <el-icon
                color="#ffd700"
                :size="32"
              >
                <Discount />
              </el-icon>
            </div>
            <div class="benefit-content">
              <h3>8折购书</h3>
              <p>购买任意小说享受8折优惠</p>
            </div>
          </div>
          <div class="benefit-card">
            <div class="benefit-icon">
              <el-icon
                color="#ffd700"
                :size="32"
              >
                <Clock />
              </el-icon>
            </div>
            <div class="benefit-content">
              <h3>会员时长可选</h3>
              <p>月/季/年多种套餐任选</p>
            </div>
          </div>
          <div class="benefit-card">
            <div class="benefit-icon">
              <el-icon
                color="#ffd700"
                :size="32"
              >
                <Unlock />
              </el-icon>
            </div>
            <div class="benefit-content">
              <h3>立即生效</h3>
              <p>支付成功后立即享受优惠</p>
            </div>
          </div>
        </div>
      </section>

      <section class="package-section">
        <h2 class="section-title">
          选择会员套餐
        </h2>
        <div class="package-grid">
          <div
            v-for="pkg in packages"
            :key="pkg.id"
            :class="['package-card', { selected: selectedPackageId === pkg.id, recommended: pkg.sortOrder === 2 }]"
            @click="selectPackage(pkg.id)"
          >
            <div
              v-if="pkg.sortOrder === 2"
              class="recommend-tag"
            >
              推荐
            </div>
            <div class="package-name">
              {{ pkg.name }}
            </div>
            <div class="package-duration">
              {{ pkg.durationDays }}天
            </div>
            <div class="package-price">
              <span class="price-symbol">&yen;</span>
              <span class="price-value">{{ pkg.price }}</span>
            </div>
            <div class="package-discount">
              购书8折
            </div>
          </div>
        </div>
      </section>

      <section class="balance-section">
        <div class="balance-card">
          <div class="balance-info">
            <span class="balance-label">我的书币余额</span>
            <div class="balance-value-row">
              <span class="balance-value">{{ balance }}</span>
              <span class="balance-unit">书币</span>
            </div>
          </div>
          <el-button
            text
            class="recharge-link"
            @click="$router.push('/recharge')"
          >
            去充值 >
          </el-button>
        </div>
      </section>

      <section class="confirm-section">
        <el-button
          type="primary"
          size="large"
          :loading="purchaseLoading"
          :disabled="!selectedPackageId"
          @click="handlePurchase"
        >
          {{ selectedPackageId ? `立即开通 ${getSelectedPackageName()}` : '请选择套餐' }}
        </el-button>
        <p class="purchase-hint">
          开通即表示同意《VIP会员服务协议》
        </p>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star, StarFilled, Discount, Clock, Unlock } from '@element-plus/icons-vue'
import { request, API } from '@/utils/request'
import NotificationBell from '@/components/NotificationBell.vue'
import AppLogo from '@/components/AppLogo.vue'

const balance = ref(0)
const packages = ref([])
const selectedPackageId = ref(null)
const purchaseLoading = ref(false)
const isVip = ref(false)
const vipInfo = ref(null)

const loadData = async () => {
  try {
    await Promise.all([
      loadBalance(),
      loadPackages(),
      loadVipStatus()
    ])
  } catch (error) {
    console.error('Load data failed:', error)
  }
}

const loadBalance = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.user.balance.path
    })
    balance.value = res.data?.balance || 0
  } catch (error) {
    console.error('Load balance failed:', error)
  }
}

const loadPackages = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: '/api/vip/packages'
    })
    if (res.data) {
      packages.value = res.data
      if (packages.value.length > 0) {
        const recommended = packages.value.find(p => p.sortOrder === 2)
        selectedPackageId.value = recommended ? recommended.id : packages.value[0].id
      }
    }
  } catch (error) {
    console.error('Load packages failed:', error)
    ElMessage.error('加载套餐失败')
  }
}

const loadVipStatus = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: '/api/vip/status'
    })
    if (res.data) {
      isVip.value = true
      vipInfo.value = res.data
    } else {
      isVip.value = false
      vipInfo.value = null
    }
  } catch (error) {
    isVip.value = false
    vipInfo.value = null
  }
}

const selectPackage = (id) => {
  selectedPackageId.value = id
}

const getSelectedPackageName = () => {
  const pkg = packages.value.find(p => p.id === selectedPackageId.value)
  return pkg ? pkg.name : ''
}

const handlePurchase = async () => {
  if (!selectedPackageId.value) {
    ElMessage.warning('请选择会员套餐')
    return
  }

  const pkg = packages.value.find(p => p.id === selectedPackageId.value)
  if (!pkg) return

  if (balance.value < pkg.price) {
    ElMessageBox.confirm(
      `余额不足，需要 ${pkg.price} 书币，当前余额 ${balance.value} 书币，是否前往充值？`,
      '余额不足',
      {
        confirmButtonText: '去充值',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(() => {
      window.location.href = '/recharge'
    }).catch(() => {})
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认开通 ${pkg.name} 吗？将扣除 ${pkg.price} 书币`,
      '开通确认',
      {
        confirmButtonText: '确认开通',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
  } catch {
    return
  }

  purchaseLoading.value = true
  try {
    await request({
      method: 'POST',
      url: '/api/vip/purchase',
      data: {
        packageId: selectedPackageId.value,
        amount: pkg.price
      }
    })
    ElMessage.success('VIP开通成功！')
    await loadVipStatus()
    await loadBalance()
  } catch (error) {
    console.error('Purchase failed:', error)
    ElMessage.error(error.message || '开通失败')
  } finally {
    purchaseLoading.value = false
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.vip-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
}

.vip-header {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 16px 24px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  cursor: pointer;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.nav-btn {
  color: rgba(255, 255, 255, 0.8);
}

.nav-btn:hover {
  color: #ffd700;
}

.vip-main {
  max-width: 900px;
  margin: 0 auto;
  padding: 40px 24px;
}

.vip-status-section {
  margin-bottom: 40px;
}

.vip-status-card {
  background: linear-gradient(135deg, #2d2d44 0%, #1f1f33 100%);
  border-radius: 16px;
  padding: 32px;
  display: flex;
  align-items: center;
  gap: 24px;
  border: 1px solid rgba(255, 215, 0, 0.3);
  box-shadow: 0 8px 32px rgba(255, 215, 0, 0.1);
}

.vip-badge {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ffd700 0%, #ffaa00 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.vip-info {
  flex: 1;
}

.vip-title {
  font-size: 28px;
  font-weight: bold;
  color: #ffd700;
  margin: 0 0 8px 0;
}

.vip-expire,
.vip-desc {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0;
}

.vip-active-tag {
  background: linear-gradient(135deg, #4caf50 0%, #2e7d32 100%);
  color: white;
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: bold;
}

.section-title {
  font-size: 20px;
  font-weight: bold;
  color: white;
  margin: 0 0 24px 0;
  padding-left: 16px;
  border-left: 4px solid #ffd700;
}

.benefits-section {
  margin-bottom: 40px;
}

.benefits-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.benefit-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 24px;
  text-align: center;
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
}

.benefit-card:hover {
  transform: translateY(-4px);
  border-color: rgba(255, 215, 0, 0.5);
  box-shadow: 0 8px 24px rgba(255, 215, 0, 0.15);
}

.benefit-icon {
  margin-bottom: 16px;
}

.benefit-content h3 {
  font-size: 16px;
  font-weight: bold;
  color: white;
  margin: 0 0 8px 0;
}

.benefit-content p {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0;
}

.package-section {
  margin-bottom: 40px;
}

.package-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.package-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 24px;
  text-align: center;
  border: 2px solid rgba(255, 255, 255, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.package-card:hover {
  border-color: rgba(255, 215, 0, 0.5);
  transform: translateY(-4px);
}

.package-card.selected {
  border-color: #ffd700;
  background: rgba(255, 215, 0, 0.1);
  box-shadow: 0 8px 24px rgba(255, 215, 0, 0.2);
}

.package-card.recommended {
  border-color: #ffd700;
}

.recommend-tag {
  position: absolute;
  top: 12px;
  right: -32px;
  background: linear-gradient(135deg, #ffd700 0%, #ffaa00 100%);
  color: #1a1a2e;
  font-size: 12px;
  font-weight: bold;
  padding: 4px 32px;
  transform: rotate(45deg);
}

.package-name {
  font-size: 18px;
  font-weight: bold;
  color: white;
  margin-bottom: 8px;
}

.package-duration {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 16px;
}

.package-price {
  margin-bottom: 8px;
}

.price-symbol {
  font-size: 16px;
  color: #ffd700;
}

.price-value {
  font-size: 32px;
  font-weight: bold;
  color: #ffd700;
}

.package-discount {
  font-size: 13px;
  color: #4caf50;
  background: rgba(76, 175, 80, 0.15);
  padding: 4px 12px;
  border-radius: 12px;
  display: inline-block;
}

.balance-section {
  margin-bottom: 40px;
}

.balance-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 20px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.balance-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.balance-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}

.balance-value-row {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.balance-value {
  font-size: 24px;
  font-weight: bold;
  color: white;
}

.balance-unit {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}

.recharge-link {
  color: #ffd700;
  font-size: 14px;
}

.confirm-section {
  text-align: center;
}

.confirm-section .el-button {
  width: 280px;
  height: 48px;
  font-size: 16px;
  background: linear-gradient(135deg, #ffd700 0%, #ffaa00 100%);
  border: none;
  color: #1a1a2e;
  font-weight: bold;
}

.confirm-section .el-button:hover {
  background: linear-gradient(135deg, #ffdd33 0%, #ffcc00 100%);
}

.confirm-section .el-button:disabled {
  background: rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.5);
}

.purchase-hint {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  margin-top: 12px;
}

@media (max-width: 768px) {
  .benefits-grid,
  .package-grid {
    grid-template-columns: 1fr;
  }

  .vip-status-card {
    flex-direction: column;
    text-align: center;
  }
}
</style>

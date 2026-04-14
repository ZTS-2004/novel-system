<template>
  <el-dialog
    :model-value="visible"
    :title="dialogTitle"
    width="600px"
    :close-on-click-modal="false"
    @update:model-value="$emit('update:visible', $event)"
    @closed="resetForm"
  >
    <div class="purchase-dialog">
      <!-- 小说信息 -->
      <div
        v-if="purchaseInfo"
        class="novel-info"
      >
        <h3>{{ purchaseInfo.novelTitle }}</h3>
        <p
          v-if="purchaseInfo.chapterTitle"
          class="chapter-info"
        >
          {{ purchaseInfo.chapterOrder ? '第' + purchaseInfo.chapterOrder + '章' : '' }} 
          {{ purchaseInfo.chapterTitle }}
        </p>
      </div>

      <!-- 已购买提示 -->
      <div
        v-if="purchaseInfo && (purchaseInfo.hasPurchasedWhole || purchaseInfo.canRead)"
        class="already-purchased"
      >
        <el-result
          icon="success"
          title="已购买"
          sub-title="您已拥有该内容的阅读权限"
        >
          <template #extra>
            <el-button
              type="primary"
              @click="startReading"
            >
              开始阅读
            </el-button>
          </template>
        </el-result>
      </div>

      <!-- 购买选项 -->
      <div
        v-else
        class="purchase-options"
      >
        <!-- 单章购买 -->
        <div 
          v-if="purchaseInfo && purchaseInfo.chapterPrice && !purchaseInfo.isFreeChapter"
          class="purchase-option chapter-option"
          :class="{ selected: purchaseType === 'CHAPTER' }"
          @click="selectPurchaseType('CHAPTER')"
        >
          <div class="option-header">
            <span class="option-title">单章购买</span>
            <span class="option-price">{{ purchaseInfo.chapterPrice }} 书币</span>
          </div>
          
          <!-- 章节预览 -->
          <div
            v-if="showPreview && purchaseInfo.previewContent"
            class="chapter-preview"
          >
            <div class="preview-header">
              <span>📖 章节预览（前500字）</span>
              <el-button
                text
                size="small"
                @click.stop="togglePreview"
              >
                {{ showPreview ? '收起' : '展开' }}
              </el-button>
            </div>
            <div
              v-show="showPreview"
              class="preview-content"
            >
              {{ purchaseInfo.previewContent }}
            </div>
          </div>
        </div>

        <!-- 整本购买 -->
        <div 
          v-if="purchaseInfo && purchaseInfo.wholeBookDiscountPrice != null"
          class="purchase-option whole-book-option"
          :class="{ selected: purchaseType === 'WHOLE_BOOK' }"
          @click="selectPurchaseType('WHOLE_BOOK')"
        >
          <div class="option-header">
            <span class="option-title">整本购买</span>
            <div class="price-info">
              <span
                v-if="purchaseInfo.wholeBookOriginalPrice !== purchaseInfo.wholeBookDiscountPrice"
                class="original-price"
              >
                原价 {{ purchaseInfo.wholeBookOriginalPrice }} 书币
              </span>
              <span class="discount-price">{{ purchaseInfo.wholeBookDiscountPrice }} 书币</span>
            </div>
          </div>
          
          <!-- 优惠信息 -->
          <div
            v-if="purchaseInfo.wholeBookSavings > 0"
            class="discount-info"
          >
            <el-tag
              type="success"
              size="small"
            >
              立省 {{ purchaseInfo.wholeBookSavings }} 书币
              <template v-if="purchaseInfo.savingsPercent">
                ({{ purchaseInfo.savingsPercent.toFixed(1) }}% OFF)
              </template>
            </el-tag>
            <span
              v-if="purchaseInfo.purchasedChapterCount > 0"
              class="upgrade-hint"
            >
              已购{{ purchaseInfo.purchasedChapterCount }}章，仅需补差价
            </span>
          </div>

          <!-- 权益说明 -->
          <div class="benefits-list">
            <div class="benefit-item">
              ✅ 永久阅读权限
            </div>
            <div class="benefit-item">
              ✅ 后续更新章节自动解锁
            </div>
            <div
              v-if="purchaseInfo.totalPaidChapters > 0"
              class="benefit-item"
            >
              📚 共{{ purchaseInfo.totalPaidChapters }}个付费章节
            </div>
          </div>
        </div>
      </div>

      <!-- 余额信息 -->
      <div
        v-if="selectedPrice > 0"
        class="balance-info"
      >
        <div class="balance-row">
          <span class="label">当前余额：</span>
          <span class="value">{{ balance }} 书币</span>
        </div>
        
        <!-- 余额不足提示 -->
        <div
          v-if="balance < selectedPrice"
          class="insufficient-balance"
        >
          <el-alert
            type="warning"
            :closable="false"
            show-icon
          >
            <template #title>
              余额不足，还需 <strong>{{ selectedPrice - balance }}</strong> 书币
            </template>
            <template #default>
              <div class="recharge-recommendation">
                <p>推荐充值套餐：</p>
                <div class="quick-packages">
                  <div
                    v-for="pkg in recommendedPackages"
                    :key="pkg.id"
                    :class="['quick-package', { recommended: pkg.recommended, sufficient: pkg.sufficient }]"
                    @click="handleQuickRecharge(pkg)"
                  >
                    <span class="package-price">¥{{ pkg.price }}</span>
                    <span class="package-coins">{{ pkg.totalCoins }}书币</span>
                    <span
                      v-if="pkg.bonusCoins > 0"
                      class="package-bonus"
                    >+{{ pkg.bonusCoins }}赠送</span>
                  </div>
                </div>
                <el-button
                  type="primary"
                  link
                  @click="goToRecharge"
                >
                  查看更多充值选项 →
                </el-button>
              </div>
            </template>
          </el-alert>
        </div>
      </div>

      <!-- 支付按钮 -->
      <div class="action-buttons">
        <el-button @click="$emit('update:visible', false)">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="purchasing"
          :disabled="!canPurchase"
          @click="confirmPurchase"
        >
          {{ purchaseButtonText }}
        </el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const props = defineProps({
  visible: Boolean,
  novelId: [Number, String],
  chapterId: [Number, String],
})

const emit = defineEmits(['update:visible', 'purchase-success', 'start-reading'])

const purchaseInfo = ref(null)
const balance = ref(0)
const purchaseType = ref('CHAPTER')
const showPreview = ref(true)
const purchasing = ref(false)
const recommendedPackages = ref([])

const dialogTitle = computed(() => {
  if (!purchaseInfo.value) return '购买确认'
  return purchaseInfo.value.chapterTitle ? '章节购买' : '小说购买'
})

const selectedPrice = computed(() => {
  if (!purchaseInfo.value) return 0
  if (purchaseType.value === 'CHAPTER') {
    return purchaseInfo.value.chapterPrice || 0
  }
  return purchaseInfo.value.wholeBookDiscountPrice || 0
})

const canPurchase = computed(() => {
  return selectedPrice.value > 0 && balance.value >= selectedPrice.value
})

const purchaseButtonText = computed(() => {
  if (purchasing.value) return '处理中...'
  if (!canPurchase.value && selectedPrice.value > 0) return '余额不足'
  const typeText = purchaseType.value === 'CHAPTER' ? '单章' : '整本'
  return `立即${typeText}购买 (${selectedPrice.value}书币)`
})

const selectPurchaseType = (type) => {
  purchaseType.value = type
}

const togglePreview = () => {
  showPreview.value = !showPreview.value
}

const fetchPurchaseInfo = async () => {
  try {
    const params = {
      novelId: props.novelId,
    }
    if (props.chapterId) {
      params.chapterId = props.chapterId
    }
    
    const response = await request.get('/pricing/purchase-info', { params })
    purchaseInfo.value = response.data
    
    if (props.chapterId) {
      purchaseType.value = 'CHAPTER'
    } else {
      purchaseType.value = 'WHOLE_BOOK'
    }
    
    await fetchBalance()
    await fetchRecommendedPackages()
  } catch (error) {
    console.error('获取购买信息失败:', error)
    ElMessage.error('获取购买信息失败')
  }
}

const fetchBalance = async () => {
  try {
    const response = await request.get('/wallet/balance')
    balance.value = response.data?.totalBalance || 0
  } catch (error) {
    console.error('获取余额失败:', error)
  }
}

const fetchRecommendedPackages = async () => {
  try {
    const targetAmount = selectedPrice.value - balance.value
    const response = await request.get('/pricing/recharge-packages', {
      params: targetAmount > 0 ? { targetAmount } : {}
    })
    recommendedPackages.value = (response.data || []).slice(0, 3)
  } catch (error) {
    console.error('获取推荐套餐失败:', error)
  }
}

const confirmPurchase = async () => {
  if (!canPurchase.value) {
    ElMessage.warning('请先充值或选择其他支付方式')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认${purchaseType.value === 'CHAPTER' ? '单章' : '整本'}购买？将扣除 ${selectedPrice.value} 书币`,
      '购买确认',
      {
        confirmButtonText: '确认购买',
        cancelButtonText: '取消',
        type: 'info',
      }
    )

    purchasing.value = true
    
    const purchaseData = {
      novelId: props.novelId,
      purchaseType: purchaseType.value === 'CHAPTER' ? 1 : 2,
    }
    
    if (purchaseType.value === 'CHAPTER' && props.chapterId) {
      purchaseData.chapterId = props.chapterId
    }

    await request.post('/users/me/purchases', purchaseData)
    
    ElMessage.success('购买成功！')
    emit('purchase-success')
    emit('update:visible', false)
    
    setTimeout(() => {
      emit('start-reading')
    }, 500)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('购买失败:', error)
      ElMessage.error(error.response?.data?.message || '购买失败，请重试')
    }
  } finally {
    purchasing.value = false
  }
}

const handleQuickRecharge = async (pkg) => {
  try {
    emit('update:visible', false)
    
    const rechargeData = {
      amount: pkg.price,
    }

    await request.post('/wallet/recharge', rechargeData)
    
    ElMessage.success(`充值成功！到账 ${pkg.totalCoins} 书币`)
    
    await fetchBalance()
    emit('update:visible', true)
  } catch (error) {
    console.error('快速充值失败:', error)
    ElMessage.error('充值失败，请重试')
  }
}

const goToRecharge = () => {
  emit('update:visible', false)
  // 使用nextTick确保对话框关闭后再跳转
  setTimeout(() => {
    window.location.href = '/recharge'
  }, 300)
}

const startReading = () => {
  emit('update:visible', false)
  emit('start-reading')
}

const resetForm = () => {
  purchaseInfo.value = null
  purchaseType.value = 'CHAPTER'
  showPreview.value = true
  purchasing.value = false
  recommendedPackages.value = []
}

watch(() => props.visible, (newVal) => {
  if (newVal && (props.novelId || props.chapterId)) {
    fetchPurchaseInfo()
  }
}, { immediate: true })

onMounted(() => {
  if (props.visible) {
    fetchPurchaseInfo()
  }
})
</script>

<style scoped>
.purchase-dialog {
  padding: 10px;
}

.novel-info {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.novel-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #303133;
}

.chapter-info {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.already-purchased {
  text-align: center;
  padding: 20px 0;
}

.purchase-options {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
}

.purchase-option {
  border: 2px solid #dcdfe6;
  border-radius: 8px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.purchase-option:hover {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.1);
}

.purchase-option.selected {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.option-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.option-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.option-price {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
}

.price-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.original-price {
  font-size: 12px;
  color: #909399;
  text-decoration: line-through;
}

.discount-price {
  font-size: 22px;
  font-weight: bold;
  color: #f56c6c;
}

.chapter-preview {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 13px;
  color: #606266;
}

.preview-content {
  background-color: #fafafa;
  padding: 12px;
  border-radius: 4px;
  font-size: 13px;
  line-height: 1.6;
  color: #606266;
  max-height: 150px;
  overflow-y: auto;
  text-align: justify;
}

.discount-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.upgrade-hint {
  font-size: 13px;
  color: #67c23a;
  font-weight: 500;
}

.benefits-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.benefit-item {
  font-size: 13px;
  color: #606266;
}

.balance-info {
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.balance-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.balance-row .label {
  color: #606266;
  font-size: 14px;
}

.balance-row .value {
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
}

.insufficient-balance {
  margin-top: 10px;
}

.recharge-recommendation {
  margin-top: 10px;
}

.recharge-recommendation p {
  margin: 0 0 10px 0;
  font-size: 13px;
  color: #606266;
}

.quick-packages {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.quick-package {
  padding: 8px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  min-width: 80px;
}

.quick-package:hover {
  border-color: #409eff;
  transform: translateY(-2px);
}

.quick-package.recommended {
  border-color: #e6a23c;
  background-color: #fdf6ec;
}

.quick-package.sufficient {
  border-color: #67c23a;
  background-color: #f0f9eb;
}

.package-price {
  font-weight: bold;
  color: #303133;
  font-size: 14px;
}

.package-coins {
  color: #409eff;
  font-size: 12px;
}

.package-bonus {
  color: #f56c6c;
  font-size: 11px;
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}
</style>

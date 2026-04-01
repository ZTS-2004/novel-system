<template>
  <div class="rating-wrapper">
    <div
      v-if="!interactive"
      class="rating-display"
    >
      <el-rate
        v-model="ratingValue"
        disabled
        show-score
        :score-template="ratingValue.toFixed(1)"
      />
      <span class="rating-count">({{ count }}人评价)</span>
    </div>
    <div
      v-else
      class="rating-interactive"
    >
      <div class="rating-label">
        {{ userScore > 0 ? '我的评分' : '点击评分' }}
      </div>
      <el-rate
        v-model="userScore"
        :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
        allow-half
        @change="handleRate"
      />
      <span
        v-if="userScore > 0"
        class="rating-text"
      >{{ getScoreText(userScore) }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { API } from '@/utils/request'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  novelId: {
    type: Number,
    required: true
  },
  rating: {
    type: Number,
    default: 0
  },
  count: {
    type: Number,
    default: 0
  },
  interactive: {
    type: Boolean,
    default: false
  }
})

const userStore = useUserStore()
const userScore = ref(0)
const ratingValue = computed(() => props.rating || 0)

const getScoreText = (score) => {
  if (score >= 4.5) return '力荐'
  if (score >= 4) return '推荐'
  if (score >= 3) return '还行'
  if (score >= 2) return '较差'
  return '很差'
}

const handleRate = async (value) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    userScore.value = 0
    return
  }
  try {
    await request({
      method: 'POST',
      url: API.novels.rate(props.novelId).path,
      data: { score: value }
    })
    ElMessage.success('评分成功')
  } catch (error) {
    ElMessage.error(error.message || '评分失败')
    userScore.value = 0
  }
}

const loadUserRating = async () => {
  if (!userStore.isLoggedIn || !props.interactive) return
  try {
    const res = await request({
      method: 'GET',
      url: API.novels.rating(props.novelId).path
    })
    userScore.value = res.data || 0
  } catch (error) {
    console.error('获取评分失败', error)
  }
}

watch(() => props.novelId, () => {
  loadUserRating()
}, { immediate: true })
</script>

<style scoped>
.rating-wrapper {
  display: inline-flex;
  align-items: center;
}

.rating-display {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rating-count {
  font-size: 12px;
  color: #909399;
}

.rating-interactive {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rating-label {
  font-size: 14px;
  color: #606266;
}

.rating-text {
  font-size: 14px;
  color: #f7ba2a;
  font-weight: 500;
}
</style>

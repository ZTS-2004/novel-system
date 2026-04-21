<template>
  <div class="ai-creation-panel">
    <!-- 功能 Tabs -->
    <el-tabs
      v-model="activeFunction"
      type="border-card"
      @tab-change="handleTabChange"
    >
      <!-- AI 扩写 -->
      <el-tab-pane
        label="AI 扩写"
        name="expand"
      >
        <div class="function-content">
          <el-input
            v-model="expandForm.context"
            type="textarea"
            :rows="6"
            placeholder="请输入前文内容，AI 将基于此进行扩写..."
            resize="vertical"
          />
          <div class="form-row">
            <el-input-number
              v-model="expandForm.length"
              :min="100"
              :max="5000"
              :step="100"
              placeholder="目标长度"
              style="width: 150px"
            />
            <span class="form-label">字</span>
            <el-input
              v-model="expandForm.prompt"
              placeholder="扩写提示（可选，如：继续描写战斗场景）"
              style="width: 300px"
            />
          </div>
          <div class="action-btns">
            <el-button
              type="primary"
              :loading="loading"
              icon="MagicStick"
              @click="handleExpand"
            >
              开始扩写
            </el-button>
          </div>
        </div>
      </el-tab-pane>

      <!-- AI 润色 -->
      <el-tab-pane
        label="AI 润色"
        name="polish"
      >
        <div class="function-content">
          <el-input
            v-model="polishForm.originalText"
            type="textarea"
            :rows="6"
            placeholder="请输入需要润色的文本内容..."
            resize="vertical"
          />
          <div class="form-row">
            <el-select
              v-model="polishForm.polishType"
              style="width: 150px"
            >
              <el-option
                label="润色优化"
                value="polish"
              />
              <el-option
                label="语法纠错"
                value="grammar"
              />
              <el-option
                label="精简表达"
                value="simplify"
              />
              <el-option
                label="增强描写"
                value="enhance"
              />
            </el-select>
            <el-input
              v-model="polishForm.style"
              placeholder="风格要求（可选，如：古风、现代、简洁）"
              style="width: 250px"
            />
          </div>
          <div class="action-btns">
            <el-button
              type="primary"
              :loading="loading"
              icon="MagicStick"
              @click="handlePolish"
            >
              开始润色
            </el-button>
          </div>
        </div>
      </el-tab-pane>

      <!-- AI 起名 -->
      <el-tab-pane
        label="AI 起名"
        name="naming"
      >
        <div class="function-content">
          <div class="form-row">
            <el-select
              v-model="namingForm.nameType"
              style="width: 180px"
            >
              <el-option
                label="角色名字"
                value="character"
              />
              <el-option
                label="地名"
                value="place"
              />
              <el-option
                label="功法/技能"
                value="skill"
              />
              <el-option
                label="宗门/门派"
                value="sect"
              />
              <el-option
                label="武器/法宝"
                value="weapon"
              />
            </el-select>
            <el-input-number
              v-model="namingForm.count"
              :min="1"
              :max="20"
              :step="1"
              placeholder="生成数量"
              style="width: 120px"
            />
          </div>
          <el-input
            v-model="namingForm.description"
            type="textarea"
            :rows="4"
            placeholder="描述要求（可选，如：清冷出尘的女主角名字）"
            resize="vertical"
          />
          <div class="action-btns">
            <el-button
              type="primary"
              :loading="loading"
              icon="MagicStick"
              @click="handleNaming"
            >
              开始生成
            </el-button>
          </div>

          <!-- 名字列表 -->
          <div
            v-if="namingResult.names.length > 0"
            class="result-section"
          >
            <el-divider content-position="left">
              生成的名字
            </el-divider>
            <div class="name-list">
              <el-tag
                v-for="(name, index) in namingResult.names"
                :key="index"
                size="large"
                effect="plain"
                class="name-tag"
              >
                {{ name }}
              </el-tag>
            </div>
          </div>
        </div>
      </el-tab-pane>

      <!-- AI 评价 -->
      <el-tab-pane
        label="AI 评价"
        name="evaluate"
      >
        <div class="function-content">
          <el-input
            v-model="evaluateForm.text"
            type="textarea"
            :rows="6"
            placeholder="请输入需要评价的小说片段..."
            resize="vertical"
          />
          <div class="action-btns">
            <el-button
              type="primary"
              :loading="loading"
              icon="MagicStick"
              @click="handleEvaluate"
            >
              开始评价
            </el-button>
          </div>

          <!-- 评价结果 -->
          <div
            v-if="evaluateResult.evaluation"
            class="result-section"
          >
            <el-divider content-position="left">
              AI 评价
            </el-divider>
            
            <!-- 评分雷达图 -->
            <div
              v-if="evaluateResult.scores && Object.keys(evaluateResult.scores).length > 0"
              class="scores-chart"
            >
              <div
                ref="radarChartRef"
                class="radar-chart"
              />
            </div>

            <!-- 评价文本 -->
            <div class="evaluation-text">
              <el-input
                v-model="evaluateResult.evaluation"
                type="textarea"
                :rows="8"
                readonly
              />
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 结果预览弹窗 -->
    <el-dialog
      v-model="resultDialogVisible"
      title="AI 生成结果"
      width="700px"
      destroy-on-close
    >
      <div class="result-dialog-content">
        <el-alert
          v-if="resultDialogData.polishedText"
          title="润色后的文本"
          type="success"
          :closable="false"
          style="margin-bottom: 16px"
        />
        <el-alert
          v-if="resultDialogData.expandedText"
          title="扩写后的文本"
          type="success"
          :closable="false"
          style="margin-bottom: 16px"
        />
        
        <el-input
          v-model="resultDialogData.content"
          type="textarea"
          :rows="12"
          readonly
          class="result-textarea"
        />
      </div>
      
      <template #footer>
        <el-button @click="resultDialogVisible = false">
          关闭
        </el-button>
        <el-button
          type="primary"
          icon="CopyDocument"
          @click="copyResult"
        >
          复制
        </el-button>
        <el-button
          v-if="resultDialogData.onApply"
          type="success"
          icon="Check"
          @click="applyResult"
        >
          应用
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import request from '@/utils/request'

// ==================== 响应式数据 ====================
const activeFunction = ref('expand')
const loading = ref(false)
const resultDialogVisible = ref(false)
const resultDialogData = reactive({
  content: '',
  polishedText: null,
  expandedText: null,
  onApply: null
})

// AI 扩写表单
const expandForm = reactive({
  context: '',
  length: 1000,
  prompt: ''
})

// AI 润色表单
const polishForm = reactive({
  originalText: '',
  polishType: 'polish',
  style: ''
})

// AI 起名表单
const namingForm = reactive({
  nameType: 'character',
  description: '',
  count: 5
})

// AI 起名结果
const namingResult = reactive({
  names: []
})

// AI 评价表单
const evaluateForm = reactive({
  text: ''
})

// AI 评价结果
const evaluateResult = reactive({
  evaluation: '',
  scores: {}
})

// 图表相关
const radarChartRef = ref(null)
let radarChartInstance = null

// ==================== 工具函数 ====================
/**
 * 复制到剪贴板
 */
const copyResult = async () => {
  try {
    await navigator.clipboard.writeText(resultDialogData.content)
    ElMessage.success('复制成功')
  } catch (error) {
    ElMessage.error('复制失败')
  }
}

/**
 * 应用结果
 */
const applyResult = () => {
  if (resultDialogData.onApply) {
    resultDialogData.onApply(resultDialogData.content)
    resultDialogVisible.value = false
    ElMessage.success('应用成功')
  }
}

/**
 * 初始化雷达图
 */
const initRadarChart = async () => {
  await nextTick()
  if (!radarChartRef.value) return

  radarChartInstance = echarts.init(radarChartRef.value)

  const option = {
    tooltip: {},
    radar: {
      indicator: [
        { name: '剧情', max: 10 },
        { name: '人物', max: 10 },
        { name: '文笔', max: 10 },
        { name: '创意', max: 10 },
        { name: '节奏', max: 10 }
      ],
      radius: '65%'
    },
    series: [{
      name: '评分',
      type: 'radar',
      data: [
        {
          value: [0, 0, 0, 0, 0],
          name: '评分',
          areaStyle: {
            color: 'rgba(64, 158, 255, 0.5)'
          },
          lineStyle: {
            color: '#409EFF'
          },
          itemStyle: {
            color: '#409EFF'
          }
        }
      ]
    }]
  }

  radarChartInstance.setOption(option)
}

/**
 * 更新雷达图数据
 */
const updateRadarChart = (scores) => {
  if (!radarChartInstance) return

  const indicators = []
  const values = []

  if (scores.plot !== undefined) {
    indicators.push({ name: '剧情', max: 10 })
    values.push(scores.plot)
  }
  if (scores.character !== undefined) {
    indicators.push({ name: '人物', max: 10 })
    values.push(scores.character)
  }
  if (scores.writing !== undefined) {
    indicators.push({ name: '文笔', max: 10 })
    values.push(scores.writing)
  }
  if (scores.creativity !== undefined) {
    indicators.push({ name: '创意', max: 10 })
    values.push(scores.creativity)
  }
  if (scores.pacing !== undefined) {
    indicators.push({ name: '节奏', max: 10 })
    values.push(scores.pacing)
  }

  radarChartInstance.setOption({
    radar: { indicator: indicators },
    series: [{
      data: [{
        value: values,
        areaStyle: { color: 'rgba(64, 158, 255, 0.5)' },
        lineStyle: { color: '#409EFF' },
        itemStyle: { color: '#409EFF' }
      }]
    }]
  })
}

// ==================== API 调用 ====================
/**
 * AI 扩写
 */
const handleExpand = async () => {
  if (!expandForm.context || !expandForm.context.trim()) {
    ElMessage.warning('请输入前文内容')
    return
  }

  loading.value = true
  try {
    const res = await request.post('/ai/expand', {
      context: expandForm.context.trim(),
      length: expandForm.length,
      prompt: expandForm.prompt || '小说续写'
    })

    if (res.code === 200 && res.data) {
      resultDialogData.content = res.data
      resultDialogData.polishedText = null
      resultDialogData.expandedText = res.data
      resultDialogData.onApply = (content) => {
        // 由父组件处理应用逻辑
        emit('apply-expand', content)
      }
      resultDialogVisible.value = true
      ElMessage.success('扩写成功')
    }
  } catch (error) {
    console.error('AI 扩写失败:', error)
    ElMessage.error('AI 扩写失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

/**
 * AI 润色
 */
const handlePolish = async () => {
  if (!polishForm.originalText || !polishForm.originalText.trim()) {
    ElMessage.warning('请输入需要润色的文本')
    return
  }

  loading.value = true
  try {
    const res = await request.post('/ai/polish', {
      originalText: polishForm.originalText.trim(),
      polishType: polishForm.polishType,
      style: polishForm.style || ''
    })

    if (res.code === 200 && res.data) {
      resultDialogData.content = res.data.polishedText
      resultDialogData.polishedText = res.data.polishedText
      resultDialogData.expandedText = null
      resultDialogData.onApply = (content) => {
        emit('apply-polish', content)
      }
      resultDialogVisible.value = true
      ElMessage.success('润色成功')
    }
  } catch (error) {
    console.error('AI 润色失败:', error)
    ElMessage.error('AI 润色失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

/**
 * AI 起名
 */
const handleNaming = async () => {
  if (!namingForm.nameType) {
    ElMessage.warning('请选择起名类型')
    return
  }

  loading.value = true
  try {
    const res = await request.post('/ai/naming', {
      nameType: namingForm.nameType,
      description: namingForm.description || '',
      count: namingForm.count
    })

    if (res.code === 200 && res.data) {
      namingResult.names = res.data.names || []
      ElMessage.success(`生成了${namingResult.names.length}个名字`)
    }
  } catch (error) {
    console.error('AI 起名失败:', error)
    ElMessage.error('AI 起名失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

/**
 * AI 评价
 */
const handleEvaluate = async () => {
  if (!evaluateForm.text || !evaluateForm.text.trim()) {
    ElMessage.warning('请输入需要评价的文本')
    return
  }

  loading.value = true
  try {
    const res = await request.post('/ai/evaluate', {
      text: evaluateForm.text.trim()
    })

    if (res.code === 200 && res.data) {
      evaluateResult.evaluation = res.data.evaluation || res.data.evaluationText
      evaluateResult.scores = res.data.scores || {}

      // 初始化并更新雷达图
      await initRadarChart()
      updateRadarChart(evaluateResult.scores)

      ElMessage.success('评价完成')
    }
  } catch (error) {
    console.error('AI 评价失败:', error)
    ElMessage.error('AI 评价失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

/**
 * Tab 切换
 */
const handleTabChange = (name) => {
  // 清空不需要的结果
  if (name !== 'naming') {
    namingResult.names = []
  }
  if (name !== 'evaluate') {
    evaluateResult.evaluation = ''
    evaluateResult.scores = {}
    radarChartInstance = null
  }
}

// ==================== 生命周期 ====================
watch(() => resultDialogVisible.value, (val) => {
  if (!val) {
    radarChartInstance = null
  }
})

// 定义 emits
const emit = defineEmits(['apply-expand', 'apply-polish'])
</script>

<style scoped>
.ai-creation-panel {
  padding: 20px;
}

.function-content {
  padding: 16px;
}

.form-row {
  margin: 16px 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.form-label {
  font-size: 14px;
  color: #909399;
}

.action-btns {
  margin-top: 16px;
  text-align: right;
}

.result-section {
  margin-top: 24px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 4px;
}

.name-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 16px;
}

.name-tag {
  font-size: 14px;
  padding: 8px 16px;
}

.scores-chart {
  margin: 20px 0;
  display: flex;
  justify-content: center;
}

.radar-chart {
  width: 400px;
  height: 400px;
}

.evaluation-text {
  margin-top: 16px;
}

.result-dialog-content {
  padding: 8px 0;
}

.result-textarea {
  font-family: 'Courier New', monospace;
  line-height: 1.8;
}
</style>

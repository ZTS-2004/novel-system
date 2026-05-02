<template>
  <el-dialog v-model="visible" title="提交反馈" width="500px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="反馈类型">
        <el-tag :type="getTypeTagType(form.type)">
          {{ getTypeLabel(form.type) }}
        </el-tag>
      </el-form-item>
      <el-form-item label="问题对象">
        <span class="target-title">{{ form.targetTitle }}</span>
      </el-form-item>
      <el-form-item label="问题描述" prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="4"
          placeholder="请详细描述您发现的问题..."
          maxlength="500"
          show-word-limit
        />
      </el-form-item>
      <el-form-item label="问题截图">
        <div class="upload-area">
          <el-upload
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :file-list="fileList"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            :limit="3"
            accept="image/*"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">最多上传3张图片，支持JPG、PNG格式</div>
        </div>
      </el-form-item>
      <el-form-item label="优先级">
        <el-radio-group v-model="form.priority">
          <el-radio :value="1">紧急</el-radio>
          <el-radio :value="2">普通</el-radio>
          <el-radio :value="3">低</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">提交反馈</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
  import { ref, reactive, computed } from 'vue'
  import { ElMessage } from 'element-plus'
  import { Plus } from '@element-plus/icons-vue'
  import { API, request } from '@/utils/request'

  const emit = defineEmits(['success'])

  const visible = ref(false)
  const submitting = ref(false)
  const formRef = ref(null)
  const fileList = ref([])
  const uploadedImages = ref([])

  const form = reactive({
    type: '',
    targetId: null,
    targetTitle: '',
    content: '',
    priority: 2,
    images: '',
  })

  const rules = {
    content: [
      { required: true, message: '请输入问题描述', trigger: 'blur' },
      { min: 10, message: '描述至少10个字', trigger: 'blur' },
    ],
  }

  const typeOptions = [
    { value: 'NOVEL', label: '小说反馈', tagType: 'danger' },
    { value: 'CHAPTER', label: '章节反馈', tagType: 'warning' },
    { value: 'COMMENT', label: '评论反馈', tagType: 'info' },
    { value: 'ORDER', label: '订单反馈', tagType: 'success' },
  ]

  const getTypeLabel = (type) => {
    const option = typeOptions.find((t) => t.value === type)
    return option ? option.label : type
  }

  const getTypeTagType = (type) => {
    const option = typeOptions.find((t) => t.value === type)
    return option ? option.tagType : 'info'
  }

  const open = (options) => {
    form.type = options.type || ''
    form.targetId = options.targetId || null
    form.targetTitle = options.targetTitle || ''
    form.content = ''
    form.priority = 2
    form.images = ''
    fileList.value = []
    uploadedImages.value = []
    visible.value = true
  }

  const handleFileChange = async (file, files) => {
    fileList.value = files
  }

  const handleFileRemove = (file, files) => {
    fileList.value = files
  }

  const uploadImages = async () => {
    const images = []
    const failedFiles = []
    for (const file of fileList.value) {
      if (file.raw) {
        const formData = new FormData()
        formData.append('file', file.raw)
        try {
          const res = await request({
            method: 'POST',
            url: '/upload/feedback',
            data: formData,
            headers: { 'Content-Type': 'multipart/form-data' },
          })
          images.push(res.data)
        } catch (error) {
          failedFiles.push(file.name || '未知文件')
          ElMessage.error(`图片 ${file.name || '未知文件'} 上传失败`)
        }
      } else if (file.url) {
        images.push(file.url)
      }
    }
    if (failedFiles.length > 0) {
      fileList.value = fileList.value.filter((f) => !failedFiles.includes(f.name || '未知文件'))
    }
    return images.join(',')
  }

  const handleSubmit = async () => {
    if (!formRef.value) return

    await formRef.value.validate(async (valid) => {
      if (!valid) return

      submitting.value = true
      try {
        if (fileList.value.length > 0) {
          form.images = await uploadImages()
        }

        await request({
          method: 'POST',
          url: API.feedback.create.path,
          data: {
            type: form.type,
            targetId: form.targetId,
            targetTitle: form.targetTitle,
            content: form.content,
            priority: form.priority,
            images: form.images,
          },
        })

        ElMessage.success('反馈提交成功，我们会尽快处理')
        visible.value = false
        emit('success')
      } catch (error) {
        if (error.message) {
          ElMessage.error(error.message)
        }
      } finally {
        submitting.value = false
      }
    })
  }

  defineExpose({ open })
</script>

<style scoped>
  .target-title {
    color: #409eff;
    font-weight: 500;
  }

  .upload-area {
    width: 100%;
  }

  .upload-tip {
    font-size: 12px;
    color: #909399;
    margin-top: 8px;
  }

  :deep(.el-upload-list--picture-card) {
    display: flex;
    flex-wrap: wrap;
  }

  :deep(.el-upload--picture-card) {
    width: 80px;
    height: 80px;
    line-height: 78px;
  }
</style>

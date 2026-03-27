<template>
  <div class="cover-upload">
    <div class="cover-preview" :class="{ 'has-image': previewUrl }" @click="triggerUpload">
      <img v-if="previewUrl" :src="previewUrl" alt="封面预览" class="preview-image" />
      <div v-else class="preview-placeholder">
        <el-icon class="upload-icon"><Plus /></el-icon>
        <span class="upload-text">{{ placeholder }}</span>
      </div>
      <div v-if="previewUrl" class="preview-overlay">
        <el-icon class="replace-icon"><Refresh /></el-icon>
        <span>点击更换</span>
      </div>
    </div>
    <input
      ref="fileInputRef"
      type="file"
      accept="image/jpeg,image/png"
      class="file-input"
      @change="handleFileChange"
    />
    <div class="cover-tips">
      <p>支持 JPG、PNG 格式</p>
      <p>文件大小不超过 2MB</p>
      <p>建议尺寸比例 2:3</p>
    </div>
    <el-dialog v-model="cropperVisible" title="裁剪封面图片" width="500px" append-to-body>
      <div class="cropper-container">
        <img ref="cropperImgRef" :src="cropperSrc" alt="裁剪预览" class="cropper-image" />
      </div>
      <template #footer>
        <el-button @click="cropperVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="handleConfirm">确认上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { API } from '@/utils/request'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  placeholder: {
    type: String,
    default: '上传封面'
  },
  required: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const fileInputRef = ref(null)
const previewUrl = ref(props.modelValue)
const cropperVisible = ref(false)
const cropperSrc = ref('')
const uploading = ref(false)

watch(() => props.modelValue, (val) => {
  previewUrl.value = val
})

const triggerUpload = () => {
  fileInputRef.value?.click()
}

const handleFileChange = (e) => {
  const file = e.target.files?.[0]
  if (!file) return

  const allowedTypes = ['image/jpeg', 'image/png']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('仅支持 JPG、PNG 格式图片')
    fileInputRef.value.value = ''
    return
  }

  if (file.size > 2 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 2MB')
    fileInputRef.value.value = ''
    return
  }

  const reader = new FileReader()
  reader.onload = (e) => {
    cropperSrc.value = e.target?.result
    cropperVisible.value = true
  }
  reader.readAsDataURL(file)
}

const handleConfirm = async () => {
  if (!cropperSrc.value) return

  uploading.value = true
  try {
    const blob = await fetch(cropperSrc.value).then(r => r.blob())
    const formData = new FormData()
    formData.append('file', blob, 'cover.jpg')

    const res = await request({
      method: 'POST',
      url: API.upload.cover.path,
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    const coverUrl = res.data
    previewUrl.value = coverUrl
    emit('update:modelValue', coverUrl)
    emit('success', coverUrl)
    ElMessage.success('封面上传成功')
    cropperVisible.value = false
  } catch (error) {
    ElMessage.error(error.message || '上传失败')
  } finally {
    uploading.value = false
    fileInputRef.value.value = ''
  }
}
</script>

<style scoped>
.cover-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.cover-preview {
  position: relative;
  width: 150px;
  height: 200px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s;
  background: #f5f7fa;
}

.cover-preview:hover {
  border-color: #409eff;
}

.cover-preview.has-image {
  border-style: solid;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.upload-icon {
  font-size: 40px;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 14px;
}

.preview-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
}

.cover-preview:hover .preview-overlay {
  opacity: 1;
}

.replace-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.file-input {
  display: none;
}

.cover-tips {
  text-align: center;
  font-size: 12px;
  color: #909399;
  margin: 0;
}

.cover-tips p {
  margin: 2px 0;
}

.cropper-container {
  width: 100%;
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border-radius: 8px;
}

.cropper-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}
</style>

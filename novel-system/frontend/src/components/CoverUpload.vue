<template>
  <div class="cover-upload">
    <div class="cover-preview" :class="{ 'has-image': previewUrl }" @click="triggerUpload">
      <img v-if="previewUrl" :src="getFullUrl(previewUrl)" alt="封面预览" class="preview-image" />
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
      <p>建议尺寸比例 2:3</p>
      <p>可裁剪调整图片</p>
    </div>
    <el-dialog v-model="cropperVisible" title="裁剪封面图片" width="700px" append-to-body>
      <div class="cropper-wrapper">
        <div class="cropper-main">
          <img ref="cropperImgRef" :src="cropperSrc" alt="裁剪图片" class="cropper-image" />
        </div>
        <div class="cropper-sidebar">
          <div class="preview-title">预览效果</div>
          <div class="preview-box">
            <img v-if="croppedImage" :src="croppedImage" alt="裁剪预览" />
            <div v-else class="preview-placeholder-small">等待裁剪...</div>
          </div>
          <div class="cropper-actions">
            <el-button-group>
              <el-button @click="rotateLeft" title="向左旋转90度">
                <el-icon><RefreshLeft /></el-icon>
              </el-button>
              <el-button @click="rotateRight" title="向右旋转90度">
                <el-icon><RefreshRight /></el-icon>
              </el-button>
            </el-button-group>
          </div>
          <div class="cropper-zoom">
            <span class="zoom-label">缩放</span>
            <el-slider v-model="zoomValue" :min="-50" :max="50" :show-tooltip="false" @input="handleZoom" />
          </div>
          <div class="size-tips">
            <p>拖动图片可调整位置</p>
            <p>拖动裁剪框可调整区域</p>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="cropperVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="handleConfirm">确认裁剪并上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, nextTick, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Refresh, RefreshLeft, RefreshRight } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { API } from '@/utils/request'
import Cropper from 'cropperjs'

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
const cropperImgRef = ref(null)
const previewUrl = ref(props.modelValue)
const cropperVisible = ref(false)
const cropperSrc = ref('')
const croppedImage = ref('')
const uploading = ref(false)
const originalFile = ref(null)
const zoomValue = ref(0)

let cropperInstance = null

const getFullUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return path
}

watch(() => props.modelValue, (val) => {
  previewUrl.value = val
})

watch(cropperVisible, async (val) => {
  if (val) {
    await nextTick()
    setTimeout(() => {
      initCropper()
    }, 100)
  } else {
    if (cropperInstance) {
      cropperInstance.destroy()
      cropperInstance = null
    }
  }
})

const initCropper = () => {
  if (cropperInstance) {
    cropperInstance.destroy()
    cropperInstance = null
  }

  const imgEl = cropperImgRef.value
  if (!imgEl || !imgEl.complete || !imgEl.naturalWidth) {
    setTimeout(initCropper, 100)
    return
  }

  cropperInstance = new Cropper(imgEl, {
    aspectRatio: 2 / 3,
    viewMode: 1,
    dragMode: 'crop',
    autoCropArea: 0.8,
    restore: false,
    guides: true,
    center: true,
    highlight: false,
    cropBoxMovable: true,
    cropBoxResizable: true,
    toggleDragModeOnDblclick: false,
    background: true,
    responsive: true,
    ready: () => {
      updatePreview()
    },
    crop: () => {
      updatePreview()
    }
  })
}

const updatePreview = () => {
  if (!cropperInstance) return
  const canvas = cropperInstance.getCroppedCanvas({
    width: 300,
    height: 450,
    imageSmoothingEnabled: true,
    imageSmoothingQuality: 'high'
  })
  if (canvas) {
    croppedImage.value = canvas.toDataURL('image/jpeg', 0.9)
  }
}

const rotateLeft = () => {
  if (!cropperInstance) return
  cropperInstance.rotate(-90)
}

const rotateRight = () => {
  if (!cropperInstance) return
  cropperInstance.rotate(90)
}

const handleZoom = (value) => {
  if (!cropperInstance) return
  try {
    const imageData = cropperInstance.getImageData()
    if (imageData && typeof imageData.scaleX === 'number') {
      const currentScale = imageData.scaleX
      const scaleDelta = (value - zoomValue.value) * 0.01
      const newScale = currentScale + scaleDelta
      cropperInstance.zoomTo(newScale)
    }
  } catch (e) {
    console.warn('Zoom failed:', e)
  }
  zoomValue.value = value
}

const handleConfirm = async () => {
  if (!cropperInstance) {
    ElMessage.error('裁剪组件未初始化')
    return
  }

  uploading.value = true
  try {
    const canvas = cropperInstance.getCroppedCanvas({
      width: 600,
      height: 900,
      imageSmoothingEnabled: true,
      imageSmoothingQuality: 'high'
    })

    if (!canvas) {
      throw new Error('裁剪失败')
    }

    const blob = await new Promise((resolve) => {
      canvas.toBlob(resolve, 'image/jpeg', 0.9)
    })

    const formData = new FormData()
    formData.append('file', blob, 'cover.jpg')

    const res = await request({
      method: 'POST',
      url: API.upload.cover.path,
      data: formData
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
    originalFile.value = null
  }
}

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

  originalFile.value = file

  const reader = new FileReader()
  reader.onload = (e) => {
    cropperSrc.value = e.target?.result
    croppedImage.value = ''
    zoomValue.value = 0
    cropperVisible.value = true
  }
  reader.readAsDataURL(file)
}

onUnmounted(() => {
  if (cropperInstance) {
    cropperInstance.destroy()
  }
})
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

.cropper-wrapper {
  display: flex;
  gap: 20px;
  height: 400px;
  width: 100%;
}

.cropper-main {
  flex: 1;
  min-height: 350px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border-radius: 8px;
  overflow: hidden;
}

.cropper-image {
  display: block;
  max-width: 100%;
  max-height: 100%;
}

.cropper-sidebar {
  width: 130px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.preview-title {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
}

.preview-box {
  width: 80px;
  height: 120px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  background: #f5f7fa;
}

.preview-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-placeholder-small {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  color: #909399;
}

.cropper-actions {
  display: flex;
  gap: 8px;
}

.cropper-zoom {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.zoom-label {
  font-size: 12px;
  color: #606266;
}

.size-tips {
  font-size: 11px;
  color: #909399;
  text-align: center;
}

.size-tips p {
  margin: 2px 0;
}

:deep(.cropper-view-box) {
  outline: 2px solid #409eff;
  outline-color: rgba(64, 158, 255, 0.75);
}

:deep(.cropper-line) {
  background-color: #409eff;
}

:deep(.cropper-point) {
  background-color: #409eff;
  width: 8px;
  height: 8px;
  opacity: 1;
}

:deep(.cropper-modal) {
  background-color: rgba(0, 0, 0, 0.5);
}

:deep(.cropper-crop-box) {
  border: 1px solid #fff;
}

:deep(.cropper-container) {
  width: 100%;
  height: 100%;
}

:deep(.cropper-canvas) {
  width: 100%;
  height: 100%;
}

:deep(img) {
  max-width: 100%;
}
</style>

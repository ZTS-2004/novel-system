<template>
  <div class="cover-upload">
    <div class="cover-preview" :class="{ 'has-image': previewUrl }" @click="triggerUpload">
      <img v-if="previewUrl" :src="getFullUrl(previewUrl)" alt="封面预览" class="preview-image" />
      <div v-else class="preview-placeholder">
        <el-icon class="upload-icon">
          <Plus />
        </el-icon>
        <span class="upload-text">{{ placeholder }}</span>
      </div>
      <div v-if="previewUrl" class="preview-overlay">
        <el-icon class="replace-icon">
          <Refresh />
        </el-icon>
        <span>点击更换</span>
      </div>
    </div>
    <input ref="fileInputRef" type="file" accept="image/jpeg,image/png" class="file-input" @change="handleFileChange" />
    <div class="cover-tips">
      <p>支持 JPG、PNG 格式</p>
      <p>建议尺寸比例 {{ displayRatio }}</p>
      <p>可裁剪调整图片</p>
    </div>
    <el-button class="random-cover-btn" type="primary" plain :loading="randomLoading" @click.stop="handleRandomCover">
      <el-icon><Picture /></el-icon>
      随机封面
    </el-button>
    <el-dialog
      v-model="cropperVisible"
      title="裁剪封面图片"
      width="800px"
      append-to-body
      destroy-on-close
      @closed="onDialogClosed"
    >
      <div class="cropper-container-wrapper">
        <div class="cropper-area">
          <img ref="cropperImgRef" :src="cropperSrc" alt="裁剪图片" crossorigin="anonymous" />
        </div>
        <div class="cropper-sidebar">
          <div class="preview-title">预览效果</div>
          <div class="preview-box">
            <canvas ref="previewCanvasRef" :width="100" :height="Math.round(100 / props.aspectRatio)" />
          </div>
          <div class="cropper-actions">
            <el-button-group>
              <el-button title="向左旋转90度" @click="rotate(-90)">
                <el-icon><RefreshLeft /></el-icon>
              </el-button>
              <el-button title="向右旋转90度" @click="rotate(90)">
                <el-icon><RefreshRight /></el-icon>
              </el-button>
            </el-button-group>
          </div>
          <div class="size-tips">
            <p>拖动裁剪框调整区域</p>
            <p>点击确认上传</p>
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
  import { ref, watch, nextTick, onUnmounted, computed } from 'vue'
  import { ElMessage } from 'element-plus'
  import { Plus, Refresh, RefreshLeft, RefreshRight, Picture } from '@element-plus/icons-vue'
  import request from '@/utils/request'
  import { API } from '@/utils/request'
  import { useUserStore } from '@/stores/user'
  import Cropper from 'cropperjs'
  import 'cropperjs/dist/cropper.css'

  const userStore = useUserStore()

  const props = defineProps({
    modelValue: {
      type: String,
      default: '',
    },
    placeholder: {
      type: String,
      default: '上传封面',
    },
    required: {
      type: Boolean,
      default: false,
    },
    aspectRatio: {
      type: Number,
      default: 2 / 3,
    },
  })

  const emit = defineEmits(['update:modelValue', 'success'])

  const displayRatio = computed(() => {
    const ratio = props.aspectRatio
    if (Math.abs(ratio - 2 / 3) < 0.01) return '2:3'
    if (Math.abs(ratio - 3 / 2) < 0.01) return '3:2'
    if (Math.abs(ratio - 4 / 3) < 0.01) return '4:3'
    return `${ratio.toFixed(2)}:1`
  })

  const fileInputRef = ref(null)
  const cropperImgRef = ref(null)
  const previewCanvasRef = ref(null)
  const previewUrl = ref(props.modelValue)
  const cropperVisible = ref(false)
  const cropperSrc = ref('')
  const uploading = ref(false)
  const randomLoading = ref(false)
  const originalFile = ref(null)

  let cropperInstance = null
  let currentRotation = 0

  // 统一使用与 request.ts 相同的 getFileUrl 逻辑
  const getFullUrl = (path) => {
    if (!path) return ''
    if (path.startsWith('http')) return path
    if (path.startsWith('/default-cover')) return path
    if (path.startsWith('/uploads')) return path.replace('/uploads', '/api/upload')
    if (path.startsWith('/upload')) return `/api${path}`
    // 文件名拼接 /api/upload/ 前缀
    const normalizedPath = path.startsWith('/') ? path.slice(1) : path
    return `/api/upload/${normalizedPath}`
  }

  watch(
    () => props.modelValue,
    (val) => {
      previewUrl.value = val
    }
  )

  watch(cropperVisible, async (val) => {
    if (val) {
      await nextTick()
      initCropper()
    } else {
      destroyCropper()
    }
  })

  const onDialogClosed = () => {
    destroyCropper()
    cropperSrc.value = ''
  }

  const destroyCropper = () => {
    if (cropperInstance) {
      cropperInstance.destroy()
      cropperInstance = null
    }
    currentRotation = 0
  }

  const initCropper = () => {
    destroyCropper()

    const imageElement = cropperImgRef.value
    if (!imageElement) {
      setTimeout(initCropper, 100)
      return
    }

    const initCropperInstance = () => {
      if (!imageElement || !imageElement.complete || imageElement.naturalWidth === 0) {
        setTimeout(initCropperInstance, 100)
        return
      }

      cropperInstance = new Cropper(imageElement, {
        aspectRatio: props.aspectRatio,
        viewMode: 1,
        dragMode: 'move',
        autoCropArea: 0.95,
        restore: false,
        guides: true,
        center: true,
        highlight: false,
        cropBoxMovable: true,
        cropBoxResizable: true,
        toggleDragModeOnDblclick: false,
        background: true,
        responsive: true,
        preview: previewCanvasRef.value,
        ready() {
          updatePreview()
        },
        crop() {
          updatePreview()
        },
      })
    }

    if (imageElement.complete && imageElement.naturalWidth > 0) {
      initCropperInstance()
    } else {
      imageElement.onload = initCropperInstance
      if (cropperSrc.value) {
        imageElement.src = cropperSrc.value
      }
    }
  }

  const updatePreview = () => {
    if (!cropperInstance) return
    const croppedCanvas = cropperInstance.getCroppedCanvas({
      width: 80,
      height: 120,
      imageSmoothingEnabled: true,
      imageSmoothingQuality: 'medium',
    })
    if (croppedCanvas && previewCanvasRef.value) {
      const ctx = previewCanvasRef.value.getContext('2d')
      if (ctx) {
        ctx.clearRect(0, 0, previewCanvasRef.value.width, previewCanvasRef.value.height)
        ctx.drawImage(croppedCanvas, 0, 0, previewCanvasRef.value.width, previewCanvasRef.value.height)
      }
    }
  }

  const rotate = (degree) => {
    if (!cropperInstance) return
    currentRotation += degree
    cropperInstance.rotate(degree)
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
        height: Math.round(600 / props.aspectRatio),
        imageSmoothingEnabled: true,
        imageSmoothingQuality: 'high',
      })

      if (!canvas) {
        throw new Error('裁剪失败，请重试')
      }

      const blob = await new Promise((resolve, reject) => {
        canvas.toBlob(
          (b) => {
            if (b) resolve(b)
            else reject(new Error('生成图片失败'))
          },
          'image/jpeg',
          0.92
        )
      })

      if (blob.size > 2 * 1024 * 1024) {
        ElMessage.error('图片大小不能超过2MB')
        return
      }

      const formData = new FormData()
      formData.append('file', blob, 'cover.jpg')

      const res = await request({
        method: 'POST',
        url: API.upload.cover.path,
        data: formData,
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      })

      const coverUrl = res.data
      previewUrl.value = coverUrl
      emit('update:modelValue', coverUrl)
      emit('success', coverUrl)
      ElMessage.success('封面上传成功')
      cropperVisible.value = false
    } catch (error) {
      console.error('上传失败:', error)
      if (error.code === 403) {
        const refreshed = await userStore.refreshToken()
        if (refreshed) {
          ElMessage.info('权限已更新，请重新上传')
        } else {
          ElMessage.error('无权限上传，请先申请成为作者')
        }
      } else if (error.code === 401) {
        ElMessage.error('请先登录')
      } else {
        ElMessage.error(error.message || '上传失败，请重试')
      }
    } finally {
      uploading.value = false
      if (fileInputRef.value) {
        fileInputRef.value.value = ''
      }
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
      if (fileInputRef.value) {
        fileInputRef.value.value = ''
      }
      return
    }

    if (file.size > 5 * 1024 * 1024) {
      ElMessage.error('图片大小不能超过5MB')
      if (fileInputRef.value) {
        fileInputRef.value.value = ''
      }
      return
    }

    originalFile.value = file

    const reader = new FileReader()
    reader.onload = (e) => {
      cropperSrc.value = e.target?.result
      cropperVisible.value = true
    }
    reader.onerror = () => {
      ElMessage.error('读取图片失败')
      if (fileInputRef.value) {
        fileInputRef.value.value = ''
      }
    }
    reader.readAsDataURL(file)
  }

  const handleRandomCover = async () => {
    randomLoading.value = true
    try {
      const res = await request({
        method: API.upload.randomCover.method,
        url: API.upload.randomCover.path,
      })
      const coverUrl = res.data
      previewUrl.value = coverUrl
      emit('update:modelValue', coverUrl)
      emit('success', coverUrl)
      ElMessage.success('已随机生成封面')
    } catch (error) {
      console.error('获取随机封面失败:', error)
      ElMessage.error(error.message || '获取随机封面失败')
    } finally {
      randomLoading.value = false
    }
  }

  onUnmounted(() => {
    destroyCropper()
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

  .cropper-container-wrapper {
    display: flex;
    gap: 20px;
    height: 450px;
  }

  .cropper-area {
    flex: 1;
    background: #f5f7fa;
    border-radius: 8px;
    overflow: hidden;
    position: relative;
    min-height: 400px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .cropper-area img {
    display: block;
    max-width: 100%;
    max-height: 100%;
  }

  .cropper-sidebar {
    width: 140px;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 16px;
    padding-top: 10px;
  }

  .preview-title {
    font-size: 14px;
    color: #606266;
    font-weight: 500;
  }

  .preview-box {
    width: 80px;
    height: 120px;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    overflow: hidden;
    background: #fff;
  }

  .preview-box canvas {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .cropper-actions {
    display: flex;
    gap: 8px;
  }

  .size-tips {
    font-size: 12px;
    color: #909399;
    text-align: center;
  }

  .size-tips p {
    margin: 4px 0;
  }

  .random-cover-btn {
    margin-top: 8px;
  }
</style>

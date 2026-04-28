<template>
  <Teleport to="body">
    <Transition name="confirm-dialog">
      <div
        v-if="modelValue"
        class="confirm-dialog-overlay"
        :class="{ 'is-visible': modelValue }"
        @click.self="handleOverlayClick"
        @keydown.esc="handleCancel"
      >
        <div
          ref="dialogRef"
          class="confirm-dialog-container"
          :class="[`dialog-${type}`, { 'is-loading': loading }]"
          role="alertdialog"
          :aria-modal="true"
          :aria-labelledby="dialogId + '-title'"
          :aria-describedby="dialogId + '-content'"
          tabindex="-1"
          @keydown.tab="handleTabKey"
        >
          <!-- 对话框头部 -->
          <div class="dialog-header">
            <div class="header-content">
              <div class="dialog-icon" :class="`icon-${type}`">
                <slot name="icon">
                  <el-icon>
                    <Warning v-if="type === 'warning'" />
                    <SuccessFilled v-else-if="type === 'success'" />
                    <InfoFilled v-else-if="type === 'info'" />
                    <CircleCloseFilled v-else-if="type === 'error'" />
                    <QuestionFilled v-else />
                  </el-icon>
                </slot>
              </div>
              <h3 :id="dialogId + '-title'" class="dialog-title">
                {{ title }}
              </h3>
            </div>
            <button
              v-if="showClose"
              type="button"
              class="dialog-close-btn"
              aria-label="关闭对话框"
              @click="handleCancel"
            >
              <el-icon><Close /></el-icon>
            </button>
          </div>

          <!-- 对话框内容 -->
          <div :id="dialogId + '-content'" class="dialog-body">
            <p class="dialog-message">
              <slot>{{ message }}</slot>
            </p>

            <!-- 自定义输入框（可选） -->
            <div v-if="showInput" class="dialog-input-wrapper">
              <el-input
                ref="inputRef"
                v-model="inputValue"
                :placeholder="inputPlaceholder"
                :type="inputType"
                :maxlength="inputMaxLength"
                show-word-limit
                autofocus
                @keyup.enter="handleConfirm"
              />
              <span v-if="inputError" class="input-error-msg">{{ inputError }}</span>
            </div>
          </div>

          <!-- 对话框底部按钮 -->
          <div class="dialog-footer">
            <button
              ref="cancelBtnRef"
              type="button"
              class="dialog-btn btn-cancel"
              :disabled="loading"
              @click="handleCancel"
            >
              {{ cancelButtonText }}
            </button>
            <button
              ref="confirmBtnRef"
              type="button"
              class="dialog-btn btn-confirm"
              :class="`btn-${type}`"
              :disabled="loading || (showInput && !inputValue.trim())"
              @click="handleConfirm"
            >
              <span v-if="loading" class="btn-loading">
                <el-icon class="is-loading"><Loading /></el-icon>
              </span>
              <span>{{ confirmButtonText }}</span>
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
  import { ref, watch, nextTick, onMounted, onUnmounted, computed } from 'vue'
  import {
    Warning,
    SuccessFilled,
    InfoFilled,
    CircleCloseFilled,
    QuestionFilled,
    Close,
    Loading,
  } from '@element-plus/icons-vue'

  const props = defineProps({
    modelValue: {
      type: Boolean,
      default: false,
    },
    title: {
      type: String,
      default: '提示',
    },
    message: {
      type: String,
      default: '',
    },
    type: {
      type: String,
      default: 'warning',
      validator: (value) => ['warning', 'success', 'info', 'error'].includes(value),
    },
    confirmButtonText: {
      type: String,
      default: '确定',
    },
    cancelButtonText: {
      type: String,
      default: '取消',
    },
    showClose: {
      type: Boolean,
      default: true,
    },
    closeOnClickModal: {
      type: Boolean,
      default: true,
    },
    loading: {
      type: Boolean,
      default: false,
    },
    showInput: {
      type: Boolean,
      default: false,
    },
    inputPlaceholder: {
      type: String,
      default: '请输入内容',
    },
    inputType: {
      type: String,
      default: 'text',
    },
    inputMaxLength: {
      type: Number,
      default: 100,
    },
  })

  const emit = defineEmits(['update:modelValue', 'confirm', 'cancel', 'close'])

  const dialogRef = ref(null)
  const cancelBtnRef = ref(null)
  const confirmBtnRef = ref(null)
  const inputRef = ref(null)
  const inputValue = ref('')
  const inputError = ref('')
  const dialogId = `confirm-dialog-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`

  const previouslyFocusedElement = ref(null)

  watch(
    () => props.modelValue,
    async (newVal) => {
      if (newVal) {
        previouslyFocusedElement.value = document.activeElement
        await nextTick()
        dialogRef.value?.focus()
        if (props.showInput) {
          await nextTick()
          inputRef.value?.focus()
        } else {
          confirmBtnRef.value?.focus()
        }
      } else {
        inputValue.value = ''
        inputError.value = ''
        previouslyFocusedElement.value?.focus()
      }
    }
  )

  const handleConfirm = () => {
    if (props.loading) return

    if (props.showInput) {
      const value = inputValue.value.trim()
      if (!value) {
        inputError.value = '请输入内容'
        return
      }
      emit('confirm', value)
    } else {
      emit('confirm')
    }

    emit('update:modelValue', false)
  }

  const handleCancel = () => {
    if (props.loading) return
    emit('cancel')
    emit('close')
    emit('update:modelValue', false)
  }

  const handleOverlayClick = () => {
    if (props.closeOnClickModal && !props.loading) {
      handleCancel()
    }
  }

  const handleTabKey = (event) => {
    const focusableElements = dialogRef.value?.querySelectorAll(
      'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'
    )

    if (!focusableElements || focusableElements.length === 0) return

    const firstElement = focusableElements[0]
    const lastElement = focusableElements[focusableElements.length - 1]

    if (event.shiftKey) {
      if (document.activeElement === firstElement) {
        event.preventDefault()
        lastElement.focus()
      }
    } else {
      if (document.activeElement === lastElement) {
        event.preventDefault()
        firstElement.focus()
      }
    }
  }

  onMounted(() => {
    document.addEventListener('keydown', handleEscapeKey)
  })

  onUnmounted(() => {
    document.removeEventListener('keydown', handleEscapeKey)
  })

  const handleEscapeKey = (event) => {
    if (event.key === 'Escape' && props.modelValue && !props.loading) {
      event.preventDefault()
      handleCancel()
    }
  }
</script>

<style scoped>
  .confirm-dialog-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 3000;
    padding: 20px;
    backdrop-filter: blur(4px);
  }

  .confirm-dialog-container {
    position: relative;
    width: 100%;
    max-width: 420px;
    background: #ffffff;
    border-radius: 16px;
    box-shadow:
      0 20px 60px rgba(0, 0, 0, 0.15),
      0 8px 24px rgba(0, 0, 0, 0.08);
    overflow: hidden;
    outline: none;
    transform: scale(1);
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  }

  .confirm-dialog-container.is-loading {
    pointer-events: none;
  }

  .dialog-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 20px 24px 16px;
    border-bottom: 1px solid #f0f0f0;
  }

  .header-content {
    display: flex;
    align-items: center;
    gap: 12px;
    flex: 1;
  }

  .dialog-icon {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;
    flex-shrink: 0;
    transition: transform 0.2s ease;
  }

  .dialog-icon.icon-warning {
    background: linear-gradient(135deg, #fff7e6 0%, #ffe7ba 100%);
    color: #fa8c16;
  }

  .dialog-icon.icon-success {
    background: linear-gradient(135deg, #f6ffed 0%, #d9f7be 100%);
    color: #52c41a;
  }

  .dialog-icon.icon-info {
    background: linear-gradient(135deg, #e6f7ff 0%, #bae7ff 100%);
    color: #1890ff;
  }

  .dialog-icon.icon-error {
    background: linear-gradient(135deg, #fff2f0 0%, #ffccc7 100%);
    color: #ff4d4f;
  }

  .dialog-title {
    font-size: 18px;
    font-weight: 600;
    color: #1a1a1a;
    margin: 0;
    line-height: 1.4;
  }

  .dialog-close-btn {
    width: 32px;
    height: 32px;
    border: none;
    background: transparent;
    border-radius: 8px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #999;
    font-size: 16px;
    transition: all 0.2s ease;
    flex-shrink: 0;
  }

  .dialog-close-btn:hover {
    background: #f5f5f5;
    color: #666;
    transform: rotate(90deg);
  }

  .dialog-body {
    padding: 20px 24px;
  }

  .dialog-message {
    font-size: 15px;
    line-height: 1.6;
    color: #595959;
    margin: 0;
    word-break: break-word;
  }

  .dialog-input-wrapper {
    margin-top: 16px;
  }

  .input-error-msg {
    display: block;
    margin-top: 6px;
    font-size: 12px;
    color: #ff4d4f;
  }

  .dialog-footer {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 12px;
    padding: 16px 24px 20px;
    border-top: 1px solid #f0f0f0;
  }

  .dialog-btn {
    min-width: 88px;
    height: 38px;
    padding: 0 20px;
    border: 1px solid #d9d9d9;
    border-radius: 8px;
    background: #ffffff;
    color: #595959;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
    position: relative;
    overflow: hidden;
  }

  .dialog-btn:hover:not(:disabled) {
    border-color: #40a9ff;
    color: #40a9ff;
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(64, 169, 255, 0.15);
  }

  .dialog-btn:active:not(:disabled) {
    transform: translateY(0);
  }

  .dialog-btn:focus-visible {
    outline: 2px solid #1890ff;
    outline-offset: 2px;
  }

  .dialog-btn:disabled {
    opacity: 0.65;
    cursor: not-allowed;
    transform: none;
  }

  .btn-confirm {
    border: none;
    color: #ffffff;
    font-weight: 500;
  }

  .btn-confirm.btn-warning {
    background: linear-gradient(135deg, #fa8c16 0%, #ff9c1a 100%);
    box-shadow: 0 4px 14px rgba(250, 140, 22, 0.35);
  }

  .btn-confirm.btn-warning:hover:not(:disabled) {
    background: linear-gradient(135deg, #ff9c1a 0%, #ffb340 100%);
    box-shadow: 0 6px 20px rgba(250, 140, 22, 0.45);
    color: #ffffff;
    transform: translateY(-2px);
  }

  .btn-confirm.btn-success {
    background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
    box-shadow: 0 4px 14px rgba(82, 196, 26, 0.35);
  }

  .btn-confirm.btn-success:hover:not(:disabled) {
    background: linear-gradient(135deg, #73d13d 0%, #95de64 100%);
    box-shadow: 0 6px 20px rgba(82, 196, 26, 0.45);
    color: #ffffff;
    transform: translateY(-2px);
  }

  .btn-confirm.btn-info {
    background: linear-gradient(135deg, #1890ff 0%, #40a9ff 100%);
    box-shadow: 0 4px 14px rgba(24, 144, 255, 0.35);
  }

  .btn-confirm.btn-info:hover:not(:disabled) {
    background: linear-gradient(135deg, #40a9ff 0%, #69c0ff 100%);
    box-shadow: 0 6px 20px rgba(24, 144, 255, 0.45);
    color: #ffffff;
    transform: translateY(-2px);
  }

  .btn-confirm.btn-error {
    background: linear-gradient(135deg, #ff4d4f 0%, #ff7875 100%);
    box-shadow: 0 4px 14px rgba(255, 77, 79, 0.35);
  }

  .btn-confirm.btn-error:hover:not(:disabled) {
    background: linear-gradient(135deg, #ff7875 0%, #ffa39e 100%);
    box-shadow: 0 6px 20px rgba(255, 77, 79, 0.45);
    color: #ffffff;
    transform: translateY(-2px);
  }

  .btn-loading {
    display: inline-flex;
    animation: spin 1s linear infinite;
  }

  @keyframes spin {
    from {
      transform: rotate(0deg);
    }
    to {
      transform: rotate(360deg);
    }
  }

  /* ==================== 过渡动画 ==================== */
  .confirm-dialog-enter-active,
  .confirm-dialog-leave-active {
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  }

  .confirm-dialog-enter-from .confirm-dialog-overlay,
  .confirm-dialog-leave-to .confirm-dialog-overlay {
    opacity: 0;
  }

  .confirm-dialog-enter-from .confirm-dialog-container,
  .confirm-dialog-leave-to .confirm-dialog-container {
    opacity: 0;
    transform: scale(0.9) translateY(-20px);
  }

  .confirm-dialog-enter-active .confirm-dialog-container {
    transition: all 0.35s cubic-bezier(0.34, 1.56, 0.64, 1);
  }

  /* ==================== 响应式设计 ==================== */
  @media screen and (max-width: 480px) {
    .confirm-dialog-overlay {
      padding: 16px;
      align-items: flex-end;
    }

    .confirm-dialog-container {
      max-width: 100%;
      border-radius: 16px 16px 0 0;
      max-height: 85vh;
      overflow-y: auto;
    }

    .dialog-header {
      padding: 16px 20px 12px;
    }

    .dialog-icon {
      width: 36px;
      height: 36px;
      font-size: 20px;
    }

    .dialog-title {
      font-size: 16px;
    }

    .dialog-body {
      padding: 16px 20px;
    }

    .dialog-message {
      font-size: 14px;
    }

    .dialog-footer {
      padding: 12px 20px 16px;
      gap: 10px;
    }

    .dialog-btn {
      min-width: 80px;
      height: 36px;
      padding: 0 16px;
      font-size: 13px;
    }

    .confirm-dialog-enter-from .confirm-dialog-container,
    .confirm-dialog-leave-to .confirm-dialog-container {
      transform: scale(0.95) translateY(100%);
    }
  }

  @media screen and (max-width: 360px) {
    .dialog-footer {
      flex-direction: column-reverse;
    }

    .dialog-btn {
      width: 100%;
    }
  }

  /* ==================== 暗色模式支持 ==================== */
  @media (prefers-color-scheme: dark) {
    .confirm-dialog-container {
      background: #1f1f1f;
      box-shadow:
        0 20px 60px rgba(0, 0, 0, 0.5),
        0 8px 24px rgba(0, 0, 0, 0.3);
    }

    .dialog-header {
      border-bottom-color: #333;
    }

    .dialog-title {
      color: #ffffff;
    }

    .dialog-close-btn {
      color: #666;
    }

    .dialog-close-btn:hover {
      background: #333;
      color: #999;
    }

    .dialog-body {
      color: #d9d9d9;
    }

    .dialog-message {
      color: #bfbfbf;
    }

    .dialog-footer {
      border-top-color: #333;
    }

    .dialog-btn {
      background: #2a2a2a;
      border-color: #434343;
      color: #bfbfbf;
    }

    .dialog-btn:hover:not(:disabled) {
      border-color: #177ddc;
      color: #177ddc;
      background: #111;
    }
  }
</style>

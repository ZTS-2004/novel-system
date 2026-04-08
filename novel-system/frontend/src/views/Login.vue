<template>
  <div class="auth-container">
    <div class="auth-decoration">
      <div class="deco-circle deco-1" />
      <div class="deco-circle deco-2" />
      <div class="deco-line deco-3" />
    </div>

    <div class="auth-panel">
      <div class="panel-brand">
        <div
          class="brand-logo"
          @click="$router.push('/home')"
        >
          <svg
            viewBox="0 0 40 40"
            fill="none"
            xmlns="http://www.w3.org/2000/svg"
          >
            <rect
              x="4"
              y="6"
              width="24"
              height="30"
              rx="2"
              fill="currentColor"
            />
            <rect
              x="12"
              y="6"
              width="24"
              height="30"
              rx="2"
              fill="currentColor"
            />
            <path
              d="M20 6V36"
              stroke="var(--color-paper)"
              stroke-width="1.5"
            />
          </svg>
        </div>
        <h1 class="brand-name">
          墨韵书阁
        </h1>
        <p class="brand-slogan">
          传承千载，文脉流芳
        </p>
      </div>

      <div class="panel-card">
        <div class="card-tabs">
          <button
            :class="['tab-btn', { active: isLogin }]"
            @click="switchTab(true)"
          >
            登录
          </button>
          <button
            :class="['tab-btn', { active: !isLogin }]"
            @click="switchTab(false)"
          >
            注册
          </button>
        </div>

        <div class="card-form">
          <div class="form-group">
            <label class="form-label">用户名</label>
            <div class="input-wrapper">
              <span class="input-icon">
                <svg
                  viewBox="0 0 20 20"
                  fill="none"
                  xmlns="http://www.w3.org/2000/svg"
                >
                  <circle
                    cx="10"
                    cy="6"
                    r="3"
                    stroke="currentColor"
                    stroke-width="1.5"
                  />
                  <path
                    d="M4 18C4 14.5 6.5 12 10 12C13.5 12 16 14.5 16 18"
                    stroke="currentColor"
                    stroke-width="1.5"
                    stroke-linecap="round"
                  />
                </svg>
              </span>
              <input
                v-model="form.username"
                type="text"
                class="form-input"
                placeholder="请输入用户名"
                @keyup.enter="handleSubmit"
              >
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">密码</label>
            <div class="input-wrapper">
              <span class="input-icon">
                <svg
                  viewBox="0 0 20 20"
                  fill="none"
                  xmlns="http://www.w3.org/2000/svg"
                >
                  <rect
                    x="4"
                    y="8"
                    width="12"
                    height="10"
                    rx="2"
                    stroke="currentColor"
                    stroke-width="1.5"
                  />
                  <path
                    d="M7 8V6C7 4.5 8 3 10 3C12 3 13 4.5 13 6V8"
                    stroke="currentColor"
                    stroke-width="1.5"
                    stroke-linecap="round"
                  />
                  <circle
                    cx="10"
                    cy="13"
                    r="1.5"
                    fill="currentColor"
                  />
                </svg>
              </span>
              <input
                v-model="form.password"
                :type="showPassword ? 'text' : 'password'"
                class="form-input"
                placeholder="请输入密码"
                @keyup.enter="handleSubmit"
              >
              <button
                class="input-toggle"
                @click="showPassword = !showPassword"
              >
                <svg
                  v-if="showPassword"
                  viewBox="0 0 20 20"
                  fill="none"
                  xmlns="http://www.w3.org/2000/svg"
                >
                  <path
                    d="M2 10C2 10 5 5 10 5C15 5 18 10 18 10C18 10 15 15 10 15C5 15 2 10 2 10Z"
                    stroke="currentColor"
                    stroke-width="1.5"
                  />
                  <circle
                    cx="10"
                    cy="10"
                    r="3"
                    stroke="currentColor"
                    stroke-width="1.5"
                  />
                </svg>
                <svg
                  v-else
                  viewBox="0 0 20 20"
                  fill="none"
                  xmlns="http://www.w3.org/2000/svg"
                >
                  <path
                    d="M3 3L17 17M8.5 8.5C7.5 9.5 7 10.5 7 11C7 13 8.5 14.5 10 14.5C11.5 14.5 13 13 13 11C13 10.5 12.5 9.5 11.5 8.5"
                    stroke="currentColor"
                    stroke-width="1.5"
                    stroke-linecap="round"
                  />
                </svg>
              </button>
            </div>
          </div>

          <transition name="slide-fade">
            <div v-if="!isLogin">
              <div class="form-group">
                <label class="form-label">确认密码</label>
                <div class="input-wrapper">
                  <span class="input-icon">
                    <svg
                      viewBox="0 0 20 20"
                      fill="none"
                      xmlns="http://www.w3.org/2000/svg"
                    >
                      <rect
                        x="4"
                        y="8"
                        width="12"
                        height="10"
                        rx="2"
                        stroke="currentColor"
                        stroke-width="1.5"
                      />
                      <path
                        d="M7 8V6C7 4.5 8 3 10 3C12 3 13 4.5 13 6V8"
                        stroke="currentColor"
                        stroke-width="1.5"
                        stroke-linecap="round"
                      />
                      <circle
                        cx="10"
                        cy="13"
                        r="1.5"
                        fill="currentColor"
                      />
                    </svg>
                  </span>
                  <input
                    v-model="form.confirmPassword"
                    :type="showPassword ? 'text' : 'password'"
                    class="form-input"
                    placeholder="请再次输入密码"
                    @keyup.enter="handleSubmit"
                  >
                </div>
              </div>

              <div class="form-group">
                <label class="form-label">
                  邮箱
                  <span class="label-optional">(选填)</span>
                </label>
                <div class="input-wrapper">
                  <span class="input-icon">
                    <svg
                      viewBox="0 0 20 20"
                      fill="none"
                      xmlns="http://www.w3.org/2000/svg"
                    >
                      <rect
                        x="3"
                        y="5"
                        width="14"
                        height="11"
                        rx="2"
                        stroke="currentColor"
                        stroke-width="1.5"
                      />
                      <path
                        d="M3 7L10 11L17 7"
                        stroke="currentColor"
                        stroke-width="1.5"
                        stroke-linecap="round"
                      />
                    </svg>
                  </span>
                  <input
                    v-model="form.email"
                    type="email"
                    class="form-input"
                    placeholder="请输入邮箱地址"
                    @keyup.enter="handleSubmit"
                  >
                </div>
              </div>
            </div>
          </transition>

          <button
            class="submit-btn"
            :class="{ loading }"
            :disabled="loading"
            @click="handleSubmit"
          >
            <span
              v-if="loading"
              class="btn-loader"
            />
            <span v-else>{{ isLogin ? '登录' : '注册' }}</span>
          </button>
        </div>

        <div class="card-footer">
          <template v-if="isLogin">
            <span class="footer-text">还没有账号？</span>
            <button
              class="footer-link"
              @click="switchTab(false)"
            >
              立即注册
            </button>
          </template>
          <template v-else>
            <span class="footer-text">已有账号？</span>
            <button
              class="footer-link"
              @click="switchTab(true)"
            >
              立即登录
            </button>
          </template>
        </div>
      </div>

      <div class="panel-features">
        <div class="feature-item">
          <span class="feature-icon">
            <svg
              viewBox="0 0 24 24"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <path
                d="M12 2L2 7L12 12L22 7L12 2Z"
                stroke="currentColor"
                stroke-width="1.5"
                stroke-linejoin="round"
              />
              <path
                d="M2 17L12 22L22 17"
                stroke="currentColor"
                stroke-width="1.5"
                stroke-linecap="round"
                stroke-linejoin="round"
              />
              <path
                d="M2 12L12 17L22 12"
                stroke="currentColor"
                stroke-width="1.5"
                stroke-linecap="round"
                stroke-linejoin="round"
              />
            </svg>
          </span>
          <span class="feature-text">海量正版小说</span>
        </div>
        <div class="feature-item">
          <span class="feature-icon">
            <svg
              viewBox="0 0 24 24"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <path
                d="M13 2L3 14H12L11 22L21 10H12L13 2Z"
                stroke="currentColor"
                stroke-width="1.5"
                stroke-linecap="round"
                stroke-linejoin="round"
              />
            </svg>
          </span>
          <span class="feature-text">热门榜单推荐</span>
        </div>
        <div class="feature-item">
          <span class="feature-icon">
            <svg
              viewBox="0 0 24 24"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <circle
                cx="12"
                cy="12"
                r="10"
                stroke="currentColor"
                stroke-width="1.5"
              />
              <path
                d="M12 6V12L16 14"
                stroke="currentColor"
                stroke-width="1.5"
                stroke-linecap="round"
              />
            </svg>
          </span>
          <span class="feature-text">优质阅读体验</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { API } from '@/utils/request'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const isLogin = ref(true)
const loading = ref(false)
const showPassword = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: ''
})

const switchTab = (login) => {
  isLogin.value = login
  form.username = ''
  form.password = ''
  form.confirmPassword = ''
  form.email = ''
}

const handleSubmit = async () => {
  if (!form.username.trim()) {
    ElMessage.warning('请输入用户名')
    return
  }
  if (!form.password) {
    ElMessage.warning('请输入密码')
    return
  }
  if (!isLogin.value) {
    if (!form.confirmPassword) {
      ElMessage.warning('请确认密码')
      return
    }
    if (form.password !== form.confirmPassword) {
      ElMessage.warning('两次输入的密码不一致')
      return
    }
  }

  loading.value = true

  try {
    if (isLogin.value) {
      const res = await request({
        method: 'POST',
        url: API.auth.login.path,
        data: {
          username: form.username,
          password: form.password
        }
      })
      userStore.setToken(res.data.token)
      userStore.setUser(res.data.user)
      ElMessage.success('登录成功')
      const redirectPath = sessionStorage.getItem('redirectAfterLogin')
      sessionStorage.removeItem('redirectAfterLogin')
      router.push(redirectPath || '/home')
    } else {
      const res = await request({
        method: 'POST',
        url: API.auth.register.path,
        data: {
          username: form.username,
          password: form.password,
          email: form.email || undefined
        }
      })
      
      const userData = res.data.user || {}
      if (!userData.role) {
        userData.role = 'USER'
      }
      
      userStore.setToken(res.data.token)
      userStore.setUser(userData)
      ElMessage.success('注册成功')
      
      if (userData.role === 'ADMIN') {
        router.push('/admin/dashboard')
      } else if (userData.role === 'AUTHOR') {
        router.push('/author')
      } else {
        router.push('/home')
      }
    }
  } catch (error) {
    let errorMsg = error.message || '操作失败'

    if (error.code === 4011 || errorMsg.includes('用户名已存在')) {
      errorMsg = '用户名已存在，请更换用户名'
    } else if (error.code === 4012 || errorMsg.includes('用户名或密码错误')) {
      errorMsg = '用户名或密码错误'
    } else if (error.code === 4010 || errorMsg.includes('账号已禁用')) {
      errorMsg = '该账号已被禁用，请联系管理员'
    } else if (errorMsg.includes('用户名只能包含')) {
      errorMsg = '用户名只能包含字母、数字、下划线，长度 3-20 位'
    } else if (errorMsg.includes('密码长度')) {
      errorMsg = '密码长度至少 6 位'
    }

    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-primary);
  padding: var(--spacing-6);
  position: relative;
  overflow: hidden;
}

.auth-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.deco-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.06;
}

.deco-1 {
  width: 600px;
  height: 600px;
  background: var(--color-ink);
  top: -200px;
  right: -200px;
}

.deco-2 {
  width: 400px;
  height: 400px;
  background: var(--color-vermilion);
  bottom: -100px;
  left: -100px;
}

.deco-3 {
  position: absolute;
  width: 200px;
  height: 200px;
  border: 2px solid var(--color-ink);
  border-radius: 50%;
  top: 50%;
  left: 10%;
  opacity: 0.04;
}

.auth-panel {
  width: 100%;
  max-width: 420px;
  position: relative;
  z-index: 1;
}

.panel-brand {
  text-align: center;
  margin-bottom: var(--spacing-8);
}

.brand-logo {
  width: 56px;
  height: 56px;
  margin: 0 auto var(--spacing-4);
  color: var(--color-ink);
  cursor: pointer;
  transition: transform var(--transition-normal);
}

.brand-logo:hover {
  transform: scale(1.05);
}

.brand-logo svg {
  width: 100%;
  height: 100%;
}

.brand-name {
  font-family: var(--font-display);
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-bold);
  color: var(--color-ink);
  letter-spacing: var(--letter-spacing-wide);
  margin-bottom: var(--spacing-2);
}

.brand-slogan {
  font-size: var(--font-size-sm);
  color: var(--color-text-tertiary);
  letter-spacing: var(--letter-spacing-wider);
}

.panel-card {
  background: var(--color-bg-secondary);
  border-radius: var(--radius-2xl);
  border: 1px solid var(--color-border-light);
  padding: var(--spacing-6);
  box-shadow: var(--shadow-lg);
}

.card-tabs {
  display: flex;
  background: var(--color-bg-tertiary);
  border-radius: var(--radius-lg);
  padding: var(--spacing-1);
  margin-bottom: var(--spacing-6);
}

.tab-btn {
  flex: 1;
  padding: var(--spacing-3);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  color: var(--color-text-secondary);
  border-radius: var(--radius);
  transition: all var(--transition-fast);
}

.tab-btn:hover {
  color: var(--color-text-primary);
}

.tab-btn.active {
  background: var(--color-bg-secondary);
  color: var(--color-ink);
  box-shadow: var(--shadow-sm);
}

.form-group {
  margin-bottom: var(--spacing-5);
}

.form-label {
  display: block;
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-2);
}

.label-optional {
  font-weight: var(--font-weight-normal);
  color: var(--color-text-muted);
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: var(--spacing-4);
  width: 18px;
  height: 18px;
  color: var(--color-text-muted);
  pointer-events: none;
}

.input-icon svg {
  width: 100%;
  height: 100%;
}

.form-input {
  width: 100%;
  height: 48px;
  padding: 0 var(--spacing-4);
  padding-left: calc(var(--spacing-4) + 18px + var(--spacing-3));
  font-size: var(--font-size-base);
  color: var(--color-text-primary);
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  outline: none;
  transition: all var(--transition-fast);
}

.form-input::placeholder {
  color: var(--color-text-muted);
}

.form-input:focus {
  border-color: var(--color-ink);
  box-shadow: 0 0 0 3px rgba(27, 67, 50, 0.08);
}

.input-toggle {
  position: absolute;
  right: var(--spacing-4);
  width: 20px;
  height: 20px;
  color: var(--color-text-muted);
  cursor: pointer;
  transition: color var(--transition-fast);
}

.input-toggle:hover {
  color: var(--color-text-secondary);
}

.input-toggle svg {
  width: 100%;
  height: 100%;
}

.submit-btn {
  width: 100%;
  height: 48px;
  margin-top: var(--spacing-6);
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  color: var(--color-text-inverse);
  background: var(--color-ink);
  border-radius: var(--radius-lg);
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  justify-content: center;
}

.submit-btn:hover:not(:disabled) {
  background: var(--color-ink-light);
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-loader {
  width: 20px;
  height: 20px;
  border: 2px solid transparent;
  border-top-color: currentColor;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.card-footer {
  text-align: center;
  margin-top: var(--spacing-6);
  padding-top: var(--spacing-6);
  border-top: 1px solid var(--color-border-light);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-container {
    padding: var(--spacing-4);
  }

  .login-card {
    max-width: 100%;
    padding: var(--spacing-6);
  }

  .card-header h2 {
    font-size: var(--font-size-2xl);
  }
}

@media (max-width: 480px) {
  .login-card {
    padding: var(--spacing-5);
    border-radius: var(--radius-lg);
  }

  .card-header h2 {
    font-size: var(--font-size-xl);
  }
}

.footer-text {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.footer-link {
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  color: var(--color-vermilion);
  margin-left: var(--spacing-1);
  transition: color var(--transition-fast);
}

.footer-link:hover {
  color: var(--color-vermilion-dark);
}

.panel-features {
  display: flex;
  justify-content: center;
  gap: var(--spacing-8);
  margin-top: var(--spacing-8);
}

.feature-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

.feature-icon {
  width: 20px;
  height: 20px;
  color: var(--color-bamboo);
}

.feature-icon svg {
  width: 100%;
  height: 100%;
}

.feature-text {
  font-size: var(--font-size-sm);
  color: var(--color-text-tertiary);
}

.slide-fade-enter-active {
  transition: all 0.3s ease-out;
}

.slide-fade-leave-active {
  transition: all 0.2s ease-in;
}

.slide-fade-enter-from {
  transform: translateY(-10px);
  opacity: 0;
}

.slide-fade-leave-to {
  transform: translateY(-10px);
  opacity: 0;
}
</style>

<template>
  <div class="auth-container">
    <div class="auth-left">
      <div class="brand-area">
        <div class="logo" @click="$router.push('/home')">
          <AppLogo title="墨韵" subtitle="书阁" />
        </div>
        <h1 class="slogan">海量小说 · 免费阅读</h1>
        <p class="desc">千万读者首选的阅读平台</p>
        <div class="features">
          <div class="feature-item">
            <span class="feature-icon">📖</span>
            <span>海量正版小说</span>
          </div>
          <div class="feature-item">
            <span class="feature-icon">🔥</span>
            <span>热门排行榜单</span>
          </div>
          <div class="feature-item">
            <span class="feature-icon">✨</span>
            <span>优质阅读体验</span>
          </div>
        </div>
      </div>
    </div>

    <div class="auth-right">
      <div class="auth-card">
        <div class="card-header">
          <h2 class="card-title">注册账号</h2>
          <p class="card-desc">加入小说网站，开启阅读之旅</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" class="auth-form">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" class="form-input" size="large">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              class="form-input"
              size="large"
              show-password
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请确认密码"
              class="form-input"
              size="large"
              show-password
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="email">
            <el-input v-model="form.email" placeholder="请输入邮箱（选填）" class="form-input" size="large">
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-button type="primary" class="submit-btn" :loading="loading" @click="handleRegister">立即注册</el-button>
        </el-form>

        <div class="card-footer">
          <span class="footer-text">已有账号？</span>
          <el-button type="primary" text @click="$router.push('/login')">立即登录</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
  import { ref, reactive } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage } from 'element-plus'
  import { User, Lock, Message } from '@element-plus/icons-vue'
  import request from '@/utils/request'
  import { API } from '@/utils/request'
  import { useUserStore } from '@/stores/user'
  import AppLogo from '@/components/AppLogo.vue'

  const router = useRouter()
  const userStore = useUserStore()
  const formRef = ref(null)
  const loading = ref(false)

  const form = reactive({
    username: '',
    password: '',
    confirmPassword: '',
    email: '',
  })

  const validateConfirmPassword = (rule, value, callback) => {
    if (value !== form.password) {
      callback(new Error('两次输入的密码不一致'))
    } else {
      callback()
    }
  }

  const rules = {
    username: [
      { required: true, message: '请输入用户名', trigger: 'blur' },
      { min: 2, max: 20, message: '用户名长度为 2-20 个字符', trigger: 'blur' },
      { pattern: /^[a-zA-Z0-9_\u4e00-\u9fa5]+$/, message: '用户名只能包含字母、数字、下划线、中文', trigger: 'blur' },
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 6, max: 20, message: '密码长度至少 6 位', trigger: 'blur' },
    ],
    confirmPassword: [
      { required: true, message: '请确认密码', trigger: 'blur' },
      { validator: validateConfirmPassword, trigger: 'blur' },
    ],
    email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }],
  }

  const handleRegister = async () => {
    if (!formRef.value) return
    await formRef.value.validate(async (valid) => {
      if (!valid) return
      loading.value = true
      try {
        const res = await request({
          method: 'POST',
          url: API.auth.register.path,
          data: {
            username: form.username,
            password: form.password,
            email: form.email,
          },
        })
        userStore.setToken(res.data.token)
        userStore.setUser(res.data.user)
        ElMessage.success('注册成功')
        router.push('/home')
      } catch (error) {
        // 处理后端返回的具体错误信息
        let errorMsg = error.message || '注册失败'

        // 根据错误码提供更友好的提示
        if (error.code === 4011 || errorMsg.includes('用户名已存在')) {
          errorMsg = '用户名已存在，请更换用户名'
        } else if (errorMsg.includes('用户名只能包含')) {
          errorMsg = '用户名只能包含字母、数字、下划线，长度 3-20 位'
        } else if (errorMsg.includes('密码长度')) {
          errorMsg = '密码长度至少 6 位'
        } else if (errorMsg.includes('用户名不能为空')) {
          errorMsg = '用户名不能为空'
        }

        ElMessage.error(errorMsg)
      } finally {
        loading.value = false
      }
    })
  }
</script>

<style scoped>
  .auth-container {
    min-height: 100vh;
    display: flex;
    background: var(--bg-primary);
  }

  .auth-left {
    flex: 1;
    background: linear-gradient(135deg, #ff4d4f 0%, #ff7a45 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 40px;
    position: relative;
    overflow: hidden;
  }

  .auth-left::before {
    content: '';
    position: absolute;
    top: -50%;
    left: -50%;
    width: 200%;
    height: 200%;
    background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
    animation: rotate 30s linear infinite;
  }

  @keyframes rotate {
    from {
      transform: rotate(0deg);
    }
    to {
      transform: rotate(360deg);
    }
  }

  .brand-area {
    position: relative;
    z-index: 1;
    text-align: center;
    color: white;
  }

  .logo {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    margin-bottom: 24px;
  }

  .logo-icon {
    font-size: 48px;
  }

  .logo-text {
    font-size: 32px;
    font-weight: 700;
  }

  .slogan {
    font-size: 28px;
    font-weight: 600;
    margin: 0 0 12px;
  }

  .desc {
    font-size: 16px;
    opacity: 0.9;
    margin: 0 0 40px;
  }

  .features {
    display: flex;
    flex-direction: column;
    gap: 16px;
    align-items: center;
  }

  .feature-item {
    display: flex;
    align-items: center;
    gap: 12px;
    font-size: 16px;
    opacity: 0.95;
  }

  .feature-icon {
    font-size: 24px;
  }

  .auth-right {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 40px;
    background: var(--bg-primary);
  }

  .auth-card {
    width: 100%;
    max-width: 400px;
  }

  .card-header {
    text-align: center;
    margin-bottom: 32px;
  }

  .card-title {
    font-size: 28px;
    font-weight: 700;
    color: var(--text-primary);
    margin: 0 0 8px;
  }

  .card-desc {
    font-size: 14px;
    color: var(--text-tertiary);
    margin: 0;
  }

  .auth-form {
    margin-bottom: 24px;
  }

  .form-input :deep(.el-input__wrapper) {
    border-radius: 8px;
    background: var(--bg-secondary);
    box-shadow: none;
    border: 1px solid var(--border-color);
    padding: 4px 12px;
  }

  .form-input :deep(.el-input__wrapper:focus-within) {
    border-color: var(--primary-color);
  }

  .form-input :deep(.el-input__prefix) {
    color: var(--text-tertiary);
  }

  .submit-btn {
    width: 100%;
    height: 48px;
    font-size: 16px;
    font-weight: 600;
    border-radius: 8px;
    margin-top: 8px;
  }

  .card-footer {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 4px;
  }

  .footer-text {
    font-size: 14px;
    color: var(--text-tertiary);
  }

  @media (max-width: 768px) {
    .auth-container {
      flex-direction: column;
    }

    .auth-left {
      padding: 60px 24px 40px;
    }

    .logo-icon {
      font-size: 36px;
    }

    .logo-text {
      font-size: 24px;
    }

    .slogan {
      font-size: 22px;
    }

    .desc {
      font-size: 14px;
      margin-bottom: 24px;
    }

    .feature-item {
      font-size: 14px;
    }

    .auth-right {
      padding: 24px;
    }

    .card-title {
      font-size: 24px;
    }
  }
</style>

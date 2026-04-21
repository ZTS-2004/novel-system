<template>
  <header class="app-header">
    <div class="header-inner">
      <AppLogo
        title="墨韵"
        subtitle="书阁"
      />

      <div
        v-if="showSearch"
        class="search-wrapper"
      >
        <div class="search-box">
          <div class="search-icon">
            <svg
              viewBox="0 0 20 20"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <circle
                cx="8.5"
                cy="8.5"
                r="5.5"
                stroke="currentColor"
                stroke-width="1.5"
              />
              <path
                d="M13 13L17 17"
                stroke="currentColor"
                stroke-width="1.5"
                stroke-linecap="round"
              />
            </svg>
          </div>
          <input
            v-model="searchKeyword"
            type="text"
            class="search-input"
            placeholder="寻书问道..."
            @keyup.enter="handleSearch"
          >
          <button
            v-if="searchKeyword"
            class="search-clear"
            @click="searchKeyword = ''"
          >
            <svg
              viewBox="0 0 16 16"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <path
                d="M4 4L12 12M12 4L4 12"
                stroke="currentColor"
                stroke-width="1.5"
                stroke-linecap="round"
              />
            </svg>
          </button>
        </div>
      </div>

      <nav class="header-nav">
        <template v-if="showNavButtons">
          <button
            class="nav-btn"
            @click="$router.push('/home')"
          >
            <svg
              viewBox="0 0 20 20"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <path
                d="M10 2L2 8V18H7V13H13V18H18V8L10 2Z"
                stroke="currentColor"
                stroke-width="1.5"
                stroke-linejoin="round"
              />
            </svg>
            <span>首页</span>
          </button>
          <button
            class="nav-btn"
            @click="$router.back()"
          >
            <svg
              viewBox="0 0 20 20"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <path
                d="M12 4L6 10L12 16"
                stroke="currentColor"
                stroke-width="1.5"
                stroke-linecap="round"
                stroke-linejoin="round"
              />
            </svg>
            <span>返回</span>
          </button>
        </template>
      </nav>

      <div class="header-actions">
        <template v-if="userStore.isLoggedIn">
          <div
            v-if="showNotification"
            class="notification-btn"
          >
            <NotificationBell :unread-count="unreadCount" />
          </div>

          <el-dropdown
            trigger="click"
            placement="bottom-end"
            @command="handleCommand"
          >
            <div class="user-card">
              <div
                class="user-avatar"
                :class="{ loading: avatarLoading }"
              >
                <img
                  v-if="userStore.user?.avatar && !avatarError"
                  :src="getFileUrl(userStore.user.avatar)"
                  alt="avatar"
                  @error="avatarError = true"
                >
                <span v-else-if="avatarError">{{ userStore.user?.username?.charAt(0)?.toUpperCase() }}</span>
                <span v-else>{{ userStore.user?.username?.charAt(0)?.toUpperCase() }}</span>
                <div
                  v-if="avatarLoading"
                  class="avatar-loading-mask"
                >
                  <el-icon class="loading-spinner">
                    <Loading />
                  </el-icon>
                </div>
              </div>
              <div class="user-info">
                <span class="user-name">{{ userStore.user?.username }}</span>
                <span class="user-role">{{ roleLabel }}</span>
              </div>
              <svg
                class="dropdown-arrow"
                viewBox="0 0 12 12"
                fill="none"
                xmlns="http://www.w3.org/2000/svg"
              >
                <path
                  d="M3 4.5L6 7.5L9 4.5"
                  stroke="currentColor"
                  stroke-width="1.2"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                />
              </svg>
            </div>
            <template #dropdown>
              <div class="dropdown-header">
                <span>账户管理</span>
              </div>
              <el-dropdown-menu class="user-dropdown">
                <el-dropdown-item command="userCenter">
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
                  <span>个人中心</span>
                </el-dropdown-item>
                <el-dropdown-item
                  v-if="userStore.isAuthor"
                  command="authorCenter"
                >
                  <svg
                    viewBox="0 0 20 20"
                    fill="none"
                    xmlns="http://www.w3.org/2000/svg"
                  >
                    <path
                      d="M14 3L17 6L8 15H5V12L14 3Z"
                      stroke="currentColor"
                      stroke-width="1.5"
                      stroke-linejoin="round"
                    />
                  </svg>
                  <span>作者中心</span>
                </el-dropdown-item>
                <el-dropdown-item
                  v-if="userStore.isAdmin"
                  command="admin"
                >
                  <svg
                    viewBox="0 0 20 20"
                    fill="none"
                    xmlns="http://www.w3.org/2000/svg"
                  >
                    <circle
                      cx="10"
                      cy="10"
                      r="2"
                      stroke="currentColor"
                      stroke-width="1.5"
                    />
                    <path
                      d="M10 2V5M10 15V18M18 10H15M5 10H2M15.5 4.5L13 7M7 13L4.5 15.5M15.5 15.5L13 13M7 7L4.5 4.5"
                      stroke="currentColor"
                      stroke-width="1.5"
                      stroke-linecap="round"
                    />
                  </svg>
                  <span>管理后台</span>
                </el-dropdown-item>
                <div class="dropdown-divider" />
                <el-dropdown-item
                  command="logout"
                  class="logout-item"
                >
                  <svg
                    viewBox="0 0 20 20"
                    fill="none"
                    xmlns="http://www.w3.org/2000/svg"
                  >
                    <path
                      d="M7 10H4M13 7L16 10L13 13"
                      stroke="currentColor"
                      stroke-width="1.5"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                    />
                    <path
                      d="M14 10H4"
                      stroke="currentColor"
                      stroke-width="1.5"
                      stroke-linecap="round"
                    />
                    <path
                      d="M8 4H4V16H8"
                      stroke="currentColor"
                      stroke-width="1.5"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                    />
                  </svg>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <button
            class="auth-btn login"
            @click="$router.push('/login')"
          >
            <span>登录</span>
          </button>
          <button
            class="auth-btn register"
            @click="$router.push('/register')"
          >
            <span>注册</span>
          </button>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElIcon } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import request, { getFileUrl } from '@/utils/request'
import { API } from '@/utils/request'
import AppLogo from './AppLogo.vue'
import NotificationBell from './NotificationBell.vue'
import { onAvatarUpdate } from '@/utils/eventBus'

const props = defineProps({
  siteName: {
    type: String,
    default: '墨韵书阁'
  },
  showSearch: {
    type: Boolean,
    default: true
  },
  showNavButtons: {
    type: Boolean,
    default: false
  },
  showNotification: {
    type: Boolean,
    default: true
  }
})

const router = useRouter()
const userStore = useUserStore()
const searchKeyword = ref('')
const avatarLoading = ref(false)
const avatarError = ref(false)
const unreadCount = ref(0)
let unsubscribe = null
let refreshUnreadTimer = null
let lastFetchTime = 0
const CACHE_DURATION = 30000

const roleLabel = computed(() => {
  if (userStore.isAdmin) return '管理员'
  if (userStore.isAuthor) return '作者'
  return '读者'
})

const loadUnreadCount = async () => {
  if (!userStore.isLoggedIn) return
  if (Date.now() - lastFetchTime < CACHE_DURATION) return

  try {
    const res = await request({
      method: 'GET',
      url: API.notification.unreadCount.path
    })
    unreadCount.value = res.data || 0
    lastFetchTime = Date.now()
  } catch (error) {
    if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
      unreadCount.value = 0
      return
    }
    console.error('获取未读消息数失败', error)
  }
}

onMounted(() => {
  unsubscribe = onAvatarUpdate((data) => {
    if (data?.avatar) {
      handleAvatarUpdate(data.avatar)
    }
  })
  
  if (userStore.isLoggedIn && props.showNotification) {
    loadUnreadCount()
    refreshUnreadTimer = setInterval(loadUnreadCount, 60000)
  }
})

onUnmounted(() => {
  if (unsubscribe) {
    unsubscribe()
  }
  if (refreshUnreadTimer) {
    clearInterval(refreshUnreadTimer)
  }
})

const handleAvatarUpdate = (newAvatar) => {
  if (!newAvatar) return

  avatarLoading.value = true
  avatarError.value = false

  const img = new Image()
  img.onload = () => {
    if (userStore.user) {
      const updatedUser = { ...userStore.user, avatar: newAvatar }
      userStore.updateUser(updatedUser)
    }
    avatarLoading.value = false
  }
  img.onerror = () => {
    console.error('[AppHeader] 头像加载失败:', newAvatar)
    avatarError.value = true
    avatarLoading.value = false
  }
  img.src = `${newAvatar}${newAvatar.includes('?') ? '&' : '?'}_t=${Date.now()}`
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/search', query: { keyword: searchKeyword.value.trim() } })
    searchKeyword.value = ''
  }
}

const handleCommand = (command) => {
  switch (command) {
    case 'userCenter':
      router.push('/user')
      break
    case 'authorCenter':
      router.push('/author')
      break
    case 'admin':
      router.push('/admin/dashboard')
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/home')
      break
  }
}
</script>

<style scoped>
.app-header {
  position: sticky;
  top: 0;
  z-index: var(--z-sticky);
  background: var(--color-bg-secondary);
  border-bottom: 1px solid var(--color-border-light);
  backdrop-filter: blur(12px);
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 var(--spacing-6);
  height: 64px;
  display: flex;
  align-items: center;
  gap: var(--spacing-6);
}

.logo {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  cursor: pointer;
  flex-shrink: 0;
  transition: opacity var(--transition-fast);
}

.logo:hover {
  opacity: 0.8;
}

.logo-icon {
  width: 36px;
  height: 36px;
  color: var(--color-ink);
}

.logo-icon svg {
  width: 100%;
  height: 100%;
}

.logo-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.logo-title {
  font-family: var(--font-display);
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  color: var(--color-ink);
  letter-spacing: var(--letter-spacing-wide);
}

.logo-subtitle {
  font-family: var(--font-display);
  font-size: var(--font-size-xs);
  color: var(--color-text-tertiary);
  letter-spacing: var(--letter-spacing-wider);
}

.search-wrapper {
  flex: 1;
  max-width: 380px;
}

.search-box {
  position: relative;
  display: flex;
  align-items: center;
  background: var(--color-bg-tertiary);
  border: 1px solid transparent;
  border-radius: var(--radius-full);
  padding: 0 var(--spacing-4);
  height: 40px;
  transition: all var(--transition-normal);
}

.search-box:focus-within {
  background: var(--color-bg-secondary);
  border-color: var(--color-ink);
  box-shadow: 0 0 0 3px rgba(27, 67, 50, 0.08);
}

.search-icon {
  width: 18px;
  height: 18px;
  color: var(--color-text-muted);
  flex-shrink: 0;
  transition: color var(--transition-fast);
}

.search-box:focus-within .search-icon {
  color: var(--color-ink);
}

.search-input {
  flex: 1;
  border: none;
  background: none;
  outline: none;
  padding: 0 var(--spacing-3);
  font-size: var(--font-size-sm);
  color: var(--color-text-primary);
}

.search-input::placeholder {
  color: var(--color-text-muted);
}

.search-clear {
  width: 18px;
  height: 18px;
  color: var(--color-text-muted);
  cursor: pointer;
  transition: color var(--transition-fast);
}

.search-clear:hover {
  color: var(--color-text-secondary);
}

.header-nav {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

.nav-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
  padding: var(--spacing-2) var(--spacing-3);
  border-radius: var(--radius);
  color: var(--color-text-secondary);
  font-size: var(--font-size-sm);
  transition: all var(--transition-fast);
}

.nav-btn svg {
  width: 16px;
  height: 16px;
}

.nav-btn:hover {
  background: var(--color-bg-hover);
  color: var(--color-ink);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  margin-left: auto;
}

.notification-btn {
  position: relative;
}

.icon-btn {
  position: relative;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius);
  color: var(--color-text-secondary);
  transition: all var(--transition-fast);
}

.icon-btn svg {
  width: 20px;
  height: 20px;
}

.icon-btn:hover {
  background: var(--color-bg-hover);
  color: var(--color-ink);
}

.notification-badge {
  position: absolute;
  top: 2px;
  right: 2px;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  font-size: 10px;
  font-weight: var(--font-weight-semibold);
  color: white;
  background: var(--color-vermilion);
  border-radius: var(--radius-full);
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-card {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  padding: var(--spacing-2);
  padding-right: var(--spacing-3);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: background var(--transition-fast);
}

.user-card:hover {
  background: var(--color-bg-hover);
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: var(--radius);
  background: linear-gradient(135deg, var(--color-ink) 0%, var(--color-ink-light) 100%);
  color: var(--color-text-inverse);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-semibold);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: opacity 0.3s ease;
}

.user-avatar.loading img {
  opacity: 0.5;
}

.avatar-loading-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.7);
  border-radius: inherit;
  display: flex;
  align-items: center;
  justify-content: center;
}

.loading-spinner {
  animation: spin 1s linear infinite;
  color: var(--color-ink);
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.user-info {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.user-name {
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  color: var(--color-text-primary);
}

.user-role {
  font-size: var(--font-size-xs);
  color: var(--color-text-tertiary);
}

.dropdown-arrow {
  width: 12px;
  height: 12px;
  color: var(--color-text-muted);
  transition: transform var(--transition-fast);
}

.user-card:hover .dropdown-arrow {
  transform: translateY(1px);
}

.dropdown-header {
  padding: var(--spacing-3) var(--spacing-4);
  font-size: var(--font-size-xs);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: var(--letter-spacing-wider);
  border-bottom: 1px solid var(--color-border-light);
}

:deep(.user-dropdown) {
  min-width: 180px;
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  padding: var(--spacing-3) var(--spacing-4);
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  transition: all var(--transition-fast);
}

:deep(.el-dropdown-menu__item svg) {
  width: 18px;
  height: 18px;
  color: var(--color-text-tertiary);
  transition: color var(--transition-fast);
}

:deep(.el-dropdown-menu__item:hover) {
  background: var(--color-bg-hover);
  color: var(--color-ink);
}

:deep(.el-dropdown-menu__item:hover svg) {
  color: var(--color-ink);
}

.dropdown-divider {
  height: 1px;
  background: var(--color-border-light);
  margin: var(--spacing-2) 0;
}

.logout-item {
  color: var(--color-vermilion) !important;
}

.logout-item:hover {
  background: rgba(200, 75, 49, 0.08) !important;
}

.auth-btn {
  height: 36px;
  padding: 0 var(--spacing-5);
  border-radius: var(--radius);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  transition: all var(--transition-fast);
}

.auth-btn.login {
  color: var(--color-text-secondary);
}

.auth-btn.login:hover {
  color: var(--color-ink);
  background: var(--color-bg-hover);
}

.auth-btn.register {
  background: var(--color-ink);
  color: var(--color-text-inverse);
}

.auth-btn.register:hover {
  background: var(--color-ink-light);
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}
</style>

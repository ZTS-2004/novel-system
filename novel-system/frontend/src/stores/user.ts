import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo } from '@/types'
import request from '@/utils/request'
import { API } from '@/utils/request'
import { logger } from '@/utils/logger'
import { STORAGE_KEYS } from '@/constants'

export const useUserStore = defineStore('user', () => {
  // 使用 ref 初始化，持久化插件会自动处理 localStorage
  const user = ref<UserInfo | null>(null)
  const token = ref<string>('')

  const isLoggedIn = computed(() => Boolean(token.value))
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const isAuthor = computed(() => user.value?.role === 'AUTHOR')

  function setToken(tokenValue: string) {
    token.value = tokenValue
  }

  function setUser(userData: UserInfo | null) {
    user.value = userData
  }

  function setUserInfo(userData: UserInfo, userToken: string) {
    user.value = userData
    token.value = userToken
  }

  function updateUser(userData: UserInfo) {
    user.value = userData
  }

  async function refreshToken(): Promise<boolean> {
    try {
      const res = await request({
        method: API.auth.refreshToken.method,
        url: API.auth.refreshToken.path,
      })
      if ((res as any).data) {
        setUserInfo((res as any).data.user, (res as any).data.token)
        return true
      }
      return false
    } catch (error) {
      logger.error('刷新Token失败:', error)
      return false
    }
  }

  function logout() {
    user.value = null
    token.value = ''
  }

  return {
    user,
    token,
    isLoggedIn,
    isAdmin,
    isAuthor,
    setToken,
    setUser,
    setUserInfo,
    updateUser,
    refreshToken,
    logout,
  }
}, {
  // 配置持久化插件
  persist: {
    key: STORAGE_KEYS.USER,
    storage: localStorage,
    paths: ['user', 'token']
  }
})

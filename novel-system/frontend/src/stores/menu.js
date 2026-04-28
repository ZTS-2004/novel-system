import { defineStore } from 'pinia'
import request from '@/utils/request'

const CACHE_DURATION = 30000

export const useMenuStore = defineStore('menu', {
  state: () => ({
    unreadCount: {
      novelAudit: 0,
      chapterAudit: 0,
      commentManage: 0,
      authorApply: 0,
      orderManage: 0,
      feedbackManage: 0,
    },
    lastFetchTime: 0,
  }),

  getters: {
    isCacheValid() {
      return Date.now() - this.lastFetchTime < CACHE_DURATION
    },
  },

  actions: {
    async fetchUnreadCount(force = false) {
      if (!force && this.isCacheValid) {
        return
      }

      try {
        const res = await request({
          method: 'GET',
          url: '/admin/menu/unread-count',
        })
        if (res.code === 200) {
          this.unreadCount = res.data
          this.lastFetchTime = Date.now()
        }
      } catch (error) {
        console.error('获取菜单未读数失败', error)
      }
    },

    clearUnreadCount(menuKey) {
      if (this.unreadCount[menuKey] !== undefined) {
        this.unreadCount[menuKey] = 0
      }
    },
  },
})

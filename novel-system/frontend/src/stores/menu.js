import { defineStore } from 'pinia'
import request from '@/utils/request'

export const useMenuStore = defineStore('menu', {
  state: () => ({
    unreadCount: {
      novelAudit: 0,
      chapterAudit: 0,
      commentManage: 0,
      authorApply: 0,
      orderManage: 0,
      feedbackManage: 0
    }
  }),

  actions: {
    async fetchUnreadCount() {
      try {
        const res = await request({
          method: 'GET',
          url: '/admin/menu/unread-count'
        })
        if (res.code === 200) {
          this.unreadCount = res.data
        }
      } catch (error) {
        console.error('获取菜单未读数失败', error)
      }
    },

    clearUnreadCount(menuKey) {
      if (this.unreadCount[menuKey] !== undefined) {
        this.unreadCount[menuKey] = 0
      }
    }
  }
})
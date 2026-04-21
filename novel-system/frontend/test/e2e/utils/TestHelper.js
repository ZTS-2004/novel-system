import { test, expect } from '@playwright/test'

test.describe('小说系统 E2E 测试', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/')
  })

  test.afterEach(async ({ page }) => {
    await page.close()
  })
})

export const TEST_USERS = {
  user: {
    username: `e2e_user_${Date.now()}`,
    password: 'Test123456',
    role: 'USER'
  },
  author: {
    username: 'author1',
    password: 'password123',
    role: 'AUTHOR'
  },
  admin: {
    username: 'admin',
    password: 'admin123',
    role: 'ADMIN'
  }
}

export const TEST_NOVEL = {
  title: `测试小说_${Date.now()}`,
  category: '玄幻',
  intro: '这是一本测试用小说'
}

export async function login(page, username, password) {
  await page.goto('/login')
  await page.fill('input[placeholder*="账号"]', username)
  await page.fill('input[placeholder*="密码"]', password)
  await page.click('button[type="submit"]')
  await page.waitForURL('**/home**/')
  await expect(page.locator('text=退出')).toBeVisible()
}

export async function logout(page) {
  await page.click('text=退出')
  await page.waitForURL('**/login**/')
}

export async function waitForNotification(page, timeout = 5000) {
  return page.waitForSelector('.el-notification', { timeout })
}
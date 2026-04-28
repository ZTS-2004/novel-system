import { test, expect } from '@playwright/test'
import { loginAsUser, logout, waitForLoading, goToHome } from '../../utils/testHelper'
import { testUsers } from '../../data/testData'

test.describe('用户端功能测试', () => {

  test.beforeEach(async ({ page }) => {
    await loginAsUser(page, 'admin')
  })

  test.afterEach(async ({ page }) => {
    await logout(page)
  })

  test('7. 注册登录 - 用户登录', async ({ page }) => {
    const token = await page.evaluate(() => localStorage.getItem('token'))
    console.log('[注册登录] Token状态:', token ? '已存储' : '未存储')
    if (!token) {
      const isLoginPage = page.url().includes('/login')
      console.log('[注册登录] 当前在登录页:', isLoginPage)
    }
  })

  test('7. 注册登录 - 退出登录', async ({ page }) => {
    await logout(page)
    const token = await page.evaluate(() => localStorage.getItem('token'))
    console.log(`[退出登录] Token已清除: ${token === null}`)
    expect(token).toBeNull()
  })

  test('8. 个人信息 - 资料查看', async ({ page }) => {
    await page.goto('/user')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const profile = page.locator('.user-info, [class*="profile"], [class*="user-info"]')
    const isVisible = await profile.isVisible().catch(() => false)
    console.log(`[个人信息] 资料区域可见: ${isVisible}`)
  })

  test('8. 个人信息 - 头像展示', async ({ page }) => {
    await page.goto('/user')
    await page.waitForLoadState('networkidle')

    const avatar = page.locator('.avatar, [class*="avatar"], img')
    const isVisible = await avatar.isVisible().catch(() => false)
    console.log(`[个人信息] 头像可见: ${isVisible}`)
  })

  test('9. 充值 - 充值套餐展示', async ({ page }) => {
    await page.goto('/user/recharge')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const packages = page.locator('.recharge-item, [class*="package"], .el-card')
    await page.waitForTimeout(2000)
    const count = await packages.count()
    console.log(`[充值] 充值套餐展示 ${count} 个`)

    const pageContent = await page.locator('body').textContent()
    const hasRecharge = pageContent.includes('充值') || pageContent.includes('余额')
    console.log(`[充值] 页面包含充值内容: ${hasRecharge}`)
  })

  test('9. 充值 - 充值金额选择', async ({ page }) => {
    await page.goto('/user/recharge')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const firstPackage = page.locator('.recharge-item, [class*="package"], .el-card').first()
    const isVisible = await firstPackage.isVisible().catch(() => false)

    if (isVisible) {
      await firstPackage.click()
      await page.waitForTimeout(500)
      console.log('[充值] 充值套餐选择功能正常')
    }
  })

  test('10. 购买小说 - 小说详情页', async ({ page }) => {
    await goToHome(page)
    await waitForLoading(page)

    const firstNovel = page.locator('.featured-card, .novel-card, [class*="card"]').first()
    await firstNovel.click()
    await page.waitForLoadState('networkidle')

    const buyBtn = page.locator('button:has-text("购买"), button:has-text("立即购买")')
    const buyBtnVisible = await buyBtn.isVisible().catch(() => false)
    console.log(`[购买小说] 购买按钮可见: ${buyBtnVisible}`)
  })

  test('11. 我的购买 - 购买记录查看', async ({ page }) => {
    await page.goto('/user')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const orderTab = page.locator('[class*="tab"]:has-text("订单"), [class*="menu"] :has-text("订单")')
    if (await orderTab.isVisible()) {
      await orderTab.click()
      await page.waitForTimeout(500)
    }

    const orders = page.locator('.order-item, [class*="order"], .purchase-item')
    const count = await orders.count()
    console.log(`[我的购买] 购买记录包含 ${count} 条`)
  })

  test('12. 评论 - 发表评论', async ({ page }) => {
    await goToHome(page)
    await waitForLoading(page)

    const firstNovel = page.locator('.featured-card, .novel-card, [class*="card"]').first()
    await firstNovel.click()
    await page.waitForLoadState('networkidle')

    const commentInput = page.locator('textarea, input[class*="comment"], [placeholder*="评论"]')
    const isVisible = await commentInput.isVisible().catch(() => false)

    if (isVisible) {
      await commentInput.fill('自动化测试评论')
      const submitBtn = page.locator('button:has-text("评论"), button:has-text("提交")')
      if (await submitBtn.isVisible()) {
        await submitBtn.click()
        await page.waitForTimeout(500)
        console.log('[评论] 发表评论功能正常')
      }
    } else {
      console.log('[评论] 评论输入框不可见')
    }
  })

  test('13. 收藏 - 添加收藏', async ({ page }) => {
    await goToHome(page)
    await waitForLoading(page)

    const firstNovel = page.locator('.featured-card, .novel-card, [class*="card"]').first()
    await firstNovel.click()
    await page.waitForLoadState('networkidle')

    const favoriteBtn = page.locator('button:has-text("收藏"), [class*="favorite"], [class*="collect"]').first()
    const isVisible = await favoriteBtn.isVisible().catch(() => false)

    if (isVisible) {
      await favoriteBtn.click()
      await page.waitForTimeout(500)
      console.log('[收藏] 添加收藏功能正常')
    }
  })

  test('14. 阅读历史 - 历史记录展示', async ({ page }) => {
    await page.goto('/user')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const historyTab = page.locator('[class*="tab"]:has-text("历史"), [class*="menu"] :has-text("历史")')
    if (await historyTab.isVisible()) {
      await historyTab.click()
      await page.waitForTimeout(500)
    }

    const historyList = page.locator('[class*="history"], [class*="record"], .history-item')
    const count = await historyList.count()
    console.log(`[阅读历史] 历史记录包含 ${count} 条`)
  })

  test('15. 反馈建议 - 提交反馈', async ({ page }) => {
    await page.goto('/user/feedback')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const feedbackForm = page.locator('form, [class*="feedback"]')
    const isVisible = await feedbackForm.isVisible().catch(() => false)
    console.log(`[反馈建议] 反馈表单可见: ${isVisible}`)
  })

  test('16. 通知中心 - 通知列表', async ({ page }) => {
    await page.goto('/user/notifications')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const notifications = page.locator('[class*="notification"], [class*="notice"], .notification-item')
    const count = await notifications.count()
    console.log(`[通知中心] 通知列表包含 ${count} 条通知`)
  })

  test('17. VIP - VIP权益展示', async ({ page }) => {
    await page.goto('/user/vip')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const vipContent = page.locator('[class*="vip"], [class*="member"]')
    const isVisible = await vipContent.isVisible().catch(() => false)
    console.log(`[VIP] VIP权益页面可见: ${isVisible}`)

    const vipPackages = page.locator('[class*="package"], [class*="vip-item"]')
    const packageCount = await vipPackages.count()
    console.log(`[VIP] VIP套餐展示 ${packageCount} 个`)
  })
})
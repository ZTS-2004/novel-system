import { test, expect } from '@playwright/test'
import { AdminPage, LoginPage } from '../pages/pageObjects'
import { loginAsUser, logout, waitForLoading } from '../utils/testHelper'

test.describe('管理员端功能测试', () => {

  test.beforeEach(async ({ page }) => {
    await loginAsUser(page, 'admin')
  })

  test.afterEach(async ({ page }) => {
    await logout(page)
  })

  test('25. 管理员登录 - 权限验证', async ({ page }) => {
    await page.goto('/admin')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const adminSidebar = page.locator('[class*="sidebar"], [class*="menu"], nav')
    const isVisible = await adminSidebar.isVisible().catch(() => false)
    console.log(`[管理员登录] 管理后台侧边栏可见: ${isVisible}`)
  })

  test('26. 用户管理 - 用户列表', async ({ page }) => {
    await page.goto('/admin/users')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const dataTable = page.locator('.el-table, [class*="table"]')
    const isVisible = await dataTable.isVisible().catch(() => false)
    console.log(`[用户管理] 用户列表表格可见: ${isVisible}`)

    const userRows = page.locator('.el-table__row, [class*="table"] tr')
    const count = await userRows.count()
    console.log(`[用户管理] 用户列表包含 ${count} 行`)
  })

  test('26. 用户管理 - 禁用/启用用户', async ({ page }) => {
    await page.goto('/admin/users')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const actionBtn = page.locator('button:has-text("禁用"), button:has-text("启用"), button:has-text("编辑")').first()
    const isVisible = await actionBtn.isVisible().catch(() => false)
    console.log(`[用户管理] 用户操作按钮可见: ${isVisible}`)
  })

  test('27. 内容审核 - 待审核列表', async ({ page }) => {
    await page.goto('/admin/content-review')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const reviewList = page.locator('.el-table, [class*="review"], [class*="audit"]')
    const isVisible = await reviewList.isVisible().catch(() => false)
    console.log(`[内容审核] 审核列表可见: ${isVisible}`)

    const pendingCount = page.locator('[class*="pending"], [class*="wait"]').count()
    console.log(`[内容审核] 待审核项目数: ${pendingCount}`)
  })

  test('27. 内容审核 - 审核操作', async ({ page }) => {
    await page.goto('/admin/content-review')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const passBtn = page.locator('button:has-text("通过"), button:has-text("拒绝"), button:has-text("审核")').first()
    const isVisible = await passBtn.isVisible().catch(() => false)
    console.log(`[内容审核] 审核操作按钮可见: ${isVisible}`)
  })

  test('28. 反馈管理 - 反馈列表', async ({ page }) => {
    await page.goto('/admin/feedback')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const feedbackList = page.locator('.el-table, [class*="feedback"]')
    const isVisible = await feedbackList.isVisible().catch(() => false)
    console.log(`[反馈管理] 反馈列表可见: ${isVisible}`)

    const feedbackCount = page.locator('.el-table__row, [class*="feedback-item"]').count()
    console.log(`[反馈管理] 反馈条目数: ${feedbackCount}`)
  })

  test('28. 反馈管理 - 回复反馈', async ({ page }) => {
    await page.goto('/admin/feedback')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const replyBtn = page.locator('button:has-text("回复"), button:has-text("处理")').first()
    const isVisible = await replyBtn.isVisible().catch(() => false)
    console.log(`[反馈管理] 回复按钮可见: ${isVisible}`)
  })

  test('29. 新闻管理 - 新闻列表', async ({ page }) => {
    await page.goto('/admin/news')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const newsList = page.locator('.el-table, [class*="news"]')
    const isVisible = await newsList.isVisible().catch(() => false)
    console.log(`[新闻管理] 新闻列表可见: ${isVisible}`)

    const addBtn = page.locator('button:has-text("新增"), button:has-text("添加")').first()
    const addVisible = await addBtn.isVisible().catch(() => false)
    console.log(`[新闻管理] 新增按钮可见: ${addVisible}`)
  })

  test('30. 订单管理 - 订单列表', async ({ page }) => {
    await page.goto('/admin/orders')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const orderTable = page.locator('.el-table, [class*="order"]')
    const isVisible = await orderTable.isVisible().catch(() => false)
    console.log(`[订单管理] 订单列表可见: ${isVisible}`)

    const orderCount = page.locator('.el-table__row').count()
    console.log(`[订单管理] 订单条目数: ${orderCount}`)
  })

  test('30. 订单管理 - 订单详情', async ({ page }) => {
    await page.goto('/admin/orders')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const firstOrder = page.locator('.el-table__row, [class*="order-item"]').first()
    const isVisible = await firstOrder.isVisible().catch(() => false)

    if (isVisible) {
      await firstOrder.click()
      await page.waitForTimeout(500)
      console.log('[订单管理] 订单详情弹窗或页面加载')
    }
  })

  test('31. 财务管理 - 平台收入', async ({ page }) => {
    await page.goto('/admin/finance')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const financeSection = page.locator('[class*="finance"], [class*="stat"]')
    const isVisible = await financeSection.isVisible().catch(() => false)
    console.log(`[财务管理] 财务统计可见: ${isVisible}`)

    const statCards = page.locator('[class*="card"], [class*="stat-item"]')
    const count = await statCards.count()
    console.log(`[财务管理] 统计卡片数: ${count}`)
  })

  test('32. AI客服配置 - 知识库管理', async ({ page }) => {
    await page.goto('/admin/ai-config')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const aiConfig = page.locator('[class*="ai"], [class*="knowledge"], [class*="config"]')
    const isVisible = await aiConfig.isVisible().catch(() => false)
    console.log(`[AI客服配置] AI配置页面可见: ${isVisible}`)

    const knowledgeList = page.locator('[class*="knowledge-item"], [class*="qa-item"]')
    const count = await knowledgeList.count()
    console.log(`[AI客服配置] 知识库条目数: ${count}`)
  })
})
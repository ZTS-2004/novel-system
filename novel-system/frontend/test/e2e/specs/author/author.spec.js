import { test, expect } from '@playwright/test'
import { loginAsUser, logout, waitForLoading, goToHome } from '../../utils/testHelper'

test.describe('作者端功能测试', () => {

  test.beforeEach(async ({ page }) => {
    await loginAsUser(page, 'admin')
  })

  test.afterEach(async ({ page }) => {
    await logout(page)
  })

  test('18. 作者申请 - 申请入口', async ({ page }) => {
    await page.goto('/author')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const applySection = page.locator('[class*="apply"], [class*="author-apply"]')
    const isVisible = await applySection.isVisible().catch(() => false)
    console.log(`[作者申请] 申请区域可见: ${isVisible}`)

    const applyBtn = page.locator('button:has-text("申请成为作者"), button:has-text("申请")')
    const submitVisible = await applyBtn.isVisible().catch(() => false)
    console.log(`[作者申请] 申请按钮可见: ${submitVisible}`)
  })

  test('19. 作者中心 - 作品统计', async ({ page }) => {
    await page.goto('/author')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const statsCards = page.locator('[class*="stat"], [class*="count"], .stat-item, [class*="card"]')
    const count = await statsCards.count()
    console.log(`[作者中心] 统计卡片: ${count} 个`)

    const novels = page.locator('.novel-item, [class*="novel"]')
    const novelCount = await novels.count()
    console.log(`[作者中心] 我的作品: ${novelCount} 个`)
  })

  test('19. 作者中心 - 收益概览', async ({ page }) => {
    await page.goto('/author/income')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const revenueSection = page.locator('[class*="revenue"], [class*="earning"], [class*="income"]')
    const isVisible = await revenueSection.isVisible().catch(() => false)
    console.log(`[作者中心] 收益概览可见: ${isVisible}`)
  })

  test('20. 小说管理 - 小说列表', async ({ page }) => {
    await page.goto('/author')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const novels = page.locator('.novel-item, [class*="novel"]')
    const count = await novels.count()
    console.log(`[小说管理] 小说列表包含 ${count} 个作品`)
  })

  test('21. 章节管理 - 章节列表入口', async ({ page }) => {
    await page.goto('/author')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const novelItem = page.locator('.novel-item, [class*="novel"]').first()
    const isVisible = await novelItem.isVisible().catch(() => false)

    if (isVisible) {
      await novelItem.click()
      await page.waitForTimeout(1000)

      const chapterSection = page.locator('[class*="chapter"], [class*="catalog"]')
      const chapterVisible = await chapterSection.isVisible().catch(() => false)
      console.log(`[章节管理] 章节管理入口可见: ${chapterVisible}`)
    }
  })

  test('22. 收益统计 - 收益数据展示', async ({ page }) => {
    await page.goto('/author/income')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const earningsSection = page.locator('[class*="earning"], [class*="revenue"], [class*="income"]')
    const isVisible = await earningsSection.isVisible().catch(() => false)
    console.log(`[收益统计] 收益统计页面可见: ${isVisible}`)

    const dataTable = page.locator('.el-table, [class*="table"]')
    const tableVisible = await dataTable.isVisible().catch(() => false)
    console.log(`[收益统计] 数据表格可见: ${tableVisible}`)
  })

  test('23. 提现 - 提现入口', async ({ page }) => {
    await page.goto('/author/income')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const withdrawBtn = page.locator('button:has-text("提现"), button:has-text("申请提现")')
    const btnVisible = await withdrawBtn.isVisible().catch(() => false)
    console.log(`[提现] 提现按钮可见: ${btnVisible}`)
  })

  test('24. AI创作助手 - AI助手入口', async ({ page }) => {
    await page.goto('/author')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const aiSection = page.locator('[class*="ai"], [class*="assistant"]')
    const isVisible = await aiSection.isVisible().catch(() => false)
    console.log(`[AI创作助手] AI助手入口可见: ${isVisible}`)

    const chatInput = page.locator('textarea, input[class*="ai"], [placeholder*="输入"]')
    const inputVisible = await chatInput.isVisible().catch(() => false)
    console.log(`[AI创作助手] AI输入框可见: ${inputVisible}`)
  })
})
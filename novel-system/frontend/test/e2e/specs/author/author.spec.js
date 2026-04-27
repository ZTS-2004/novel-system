import { test, expect } from '@playwright/test'
import { AuthorCenterPage } from '../pages/pageObjects'
import { loginAsUser, logout, waitForLoading, goToHome } from '../utils/testHelper'
import { testNovel } from '../data/testData'

test.describe('作者端功能测试', () => {

  test.beforeEach(async ({ page }) => {
    await loginAsUser(page, 'author')
  })

  test.afterEach(async ({ page }) => {
    await logout(page)
  })

  test('18. 作者申请 - 申请入口', async ({ page }) => {
    await page.goto('/author-apply')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const applyForm = page.locator('form, [class*="apply"]')
    const isVisible = await applyForm.isVisible().catch(() => false)
    console.log(`[作者申请] 申请表单可见: ${isVisible}`)

    const submitBtn = page.locator('button:has-text("申请"), button:has-text("提交")')
    const submitVisible = await submitBtn.isVisible().catch(() => false)
    console.log(`[作者申请] 提交按钮可见: ${submitVisible}`)
  })

  test('19. 作者中心 - 作品统计', async ({ page }) => {
    const authorCenter = new AuthorCenterPage(page)
    await authorCenter.goto()
    await waitForLoading(page)

    const statsCards = page.locator('[class*="stat"], [class*="count"], .stat-item')
    const count = await statsCards.count()
    console.log(`[作者中心] 作品统计卡片: ${count} 个`)

    const novels = authorCenter.myNovels
    const novelCount = await novels.count()
    console.log(`[作者中心] 我的作品: ${novelCount} 个`)
  })

  test('19. 作者中心 - 收益概览', async ({ page }) => {
    await page.goto('/author-center')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const revenueSection = page.locator('[class*="revenue"], [class*="earning"], [class*="income"]')
    const isVisible = await revenueSection.isVisible().catch(() => false)
    console.log(`[作者中心] 收益概览可见: ${isVisible}`)
  })

  test('20. 小说管理 - 创建小说入口', async ({ page }) => {
    await page.goto('/author-center')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const createBtn = authorCenter.createNovelButton
    const isVisible = await createBtn.isVisible().catch(() => false)

    if (isVisible) {
      console.log('[小说管理] 创建按钮可见')
    } else {
      console.log('[小说管理] 创建按钮不可见（可能未申请作者）')
    }
  })

  test('20. 小说管理 - 小说列表', async ({ page }) => {
    await page.goto('/author-center')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const novels = page.locator('[class*="novel"], [class*="book"], .novel-item')
    const count = await novels.count()
    console.log(`[小说管理] 小说列表包含 ${count} 个作品`)
  })

  test('21. 章节管理 - 章节列表入口', async ({ page }) => {
    await page.goto('/author-center')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const firstNovel = page.locator('[class*="novel"], [class*="book"], .novel-item').first()
    const isVisible = await firstNovel.isVisible().catch(() => false)

    if (isVisible) {
      await firstNovel.click()
      await page.waitForTimeout(1000)

      const chapterSection = page.locator('[class*="chapter"], [class*="catalog"]')
      const chapterVisible = await chapterSection.isVisible().catch(() => false)
      console.log(`[章节管理] 章节管理入口可见: ${chapterVisible}`)
    }
  })

  test('22. 收益统计 - 收益数据展示', async ({ page }) => {
    await page.goto('/author-center/earnings')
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
    await page.goto('/author-center/withdraw')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const withdrawForm = page.locator('form, [class*="withdraw"]')
    const isVisible = await withdrawForm.isVisible().catch(() => false)
    console.log(`[提现] 提现表单可见: ${isVisible}`)

    const withdrawBtn = page.locator('button:has-text("提现"), button:has-text("申请提现")')
    const btnVisible = await withdrawBtn.isVisible().catch(() => false)
    console.log(`[提现] 提现按钮可见: ${btnVisible}`)
  })

  test('24. AI创作助手 - AI助手入口', async ({ page }) => {
    await page.goto('/author-center/ai-assistant')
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
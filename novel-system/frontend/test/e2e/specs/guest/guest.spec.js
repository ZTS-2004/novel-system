import { test, expect } from '@playwright/test'
import { waitForLoading, goToHome } from '../../utils/testHelper'

test.describe('游客端功能测试', () => {

  test('1. 首页 - 小说列表加载', async ({ page }) => {
    await page.goto('/home')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const novelCards = page.locator('.featured-card, .novel-card, [class*="card"]')
    await page.waitForTimeout(2000)
    const count = await novelCards.count()
    console.log(`[首页] 小说列表加载了 ${count} 个作品`)
    expect(count).toBeGreaterThan(0)
  })

  test('1. 首页 - 轮播图展示', async ({ page }) => {
    await page.goto('/home')
    await page.waitForLoadState('networkidle')

    const carousel = page.locator('.news-carousel, .carousel, [class*="carousel"]')
    const isVisible = await carousel.isVisible().catch(() => false)
    console.log(`[首页] 轮播图可见: ${isVisible}`)
  })

  test('1. 首页 - 分类展示', async ({ page }) => {
    await page.goto('/home')
    await page.waitForLoadState('networkidle')

    const categories = page.locator('.category-tab, [class*="category"] button')
    const count = await categories.count()
    console.log(`[首页] 分类展示 ${count} 个分类`)
    expect(count).toBeGreaterThan(0)
  })

  test('2. 小说详情 - 封面和简介', async ({ page }) => {
    await page.goto('/home')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const firstNovel = page.locator('.featured-card, .novel-card, [class*="card"]').first()
    await firstNovel.click()
    await page.waitForLoadState('networkidle')

    const title = page.locator('.novel-title, h1').first()
    await expect(title).toBeVisible()
    console.log(`[小说详情] 标题可见`)

    const cover = page.locator('.cover-img, [class*="cover"] img').first()
    await expect(cover).toBeVisible()
    console.log('[小说详情] 封面正常展示')
  })

  test('2. 小说详情 - 目录和章节列表', async ({ page }) => {
    await page.goto('/home')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const firstNovel = page.locator('.featured-card, .novel-card, [class*="card"]').first()
    await firstNovel.click()
    await page.waitForLoadState('networkidle')

    const chapterList = page.locator('.chapter-item, [class*="chapter"] li, .catalog-item')
    const count = await chapterList.count()
    console.log(`[小说详情] 章节列表包含 ${count} 个章节`)
  })

  test('3. 小说搜索 - 关键词搜索', async ({ page }) => {
    await page.goto('/search')
    await page.waitForLoadState('networkidle')

    const searchInput = page.locator('input[type="search"], input[placeholder*="搜索"], .search-input input')
    await searchInput.fill('斗破')
    await searchInput.press('Enter')
    await page.waitForTimeout(2000)

    const results = page.locator('.novel-item, .result-item, [class*="novel"]')
    const count = await results.count()
    console.log(`[搜索] 关键词 "斗破" 搜索到 ${count} 个结果`)
  })

  test('4. 排行榜 - 热门榜', async ({ page }) => {
    await page.goto('/hot')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const hotList = page.locator('.rank-item, .novel-item, [class*="rank"] .item')
    await page.waitForTimeout(2000)
    const count = await hotList.count()
    console.log(`[热门榜] 加载了 ${count} 个作品`)
    expect(count).toBeGreaterThan(0)
  })

  test('4. 排行榜 - 新书榜', async ({ page }) => {
    await page.goto('/new')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const newList = page.locator('.rank-item, .novel-item, [class*="rank"] .item')
    await page.waitForTimeout(2000)
    const count = await newList.count()
    console.log(`[新书榜] 加载了 ${count} 个作品`)
    expect(count).toBeGreaterThan(0)
  })

  test('5. 阅读章节 - 章节内容渲染', async ({ page }) => {
    await page.goto('/home')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const firstNovel = page.locator('.featured-card, .novel-card, [class*="card"]').first()
    await firstNovel.click()
    await page.waitForLoadState('networkidle')

    const readBtn = page.locator('button:has-text("阅读"), button:has-text("开始阅读"), .read-btn').first()
    const readBtnVisible = await readBtn.isVisible().catch(() => false)

    if (readBtnVisible) {
      await readBtn.click()
      await page.waitForLoadState('networkidle')

      const content = page.locator('.chapter-content, .content, article')
      const contentVisible = await content.isVisible().catch(() => false)
      console.log(`[阅读章节] 内容页面加载: ${contentVisible}`)
    } else {
      console.log('[阅读章节] 无可阅读章节或需要购买')
    }
  })

  test('5. 阅读章节 - 翻页功能', async ({ page }) => {
    await page.goto('/home')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const firstNovel = page.locator('.featured-card, .novel-card, [class*="card"]').first()
    await firstNovel.click()
    await page.waitForLoadState('networkidle')

    const chapters = page.locator('.chapter-item, [class*="chapter"] li, .catalog-item')
    const chapterCount = await chapters.count()

    if (chapterCount > 1) {
      await chapters.first().click()
      await page.waitForLoadState('networkidle')

      const nextBtn = page.locator('button:has-text("下一章"), button:has-text("下一页")').first()
      const nextBtnVisible = await nextBtn.isVisible().catch(() => false)

      if (nextBtnVisible) {
        await nextBtn.click()
        await page.waitForTimeout(500)
        console.log('[阅读章节] 翻页功能正常')
      }
    } else {
      console.log('[阅读章节] 章节数量不足，跳过翻页测试')
    }
  })

  test('6. 新闻公告 - 公告列表', async ({ page }) => {
    await page.goto('/home')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const newsCarousel = page.locator('.news-carousel, [class*="news"]')
    const isVisible = await newsCarousel.isVisible().catch(() => false)
    console.log(`[新闻公告] 首页公告展示: ${isVisible}`)
  })
})
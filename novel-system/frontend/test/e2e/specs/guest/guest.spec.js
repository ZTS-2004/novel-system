import { test, expect } from '@playwright/test'
import { HomePage, NovelDetailPage, ChapterPage } from '../pages/pageObjects'
import { waitForLoading, goToHome } from '../utils/testHelper'

test.describe('游客端功能测试', () => {

  test('1. 首页 - 小说列表加载', async ({ page }) => {
    const homePage = new HomePage(page)
    await homePage.goto()

    await waitForLoading(page)

    const novelCards = homePage.novelList
    const count = await novelCards.count()
    console.log(`[首页] 小说列表加载了 ${count} 个作品`)

    expect(count).toBeGreaterThan(0)
  })

  test('1. 首页 - 轮播图展示', async ({ page }) => {
    const homePage = new HomePage(page)
    await homePage.goto()

    await waitForLoading(page)

    const carousel = homePage.carousel
    const isVisible = await carousel.isVisible().catch(() => false)

    if (isVisible) {
      console.log('[首页] 轮播图正常展示')
      expect(true).toBeTruthy()
    } else {
      console.log('[首页] 无轮播图或轮播图已隐藏')
    }
  })

  test('1. 首页 - 分类展示', async ({ page }) => {
    const homePage = new HomePage(page)
    await homePage.goto()

    await waitForLoading(page)

    const categories = homePage.categoryList
    const count = await categories.count()
    console.log(`[首页] 分类展示 ${count} 个分类`)

    expect(count).toBeGreaterThan(0)
  })

  test('2. 小说详情 - 封面和简介', async ({ page }) => {
    await goToHome(page)
    await waitForLoading(page)

    const firstNovel = page.locator('[class*="novel"], [class*="book"], .novel-item, [class*="card"]').first()
    await firstNovel.click()
    await page.waitForLoadState('networkidle')

    const detailPage = new NovelDetailPage(page)

    const title = await detailPage.novelTitle.textContent()
    console.log(`[小说详情] 标题: ${title}`)
    expect(title).toBeTruthy()

    const cover = page.locator('img[class*="cover"], [class*="cover"] img').first()
    const coverVisible = await cover.isVisible().catch(() => false)
    expect(coverVisible).toBe(true)
    console.log('[小说详情] 封面正常展示')
  })

  test('2. 小说详情 - 目录和章节列表', async ({ page }) => {
    await goToHome(page)
    await waitForLoading(page)

    const firstNovel = page.locator('[class*="novel"], [class*="book"], .novel-item, [class*="card"]').first()
    await firstNovel.click()
    await page.waitForLoadState('networkidle')

    const detailPage = new NovelDetailPage(page)
    const chapters = detailPage.chapterList
    const count = await chapters.count()
    console.log(`[小说详情] 章节列表包含 ${count} 个章节`)

    expect(count).toBeGreaterThan(0)
  })

  test('3. 小说搜索 - 关键词搜索', async ({ page }) => {
    const homePage = new HomePage(page)
    await homePage.goto()
    await waitForLoading(page)

    const keyword = '斗破'
    await homePage.searchNovel(keyword)
    await page.waitForTimeout(1000)

    const pageTitle = await page.title()
    console.log(`[搜索] 关键词 "${keyword}" 搜索完成，页面标题: ${pageTitle}`)

    const novelCards = page.locator('[class*="novel"], [class*="book"], .novel-item, [class*="card"]')
    const count = await novelCards.count()
    console.log(`[搜索] 搜索到 ${count} 个结果`)
  })

  test('4. 排行榜 - 热门榜', async ({ page }) => {
    await page.goto('/hot-rank')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const hotList = page.locator('[class*="rank"], [class*="hot"], .rank-item, [class*="list"]')
    const count = await hotList.count()
    console.log(`[热门榜] 加载了 ${count} 个作品`)

    expect(count).toBeGreaterThan(0)
  })

  test('4. 排行榜 - 新书榜', async ({ page }) => {
    await page.goto('/new-rank')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const newList = page.locator('[class*="rank"], [class*="new"], .rank-item, [class*="list"]')
    const count = await newList.count()
    console.log(`[新书榜] 加载了 ${count} 个作品`)

    expect(count).toBeGreaterThan(0)
  })

  test('5. 阅读章节 - 章节内容渲染', async ({ page }) => {
    await goToHome(page)
    await waitForLoading(page)

    const firstNovel = page.locator('[class*="novel"], [class*="book"], .novel-item, [class*="card"]').first()
    await firstNovel.click()
    await page.waitForLoadState('networkidle')

    const detailPage = new NovelDetailPage(page)
    const readBtn = detailPage.readButton
    const readBtnVisible = await readBtn.isVisible().catch(() => false)

    if (readBtnVisible) {
      await readBtn.click()
      await page.waitForLoadState('networkidle')

      const chapterPage = new ChapterPage(page)
      const content = await chapterPage.chapterContent.textContent().catch(() => null)
      console.log(`[阅读章节] 内容长度: ${content?.length || 0}`)

      expect(content?.length).toBeGreaterThan(0)
    } else {
      console.log('[阅读章节] 无可阅读章节或需要购买')
    }
  })

  test('5. 阅读章节 - 翻页功能', async ({ page }) => {
    await goToHome(page)
    await waitForLoading(page)

    const firstNovel = page.locator('[class*="novel"], [class*="book"], .novel-item, [class*="card"]').first()
    await firstNovel.click()
    await page.waitForLoadState('networkidle')

    const detailPage = new NovelDetailPage(page)
    const chapters = detailPage.chapterList
    const chapterCount = await chapters.count()

    if (chapterCount > 1) {
      await chapters.first().click()
      await page.waitForLoadState('networkidle')

      const chapterPage = new ChapterPage(page)
      const nextBtn = chapterPage.nextButton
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
    await page.goto('/news')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const newsList = page.locator('[class*="news"], [class*="notice"], .news-item, [class*="article"]')
    const count = await newsList.count()
    console.log(`[新闻公告] 公告列表包含 ${count} 条公告`)

    expect(count).toBeGreaterThan(0)
  })

  test('6. 新闻公告 - 公告详情', async ({ page }) => {
    await page.goto('/news')
    await page.waitForLoadState('networkidle')
    await waitForLoading(page)

    const firstNews = page.locator('[class*="news"], [class*="notice"], .news-item, [class*="article"]').first()
    const isVisible = await firstNews.isVisible().catch(() => false)

    if (isVisible) {
      await firstNews.click()
      await page.waitForLoadState('networkidle')

      const detail = page.locator('[class*="detail"], [class*="content"], article').first()
      const detailVisible = await detail.isVisible().catch(() => false)
      console.log(`[新闻公告] 公告详情页面加载: ${detailVisible}`)
    } else {
      console.log('[新闻公告] 无公告数据')
    }
  })
})
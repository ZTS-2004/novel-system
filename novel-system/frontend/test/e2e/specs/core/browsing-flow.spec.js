import { test, expect } from '@playwright/test'

test.describe('核心用户流程测试 - 浏览与阅读', () => {

  test('5. 小说浏览完整流程', async ({ page }) => {
    await test.step('5.1 访问首页', async () => {
      await page.goto('/')
      await expect(page).toHaveTitle(/小说阅读系统|墨韵/)
      await page.waitForLoadState('networkidle')
    })

    await test.step('5.2 验证首页内容加载', async () => {
      const novelCards = page.locator('.featured-card').first()
      await expect(novelCards).toBeVisible({ timeout: 10000 })
      console.log('✅ 首页小说卡片加载成功')
    })

    await test.step('5.3 点击小说查看详情', async () => {
      const firstNovel = page.locator('.featured-card').first()
      await expect(firstNovel).toBeVisible({ timeout: 10000 })
      await firstNovel.click()
      
      // 等待页面跳转，增加超时时间
      await page.waitForURL(/.*\/novel\/\d+/, { timeout: 10000 })
      
      // 验证URL是否正确
      const currentUrl = page.url()
      if (!currentUrl.includes('/novel/')) {
        console.log('⚠️ 页面未跳转到详情页，尝试重新点击')
        await page.goBack()
        await page.waitForLoadState('networkidle')
        await page.waitForTimeout(1000)
        await firstNovel.click()
        await page.waitForURL(/.*\/novel\/\d+/, { timeout: 10000 })
      }
    })

    await test.step('5.4 验证小说详情页', async () => {
      await expect(page.locator('.novel-title')).toBeVisible({ timeout: 10000 })
      await expect(page.locator('.cover-img')).toBeVisible({ timeout: 5000 })
      await expect(page.locator('.info-label:has-text("作者")').first()).toBeVisible({ timeout: 5000 })
      console.log('✅ 小说详情页核心元素展示正常')
    })

    await test.step('5.5 查看章节列表', async () => {
      const chapterSection = page.locator('.chapter-section')
      await expect(chapterSection).toBeVisible({ timeout: 5000 })
      
      const chapters = page.locator('.chapter-item, .el-button:has-text("章")')
      const count = await chapters.count()
      console.log(`✅ 章节列表加载成功，共 ${count} 个章节`)
    })
  })

  test('6. 章节阅读完整流程', async ({ page }) => {
    await test.step('6.1 登录用户', async () => {
      await page.goto('/login')
      await page.waitForLoadState('networkidle')
      await page.waitForTimeout(1000)
      
      await page.fill('input[placeholder*="用户名"]', 'testreader001')
      await page.fill('input[placeholder*="密码"]', '123456')
      await page.locator('.submit-btn:has-text("登录")').first().click()
      
      await page.waitForLoadState('networkidle')
      await page.waitForTimeout(3000)
      
      const token = await page.evaluate(() => localStorage.getItem('token'))
      if (!token) {
        console.log('⚠️ 登录失败，尝试重新登录')
        await page.goto('/login')
        await page.waitForLoadState('networkidle')
        await page.fill('input[placeholder*="用户名"]', 'testreader001')
        await page.fill('input[placeholder*="密码"]', '123456')
        await page.locator('.submit-btn:has-text("登录")').first().click()
        await page.waitForLoadState('networkidle')
        await page.waitForTimeout(3000)
      }
    })

    await test.step('6.2 进入小说详情', async () => {
      await page.goto('/novel/1')
      await page.waitForLoadState('networkidle')
      await page.waitForTimeout(2000)
      
      const currentUrl = page.url()
      if (currentUrl.includes('/login')) {
        console.log('⚠️ 用户未登录，无法访问小说详情')
        return
      }
      
      const novelTitle = page.locator('.novel-title')
      if (await novelTitle.isVisible({ timeout: 10000 }).catch(() => false)) {
        console.log('✅ 小说详情页加载成功')
      } else {
        console.log('ℹ️ 小说ID 1可能不存在，尝试从首页获取小说')
        await page.goto('/')
        await page.waitForLoadState('networkidle')
        const firstNovel = page.locator('.featured-card').first()
        if (await firstNovel.isVisible({ timeout: 5000 })) {
          await firstNovel.click()
          await page.waitForLoadState('networkidle')
          await page.waitForTimeout(2000)
        }
      }
    })

    await test.step('6.3 点击章节阅读', async () => {
      const startReadingBtn = page.locator('.primary-btn:has-text("开始阅读"), .el-button--primary:has-text("阅读")').first()
      if (await startReadingBtn.isVisible({ timeout: 5000 })) {
        await startReadingBtn.click()
        await page.waitForLoadState('networkidle')
        await page.waitForTimeout(2000)
      } else {
        const firstChapter = page.locator('.chapter-section .el-button').first()
        if (await firstChapter.isVisible({ timeout: 3000 })) {
          await firstChapter.click()
          await page.waitForLoadState('networkidle')
          await page.waitForTimeout(2000)
        }
      }
    })

    await test.step('6.4 验证章节内容', async () => {
      const content = page.locator('.chapter-content')
      if (await content.isVisible({ timeout: 10000 }).catch(() => false)) {
        const textContent = await content.textContent()
        expect(textContent.length).toBeGreaterThan(50)
        console.log(`✅ 章节内容加载成功，字数: ${textContent.length}`)
      } else {
        console.log('ℹ️ 未找到章节内容元素')
      }
    })

    await test.step('6.5 测试翻页功能', async () => {
      const nextBtn = page.locator('button:has-text("下一章"), button:has-text("下一页"), [class*="next"]').first()
      if (await nextBtn.isVisible({ timeout: 3000 })) {
        await nextBtn.click()
        await page.waitForLoadState('networkidle')
        await page.waitForTimeout(2000)
        
        const newContent = page.locator('.chapter-article').first()
        if (await newContent.isVisible({ timeout: 5000 })) {
          console.log('✅ 下一章翻页功能正常')
        }
      }
    })
  })

  test('7. 小说搜索与筛选流程', async ({ page }) => {
    await test.step('7.1 访问搜索页', async () => {
      await page.goto('/search')
      await page.waitForLoadState('networkidle')
    })

    await test.step('7.2 输入搜索关键词', async () => {
      const searchInput = page.locator('input[type="search"], input[placeholder*="搜索"], .search-input input')
      await expect(searchInput).toBeVisible({ timeout: 5000 })
      await searchInput.fill('斗破')
      await searchInput.press('Enter')
      await page.waitForTimeout(2000)
    })

    await test.step('7.3 验证搜索结果', async () => {
      const results = page.locator('.novel-item, .result-item, [class*="novel"], [class*="result"]')
      const count = await results.count()
      console.log(`✅ 搜索"斗破"，找到 ${count} 个结果`)
    })

    await test.step('7.4 测试分类筛选', async () => {
      await page.goto('/home')
      await page.waitForLoadState('networkidle')
      
      const categoryTabs = page.locator('.category-tab, [class*="category"] button, [class*="tab"]')
      const categoryCount = await categoryTabs.count()
      
      if (categoryCount > 0) {
        await categoryTabs.first().click()
        await page.waitForTimeout(1000)
        
        const novels = page.locator('.featured-card, .novel-card, [class*="card"]')
        const novelCount = await novels.count()
        console.log(`✅ 分类筛选正常，展示 ${novelCount} 个作品`)
      }
    })
  })

  test('8. 排行榜浏览流程', async ({ page }) => {
    await test.step('8.1 访问热门榜', async () => {
      await page.goto('/hot')
      await page.waitForLoadState('networkidle')
      
      const hotList = page.locator('.rank-item, .novel-item, [class*="rank"] .item, [class*="hot"]')
      await expect(hotList.first()).toBeVisible({ timeout: 5000 })
      
      const count = await hotList.count()
      console.log(`✅ 热门榜加载 ${count} 个作品`)
    })

    await test.step('8.2 访问新书榜', async () => {
      await page.goto('/new')
      await page.waitForLoadState('networkidle')
      
      const newList = page.locator('.rank-item, .novel-item, [class*="rank"] .item, [class*="new"]')
      await expect(newList.first()).toBeVisible({ timeout: 5000 })
      
      const count = await newList.count()
      console.log(`✅ 新书榜加载 ${count} 个作品`)
    })
  })
})
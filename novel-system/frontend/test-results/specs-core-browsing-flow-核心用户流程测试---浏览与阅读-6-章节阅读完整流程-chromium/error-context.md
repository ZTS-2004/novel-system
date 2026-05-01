# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: specs\core\browsing-flow.spec.js >> 核心用户流程测试 - 浏览与阅读 >> 6. 章节阅读完整流程
- Location: test\e2e\specs\core\browsing-flow.spec.js:42:7

# Error details

```
Error: expect(locator).toBeVisible() failed

Locator: locator('.novel-title')
Expected: visible
Timeout: 5000ms
Error: element(s) not found

Call log:
  - Expect "toBeVisible" with timeout 5000ms
  - waiting for locator('.novel-title')

```

# Page snapshot

```yaml
- generic [ref=e4]:
  - banner [ref=e5]:
    - generic [ref=e6]:
      - generic [ref=e7] [cursor=pointer]:
        - img [ref=e9]
        - generic [ref=e16]:
          - generic [ref=e17]: 墨韵
          - generic [ref=e18]: 书阁
      - navigation [ref=e19]:
        - button "首页" [ref=e20] [cursor=pointer]:
          - img [ref=e21]
          - generic [ref=e23]: 首页
        - button "返回" [ref=e24] [cursor=pointer]:
          - img [ref=e25]
          - generic [ref=e27]: 返回
      - generic [ref=e28]:
        - button "登录" [ref=e29] [cursor=pointer]
        - button "注册" [ref=e30] [cursor=pointer]
  - main [ref=e31]
```

# Test source

```ts
  1   | import { test, expect } from '@playwright/test'
  2   | 
  3   | test.describe('核心用户流程测试 - 浏览与阅读', () => {
  4   | 
  5   |   test('5. 小说浏览完整流程', async ({ page }) => {
  6   |     await test.step('5.1 访问首页', async () => {
  7   |       await page.goto('/')
  8   |       await expect(page).toHaveTitle(/小说阅读系统|墨韵/)
  9   |       await page.waitForLoadState('networkidle')
  10  |     })
  11  | 
  12  |     await test.step('5.2 验证首页内容加载', async () => {
  13  |       const novelCards = page.locator('.featured-card').first()
  14  |       await expect(novelCards).toBeVisible({ timeout: 10000 })
  15  |       console.log('✅ 首页小说卡片加载成功')
  16  |     })
  17  | 
  18  |     await test.step('5.3 点击小说查看详情', async () => {
  19  |       const firstNovel = page.locator('.featured-card').first()
  20  |       await firstNovel.click()
  21  |       await page.waitForTimeout(2000)
  22  |       await expect(page).toHaveURL(/.*\/novel\/\d+/, { timeout: 5000 })
  23  |     })
  24  | 
  25  |     await test.step('5.4 验证小说详情页', async () => {
  26  |       await expect(page.locator('.novel-title')).toBeVisible({ timeout: 5000 })
  27  |       await expect(page.locator('.cover-img')).toBeVisible({ timeout: 5000 })
  28  |       await expect(page.locator('text=作者')).toBeVisible({ timeout: 5000 })
  29  |       console.log('✅ 小说详情页核心元素展示正常')
  30  |     })
  31  | 
  32  |     await test.step('5.5 查看章节列表', async () => {
  33  |       const chapterSection = page.locator('.chapter-section')
  34  |       await expect(chapterSection).toBeVisible({ timeout: 5000 })
  35  |       
  36  |       const chapters = page.locator('.chapter-item, .el-button:has-text("章")')
  37  |       const count = await chapters.count()
  38  |       console.log(`✅ 章节列表加载成功，共 ${count} 个章节`)
  39  |     })
  40  |   })
  41  | 
  42  |   test('6. 章节阅读完整流程', async ({ page }) => {
  43  |     await test.step('6.1 登录用户', async () => {
  44  |       await page.goto('/login')
  45  |       await page.fill('input[placeholder*="用户名"]', 'testreader001')
  46  |       await page.fill('input[placeholder*="密码"]', '123456')
  47  |       await page.locator('.submit-btn:has-text("登录")').first().click()
  48  |       await page.waitForTimeout(3000)
  49  |     })
  50  | 
  51  |     await test.step('6.2 进入小说详情', async () => {
  52  |       await page.goto('/novel/1')
> 53  |       await expect(page.locator('.novel-title')).toBeVisible({ timeout: 5000 })
      |                                                  ^ Error: expect(locator).toBeVisible() failed
  54  |     })
  55  | 
  56  |     await test.step('6.3 点击章节阅读', async () => {
  57  |       const startReadingBtn = page.locator('.primary-btn:has-text("开始阅读"), .el-button--primary:has-text("阅读")').first()
  58  |       if (await startReadingBtn.isVisible({ timeout: 5000 })) {
  59  |         await startReadingBtn.click()
  60  |         await page.waitForLoadState('networkidle')
  61  |         await page.waitForTimeout(2000)
  62  |       } else {
  63  |         const firstChapter = page.locator('.chapter-item, .el-button:has-text("章")').first()
  64  |         if (await firstChapter.isVisible({ timeout: 3000 })) {
  65  |           await firstChapter.click()
  66  |           await page.waitForLoadState('networkidle')
  67  |           await page.waitForTimeout(2000)
  68  |         }
  69  |       }
  70  |     })
  71  | 
  72  |     await test.step('6.4 验证章节内容', async () => {
  73  |       const content = page.locator('.chapter-content, .chapter-article')
  74  |       await expect(content).toBeVisible({ timeout: 5000 })
  75  |       
  76  |       const textContent = await content.textContent()
  77  |       expect(textContent.length).toBeGreaterThan(50)
  78  |       console.log(`✅ 章节内容加载成功，字数: ${textContent.length}`)
  79  |     })
  80  | 
  81  |     await test.step('6.5 测试翻页功能', async () => {
  82  |       const nextBtn = page.locator('button:has-text("下一章"), button:has-text("下一页"), [class*="next"]').first()
  83  |       if (await nextBtn.isVisible({ timeout: 3000 })) {
  84  |         await nextBtn.click()
  85  |         await page.waitForLoadState('networkidle')
  86  |         
  87  |         const newContent = page.locator('.chapter-content, .content, article')
  88  |         await expect(newContent).toBeVisible({ timeout: 5000 })
  89  |         console.log('✅ 下一章翻页功能正常')
  90  |       }
  91  |     })
  92  |   })
  93  | 
  94  |   test('7. 小说搜索与筛选流程', async ({ page }) => {
  95  |     await test.step('7.1 访问搜索页', async () => {
  96  |       await page.goto('/search')
  97  |       await page.waitForLoadState('networkidle')
  98  |     })
  99  | 
  100 |     await test.step('7.2 输入搜索关键词', async () => {
  101 |       const searchInput = page.locator('input[type="search"], input[placeholder*="搜索"], .search-input input')
  102 |       await expect(searchInput).toBeVisible({ timeout: 5000 })
  103 |       await searchInput.fill('斗破')
  104 |       await searchInput.press('Enter')
  105 |       await page.waitForTimeout(2000)
  106 |     })
  107 | 
  108 |     await test.step('7.3 验证搜索结果', async () => {
  109 |       const results = page.locator('.novel-item, .result-item, [class*="novel"], [class*="result"]')
  110 |       const count = await results.count()
  111 |       console.log(`✅ 搜索"斗破"，找到 ${count} 个结果`)
  112 |     })
  113 | 
  114 |     await test.step('7.4 测试分类筛选', async () => {
  115 |       await page.goto('/home')
  116 |       await page.waitForLoadState('networkidle')
  117 |       
  118 |       const categoryTabs = page.locator('.category-tab, [class*="category"] button, [class*="tab"]')
  119 |       const categoryCount = await categoryTabs.count()
  120 |       
  121 |       if (categoryCount > 0) {
  122 |         await categoryTabs.first().click()
  123 |         await page.waitForTimeout(1000)
  124 |         
  125 |         const novels = page.locator('.featured-card, .novel-card, [class*="card"]')
  126 |         const novelCount = await novels.count()
  127 |         console.log(`✅ 分类筛选正常，展示 ${novelCount} 个作品`)
  128 |       }
  129 |     })
  130 |   })
  131 | 
  132 |   test('8. 排行榜浏览流程', async ({ page }) => {
  133 |     await test.step('8.1 访问热门榜', async () => {
  134 |       await page.goto('/hot')
  135 |       await page.waitForLoadState('networkidle')
  136 |       
  137 |       const hotList = page.locator('.rank-item, .novel-item, [class*="rank"] .item, [class*="hot"]')
  138 |       await expect(hotList.first()).toBeVisible({ timeout: 5000 })
  139 |       
  140 |       const count = await hotList.count()
  141 |       console.log(`✅ 热门榜加载 ${count} 个作品`)
  142 |     })
  143 | 
  144 |     await test.step('8.2 访问新书榜', async () => {
  145 |       await page.goto('/new')
  146 |       await page.waitForLoadState('networkidle')
  147 |       
  148 |       const newList = page.locator('.rank-item, .novel-item, [class*="rank"] .item, [class*="new"]')
  149 |       await expect(newList.first()).toBeVisible({ timeout: 5000 })
  150 |       
  151 |       const count = await newList.count()
  152 |       console.log(`✅ 新书榜加载 ${count} 个作品`)
  153 |     })
```
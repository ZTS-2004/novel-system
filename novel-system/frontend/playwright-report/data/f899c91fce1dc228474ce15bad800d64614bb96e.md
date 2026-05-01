# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: specs\core\browsing-flow.spec.js >> 核心用户流程测试 - 浏览与阅读 >> 5. 小说浏览完整流程
- Location: test\e2e\specs\core\browsing-flow.spec.js:5:7

# Error details

```
Error: expect(locator).toBeVisible() failed

Locator: locator('text=作者')
Expected: visible
Error: strict mode violation: locator('text=作者') resolved to 2 elements:
    1) <span data-v-49c4b005="" class="info-label">作者：</span> aka getByText('作者：')
    2) <span data-v-49c4b005="">作者</span> aka getByText('作者', { exact: true })

Call log:
  - Expect "toBeVisible" with timeout 5000ms
  - waiting for locator('text=作者')

```

# Page snapshot

```yaml
- generic [active] [ref=e1]:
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
    - main [ref=e31]:
      - generic [ref=e32]:
        - generic [ref=e33]:
          - generic [ref=e35]:
            - generic [ref=e37]: 免费
            - generic [ref=e38]:
              - heading "诡秘之主" [level=1] [ref=e39]
              - generic [ref=e40]:
                - generic [ref=e41]: 连载中
                - generic [ref=e42]: 游戏
              - generic [ref=e43]:
                - generic [ref=e44]: 作者：
                - generic [ref=e45]: admin
              - generic [ref=e46]:
                - generic [ref=e47]: 字数：
                - generic [ref=e48]: 27.5 万字
              - generic [ref=e49]:
                - generic [ref=e50]: 最近更新：
                - generic [ref=e51]: 第53章 虚拟征途·第53关 2天前
              - generic [ref=e52]:
                - button "开始阅读" [ref=e53] [cursor=pointer]:
                  - generic [ref=e54]:
                    - img [ref=e56]
                    - text: 开始阅读
                - button "加入书架" [ref=e59] [cursor=pointer]:
                  - generic [ref=e60]:
                    - img [ref=e62]
                    - text: 加入书架
                - button "举报" [ref=e64] [cursor=pointer]:
                  - generic [ref=e65]:
                    - img [ref=e67]
                    - text: 举报
          - generic [ref=e69]:
            - heading "作品简介" [level=2] [ref=e70]
            - paragraph [ref=e72]: 这是一部精彩的游戏小说，讲述主角在逆境中成长的故事。
          - generic [ref=e73]:
            - heading "目录 · 53章" [level=2] [ref=e75]
            - generic [ref=e77]:
              - generic [ref=e78]: 第1卷 · 共53章
              - generic [ref=e79]:
                - generic [ref=e81] [cursor=pointer]: 第1章 虚拟世界·全新开始
                - generic [ref=e83] [cursor=pointer]: 第2章 新手试炼·初入游
                - generic [ref=e85] [cursor=pointer]: 第3章 副本探险·惊险刺激
                - generic [ref=e87] [cursor=pointer]: 第4章 技能觉醒·实力飙升
                - generic [ref=e89] [cursor=pointer]: 第5章 公会崛起·并肩作战
                - generic [ref=e91] [cursor=pointer]: 第6章 竞技对决·巅峰之战
                - generic [ref=e93] [cursor=pointer]: 第7章 世界BOSS·热血激战
                - generic [ref=e95] [cursor=pointer]: 第8章 隐藏任务·意外惊喜
                - generic [ref=e97] [cursor=pointer]: 第9章 跨服争霸·谁与争锋
                - generic [ref=e99] [cursor=pointer]: 第10章 天下第一·荣耀加身
                - generic [ref=e101] [cursor=pointer]: 第11章 虚拟征途·第11关
                - generic [ref=e103] [cursor=pointer]: 第12章 虚拟征途·第12关
                - generic [ref=e105] [cursor=pointer]: 第13章 虚拟征途·第13关
                - generic [ref=e107] [cursor=pointer]: 第14章 虚拟征途·第14关
                - generic [ref=e109] [cursor=pointer]: 第15章 虚拟征途·第15关
                - generic [ref=e111] [cursor=pointer]: 第16章 虚拟征途·第16关
                - generic [ref=e113] [cursor=pointer]: 第17章 虚拟征途·第17关
                - generic [ref=e115] [cursor=pointer]: 第18章 虚拟征途·第18关
                - generic [ref=e117] [cursor=pointer]: 第19章 虚拟征途·第19关
                - generic [ref=e119] [cursor=pointer]: 第20章 虚拟征途·第20关
                - generic [ref=e121] [cursor=pointer]: 第21章 虚拟征途·第21关
                - generic [ref=e123] [cursor=pointer]: 第22章 虚拟征途·第22关
                - generic [ref=e125] [cursor=pointer]: 第23章 虚拟征途·第23关
                - generic [ref=e127] [cursor=pointer]: 第24章 虚拟征途·第24关
                - generic [ref=e129] [cursor=pointer]: 第25章 虚拟征途·第25关
                - generic [ref=e131] [cursor=pointer]: 第26章 虚拟征途·第26关
                - generic [ref=e133] [cursor=pointer]: 第27章 虚拟征途·第27关
                - generic [ref=e135] [cursor=pointer]: 第28章 虚拟征途·第28关
                - generic [ref=e137] [cursor=pointer]: 第29章 虚拟征途·第29关
                - generic [ref=e139] [cursor=pointer]: 第30章 虚拟征途·第30关
                - generic [ref=e141] [cursor=pointer]: 第31章 虚拟征途·第31关
                - generic [ref=e143] [cursor=pointer]: 第32章 虚拟征途·第32关
                - generic [ref=e145] [cursor=pointer]: 第33章 虚拟征途·第33关
                - generic [ref=e147] [cursor=pointer]: 第34章 虚拟征途·第34关
                - generic [ref=e149] [cursor=pointer]: 第35章 虚拟征途·第35关
                - generic [ref=e151] [cursor=pointer]: 第36章 虚拟征途·第36关
                - generic [ref=e153] [cursor=pointer]: 第37章 虚拟征途·第37关
                - generic [ref=e155] [cursor=pointer]: 第38章 虚拟征途·第38关
                - generic [ref=e157] [cursor=pointer]: 第39章 虚拟征途·第39关
                - generic [ref=e159] [cursor=pointer]: 第40章 虚拟征途·第40关
                - generic [ref=e161] [cursor=pointer]: 第41章 虚拟征途·第41关
                - generic [ref=e163] [cursor=pointer]: 第42章 虚拟征途·第42关
                - generic [ref=e165] [cursor=pointer]: 第43章 虚拟征途·第43关
                - generic [ref=e167] [cursor=pointer]: 第44章 虚拟征途·第44关
                - generic [ref=e169] [cursor=pointer]: 第45章 虚拟征途·第45关
                - generic [ref=e171] [cursor=pointer]: 第46章 虚拟征途·第46关
                - generic [ref=e173] [cursor=pointer]: 第47章 虚拟征途·第47关
                - generic [ref=e175] [cursor=pointer]: 第48章 虚拟征途·第48关
                - generic [ref=e177] [cursor=pointer]: 第49章 虚拟征途·第49关
                - generic [ref=e179] [cursor=pointer]: 第50章 虚拟征途·第50关
                - generic [ref=e181] [cursor=pointer]: 第51章 虚拟征途·第51关
                - generic [ref=e183] [cursor=pointer]: 第52章 虚拟征途·第52关
                - generic [ref=e185] [cursor=pointer]: 第53章 虚拟征途·第53关
          - generic [ref=e187]:
            - generic [ref=e188]:
              - heading "评论 (0)" [level=3] [ref=e189]
              - radiogroup "radio-group" [ref=e191]:
                - generic [ref=e192]:
                  - radio "最热" [ref=e193]
                  - generic [ref=e194] [cursor=pointer]: 最热
                - generic [ref=e195]:
                  - radio "最新" [checked] [ref=e196]
                  - generic [ref=e197] [cursor=pointer]: 最新
                - generic [ref=e198]:
                  - radio "最早" [ref=e199]
                  - generic [ref=e200] [cursor=pointer]: 最早
            - generic [ref=e201]:
              - generic [ref=e204]: 游
              - generic [ref=e205]:
                - textbox "发表你的看法..." [disabled] [ref=e207]
                - generic [ref=e208]:
                  - button "😊" [ref=e210] [cursor=pointer]
                  - generic [ref=e211]:
                    - generic [ref=e212]: 0/1000
                    - button "发表评论" [disabled] [ref=e213]:
                      - generic [ref=e214]: 发表评论
            - generic [ref=e215]:
              - img [ref=e218]
              - paragraph [ref=e225]: 暂无评论，来发表第一看法吧~
        - complementary [ref=e226]:
          - generic [ref=e227]:
            - img [ref=e230]
            - generic [ref=e231]:
              - generic [ref=e232]:
                - img [ref=e234]
                - generic [ref=e237]: 作者
              - generic [ref=e238]: admin
              - generic [ref=e239]: 用心写出不一样的故事
  - alert [ref=e240]:
    - img [ref=e242]
    - paragraph [ref=e244]: 请求失败
  - alert [ref=e245]:
    - img [ref=e247]
    - paragraph [ref=e249]: 加载评论失败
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
> 28  |       await expect(page.locator('text=作者')).toBeVisible({ timeout: 5000 })
      |                                             ^ Error: expect(locator).toBeVisible() failed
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
  53  |       await expect(page.locator('.novel-title')).toBeVisible({ timeout: 5000 })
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
```
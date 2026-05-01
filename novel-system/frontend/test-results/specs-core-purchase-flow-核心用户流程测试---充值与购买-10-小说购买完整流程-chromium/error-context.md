# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: specs\core\purchase-flow.spec.js >> 核心用户流程测试 - 充值与购买 >> 10. 小说购买完整流程
- Location: test\e2e\specs\core\purchase-flow.spec.js:59:7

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
  3   | test.describe('核心用户流程测试 - 充值与购买', () => {
  4   | 
  5   |   test('9. 用户充值完整流程', async ({ page }) => {
  6   |     await test.step('9.1 登录用户', async () => {
  7   |       await page.goto('/login')
  8   |       await page.fill('input[placeholder*="用户名"]', 'testreader001')
  9   |       await page.fill('input[placeholder*="密码"]', '123456')
  10  |       await page.locator('.submit-btn:has-text("登录")').first().click()
  11  |       await page.waitForTimeout(3000)
  12  |     })
  13  | 
  14  |     await test.step('9.2 进入充值页面', async () => {
  15  |       await page.goto('/user/recharge')
  16  |       await page.waitForTimeout(2000)
  17  |     })
  18  | 
  19  |     await test.step('9.3 查看充值套餐', async () => {
  20  |       const packages = page.locator('.package-card')
  21  |       await expect(packages.first()).toBeVisible({ timeout: 5000 })
  22  |       
  23  |       const count = await packages.count()
  24  |       console.log(`✅ 充值套餐展示 ${count} 个`)
  25  |     })
  26  | 
  27  |     await test.step('9.4 选择充值金额', async () => {
  28  |       const firstPackage = page.locator('.package-card').first()
  29  |       await firstPackage.click()
  30  |       await page.waitForTimeout(1000)
  31  |       
  32  |       const isSelected = await firstPackage.locator('.selected').isVisible().catch(() => false)
  33  |       console.log(`✅ 充值套餐选择成功`)
  34  |     })
  35  | 
  36  |     await test.step('9.5 确认充值', async () => {
  37  |       const confirmBtn = page.locator('.primary-btn:has-text("确认"), .el-button--primary:has-text("充值"), button:has-text("立即充值")').first()
  38  |       if (await confirmBtn.isVisible({ timeout: 3000 })) {
  39  |         await confirmBtn.click()
  40  |         await page.waitForTimeout(3000)
  41  |         
  42  |         const successMsg = await page.locator('.el-message--success, [class*="success"]').textContent().catch(() => '')
  43  |         console.log(`充值结果: ${successMsg || '充值流程完成'}`)
  44  |       }
  45  |     })
  46  | 
  47  |     await test.step('9.6 验证余额更新', async () => {
  48  |       await page.goto('/user')
  49  |       await page.waitForLoadState('networkidle')
  50  |       
  51  |       const balance = page.locator('[class*="balance"], [class*="wallet"], text=余额')
  52  |       if (await balance.isVisible({ timeout: 5000 })) {
  53  |         const balanceText = await balance.textContent()
  54  |         console.log(`✅ 用户余额信息: ${balanceText}`)
  55  |       }
  56  |     })
  57  |   })
  58  | 
  59  |   test('10. 小说购买完整流程', async ({ page }) => {
  60  |     await test.step('10.1 登录用户', async () => {
  61  |       await page.goto('/login')
  62  |       await page.fill('input[placeholder*="用户名"]', 'testreader001')
  63  |       await page.fill('input[placeholder*="密码"]', '123456')
  64  |       await page.locator('.submit-btn:has-text("登录")').first().click()
  65  |       await page.waitForTimeout(3000)
  66  |     })
  67  | 
  68  |     await test.step('10.2 进入小说详情页', async () => {
  69  |       await page.goto('/novel/1')
> 70  |       await expect(page.locator('.novel-title')).toBeVisible({ timeout: 5000 })
      |                                                  ^ Error: expect(locator).toBeVisible() failed
  71  |     })
  72  | 
  73  |     await test.step('10.3 查找购买按钮', async () => {
  74  |       const buyBtn = page.locator('button:has-text("购买"), button:has-text("立即购买"), button:has-text("解锁")').first()
  75  |       const isVisible = await buyBtn.isVisible({ timeout: 5000 })
  76  |       
  77  |       if (!isVisible) {
  78  |         console.log('ℹ️  该小说可能已购买或免费，跳过购买测试')
  79  |         return
  80  |       }
  81  |     })
  82  | 
  83  |     await test.step('10.4 点击购买', async () => {
  84  |       const buyBtn = page.locator('button:has-text("购买"), button:has-text("立即购买"), button:has-text("解锁")').first()
  85  |       await buyBtn.click()
  86  |       await page.waitForTimeout(2000)
  87  |     })
  88  | 
  89  |     await test.step('10.5 确认购买弹窗', async () => {
  90  |       const dialog = page.locator('.el-dialog, [class*="dialog"], [class*="modal"], [class*="popup"]')
  91  |       if (await dialog.isVisible({ timeout: 5000 })) {
  92  |         const confirmBtn = page.locator('button:has-text("确认"), button:has-text("确定"), button:has-text("支付")').first()
  93  |         if (await confirmBtn.isVisible({ timeout: 3000 })) {
  94  |           await confirmBtn.click()
  95  |           await page.waitForTimeout(3000)
  96  |           
  97  |           const successMsg = await page.locator('[class*="success"], [class*="message"], .el-message').textContent().catch(() => '')
  98  |           console.log(`购买结果: ${successMsg || '购买流程完成'}`)
  99  |         }
  100 |       }
  101 |     })
  102 | 
  103 |     await test.step('10.6 验证购买结果', async () => {
  104 |       await page.reload()
  105 |       await page.waitForLoadState('networkidle')
  106 |       
  107 |       const purchasedTag = page.locator('text=已购买, text=已解锁, [class*="purchased"]')
  108 |       const isPurchased = await purchasedTag.isVisible({ timeout: 3000 }).catch(() => false)
  109 |       console.log(`✅ 购买状态: ${isPurchased ? '已购买' : '未购买或无需购买'}`)
  110 |     })
  111 |   })
  112 | 
  113 |   test('11. 购买记录查询流程', async ({ page }) => {
  114 |     await test.step('11.1 登录用户', async () => {
  115 |       await page.goto('/login')
  116 |       await page.fill('input[placeholder*="用户名"]', 'testreader001')
  117 |       await page.fill('input[placeholder*="密码"]', '123456')
  118 |       await page.locator('.submit-btn:has-text("登录")').first().click()
  119 |       await page.waitForTimeout(3000)
  120 |     })
  121 | 
  122 |     await test.step('11.2 进入个人中心页面', async () => {
  123 |       await page.goto('/user')
  124 |       await page.waitForLoadState('networkidle')
  125 |       await page.waitForTimeout(2000)
  126 |     })
  127 | 
  128 |     await test.step('11.3 验证用户信息展示', async () => {
  129 |       const userInfo = page.locator('.user-info, .user-profile, [class*="user"]')
  130 |       const isVisible = await userInfo.first().isVisible({ timeout: 5000 })
  131 |       console.log(`✅ 用户信息展示: ${isVisible ? '正常' : '未找到'}`)
  132 |     })
  133 | 
  134 |     await test.step('11.4 查看余额信息', async () => {
  135 |       const balance = page.locator('.balance-value')
  136 |       if (await balance.first().isVisible({ timeout: 5000 }).catch(() => false)) {
  137 |         const balanceText = await balance.first().textContent()
  138 |         console.log(`✅ 用户余额信息: ${balanceText}`)
  139 |       } else {
  140 |         const balanceAlt = page.locator('text=书币')
  141 |         if (await balanceAlt.first().isVisible({ timeout: 3000 }).catch(() => false)) {
  142 |           const balanceText = await balanceAlt.first().textContent()
  143 |           console.log(`✅ 用户余额信息: ${balanceText}`)
  144 |         }
  145 |       }
  146 |     })
  147 |   })
  148 | })
```
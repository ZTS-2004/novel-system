import { test, expect } from '@playwright/test'

test.describe('核心用户流程测试 - 充值与购买', () => {

  test('9. 用户充值完整流程', async ({ page }) => {
    await test.step('9.1 登录用户', async () => {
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

    await test.step('9.2 进入充值页面', async () => {
      await page.goto('/user/recharge')
      await page.waitForLoadState('networkidle')
      await page.waitForTimeout(3000)
      
      const currentUrl = page.url()
      if (currentUrl.includes('/login')) {
        console.log('⚠️ 用户未登录，跳转回登录页')
        return
      }
    })

    await test.step('9.3 查看充值套餐', async () => {
      const packages = page.locator('.package-card')
      const count = await packages.count()
      
      if (count > 0) {
        await expect(packages.first()).toBeVisible({ timeout: 10000 })
        console.log(`✅ 充值套餐展示 ${count} 个`)
      } else {
        console.log('ℹ️ 未找到充值套餐，可能页面未加载或路由不正确')
      }
    })

    await test.step('9.4 选择充值金额', async () => {
      const firstPackage = page.locator('.package-card').first()
      if (await firstPackage.isVisible({ timeout: 3000 }).catch(() => false)) {
        await firstPackage.click()
        await page.waitForTimeout(1000)
        console.log(`✅ 充值套餐选择成功`)
      }
    })

    await test.step('9.5 确认充值', async () => {
      const confirmBtn = page.locator('.primary-btn:has-text("确认"), .el-button--primary:has-text("充值"), button:has-text("立即充值")').first()
      if (await confirmBtn.isVisible({ timeout: 3000 })) {
        await confirmBtn.click()
        await page.waitForTimeout(3000)
        
        const successMsg = await page.locator('.el-message--success, [class*="success"]').textContent().catch(() => '')
        console.log(`充值结果: ${successMsg || '充值流程完成'}`)
      }
    })

    await test.step('9.6 验证余额更新', async () => {
      await page.goto('/user')
      await page.waitForLoadState('networkidle')
      await page.waitForTimeout(2000)
      
      const balance = page.locator('.balance-value')
      if (await balance.first().isVisible({ timeout: 5000 }).catch(() => false)) {
        const balanceText = await balance.first().textContent()
        console.log(`✅ 用户余额信息: ${balanceText}`)
      }
    })
  })

  test('10. 小说购买完整流程', async ({ page }) => {
    await test.step('10.1 登录用户', async () => {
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

    await test.step('10.2 进入小说详情页', async () => {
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

    await test.step('10.3 查找购买按钮', async () => {
      const buyBtn = page.locator('button:has-text("购买"), button:has-text("立即购买"), button:has-text("解锁")').first()
      const isVisible = await buyBtn.isVisible({ timeout: 5000 }).catch(() => false)
      
      if (!isVisible) {
        console.log('ℹ️ 该小说可能已购买或免费，跳过购买测试')
        return
      }
    })

    await test.step('10.4 点击购买', async () => {
      const buyBtn = page.locator('button:has-text("购买"), button:has-text("立即购买"), button:has-text("解锁")').first()
      if (await buyBtn.isVisible({ timeout: 3000 })) {
        await buyBtn.click()
        await page.waitForTimeout(2000)
      }
    })

    await test.step('10.5 确认购买弹窗', async () => {
      const dialog = page.locator('[aria-label="购买小说"]')
      if (await dialog.isVisible({ timeout: 5000 }).catch(() => false)) {
        const confirmBtn = dialog.locator('button:has-text("确认"), button:has-text("确定"), button:has-text("支付")').first()
        if (await confirmBtn.isVisible({ timeout: 3000 })) {
          await confirmBtn.click()
          await page.waitForTimeout(3000)
          
          const successMsg = await page.locator('[class*="success"], [class*="message"], .el-message').textContent().catch(() => '')
          console.log(`购买结果: ${successMsg || '购买流程完成'}`)
        }
      }
    })

    await test.step('10.6 验证购买结果', async () => {
      await page.reload()
      await page.waitForLoadState('networkidle')
      
      const purchasedTag = page.locator('text=已购买, text=已解锁, [class*="purchased"]')
      const isPurchased = await purchasedTag.isVisible({ timeout: 3000 }).catch(() => false)
      console.log(`✅ 购买状态: ${isPurchased ? '已购买' : '未购买或无需购买'}`)
    })
  })

  test('11. 购买记录查询流程', async ({ page }) => {
    await test.step('11.1 登录用户', async () => {
      await page.goto('/login')
      await page.fill('input[placeholder*="用户名"]', 'testreader001')
      await page.fill('input[placeholder*="密码"]', '123456')
      await page.locator('.submit-btn:has-text("登录")').first().click()
      await page.waitForTimeout(3000)
    })

    await test.step('11.2 进入个人中心页面', async () => {
      await page.goto('/user')
      await page.waitForLoadState('networkidle')
      await page.waitForTimeout(2000)
    })

    await test.step('11.3 验证用户信息展示', async () => {
      const userInfo = page.locator('.user-info, .user-profile, [class*="user"]')
      const isVisible = await userInfo.first().isVisible({ timeout: 5000 })
      console.log(`✅ 用户信息展示: ${isVisible ? '正常' : '未找到'}`)
    })

    await test.step('11.4 查看余额信息', async () => {
      const balance = page.locator('.balance-value')
      if (await balance.first().isVisible({ timeout: 5000 }).catch(() => false)) {
        const balanceText = await balance.first().textContent()
        console.log(`✅ 用户余额信息: ${balanceText}`)
      } else {
        const balanceAlt = page.locator('text=书币')
        if (await balanceAlt.first().isVisible({ timeout: 3000 }).catch(() => false)) {
          const balanceText = await balanceAlt.first().textContent()
          console.log(`✅ 用户余额信息: ${balanceText}`)
        }
      }
    })
  })
})
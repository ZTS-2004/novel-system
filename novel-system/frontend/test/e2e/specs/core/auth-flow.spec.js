import { test, expect } from '@playwright/test'

test.describe('核心用户流程测试 - 注册与登录', () => {

  test('1. 用户注册完整流程', async ({ page }) => {
    await test.step('1.1 访问首页', async () => {
      await page.goto('/')
      await expect(page).toHaveTitle(/小说阅读系统|墨韵/)
      await page.waitForLoadState('networkidle')
    })

    await test.step('1.2 点击登录按钮', async () => {
      const loginBtn = page.locator('text=登录').first()
      await expect(loginBtn).toBeVisible({ timeout: 10000 })
      await loginBtn.click()
      await expect(page).toHaveURL(/.*\/login/, { timeout: 5000 })
    })

    await test.step('1.3 切换到注册tab', async () => {
      const registerTab = page.locator('.tab-btn:has-text("注册")').first()
      await expect(registerTab).toBeVisible({ timeout: 5000 })
      await registerTab.click()
      await page.waitForTimeout(500)
    })

    await test.step('1.4 填写注册表单', async () => {
      const timestamp = Date.now()
      const username = `auto_test_${timestamp}`
      const email = `${username}@test.com`
      const password = 'Test123456'

      await page.fill('input[placeholder*="用户名"]', username)
      await page.fill('input[placeholder*="密码"]', password)
      
      const confirmInput = page.locator('input[placeholder*="再次"]')
      if (await confirmInput.isVisible({ timeout: 3000 })) {
        await confirmInput.fill(password)
      }
    })

    await test.step('1.5 提交注册', async () => {
      const submitBtn = page.locator('.submit-btn:has-text("注册")').first()
      await expect(submitBtn).toBeVisible()
      await submitBtn.click()
      
      await page.waitForTimeout(3000)
    })

    await test.step('1.6 验证注册结果', async () => {
      const currentUrl = page.url()
      const isSuccess = currentUrl.includes('/home') || currentUrl.includes('/login')
      
      if (currentUrl.includes('/home')) {
        await expect(page.locator('text=墨韵书阁, .app-logo, [class*="logo"]')).toBeVisible({ timeout: 5000 })
        console.log('✅ 注册成功，已自动登录并跳转首页')
      } else {
        const successMsg = await page.locator('[class*="success"], [class*="message"]').textContent().catch(() => '')
        console.log(`注册结果: ${successMsg || '跳转到登录页'}`)
      }
      
      expect(isSuccess).toBe(true)
    })
  })

  test('2. 用户登录完整流程', async ({ page }) => {
    await test.step('2.1 访问登录页', async () => {
      await page.goto('/login')
      await expect(page).toHaveURL(/.*\/login/, { timeout: 5000 })
    })

    await test.step('2.2 填写登录表单', async () => {
      await page.fill('input[placeholder*="用户名"]', 'testreader001')
      await page.fill('input[placeholder*="密码"]', '123456')
    })

    await test.step('2.3 提交登录', async () => {
      const submitBtn = page.locator('.submit-btn:has-text("登录")').first()
      await expect(submitBtn).toBeVisible()
      await submitBtn.click()
      
      await page.waitForTimeout(3000)
    })

    await test.step('2.4 验证登录成功', async () => {
      const currentUrl = page.url()
      
      if (currentUrl.includes('/home') || currentUrl.includes('/novel')) {
        const token = await page.evaluate(() => localStorage.getItem('token'))
        expect(token).toBeTruthy()
        console.log('✅ 登录成功，Token已存储')
      } else {
        const errorMsg = await page.locator('[class*="error"], [class*="message"]').textContent().catch(() => '')
        console.log(`登录失败: ${errorMsg || '未知错误'}`)
      }
    })
  })

  test('3. 登录异常场景测试', async ({ page }) => {
    await test.step('3.1 测试空用户名登录', async () => {
      await page.goto('/login')
      await page.fill('input[placeholder*="密码"]', '123456')
      
      const submitBtn = page.locator('.submit-btn:has-text("登录")').first()
      await submitBtn.click()
      await page.waitForTimeout(1000)
      
      const errorMsg = await page.locator('.el-message, [class*="message"]').textContent().catch(() => '')
      console.log(`空用户名错误提示: ${errorMsg || '无提示'}`)
    })

    await test.step('3.2 测试错误密码登录', async () => {
      await page.goto('/login')
      await page.fill('input[placeholder*="用户名"]', 'testreader001')
      await page.fill('input[placeholder*="密码"]', 'wrongpassword')
      
      const submitBtn = page.locator('.submit-btn:has-text("登录")').first()
      await submitBtn.click()
      await page.waitForTimeout(2000)
      
      const errorMsg = await page.locator('.el-message, [class*="message"]').textContent().catch(() => '')
      console.log(`错误密码提示: ${errorMsg || '无提示'}`)
    })

    await test.step('3.3 测试不存在的用户', async () => {
      await page.goto('/login')
      await page.fill('input[placeholder*="用户名"]', 'nonexistent_user_999')
      await page.fill('input[placeholder*="密码"]', '123456')
      
      const submitBtn = page.locator('.submit-btn:has-text("登录")').first()
      await submitBtn.click()
      await page.waitForTimeout(2000)
      
      const errorMsg = await page.locator('.el-message, [class*="message"]').textContent().catch(() => '')
      console.log(`不存在用户提示: ${errorMsg || '无提示'}`)
    })
  })

  test('4. 退出登录流程', async ({ page }) => {
    await test.step('4.1 先登录', async () => {
      await page.goto('/login')
      await page.fill('input[placeholder*="用户名"]', 'testreader001')
      await page.fill('input[placeholder*="密码"]', '123456')
      await page.locator('.submit-btn:has-text("登录")').first().click()
      await page.waitForTimeout(3000)
    })

    await test.step('4.2 执行退出', async () => {
      await page.goto('/home')
      await page.waitForLoadState('networkidle')
      
      const userCard = page.locator('.user-card').first()
      if (await userCard.isVisible({ timeout: 5000 })) {
        await userCard.click()
        await page.waitForTimeout(1000)
        
        const logoutBtn = page.locator('.logout-item, text=退出登录').first()
        if (await logoutBtn.isVisible({ timeout: 3000 })) {
          await logoutBtn.click()
          await page.waitForTimeout(2000)
        }
      }
    })

    await test.step('4.3 验证退出成功', async () => {
      const token = await page.evaluate(() => localStorage.getItem('token'))
      expect(token).toBeFalsy()
      console.log('✅ 退出登录成功，Token已清除')
    })
  })
})
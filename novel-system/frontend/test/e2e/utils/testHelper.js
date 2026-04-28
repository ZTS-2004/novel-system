import { testUsers as users } from '../data/testData'

export async function loginAsUser(page, userType = 'admin') {
  const user = users[userType] || users.admin
  if (!user) throw new Error(`Unknown user type: ${userType}`)

  console.log(`[Login] Starting login for ${userType}: ${user.username}`)

  await page.goto('/login')
  await page.waitForLoadState('networkidle')
  await page.waitForTimeout(1000)

  const usernameInput = page.locator('input[placeholder="请输入用户名"], input[placeholder*="用户名"]').first()
  const passwordInput = page.locator('input[placeholder="请输入密码"]').first()

  await usernameInput.waitFor({ state: 'visible', timeout: 15000 })
  await usernameInput.fill(user.username)
  await passwordInput.fill(user.password)

  const submitBtn = page.locator('button[type="submit"], .login-btn, button:has-text("登录")').first()
  await submitBtn.click()

  try {
    await page.waitForURL('**/home**', { timeout: 15000 })
    console.log(`[Login] Navigated to home page`)
  } catch (e) {
    console.log(`[Login] Did not navigate to home, staying on: ${page.url()}`)
  }

  await page.waitForTimeout(2000)

  const token = await page.evaluate(() => localStorage.getItem('token'))
  if (token) {
    console.log(`[Login] ${userType} (${user.username}) logged in successfully`)
    return token
  }

  console.log(`[Login] ${userType} login may have failed`)
  return null
}

export async function logout(page) {
  try {
    await page.goto('/home')
    await page.waitForLoadState('networkidle')

    const logoutBtn = page.locator('button:has-text("退出"), button:has-text("Logout"), [class*="logout"]').first()
    if (await logoutBtn.isVisible({ timeout: 3000 }).catch(() => false)) {
      await logoutBtn.click()
      await page.waitForTimeout(1000)
    }
  } catch (e) {
    console.log(`[Logout] Logout button not found, clearing storage directly`)
  }

  await page.evaluate(() => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  })

  const token = await page.evaluate(() => localStorage.getItem('token'))
  console.log(`[Logout] Token after logout: ${token}`)
}

export async function goToHome(page) {
  await page.goto('/home')
  await page.waitForLoadState('networkidle')
}

export async function waitForLoading(page, timeout = 5000) {
  const loadingSelector = '.el-loading-mask, [class*="loading"], .el-spinner'
  try {
    await page.waitForSelector(loadingSelector, { state: 'hidden', timeout })
  } catch (e) {
  }
  await page.waitForTimeout(500)
}

export async function takeScreenshot(page, name) {
  await page.screenshot({ path: `test-results/${name}-${Date.now()}.png` })
}

export async function assertElementVisible(page, selector, message = '') {
  const element = page.locator(selector)
  const isVisible = await element.isVisible().catch(() => false)
  if (!isVisible) {
    throw new Error(`${message || selector} should be visible`)
  }
}

export async function fillForm(page, formData) {
  for (const [selector, value] of Object.entries(formData)) {
    const input = page.locator(selector)
    if (await input.isVisible()) {
      await input.fill(value)
    }
  }
}
import { testUsers } from '../data/testData'

export async function loginAsUser(page, userType = 'user') {
  const user = testUsers[userType]
  if (!user) throw new Error(`Unknown user type: ${userType}`)

  await page.goto('/login')
  await page.waitForLoadState('networkidle')

  await page.fill('input[placeholder*="账号"], input[type="text"]', user.username)
  await page.fill('input[type="password"]', user.password)

  await page.click('button[type="submit"], button:has-text("登录")')
  await page.waitForTimeout(1000)

  const token = await page.evaluate(() => localStorage.getItem('token'))
  if (token) {
    console.log(`[Login] ${userType} logged in successfully`)
    return token
  }

  const errorMsg = await page.locator('.el-message--error, [class*="error"]').textContent().catch(() => null)
  if (errorMsg) {
    console.log(`[Login] ${userType} login failed: ${errorMsg}`)
  }

  return token
}

export async function logout(page) {
  await page.goto('/user-center')
  await page.waitForLoadState('networkidle')

  const logoutBtn = page.locator('button:has-text("退出"), button:has-text("Logout"), [class*="logout"]')
  if (await logoutBtn.isVisible()) {
    await logoutBtn.click()
    await page.waitForTimeout(500)
  }
  console.log('[Logout] User logged out')
}

export async function goToHome(page) {
  await page.goto('/')
  await page.waitForLoadState('networkidle')
}

export async function waitForLoading(page, timeout = 5000) {
  const loadingSelector = '.el-loading-mask, [class*="loading"], .el-spinner'
  try {
    await page.waitForSelector(loadingSelector, { state: 'hidden', timeout })
  } catch (e) {
    // Loading may have already disappeared
  }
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
import { test, expect } from '@playwright/test';

test('debug register', async ({ page }) => {
  await page.goto('http://localhost:5173/register');
  await page.waitForLoadState('networkidle');
  await page.waitForTimeout(2000);

  const allButtons = await page.locator('button').allTextContents();
  console.log('All buttons:', allButtons);

  const submitBtn = page.locator('button.submit-btn');
  const submitBtnCount = await submitBtn.count();
  console.log('submit-btn count:', submitBtnCount);
  if (submitBtnCount > 0) {
    const text = await submitBtn.first().textContent();
    console.log('submit-btn text:', text);
    const isVisible = await submitBtn.first().isVisible();
    console.log('submit-btn visible:', isVisible);
  }

  const usernameField = page.locator('input[placeholder="请输入用户名"]').first();
  await usernameField.click();
  await usernameField.fill('testuser_debug_' + Date.now());
  await usernameField.blur();

  const passwordField = page.locator('input[placeholder="请输入密码"]').first();
  await passwordField.click();
  await passwordField.fill('Test@123456');
  await passwordField.blur();

  const confirmPasswordField = page.locator('input[placeholder="请确认密码"]').first();
  await confirmPasswordField.click();
  await confirmPasswordField.fill('Test@123456');
  await confirmPasswordField.blur();

  await page.screenshot({ path: 'reports/screenshots/debug_register_filled.png' });

  if (submitBtnCount > 0) {
    await submitBtn.first().click();
  } else {
    const registerBtn = page.locator('button:has-text("注册")').first();
    await registerBtn.click();
  }

  await page.waitForTimeout(5000);

  const currentUrl = page.url();
  console.log('Current URL after submit:', currentUrl);

  const messages = await page.locator('.el-message').allTextContents();
  console.log('Messages:', messages);

  await page.screenshot({ path: 'reports/screenshots/debug_register_result.png' });

  expect(true).toBeTruthy();
});

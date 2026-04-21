import { test as base, expect, Page, BrowserContext } from '@playwright/test';
import {
  LoginPage,
  RegisterPage,
  HomePage,
  NovelDetailPage,
  ChapterPage,
  SearchPage,
  RechargePage,
  AuthorCenterPage,
  AdminLoginPage,
  AdminDashboardPage,
  CustomerServicePage,
  UserCenterPage
} from '../pages/index';
import config from '../config/env';

type TestFixtures = {
  loginPage: LoginPage;
  registerPage: RegisterPage;
  homePage: HomePage;
  novelDetailPage: NovelDetailPage;
  chapterPage: ChapterPage;
  searchPage: SearchPage;
  rechargePage: RechargePage;
  authorCenterPage: AuthorCenterPage;
  adminLoginPage: AdminLoginPage;
  adminDashboardPage: AdminDashboardPage;
  customerServicePage: CustomerServicePage;
  userCenterPage: UserCenterPage;
  authenticatedPage: Page;
  authorAuthenticatedPage: Page;
  adminAuthenticatedPage: Page;
};

export const test = base.extend<TestFixtures>({
  loginPage: async ({ page }, use) => {
    await use(new LoginPage(page));
  },

  registerPage: async ({ page }, use) => {
    await use(new RegisterPage(page));
  },

  homePage: async ({ page }, use) => {
    await use(new HomePage(page));
  },

  novelDetailPage: async ({ page }, use) => {
    await use(new NovelDetailPage(page));
  },

  chapterPage: async ({ page }, use) => {
    await use(new ChapterPage(page));
  },

  searchPage: async ({ page }, use) => {
    await use(new SearchPage(page));
  },

  rechargePage: async ({ page }, use) => {
    await use(new RechargePage(page));
  },

  authorCenterPage: async ({ page }, use) => {
    await use(new AuthorCenterPage(page));
  },

  adminLoginPage: async ({ page }, use) => {
    await use(new AdminLoginPage(page));
  },

  adminDashboardPage: async ({ page }, use) => {
    await use(new AdminDashboardPage(page));
  },

  customerServicePage: async ({ page }, use) => {
    await use(new CustomerServicePage(page));
  },

  userCenterPage: async ({ page }, use) => {
    await use(new UserCenterPage(page));
  },

  authenticatedPage: async ({ page }, use) => {
    await page.goto(config.env.frontendUrl + '/login');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(1000);
    const usernameField = page.locator('input[placeholder="请输入用户名"]').first();
    const passwordField = page.locator('input[placeholder="请输入密码"]').first();
    await usernameField.click();
    await usernameField.clear();
    await usernameField.pressSequentially(config.users.normal.username, { delay: 30 });
    await usernameField.blur();
    await passwordField.click();
    await passwordField.clear();
    await passwordField.pressSequentially(config.users.normal.password, { delay: 30 });
    await passwordField.blur();
    const submitBtn = page.locator('button:has-text("登录"):not(.tab-btn)').first();
    await submitBtn.click();
    await page.waitForURL('**/home**', { timeout: 10000 }).catch(() => {});
    await page.waitForTimeout(1000);
    await use(page);
  },

  authorAuthenticatedPage: async ({ page }, use) => {
    await page.goto(config.env.frontendUrl + '/login');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(1000);
    const usernameField = page.locator('input[placeholder="请输入用户名"]').first();
    const passwordField = page.locator('input[placeholder="请输入密码"]').first();
    await usernameField.click();
    await usernameField.clear();
    await usernameField.pressSequentially(config.users.author.username, { delay: 30 });
    await usernameField.blur();
    await passwordField.click();
    await passwordField.clear();
    await passwordField.pressSequentially(config.users.author.password, { delay: 30 });
    await passwordField.blur();
    const submitBtn = page.locator('button:has-text("登录"):not(.tab-btn)').first();
    await submitBtn.click();
    await page.waitForURL('**/home**', { timeout: 10000 }).catch(() => {});
    await page.waitForTimeout(1000);
    await use(page);
  },

  adminAuthenticatedPage: async ({ page }, use) => {
    await page.goto(config.env.frontendUrl + '/admin/login');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(1000);
    const usernameField = page.locator('input[placeholder="请输入管理员账号"]').first();
    const passwordField = page.locator('input[placeholder="请输入密码"]').first();
    await usernameField.click();
    await usernameField.clear();
    await usernameField.pressSequentially(config.users.admin.username, { delay: 30 });
    await usernameField.blur();
    await passwordField.click();
    await passwordField.clear();
    await passwordField.pressSequentially(config.users.admin.password, { delay: 30 });
    await passwordField.blur();
    const loginBtn = page.locator('button:has-text("登录")').first();
    await loginBtn.click();
    await page.waitForURL('**/admin/**', { timeout: 10000 }).catch(() => {});
    await page.waitForTimeout(1000);
    await use(page);
  }
});

export { expect };

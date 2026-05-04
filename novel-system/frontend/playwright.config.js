import { defineConfig, devices } from '@playwright/test'
import path from 'path'
import { fileURLToPath } from 'url'

const __filename = fileURLToPath(import.meta.url)
const __dirname = path.dirname(__filename)

const isCI = !!process.env.CI
const isMultiBrowser = process.env.BROWSERS === 'all'
const isResponsive = process.env.RESPONSIVE === 'true'

export default defineConfig({
  testDir: './test/e2e',
  fullyParallel: !isCI,
  forbidOnly: isCI,
  retries: isCI ? 2 : 1,
  workers: isCI ? 1 : undefined,
  timeout: 60000,
  reporter: [
    ['html', { 
      outputFolder: 'playwright-report',
      open: 'never',
      attachmentsBaseURL: 'data/'
    }],
    ['list'],
    ['junit', { 
      outputFile: 'test-results/junit.xml',
      embedAnnotationsAsProperties: true
    }],
    ['json', { outputFile: 'test-results/results.json' }]
  ],
  globalSetup: path.resolve(__dirname, './test/e2e/setup/globalSetup.cjs'),
  globalTeardown: path.resolve(__dirname, './test/e2e/setup/globalTeardown.cjs'),
  snapshotPathTemplate: '{testDir}/screenshots/{testFilePath}/{arg}{ext}',
  use: {
    baseURL: process.env.BASE_URL || 'http://localhost:5173',
    trace: 'retain-on-failure',
    screenshot: {
      mode: 'on',
      fullPage: true
    },
    video: {
      mode: 'retain-on-failure',
      size: { width: 1280, height: 720 }
    },
    outputDir: 'test-results/screenshots',
    actionTimeout: 15000,
    navigationTimeout: 30000,
    testIdAttribute: 'data-testid',
    locale: 'zh-CN',
    timezoneId: 'Asia/Shanghai'
  },
  projects: isResponsive ? [
    {
      name: 'Desktop Chrome',
      use: { ...devices['Desktop Chrome'], viewport: { width: 1920, height: 1080 } }
    },
    {
      name: 'Desktop Firefox',
      use: { ...devices['Desktop Firefox'], viewport: { width: 1920, height: 1080 } }
    },
    {
      name: 'Tablet',
      use: { ...devices['iPad Pro'], viewport: { width: 1024, height: 1366 } }
    },
    {
      name: 'Mobile',
      use: { ...devices['iPhone 14 Pro'], viewport: { width: 393, height: 852 } }
    }
  ] : isMultiBrowser ? [
    {
      name: 'chromium',
      use: { ...devices['Desktop Chrome'] }
    },
    {
      name: 'firefox',
      use: { ...devices['Desktop Firefox'] }
    },
    {
      name: 'webkit',
      use: { ...devices['Desktop Safari'] }
    }
  ] : [
    {
      name: 'chromium',
      use: { ...devices['Desktop Chrome'] }
    }
  ],
  webServer: process.env.CI ? undefined : {
    command: 'npm run dev',
    url: 'http://localhost:5173',
    reuseExistingServer: !process.env.CI,
    timeout: 120000,
    stdout: 'pipe',
    stderr: 'pipe'
  }
})
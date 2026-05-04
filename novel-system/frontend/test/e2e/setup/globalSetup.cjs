const { chromium } = require('@playwright/test')
const fs = require('fs')
const path = require('path')

async function globalSetup(config) {
  console.log('🚀 开始全局测试环境设置...')
  
  const testConfig = {
    baseURL: process.env.BASE_URL || 'http://localhost:5173',
    apiURL: process.env.API_URL || 'http://localhost:8130/api',
    testUsers: {
      admin: { username: 'admin', password: 'admin123' },
      author: { username: 'testwriter001', password: '123456' },
      user: { username: 'testreader001', password: '123456' }
    },
    timeout: parseInt(process.env.TEST_TIMEOUT || '60000'),
    retryCount: parseInt(process.env.RETRY_COUNT || '1')
  }
  
  const resultsDir = path.resolve(__dirname, '../../../test-results')
  if (!fs.existsSync(resultsDir)) {
    fs.mkdirSync(resultsDir, { recursive: true })
  }
  
  fs.writeFileSync(
    path.resolve(resultsDir, 'test-config.json'),
    JSON.stringify(testConfig, null, 2)
  )
  
  console.log('✅ 测试环境配置已生成')
  console.log(`   基础URL: ${testConfig.baseURL}`)
  console.log(`   API URL: ${testConfig.apiURL}`)
  
  try {
    const browser = await chromium.launch()
    const page = await browser.newPage()
    
    await page.goto(`${testConfig.apiURL}/health`, { timeout: 5000 })
    console.log('✅ 后端服务健康检查通过')
    
    await browser.close()
  } catch (error) {
    console.warn('⚠️  后端服务健康检查失败，请确保后端服务已启动')
  }
  
  process.env.TEST_CONFIG_PATH = path.resolve(resultsDir, 'test-config.json')
}

module.exports = globalSetup
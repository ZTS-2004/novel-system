const { chromium } = require('@playwright/test')
const fs = require('fs')
const path = require('path')

async function runTests() {
  console.log('🚀 开始执行小说系统 UI 自动化测试...')
  console.log('=' .repeat(60))

  const testResults = {
    startTime: new Date().toISOString(),
    total: 0,
    passed: 0,
    failed: 0,
    skipped: 0,
    tests: [],
    errors: []
  }

  try {
    const { execSync } = require('child_process')
    
    console.log('\n📋 执行测试命令: npx playwright test')
    console.log('-'.repeat(60))
    
    const result = execSync('npx playwright test --reporter=json', {
      cwd: path.resolve(__dirname, '../../..'),
      encoding: 'utf-8',
      stdio: ['pipe', 'pipe', 'pipe']
    })

    const jsonReport = JSON.parse(result)
    
    testResults.total = jsonReport.suites.reduce((sum, suite) => sum + suite.specs.length, 0)
    
    for (const suite of jsonReport.suites) {
      for (const spec of suite.specs) {
        for (const test of spec.tests) {
          const status = test.results[0]?.status || 'skipped'
          const duration = test.results[0]?.duration || 0
          
          testResults.tests.push({
            title: spec.title,
            file: suite.file,
            status,
            duration,
            error: test.results[0]?.error || null
          })

          if (status === 'passed') testResults.passed++
          else if (status === 'failed') testResults.failed++
          else testResults.skipped++
        }
      }
    }

  } catch (error) {
    console.error('❌ 测试执行失败:', error.message)
    testResults.errors.push(error.message)
  }

  testResults.endTime = new Date().toISOString()
  testResults.duration = new Date(testResults.endTime) - new Date(testResults.startTime)
  testResults.passRate = testResults.total > 0 
    ? ((testResults.passed / testResults.total) * 100).toFixed(2) 
    : 0

  const resultsDir = path.resolve(__dirname, '../../../test-results')
  if (!fs.existsSync(resultsDir)) {
    fs.mkdirSync(resultsDir, { recursive: true })
  }

  const reportPath = path.resolve(resultsDir, 'automation-test-report.json')
  fs.writeFileSync(reportPath, JSON.stringify(testResults, null, 2))

  const htmlReport = generateHTMLReport(testResults)
  const htmlPath = path.resolve(resultsDir, 'automation-test-report.html')
  fs.writeFileSync(htmlPath, htmlReport)

  console.log('\n' + '='.repeat(60))
  console.log('📊 测试报告已生成')
  console.log('-'.repeat(60))
  console.log(`总计: ${testResults.total} 个测试用例`)
  console.log(`通过: ${testResults.passed} ✅`)
  console.log(`失败: ${testResults.failed} ❌`)
  console.log(`跳过: ${testResults.skipped} ⏭️`)
  console.log(`通过率: ${testResults.passRate}%`)
  console.log(`总耗时: ${(testResults.duration / 1000).toFixed(2)}s`)
  console.log('-'.repeat(60))
  console.log(`JSON报告: ${reportPath}`)
  console.log(`HTML报告: ${htmlPath}`)
  console.log('=' .repeat(60))

  return testResults
}

function generateHTMLReport(results) {
  const failedTests = results.tests.filter(t => t.status === 'failed')
  
  return `
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>小说系统 UI 自动化测试报告</title>
  <style>
    * { margin: 0; padding: 0; box-sizing: border-box; }
    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif; background: #f0f2f5; color: #333; padding: 20px; }
    .container { max-width: 1400px; margin: 0 auto; }
    .header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 40px; border-radius: 12px; margin-bottom: 30px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); }
    .header h1 { font-size: 32px; margin-bottom: 10px; }
    .header p { opacity: 0.9; font-size: 14px; margin: 5px 0; }
    .summary-cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; margin-bottom: 30px; }
    .card { background: white; padding: 25px; border-radius: 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); text-align: center; transition: transform 0.2s; }
    .card:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.12); }
    .card .number { font-size: 42px; font-weight: bold; margin: 15px 0; }
    .card .label { color: #666; font-size: 14px; text-transform: uppercase; letter-spacing: 1px; }
    .card.total .number { color: #1890ff; }
    .card.passed .number { color: #52c41a; }
    .card.failed .number { color: #ff4d4f; }
    .card.rate .number { color: #722ed1; }
    .section { background: white; border-radius: 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); margin-bottom: 30px; overflow: hidden; }
    .section-header { background: #fafafa; padding: 20px; border-bottom: 1px solid #f0f0f0; }
    .section-header h2 { font-size: 20px; color: #333; }
    .test-list { max-height: 600px; overflow-y: auto; }
    .test-item { padding: 15px 20px; border-bottom: 1px solid #f5f5f5; display: flex; align-items: flex-start; transition: background 0.2s; }
    .test-item:hover { background: #fafafa; }
    .test-item:last-child { border-bottom: none; }
    .test-item .status { width: 28px; height: 28px; border-radius: 50%; margin-right: 15px; display: flex; align-items: center; justify-content: center; color: white; font-weight: bold; font-size: 14px; flex-shrink: 0; }
    .test-item .status.passed { background: #52c41a; }
    .test-item .status.failed { background: #ff4d4f; }
    .test-item .status.skipped { background: #faad14; }
    .test-item .info { flex: 1; }
    .test-item .title { font-weight: 500; margin-bottom: 8px; color: #333; }
    .test-item .meta { font-size: 12px; color: #999; }
    .test-item .duration { color: #666; font-size: 13px; margin-left: 15px; white-space: nowrap; }
    .error-detail { background: #fff2f0; border: 1px solid #ffccc7; border-radius: 6px; padding: 12px; margin-top: 10px; font-family: 'Courier New', monospace; font-size: 12px; color: #ff4d4f; line-height: 1.6; }
    .footer { text-align: center; padding: 20px; color: #999; font-size: 12px; }
  </style>
</head>
<body>
  <div class="container">
    <div class="header">
      <h1>📚 小说系统 UI 自动化测试报告</h1>
      <p>生成时间: ${new Date(results.endTime).toLocaleString('zh-CN')}</p>
      <p>测试框架: Playwright v1.59.1</p>
      <p>测试环境: ${process.env.NODE_ENV || 'development'}</p>
    </div>

    <div class="summary-cards">
      <div class="card total">
        <div class="label">总计</div>
        <div class="number">${results.total}</div>
      </div>
      <div class="card passed">
        <div class="label">通过</div>
        <div class="number">${results.passed}</div>
      </div>
      <div class="card failed">
        <div class="label">失败</div>
        <div class="number">${results.failed}</div>
      </div>
      <div class="card rate">
        <div class="label">通过率</div>
        <div class="number">${results.passRate}%</div>
      </div>
    </div>

    <div class="section">
      <div class="section-header">
        <h2>📋 测试用例详情</h2>
      </div>
      <div class="test-list">
        ${results.tests.map(test => `
          <div class="test-item">
            <div class="status ${test.status}">${test.status === 'passed' ? '✓' : test.status === 'failed' ? '✗' : '⊘'}</div>
            <div class="info">
              <div class="title">${test.title}</div>
              <div class="meta">${path.basename(test.file)}</div>
              ${test.error ? `<div class="error-detail">${test.error.message || '未知错误'}</div>` : ''}
            </div>
            <div class="duration">${(test.duration / 1000).toFixed(2)}s</div>
          </div>
        `).join('')}
      </div>
    </div>

    <div class="footer">
      <p>本报告由 Playwright 自动化测试框架生成 | 小说系统 UI 自动化测试平台</p>
    </div>
  </div>
</body>
</html>
  `
}

runTests().catch(console.error)
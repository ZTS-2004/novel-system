const fs = require('fs')
const path = require('path')

class TestReportGenerator {
  constructor() {
    this.results = []
    this.startTime = Date.now()
  }

  addResult(testInfo, status, error = null, screenshotPath = null) {
    this.results.push({
      testId: testInfo.testId,
      title: testInfo.title,
      file: testInfo.file,
      line: testInfo.line,
      status,
      duration: testInfo.duration,
      error: error ? {
        message: error.message,
        stack: error.stack
      } : null,
      screenshot: screenshotPath,
      timestamp: new Date().toISOString()
    })
  }

  generateReport() {
    const endTime = Date.now()
    const totalDuration = endTime - this.startTime

    const summary = {
      total: this.results.length,
      passed: this.results.filter(r => r.status === 'passed').length,
      failed: this.results.filter(r => r.status === 'failed').length,
      skipped: this.results.filter(r => r.status === 'skipped').length,
      duration: totalDuration,
      passRate: this.results.length > 0 
        ? ((this.results.filter(r => r.status === 'passed').length / this.results.length) * 100).toFixed(2)
        : 0
    }

    const report = {
      metadata: {
        generatedAt: new Date().toISOString(),
        framework: 'Playwright',
        version: '1.59.1',
        environment: process.env.NODE_ENV || 'development'
      },
      summary,
      results: this.results,
      failedTests: this.results.filter(r => r.status === 'failed'),
      performanceMetrics: {
        averageDuration: this.results.length > 0
          ? (this.results.reduce((sum, r) => sum + (r.duration || 0), 0) / this.results.length).toFixed(2)
          : 0,
        maxDuration: Math.max(...this.results.map(r => r.duration || 0)),
        minDuration: Math.min(...this.results.map(r => r.duration || 0))
      }
    }

    const reportDir = path.resolve(__dirname, '../../../test-results')
    if (!fs.existsSync(reportDir)) {
      fs.mkdirSync(reportDir, { recursive: true })
    }

    const reportPath = path.resolve(reportDir, 'detailed-report.json')
    fs.writeFileSync(reportPath, JSON.stringify(report, null, 2))

    const htmlReport = this.generateHTMLReport(report)
    const htmlPath = path.resolve(reportDir, 'detailed-report.html')
    fs.writeFileSync(htmlPath, htmlReport)

    console.log(`\n📊 测试报告已生成:`)
    console.log(`   JSON: ${reportPath}`)
    console.log(`   HTML: ${htmlPath}`)
    console.log(`\n📈 测试摘要:`)
    console.log(`   总计: ${summary.total}`)
    console.log(`   通过: ${summary.passed}`)
    console.log(`   失败: ${summary.failed}`)
    console.log(`   跳过: ${summary.skipped}`)
    console.log(`   通过率: ${summary.passRate}%`)
    console.log(`   总耗时: ${(totalDuration / 1000).toFixed(2)}s`)

    return report
  }

  generateHTMLReport(report) {
    return `
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>小说系统 UI 自动化测试报告</title>
  <style>
    * { margin: 0; padding: 0; box-sizing: border-box; }
    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #f5f7fa; color: #333; padding: 20px; }
    .container { max-width: 1200px; margin: 0 auto; }
    .header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 30px; border-radius: 10px; margin-bottom: 20px; }
    .header h1 { font-size: 28px; margin-bottom: 10px; }
    .header p { opacity: 0.9; }
    .summary-cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; margin-bottom: 30px; }
    .card { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); text-align: center; }
    .card .number { font-size: 36px; font-weight: bold; margin: 10px 0; }
    .card .label { color: #666; font-size: 14px; }
    .card.passed .number { color: #52c41a; }
    .card.failed .number { color: #ff4d4f; }
    .card.skipped .number { color: #faad14; }
    .card.rate .number { color: #1890ff; }
    .test-list { background: white; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); overflow: hidden; }
    .test-item { padding: 15px 20px; border-bottom: 1px solid #f0f0f0; display: flex; align-items: center; }
    .test-item:last-child { border-bottom: none; }
    .test-item .status { width: 30px; height: 30px; border-radius: 50%; margin-right: 15px; display: flex; align-items: center; justify-content: center; color: white; font-weight: bold; }
    .test-item .status.passed { background: #52c41a; }
    .test-item .status.failed { background: #ff4d4f; }
    .test-item .status.skipped { background: #faad14; }
    .test-item .info { flex: 1; }
    .test-item .title { font-weight: 500; margin-bottom: 5px; }
    .test-item .meta { font-size: 12px; color: #999; }
    .test-item .duration { color: #666; font-size: 14px; }
    .error-detail { background: #fff2f0; border: 1px solid #ffccc7; border-radius: 4px; padding: 10px; margin-top: 10px; font-family: monospace; font-size: 12px; color: #ff4d4f; }
  </style>
</head>
<body>
  <div class="container">
    <div class="header">
      <h1>📚 小说系统 UI 自动化测试报告</h1>
      <p>生成时间: ${new Date(report.metadata.generatedAt).toLocaleString('zh-CN')}</p>
      <p>测试框架: ${report.metadata.framework} v${report.metadata.version}</p>
    </div>

    <div class="summary-cards">
      <div class="card">
        <div class="label">总计</div>
        <div class="number">${report.summary.total}</div>
      </div>
      <div class="card passed">
        <div class="label">通过</div>
        <div class="number">${report.summary.passed}</div>
      </div>
      <div class="card failed">
        <div class="label">失败</div>
        <div class="number">${report.summary.failed}</div>
      </div>
      <div class="card skipped">
        <div class="label">跳过</div>
        <div class="number">${report.summary.skipped}</div>
      </div>
      <div class="card rate">
        <div class="label">通过率</div>
        <div class="number">${report.summary.passRate}%</div>
      </div>
    </div>

    <div class="test-list">
      ${report.results.map(result => `
        <div class="test-item">
          <div class="status ${result.status}">${result.status === 'passed' ? '✓' : result.status === 'failed' ? '✗' : '⊘'}</div>
          <div class="info">
            <div class="title">${result.title}</div>
            <div class="meta">${path.basename(result.file)}:${result.line}</div>
            ${result.error ? `<div class="error-detail">${result.error.message}</div>` : ''}
          </div>
          <div class="duration">${(result.duration / 1000).toFixed(2)}s</div>
        </div>
      `).join('')}
    </div>
  </div>
</body>
</html>
    `
  }
}

module.exports = TestReportGenerator
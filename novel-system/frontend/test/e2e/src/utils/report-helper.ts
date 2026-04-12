import * as fs from 'fs';
import * as path from 'path';

interface TestResult {
  name: string;
  status: 'passed' | 'failed' | 'skipped' | 'timedOut';
  duration: number;
  error?: string;
  journey: string;
  tags: string[];
}

interface ReportSummary {
  total: number;
  passed: number;
  failed: number;
  skipped: number;
  duration: number;
  journeyResults: Record<string, { total: number; passed: number; failed: number }>;
  criticalFailures: TestResult[];
}

export class ReportHelper {
  private results: TestResult[] = [];
  private reportsDir: string;

  constructor(reportsDir: string = 'reports') {
    this.reportsDir = reportsDir;
    if (!fs.existsSync(reportsDir)) {
      fs.mkdirSync(reportsDir, { recursive: true });
    }
    if (!fs.existsSync(path.join(reportsDir, 'screenshots'))) {
      fs.mkdirSync(path.join(reportsDir, 'screenshots'), { recursive: true });
    }
  }

  addResult(result: TestResult): void {
    this.results.push(result);
  }

  generateSummary(): ReportSummary {
    const summary: ReportSummary = {
      total: this.results.length,
      passed: this.results.filter(r => r.status === 'passed').length,
      failed: this.results.filter(r => r.status === 'failed').length,
      skipped: this.results.filter(r => r.status === 'skipped').length,
      duration: this.results.reduce((sum, r) => sum + r.duration, 0),
      journeyResults: {},
      criticalFailures: this.results.filter(r => r.status === 'failed' && r.tags.includes('@critical'))
    };

    for (const result of this.results) {
      if (!summary.journeyResults[result.journey]) {
        summary.journeyResults[result.journey] = { total: 0, passed: 0, failed: 0 };
      }
      summary.journeyResults[result.journey].total++;
      if (result.status === 'passed') {
        summary.journeyResults[result.journey].passed++;
      } else if (result.status === 'failed') {
        summary.journeyResults[result.journey].failed++;
      }
    }

    return summary;
  }

  generateHtmlReport(): string {
    const summary = this.generateSummary();
    const passRate = summary.total > 0 ? ((summary.passed / summary.total) * 100).toFixed(1) : '0';

    let html = `<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <title>墨韵书阁 E2E测试报告</title>
  <style>
    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; margin: 0; padding: 20px; background: #f5f5f5; }
    .container { max-width: 1200px; margin: 0 auto; }
    h1 { color: #1b4332; text-align: center; }
    .summary { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin: 20px 0; }
    .summary-card { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); text-align: center; }
    .summary-card .number { font-size: 36px; font-weight: bold; }
    .summary-card .label { color: #666; margin-top: 8px; }
    .passed .number { color: #52c41a; }
    .failed .number { color: #ff4d4f; }
    .skipped .number { color: #faad14; }
    .total .number { color: #1890ff; }
    .pass-rate { text-align: center; font-size: 24px; margin: 20px 0; color: #1b4332; }
    .journey-section { background: white; border-radius: 8px; padding: 20px; margin: 16px 0; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
    .journey-title { font-size: 18px; font-weight: bold; color: #1b4332; margin-bottom: 12px; }
    .test-item { padding: 8px 12px; margin: 4px 0; border-radius: 4px; display: flex; justify-content: space-between; }
    .test-item.passed { background: #f6ffed; border-left: 3px solid #52c41a; }
    .test-item.failed { background: #fff2f0; border-left: 3px solid #ff4d4f; }
    .test-item.skipped { background: #fffbe6; border-left: 3px solid #faad14; }
    .test-name { flex: 1; }
    .test-duration { color: #999; margin-left: 12px; }
    .test-error { color: #ff4d4f; font-size: 12px; margin-top: 4px; padding-left: 12px; }
    .critical-badge { background: #ff4d4f; color: white; padding: 2px 8px; border-radius: 4px; font-size: 12px; margin-left: 8px; }
  </style>
</head>
<body>
  <div class="container">
    <h1>📖 墨韵书阁 E2E测试报告</h1>
    <div class="pass-rate">通过率: ${passRate}%</div>
    <div class="summary">
      <div class="summary-card total"><div class="number">${summary.total}</div><div class="label">总用例</div></div>
      <div class="summary-card passed"><div class="number">${summary.passed}</div><div class="label">通过</div></div>
      <div class="summary-card failed"><div class="number">${summary.failed}</div><div class="label">失败</div></div>
      <div class="summary-card skipped"><div class="number">${summary.skipped}</div><div class="label">跳过</div></div>
    </div>`;

    for (const [journey, data] of Object.entries(summary.journeyResults)) {
      const journeyResults = this.results.filter(r => r.journey === journey);
      html += `
    <div class="journey-section">
      <div class="journey-title">${journey} (${data.passed}/${data.total} 通过)</div>`;

      for (const result of journeyResults) {
        const statusClass = result.status === 'passed' ? 'passed' : result.status === 'failed' ? 'failed' : 'skipped';
        const criticalBadge = result.tags.includes('@critical') ? '<span class="critical-badge">关键</span>' : '';
        html += `
      <div class="test-item ${statusClass}">
        <span class="test-name">${result.name}${criticalBadge}</span>
        <span class="test-duration">${(result.duration / 1000).toFixed(1)}s</span>
      </div>`;
        if (result.error) {
          html += `
      <div class="test-error">${result.error}</div>`;
        }
      }

      html += `
    </div>`;
    }

    html += `
  </div>
</body>
</html>`;

    return html;
  }

  saveReport(): void {
    const html = this.generateHtmlReport();
    const timestamp = new Date().toISOString().replace(/[:.]/g, '-');
    fs.writeFileSync(path.join(this.reportsDir, `e2e-report-${timestamp}.html`), html);

    const summary = this.generateSummary();
    fs.writeFileSync(
      path.join(this.reportsDir, `e2e-summary-${timestamp}.json`),
      JSON.stringify(summary, null, 2)
    );
  }
}

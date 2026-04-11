const fs = require('fs');
const path = require('path');

class ReportGenerator {
    constructor() {
        this.reportDir = path.join(__dirname, '../reports');
        this.screenshotDir = path.join(__dirname, '../reports/screenshots');
        this.ensureDirectories();
    }

    ensureDirectories() {
        if (!fs.existsSync(this.reportDir)) {
            fs.mkdirSync(this.reportDir, { recursive: true });
        }
        if (!fs.existsSync(this.screenshotDir)) {
            fs.mkdirSync(this.screenshotDir, { recursive: true });
        }
    }

    escapeHtml(text) {
        if (typeof text !== 'string') return '';
        const map = {
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#039;'
        };
        return text.replace(/[&<>"']/g, m => map[m]);
    }

    generateReport(testResults, consoleErrors, networkErrors, config = {}) {
        const total = testResults.length;
        const passed = testResults.filter(r => r.status === 'PASS').length;
        const failed = testResults.filter(r => r.status === 'FAIL').length;
        const skipped = testResults.filter(r => r.status === 'SKIP').length;
        const totalDuration = testResults.reduce((sum, r) => sum + (r.duration || 0), 0);
        const passRate = total > 0 ? ((passed / total) * 100).toFixed(2) : 0;

        const timestamp = new Date().toISOString();
        const reportFile = path.join(this.reportDir, `test-report-${Date.now()}.html`);

        const html = this.buildHtml({
            total, passed, failed, skipped, passRate, totalDuration,
            testResults, consoleErrors, networkErrors,
            timestamp, config
        });

        fs.writeFileSync(reportFile, html, 'utf-8');
        console.log(`\n📄 测试报告已生成: ${reportFile}`);
        return reportFile;
    }

    buildHtml(data) {
        const { total, passed, failed, skipped, passRate, totalDuration,
            testResults, consoleErrors, networkErrors, timestamp, config } = data;

        const allErrors = [...consoleErrors, ...networkErrors];
        const criticalErrors = allErrors.filter(e =>
            e.type === 'page_crash' ||
            (e.type === 'http_error' && e.status >= 500) ||
            e.message?.includes('Uncaught') ||
            e.message?.includes('TypeError') ||
            e.message?.includes('ReferenceError')
        );

        return `<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>小说系统自动化测试报告</title>
    <style>
        ${this.getReportCSS()}
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>📚 小说系统自动化测试报告</h1>
            <p class="timestamp">生成时间: ${new Date(timestamp).toLocaleString('zh-CN')}</p>
            <p class="environment">测试环境: ${config.frontendUrl || 'http://localhost:5173'}</p>
            <p class="browser">浏览器: ${config.browser || 'Chromium'}</p>
        </div>

        <div class="summary-cards">
            <div class="card total">
                <div class="card-icon">📋</div>
                <div class="card-number">${total}</div>
                <div class="card-label">总测试数</div>
            </div>
            <div class="card passed">
                <div class="card-icon">✓</div>
                <div class="card-number">${passed}</div>
                <div class="card-label">通过</div>
            </div>
            <div class="card failed">
                <div class="card-icon">✗</div>
                <div class="card-number">${failed}</div>
                <div class="card-label">失败</div>
            </div>
            <div class="card skipped">
                <div class="card-icon">⏭</div>
                <div class="card-number">${skipped}</div>
                <div class="card-label">跳过</div>
            </div>
            <div class="card duration">
                <div class="card-icon">⏱</div>
                <div class="card-number">${totalDuration}ms</div>
                <div class="card-label">总耗时</div>
            </div>
            <div class="card rate">
                <div class="card-icon">📊</div>
                <div class="card-number">${passRate}%</div>
                <div class="card-label">通过率</div>
            </div>
        </div>

        <div class="progress-section">
            <h2>📈 测试进度</h2>
            <div class="progress-bar">
                <div class="progress-fill passed" style="width:${total > 0 ? (passed * 100 / total) : 0}%"></div>
                <div class="progress-fill failed" style="width:${total > 0 ? (failed * 100 / total) : 0}%"></div>
                <div class="progress-fill skipped" style="width:${total > 0 ? (skipped * 100 / total) : 0}%"></div>
            </div>
            <div class="progress-stats">
                <span class="passed">通过: ${passed} (${total > 0 ? ((passed * 100 / total)).toFixed(1) : 0}%)</span>
                <span class="failed">失败: ${failed} (${total > 0 ? ((failed * 100 / total)).toFixed(1) : 0}%)</span>
                <span class="skipped">跳过: ${skipped} (${total > 0 ? ((skipped * 100 / total)).toFixed(1) : 0}%)</span>
            </div>
        </div>

        ${criticalErrors.length > 0 ? `
        <div class="section critical-errors">
            <h2>🚨 严重错误 (${criticalErrors.length})</h2>
            <div class="alert alert-danger">
                <p>发现 ${criticalErrors.length} 个严重错误，需要立即修复！</p>
            </div>
            <table class="error-table critical">
                <thead>
                    <tr>
                        <th>类型</th>
                        <th>错误信息</th>
                        <th>URL/位置</th>
                        <th>时间</th>
                    </tr>
                </thead>
                <tbody>
                    ${criticalErrors.map(e => `
                    <tr>
                        <td><span class="badge badge-danger">${this.escapeHtml(e.type || 'Unknown')}</span></td>
                        <td class="error-message">${this.escapeHtml(e.message || 'N/A')}</td>
                        <td class="url">${this.escapeHtml(e.url || e.location?.url || 'N/A')}</td>
                        <td>${e.timestamp ? new Date(e.timestamp).toLocaleTimeString() : 'N/A'}</td>
                    </tr>
                    `).join('')}
                </tbody>
            </table>
        </div>
        ` : ''}

        <div class="section">
            <h2>🐛 控制台错误记录 (${consoleErrors.length})</h2>
            ${consoleErrors.length > 0 ? `
            <table class="error-table">
                <thead>
                    <tr>
                        <th>类型</th>
                        <th>错误信息</th>
                        <th>堆栈</th>
                        <th>时间</th>
                    </tr>
                </thead>
                <tbody>
                    ${consoleErrors.map((e, i) => `
                    <tr>
                        <td><span class="badge badge-${e.type === 'page_crash' ? 'danger' : 'warning'}">${this.escapeHtml(e.type)}</span></td>
                        <td class="error-message">${this.escapeHtml(e.message || 'N/A').substring(0, 200)}</td>
                        <td class="stack">${this.escapeHtml(e.stack || '').substring(0, 100)}...</td>
                        <td>${e.timestamp ? new Date(e.timestamp).toLocaleTimeString() : 'N/A'}</td>
                    </tr>
                    `).join('')}
                </tbody>
            </table>
            ` : '<p class="no-errors">🎉 没有控制台错误！</p>'}
        </div>

        <div class="section">
            <h2>🌐 网络请求错误 (${networkErrors.length})</h2>
            ${networkErrors.length > 0 ? `
            <table class="error-table">
                <thead>
                    <tr>
                        <th>类型</th>
                        <th>URL</th>
                        <th>状态</th>
                        <th>时间</th>
                    </tr>
                </thead>
                <tbody>
                    ${networkErrors.map(e => `
                    <tr>
                        <td><span class="badge badge-${e.type === 'network_error' ? 'danger' : 'warning'}">${this.escapeHtml(e.type)}</span></td>
                        <td class="url">${this.escapeHtml(e.url || 'N/A').substring(0, 80)}...</td>
                        <td>${e.status || e.errorText || 'N/A'}</td>
                        <td>${e.timestamp ? new Date(e.timestamp).toLocaleTimeString() : 'N/A'}</td>
                    </tr>
                    `).join('')}
                </tbody>
            </table>
            ` : '<p class="no-errors">🎉 没有网络请求错误！</p>'}
        </div>

        <div class="section">
            <h2>📝 详细测试结果</h2>
            <table class="test-table">
                <thead>
                    <tr>
                        <th>序号</th>
                        <th>测试名称</th>
                        <th>状态</th>
                        <th>耗时</th>
                        <th>消息</th>
                    </tr>
                </thead>
                <tbody>
                    ${testResults.map((r, i) => `
                    <tr class="${r.status.toLowerCase()}">
                        <td>${i + 1}</td>
                        <td class="test-name">${this.escapeHtml(r.name || 'N/A')}</td>
                        <td><span class="status-badge ${r.status.toLowerCase()}">${r.status === 'PASS' ? '✓' : r.status === 'FAIL' ? '✗' : '⏭'} ${r.status}</span></td>
                        <td>${r.duration || 0}ms</td>
                        <td class="message">${this.escapeHtml(r.error?.message || r.message || '').substring(0, 100)}</td>
                    </tr>
                    `).join('')}
                </tbody>
            </table>
        </div>

        <div class="section statistics">
            <h2>📊 测试统计与分析</h2>
            <div class="stats-grid">
                <div class="stat-item">
                    <h3>测试覆盖</h3>
                    <ul>
                        <li>首页模块: ${testResults.filter(t => t.name?.includes('首页')).length} 个测试</li>
                        <li>登录模块: ${testResults.filter(t => t.name?.includes('登录')).length} 个测试</li>
                        <li>小说详情: ${testResults.filter(t => t.name?.includes('小说')).length} 个测试</li>
                        <li>章节模块: ${testResults.filter(t => t.name?.includes('章节')).length} 个测试</li>
                        <li>搜索模块: ${testResults.filter(t => t.name?.includes('搜索')).length} 个测试</li>
                        <li>用户中心: ${testResults.filter(t => t.name?.includes('用户')).length} 个测试</li>
                        <li>API接口: ${testResults.filter(t => t.name?.includes('API')).length} 个测试</li>
                    </ul>
                </div>
                <div class="stat-item">
                    <h3>错误分布</h3>
                    <ul>
                        <li>控制台错误: ${consoleErrors.length}</li>
                        <li>网络错误: ${networkErrors.length}</li>
                        <li>严重错误: ${criticalErrors.length}</li>
                    </ul>
                </div>
                <div class="stat-item">
                    <h3>性能指标</h3>
                    <ul>
                        <li>总耗时: ${totalDuration}ms</li>
                        <li>平均耗时: ${total > 0 ? Math.round(totalDuration / total) : 0}ms/测试</li>
                        <li>最快: ${testResults.length > 0 ? Math.min(...testResults.map(t => t.duration || 0)) : 0}ms</li>
                        <li>最慢: ${testResults.length > 0 ? Math.max(...testResults.map(t => t.duration || 0)) : 0}ms</li>
                    </ul>
                </div>
            </div>
        </div>

        <div class="footer">
            <p>自动化测试报告 - 小说系统 v1.0</p>
            <p>Generated by Novel System Automation Test Framework</p>
        </div>
    </div>
</body>
</html>`;
    }

    getReportCSS() {
        return `
            * { margin: 0; padding: 0; box-sizing: border-box; }
            body {
                font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                min-height: 100vh;
                padding: 20px;
            }
            .container {
                max-width: 1400px;
                margin: 0 auto;
                background: white;
                border-radius: 16px;
                box-shadow: 0 20px 60px rgba(0,0,0,0.3);
                overflow: hidden;
            }
            .header {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                color: white;
                padding: 40px;
                text-align: center;
            }
            .header h1 { font-size: 2.5em; margin-bottom: 10px; }
            .header .timestamp, .header .environment, .header .browser {
                font-size: 14px; opacity: 0.9; margin: 5px 0;
            }
            .summary-cards {
                display: grid;
                grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
                gap: 20px;
                padding: 30px;
                background: #f8f9fa;
            }
            .card {
                background: white;
                border-radius: 12px;
                padding: 25px;
                text-align: center;
                box-shadow: 0 4px 15px rgba(0,0,0,0.1);
                transition: transform 0.3s;
            }
            .card:hover { transform: translateY(-5px); }
            .card-icon { font-size: 2em; margin-bottom: 10px; }
            .card-number { font-size: 2.5em; font-weight: bold; }
            .card-label { font-size: 14px; color: #666; margin-top: 5px; }
            .card.passed .card-number { color: #52c41a; }
            .card.failed .card-number { color: #ff4d4f; }
            .card.skipped .card-number { color: #faad14; }
            .card.rate .card-number { color: #1890ff; }
            .progress-section {
                padding: 30px;
                border-bottom: 1px solid #eee;
            }
            .progress-section h2 { margin-bottom: 15px; color: #333; }
            .progress-bar {
                height: 30px;
                background: #f0f0f0;
                border-radius: 15px;
                overflow: hidden;
                display: flex;
            }
            .progress-fill {
                height: 100%;
                transition: width 0.5s ease;
            }
            .progress-fill.passed { background: linear-gradient(90deg, #52c41a, #73d13d); }
            .progress-fill.failed { background: linear-gradient(90deg, #ff4d4f, #ff7875); }
            .progress-fill.skipped { background: linear-gradient(90deg, #faad14, #ffc53d); }
            .progress-stats {
                margin-top: 10px;
                display: flex;
                gap: 20px;
                font-size: 14px;
            }
            .progress-stats .passed { color: #52c41a; }
            .progress-stats .failed { color: #ff4d4f; }
            .progress-stats .skipped { color: #faad14; }
            .section {
                padding: 30px;
                border-bottom: 1px solid #eee;
            }
            .section h2 { margin-bottom: 20px; color: #333; }
            .critical-errors { background: #fff2f0; }
            .alert {
                padding: 15px 20px;
                border-radius: 8px;
                margin-bottom: 20px;
            }
            .alert-danger { background: #ffebe8; border-left: 4px solid #ff4d4f; }
            .error-table, .test-table {
                width: 100%;
                border-collapse: collapse;
                font-size: 14px;
            }
            .error-table th, .test-table th {
                background: #f8f9fa;
                padding: 12px;
                text-align: left;
                font-weight: 600;
                border-bottom: 2px solid #ddd;
            }
            .error-table td, .test-table td {
                padding: 12px;
                border-bottom: 1px solid #eee;
            }
            .error-table tr:hover, .test-table tr:hover { background: #f8f9fa; }
            .badge {
                display: inline-block;
                padding: 4px 8px;
                border-radius: 4px;
                font-size: 12px;
                font-weight: 600;
            }
            .badge-danger { background: #ff4d4f; color: white; }
            .badge-warning { background: #faad14; color: white; }
            .badge-error { background: #ff7875; color: white; }
            .status-badge {
                display: inline-block;
                padding: 4px 12px;
                border-radius: 20px;
                font-size: 12px;
                font-weight: 600;
            }
            .status-badge.pass { background: #f6ffed; color: #52c41a; border: 1px solid #b7eb8f; }
            .status-badge.fail { background: #fff2f0; color: #ff4d4f; border: 1px solid #ffccc7; }
            .status-badge.skip { background: #fffbe6; color: #faad14; border: 1px solid #ffe58f; }
            .test-name { font-weight: 600; }
            .message { color: #666; font-size: 13px; }
            .url { font-family: monospace; font-size: 12px; color: #666; word-break: break-all; }
            .stack { font-family: monospace; font-size: 11px; color: #999; }
            .no-errors {
                padding: 40px;
                text-align: center;
                color: #52c41a;
                font-size: 18px;
            }
            .statistics { background: #fafafa; }
            .stats-grid {
                display: grid;
                grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
                gap: 20px;
            }
            .stat-item {
                background: white;
                padding: 20px;
                border-radius: 8px;
                box-shadow: 0 2px 8px rgba(0,0,0,0.05);
            }
            .stat-item h3 {
                margin-bottom: 15px;
                color: #333;
                border-bottom: 2px solid #667eea;
                padding-bottom: 10px;
            }
            .stat-item ul { list-style: none; }
            .stat-item li {
                padding: 8px 0;
                border-bottom: 1px solid #eee;
                color: #666;
            }
            .stat-item li:last-child { border-bottom: none; }
            .footer {
                background: #333;
                color: white;
                text-align: center;
                padding: 30px;
            }
            .footer p { margin: 5px 0; }
        `;
    }

    generateJsonReport(testResults, consoleErrors, networkErrors, config = {}) {
        const reportFile = path.join(this.reportDir, `test-report-${Date.now()}.json`);
        const report = {
            timestamp: new Date().toISOString(),
            summary: {
                total: testResults.length,
                passed: testResults.filter(r => r.status === 'PASS').length,
                failed: testResults.filter(r => r.status === 'FAIL').length,
                skipped: testResults.filter(r => r.status === 'SKIP').length,
                passRate: testResults.length > 0
                    ? ((testResults.filter(r => r.status === 'PASS').length / testResults.length) * 100).toFixed(2)
                    : 0
            },
            testResults,
            consoleErrors,
            networkErrors,
            config
        };
        fs.writeFileSync(reportFile, JSON.stringify(report, null, 2), 'utf-8');
        console.log(`📄 JSON报告已生成: ${reportFile}`);
        return reportFile;
    }
}

module.exports = ReportGenerator;
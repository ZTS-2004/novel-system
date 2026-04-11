const { TestRunner, Assert } = require('../core/TestRunner');

const API_BASE = process.env.API_BASE || 'http://localhost:8106/api';

async function runAPITests(page, browserManager, consoleMonitor) {
    const runner = TestRunner.Instance;

    const endpoints = [
        { name: '获取分类列表', url: `${API_BASE}/categories`, method: 'GET' },
        { name: '获取热门小说', url: `${API_BASE}/novels/hot?limit=6`, method: 'GET' },
        { name: '获取最新小说', url: `${API_BASE}/novels/new?limit=6`, method: 'GET' },
        { name: '获取最近更新', url: `${API_BASE}/novels/recent?limit=10`, method: 'GET' },
        { name: '获取小说列表', url: `${API_BASE}/novels?page=1&size=12`, method: 'GET' },
        { name: '获取小说详情', url: `${API_BASE}/novels/15`, method: 'GET' },
        { name: '获取小说章节列表', url: `${API_BASE}/novels/15/chapters`, method: 'GET' },
        { name: '获取章节内容', url: `${API_BASE}/chapters/593`, method: 'GET' },
        { name: '获取轮播图', url: `${API_BASE}/news/carousel`, method: 'GET' },
        { name: '搜索小说', url: `${API_BASE}/search?keyword=斗破`, method: 'GET' },
        { name: '获取热门榜单', url: `${API_BASE}/novels/hot-rank`, method: 'GET' },
        { name: '获取最新榜单', url: `${API_BASE}/novels/new-rank`, method: 'GET' },
    ];

    for (const endpoint of endpoints) {
        runner.test(`API测试: ${endpoint.name}`, async (context) => {
            const response = await page.request.get(endpoint.url);
            const status = response.status();
            Assert.isTrue(status >= 200 && status < 400, `HTTP状态码异常: ${status}`);

            const data = await response.json();
            Assert.isNotNull(data, 'API返回数据为空');

            if (data.code !== undefined) {
                Assert.isTrue(data.code === 200 || data.code === 201, `API返回错误码: ${data.code}`);
            }
        });
    }

    runner.test('API测试: 用户登录接口', async (context) => {
        const response = await page.request.post(`${API_BASE}/users/login`, {
            headers: {
                'Content-Type': 'application/json',
                'Referer': 'http://localhost:5173'
            },
            data: {
                username: 'admin',
                password: 'admin123'
            }
        });
        const status = response.status();
        Assert.isTrue(status >= 200 && status < 400, `登录接口HTTP状态码异常: ${status}`);
    });

    runner.test('API测试: 用户注册接口', async (context) => {
        const { execSync } = require('child_process');
        const timestamp = Date.now();
        const username = `testuser_${timestamp}`;
        const email = `test_${timestamp}@test.com`;

        let success = false;
        try {
            const psScript = `
                $headers = @{
                    'Content-Type' = 'application/json'
                    'Referer' = 'http://localhost:5173'
                }
                $body = @{
                    username = '${username}'
                    password = 'test123456'
                    email = '${email}'
                } | ConvertTo-Json
                try {
                    $response = Invoke-RestMethod -Method Post -Uri 'http://localhost:8106/api/users/register' -Headers $headers -Body $body
                    Write-Output 'SUCCESS'
                } catch {
                    if ($_.Exception.Response.StatusCode -eq 201) {
                        Write-Output 'SUCCESS'
                    } else {
                        Write-Output \"FAILED:$($_.Exception.Response.StatusCode)\"
                    }
                }
            `;
            const output = execSync(`powershell -Command "${psScript.replace(/"/g, '\\"').replace(/\n/g, ' ')}"`, { encoding: 'utf8' });
            success = output.includes('SUCCESS');
        } catch (e) {
            success = false;
        }
        Assert.isTrue(success, '用户注册接口调用失败');
    });

    runner.test('API测试: 错误路径404', async (context) => {
        const response = await page.request.get(`${API_BASE}/nonexistent`);
        const status = response.status();
        Assert.isTrue(status === 404 || status === 400, `期望404但得到: ${status}`);
    });

    return runner;
}

module.exports = runAPITests;
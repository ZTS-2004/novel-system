const { TestRunner, Assert } = require('../core/TestRunner');

class MockServer {
    constructor(page) {
        this.page = page;
        this.mockedRoutes = [];
        this.interceptedRequests = [];
        this.interceptedResponses = [];
    }

    async startCapture() {
        this.interceptedRequests = [];
        this.interceptedResponses = [];

        this.page.on('request', request => {
            this.interceptedRequests.push({
                url: request.url(),
                method: request.method(),
                headers: request.headers(),
                postData: request.postData(),
                timestamp: new Date().toISOString()
            });
        });

        this.page.on('response', response => {
            this.interceptedResponses.push({
                url: response.url(),
                status: response.status(),
                statusText: response.statusText(),
                headers: response.headers(),
                timestamp: new Date().toISOString()
            });
        });
    }

    async mockAPI(url, response, options = {}) {
        const route = await this.page.route(url, route => {
            if (options.delay) {
                setTimeout(() => route.fulfill(response), options.delay);
            } else {
                route.fulfill(response);
            }
        });

        this.mockedRoutes.push(url);
        return route;
    }

    async mockAPIWithError(url, status = 500, statusText = 'Internal Server Error') {
        await this.page.route(url, route => {
            route.fulfill({
                status,
                statusText,
                contentType: 'application/json',
                body: JSON.stringify({ error: statusText })
            });
        });
        this.mockedRoutes.push(url);
    }

    async mockNetworkFailure(url) {
        await this.page.route(url, route => {
            route.abort('failed');
        });
        this.mockedRoutes.push(url);
    }

    async restoreAll() {
        for (const url of this.mockedRoutes) {
            await this.page.unroute(url);
        }
        this.mockedRoutes = [];
    }

    getInterceptedRequests(method = null, urlPattern = null) {
        let requests = this.interceptedRequests;
        if (method) {
            requests = requests.filter(r => r.method === method);
        }
        if (urlPattern) {
            requests = requests.filter(r => r.url.includes(urlPattern));
        }
        return requests;
    }

    getInterceptedResponses(status = null, urlPattern = null) {
        let responses = this.interceptedResponses;
        if (status) {
            responses = responses.filter(r => r.status === status);
        }
        if (urlPattern) {
            responses = responses.filter(r => r.url.includes(urlPattern));
        }
        return responses;
    }
}

async function runAPIMockingTests(page, browserManager, consoleMonitor) {
    const runner = TestRunner.Instance;
    const mockServer = new MockServer(page);

    runner.beforeAll(async (context) => {
        console.log('\n🔧 开始API拦截与Mock测试...');
        await mockServer.startCapture();
    });

    runner.afterAll(async (context) => {
        await mockServer.restoreAll();
    });

    runner.test('小说列表API拦截测试', async (context) => {
        await page.goto('http://localhost:5173/home', { waitUntil: 'networkidle' });
        await page.waitForTimeout(2000);

        const apiRequests = mockServer.getInterceptedRequests('GET', '/api/novel');
        console.log(`   检测到小说API请求: ${apiRequests.length}次`);
    });

    runner.test('登录API拦截测试', async (context) => {
        await page.goto('http://localhost:5173/login', { waitUntil: 'networkidle' });
        await page.waitForTimeout(1000);

        const loginRequest = mockServer.getInterceptedRequests('POST', '/api/auth/login');
        if (loginRequest.length > 0) {
            console.log(`   登录API已拦截，POST请求数: ${loginRequest.length}`);
        }
    });

    runner.test('Mock小说列表API响应测试', async (context) => {
        const mockNovels = {
            code: 200,
            data: [
                { id: 999, title: '测试小说A', author: '测试作者A', cover: 'test.jpg' },
                { id: 998, title: '测试小说B', author: '测试作者B', cover: 'test2.jpg' }
            ],
            message: 'success'
        };

        await mockServer.mockAPI('**/api/novel/list**', {
            status: 200,
            contentType: 'application/json',
            body: JSON.stringify(mockNovels)
        });

        await page.goto('http://localhost:5173/home', { waitUntil: 'networkidle' });
        await page.waitForTimeout(2000);

        const novelCards = await page.$$('.novel-card, .book-item, [class*="novel"]');
        console.log(`   Mock后检测到小说卡片: ${novelCards.length}个`);
    });

    runner.test('Mock搜索API响应测试', async (context) => {
        const mockSearchResults = {
            code: 200,
            data: [
                { id: 100, title: 'Mock搜索结果1', author: '作者1' },
                { id: 101, title: 'Mock搜索结果2', author: '作者2' }
            ],
            total: 2
        };

        await mockServer.mockAPI('**/api/novel/search**', {
            status: 200,
            contentType: 'application/json',
            body: JSON.stringify(mockSearchResults)
        });

        await page.goto('http://localhost:5173/search', { waitUntil: 'networkidle' });

        const searchInput = await page.$('input[placeholder*="搜索"], input[type="search"]');
        if (searchInput) {
            await searchInput.fill('测试');
            await searchInput.press('Enter');
            await page.waitForTimeout(2000);
            console.log(`   Mock搜索API已触发`);
        }
    });

    runner.test('模拟API 500错误处理测试', async (context) => {
        await mockServer.mockAPIWithError('**/api/novel/list**', 500, 'Server Error');

        await page.goto('http://localhost:5173/home', { waitUntil: 'networkidle' });
        await page.waitForTimeout(2000);

        const errorElement = await page.$('.error, .error-message, [class*="error"]');
        if (errorElement) {
            const errorText = await errorElement.textContent();
            console.log(`   错误提示: ${errorText}`);
        }
    });

    runner.test('模拟网络失败降级测试', async (context) => {
        await mockServer.mockNetworkFailure('**/api/novel/**');

        await page.goto('http://localhost:5173/home', { waitUntil: 'networkidle' });
        await page.waitForTimeout(2000);

        const fallbackUI = await page.$('.empty, .no-data, [class*="empty"]');
        if (fallbackUI) {
            console.log(`   检测到降级UI: 空状态提示`);
        }
    });

    runner.test('API响应时间监控测试', async (context) => {
        const startTime = Date.now();
        await page.goto('http://localhost:5173/home', { waitUntil: 'networkidle' });
        const pageLoadTime = Date.now() - startTime;

        const responses = mockServer.getInterceptedResponses();
        console.log(`   页面加载时间: ${pageLoadTime}ms`);
        console.log(`   API响应数: ${responses.length}`);

        if (responses.length > 0) {
            const avgResponseTime = responses.reduce((sum, r) => {
                return sum;
            }, 0) / responses.length;
            console.log(`   平均API响应数: ${responses.length}`);
        }
    });

    runner.test('连续快速请求处理测试', async (context) => {
        await page.goto('http://localhost:5173/home', { waitUntil: 'networkidle' });
        await page.waitForTimeout(1000);

        for (let i = 0; i < 5; i++) {
            await page.reload({ waitUntil: 'networkidle' });
            await page.waitForTimeout(300);
        }

        const requests = mockServer.getInterceptedRequests('GET', '/api');
        console.log(`   连续请求数: ${requests.length}`);
    });

    runner.test('并发请求处理测试', async (context) => {
        const promises = [
            page.goto('http://localhost:5173/home', { waitUntil: 'networkidle' }),
            page.goto('http://localhost:5173/novel/15', { waitUntil: 'networkidle' }),
            page.goto('http://localhost:5173/search', { waitUntil: 'networkidle' })
        ];

        await Promise.all(promises.map(p => p.catch(e => console.log(`   请求错误: ${e.message}`))));
        await page.waitForTimeout(2000);

        console.log(`   并发请求测试完成`);
    });

    return runner;
}

module.exports = runAPIMockingTests;
module.exports.MockServer = MockServer;
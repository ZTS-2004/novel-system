module.exports = {
    test: {
        frontendUrl: process.env.FRONTEND_URL || 'http://localhost:5173',
        backendUrl: process.env.API_BASE || 'http://localhost:8107/api',
        headless: process.env.HEADLESS !== 'false',
        browser: process.env.BROWSER || 'chromium',
        viewport: {
            width: parseInt(process.env.VIEWPORT_WIDTH) || 1920,
            height: parseInt(process.env.VIEWPORT_HEIGHT) || 1080
        },
        timeout: parseInt(process.env.TIMEOUT) || 30000,
        retries: parseInt(process.env.RETRIES) || 3
    },

    screenshots: {
        enabled: process.env.SCREENSHOTS_ENABLED !== 'false',
        dir: './reports/screenshots',
        onFailure: true,
        onEveryStep: false
    },

    reporting: {
        html: true,
        json: true,
        dir: './reports'
    },

    modules: {
        home: true,
        login: true,
        register: true,
        novelDetail: true,
        chapter: true,
        search: true,
        userCenter: true,
        api: true,
        responsive: false,
        formValidation: false,
        apiMocking: false
    },

    testData: {
        users: {
            admin: { username: 'admin', password: 'admin123' },
            test: { username: 'test', password: 'test123456' }
        },
        novels: {
            default: { id: 15, chapterId: 593 },
            second: { id: 16, chapterId: 600 }
        },
        searchKeywords: ['星际', '都市', '玄幻', '张三']
    }
};
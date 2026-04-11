# UI自动化测试说明

## 概述
基于Playwright的UI自动化测试框架，覆盖Vue3小说系统的前后端关键用户交互流程。

## 测试范围

### 1. 核心模块测试
- **首页模块** (`HomeTests.js`) - 导航、轮播图、小说列表
- **登录模块** (`LoginTests.js`) - 登录表单、验证、记住我
- **注册模块** (`RegisterPage.js`) - 用户注册流程
- **小说详情** (`NovelDetailTests.js`) - 小说信息、章节列表、收藏
- **章节阅读** (`ChapterTests.js`) - 阅读功能、翻页
- **搜索模块** (`SearchTests.js`) - 搜索功能、结果展示
- **用户中心** (`UserCenterTests.js`) - 用户信息管理
- **API接口** (`APITests.js`) - 接口功能验证

### 2. 新增专项测试
- **响应式布局测试** (`ResponsiveTests.js`) - 多分辨率适配、触摸交互
- **表单验证测试** (`FormValidationTests.js`) - 输入验证、安全防护
- **API Mock测试** (`APIMockingTests.js`) - 拦截Mock、错误处理

## 快速开始

### 环境要求
- Node.js 18+
- Playwright (`npm i playwright`)
- 前端服务运行在 `http://localhost:5173`
- 后端API运行在 `http://localhost:8106/api`

### 安装依赖
```bash
cd frontend
npm install
npx playwright install --with-deps chromium
```

### 运行测试

#### 运行所有测试
```bash
npm run test:automation
```

#### 运行多浏览器测试
```bash
npm run test:multi-browser
```

#### 运行响应式测试
```bash
npm run test:responsive
```

#### 运行所有测试(含响应式)
```bash
npm run test:all
```

## 测试配置

### 环境变量
```bash
FRONTEND_URL=http://localhost:5173    # 前端地址
API_BASE=http://localhost:8106/api    # 后端API地址
BROWSER=chromium                       # 浏览器: chromium/firefox/webkit
HEADLESS=true                          # 无头模式
TIMEOUT=30000                          # 超时时间(ms)
VIEWPORT_WIDTH=1920                    # 视口宽度
VIEWPORT_HEIGHT=1080                   # 视口高度
```

### 模块开关 (`utils/config.js`)
```javascript
modules: {
    home: true,           // 首页测试
    login: true,          // 登录测试
    novelDetail: true,    // 小说详情测试
    chapter: true,        // 章节测试
    search: true,         // 搜索测试
    userCenter: true,     // 用户中心测试
    api: true,            // API测试
    responsive: false,     // 响应式测试(默认关闭)
    formValidation: false,// 表单验证测试(默认关闭)
    apiMocking: false     // API Mock测试(默认关闭)
}
```

## 测试报告

### 报告位置
- HTML报告: `test/automation/reports/*.html`
- JSON报告: `test/automation/reports/*.json`
- 截图: `test/automation/reports/screenshots/*.png`

### 查看报告
```bash
# 使用http-server启动报告服务
npx http-server test/automation/reports -p 8080
# 然后访问 http://localhost:8080
```

## CI/CD集成

### GitHub Actions
工作流文件: `.github/workflows/ui-tests.yml`

触发条件:
- Push到main/develop分支
- Pull Request
- 每日凌晨2点定时执行

### 本地CI模拟
```bash
# 设置CI环境变量
set CI=true
npm run test:automation
```

## 测试用例设计原则

### 页面对象模型(POM)
```javascript
class LoginPage extends BasePage {
    constructor(page) {
        super(page);
        this.selectors = {
            usernameInput: 'input[type="text"]',
            submitBtn: 'button[type="submit"]'
        };
    }

    async login(username, password) {
        await this.fill(this.selectors.usernameInput, username);
        await this.click(this.selectors.submitBtn);
    }
}
```

### 测试结构
```javascript
runner.test('测试名称', async (context) => {
    // Arrange - 准备测试数据
    // Act - 执行操作
    // Assert - 验证结果
    Assert.isTrue(condition, '失败提示');
});
```

### 最佳实践
1. 每个测试用例独立运行
2. 使用`beforeEach`初始化测试环境
3. 失败时自动截图
4. 控制台错误实时监控
5. 网络请求拦截记录

## 响应式测试视口

| 设备类型 | 视口尺寸 | 说明 |
|---------|---------|------|
| Desktop HD | 1920x1080 | 全高清桌面 |
| Desktop FHD | 1366x768 | 主流笔记本 |
| Tablet Landscape | 1024x768 | 平板横屏 |
| Tablet Portrait | 768x1024 | 平板竖屏 |
| Mobile Large | 414x896 | iPhone XR |
| Mobile Medium | 375x667 | iPhone 8 |
| Mobile Small | 320x568 | iPhone 5 |

## 安全测试

### SQL注入防护
```javascript
const sqlPayloads = ["' OR '1'='1", "admin'--"];
// 验证输入被正确转义
```

### XSS防护
```javascript
const xssPayloads = ['<script>alert(1)</script>'];
// 验证特殊字符被转义
```

## 故障排查

### 常见问题
1. **浏览器启动失败**: 执行 `npx playwright install --with-deps`
2. **页面加载超时**: 检查前端服务是否启动
3. **元素未找到**: 使用 `DEBUG=pw:browser` 查看详情
4. **测试挂起**: 设置合理的 `timeout`

### 调试模式
```bash
set DEBUG=pw:*
npm run test:automation
```

## 维护指南

### 添加新页面对象
1. 在 `pages/` 创建 `NewPage.js`
2. 继承 `BasePage`
3. 定义选择器和业务方法

### 添加新测试
1. 在 `tests/` 创建 `NewTests.js`
2. 引入页面对象
3. 使用 `TestRunner` 注册测试
4. 在 `tests/index.js` 导出
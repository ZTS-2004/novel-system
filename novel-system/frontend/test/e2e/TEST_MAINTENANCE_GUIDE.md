# 小说系统 UI 自动化测试维护指南

## 文档信息

| 项目 | 详情 |
|------|------|
| **文档版本** | v1.0 |
| **创建日期** | 2026-05-01 |
| **维护团队** | 测试架构组 |
| **适用范围** | 前端 UI 自动化测试 |

---

## 一、测试框架概述

### 1.1 技术栈

| 组件 | 版本 | 说明 |
|------|------|------|
| Playwright | v1.59.1 | E2E 自动化测试框架 |
| Node.js | LTS | 测试脚本运行环境 |
| Vue | v3.4.21 | 前端框架（测试目标） |
| Element Plus | v2.7.0 | UI 组件库（测试目标） |

### 1.2 目录结构

```
frontend/test/e2e/
├── setup/                    # 测试环境配置
│   ├── globalSetup.js        # 全局初始化
│   └── globalTeardown.js     # 全局清理
├── specs/                    # 测试用例目录
│   ├── core/                 # 核心业务流程测试
│   │   ├── auth-flow.spec.js     # 注册/登录流程
│   │   ├── browsing-flow.spec.js # 浏览/阅读流程
│   │   └── purchase-flow.spec.js # 充值/购买流程
│   ├── guest/                # 游客端测试
│   ├── user/                 # 用户端测试
│   ├── author/               # 作者端测试
│   ├── admin/                # 管理员端测试
│   ├── responsive/           # 响应式布局测试
│   └── full-workflow.spec.js # 完整业务流程
├── data/                     # 测试数据
│   ├── testData.js           # 测试账号、测试数据
│   └── testConfig.js         # API 端点配置
├── utils/                    # 工具函数
│   ├── testHelper.js         # 通用辅助函数
│   └── reportGenerator.js    # 测试报告生成
├── pages/                    # 页面对象模型（POM）
├── scripts/                  # 测试脚本
│   └── run-tests.js          # 测试执行脚本
└── index.js                  # 测试入口
```

---

## 二、测试用例编写规范

### 2.1 命名规范

```javascript
// 测试文件命名: {模块名}.spec.js
// 测试用例命名: 序号 + 功能描述
test('1. 用户注册完整流程', async ({ page }) => { ... })
test('2. 用户登录完整流程', async ({ page }) => { ... })
```

### 2.2 测试步骤规范

使用 `test.step()` 明确划分测试步骤，每个步骤包含：
1. 操作描述
2. 预期结果验证
3. 日志输出

```javascript
test('用户登录流程', async ({ page }) => {
  await test.step('1. 访问登录页', async () => {
    await page.goto('/login')
    await expect(page).toHaveURL(/.*\/login/, { timeout: 5000 })
  })

  await test.step('2. 填写登录表单', async () => {
    await page.fill('input[placeholder*="用户名"]', 'testuser')
    await page.fill('input[placeholder*="密码"]', '123456')
  })

  await test.step('3. 验证登录成功', async () => {
    const token = await page.evaluate(() => localStorage.getItem('token'))
    expect(token).toBeTruthy()
    console.log('✅ 登录成功，Token已存储')
  })
})
```

### 2.3 选择器使用规范

优先级从高到低：
1. `data-testid` 属性（推荐）
2. 语义化选择器（如 `button:has-text("登录")`）
3. CSS 类选择器（如 `.el-button`）
4. XPath（不推荐，仅在必要时使用）

```javascript
// 推荐
await page.locator('[data-testid="login-btn"]').click()
await page.locator('button:has-text("登录")').click()

// 可接受
await page.locator('.el-button--primary').click()

// 不推荐
await page.locator('//button[contains(text(), "登录")]').click()
```

### 2.4 断言规范

使用 Playwright 内置断言，避免使用 `if/else` 判断：

```javascript
// 推荐
await expect(page.locator('.novel-title')).toBeVisible({ timeout: 5000 })
await expect(page).toHaveURL(/.*\/home/)

// 不推荐
const isVisible = await page.locator('.novel-title').isVisible()
if (isVisible) { ... }
```

---

## 三、测试数据管理

### 3.1 测试账号

| 角色 | 用户名 | 密码 | 用途 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 管理员端测试 |
| 作者 | testwriter001 | 123456 | 作者端测试 |
| 普通用户 | testreader001 | 123456 | 用户端测试 |

### 3.2 数据隔离

- 测试数据与生产数据严格隔离
- 使用独立的测试数据库或测试 schema
- 测试完成后清理测试数据（可选）

### 3.3 动态数据生成

对于需要唯一性的数据（如用户名、邮箱），使用时间戳生成：

```javascript
const timestamp = Date.now()
const username = `auto_test_${timestamp}`
const email = `${username}@test.com`
```

---

## 四、测试用例维护策略

### 4.1 维护触发条件

以下情况需要更新测试用例：

| 触发条件 | 维护动作 | 优先级 |
|---------|---------|--------|
| UI 组件变更（类名、结构变化） | 更新选择器 | 高 |
| 业务流程变更 | 更新测试步骤 | 高 |
| 新增功能模块 | 新增测试用例 | 高 |
| 删除功能模块 | 删除对应测试用例 | 中 |
| 性能优化 | 更新超时配置 | 低 |
| 第三方依赖升级 | 验证兼容性 | 中 |

### 4.2 维护流程

```
UI 变更 → 识别影响范围 → 更新测试用例 → 本地验证 → 提交代码 → CI 验证
```

### 4.3 定期审查

- **每周**: 检查测试通过率，分析失败用例
- **每月**: 审查测试用例覆盖率，补充缺失场景
- **每季度**: 评估测试框架版本，升级依赖

### 4.4 废弃用例处理

对于不再适用的测试用例：
1. 标记为 `test.skip()` 而非直接删除
2. 添加注释说明废弃原因
3. 保留 30 天后删除

```javascript
test.skip('旧版登录流程', async ({ page }) => {
  // 已废弃: 2026-05-01 登录页改版，使用新的 auth-flow.spec.js
})
```

---

## 五、常见问题排查

### 5.1 选择器失效

**现象**: 测试报错 `element not visible` 或 `strict mode violation`

**排查步骤**:
1. 检查页面结构是否变更
2. 使用 `page.locator().count()` 确认匹配元素数量
3. 使用 `.first()` 或 `.nth()` 解决多元素匹配
4. 更新为更精确的选择器

### 5.2 超时错误

**现象**: 测试报错 `Timeout 30000ms exceeded`

**排查步骤**:
1. 检查网络请求是否阻塞
2. 增加 `waitForLoadState('networkidle')`
3. 调整超时配置: `await expect(locator).toBeVisible({ timeout: 10000 })`
4. 检查后端服务是否正常响应

### 5.3 登录状态丢失

**现象**: 登录后跳转页面，登录状态失效

**排查步骤**:
1. 确认 Token 存储方式（localStorage/sessionStorage）
2. 检查跨域配置
3. 使用 `page.context().addCookies()` 保持会话
4. 验证后端 Token 校验逻辑

---

## 六、最佳实践

### 6.1 测试独立性

- 每个测试用例应独立运行，不依赖其他测试
- 使用 `test.beforeEach()` 和 `test.afterEach()` 管理测试状态

### 6.2 重试机制

- 对于不稳定的测试，配置重试: `retries: 1`
- 使用 `test.slow()` 标记慢速测试

### 6.3 并行执行

- 测试用例应支持并行执行
- 避免共享状态或资源竞争
- 使用独立的测试账号

### 6.4 截图策略

- 失败时自动截图: `screenshot: 'only-on-failure'`
- 关键步骤手动截图: `await page.screenshot({ path: 'step1.png' })`
- 全页面截图: `fullPage: true`

### 6.5 日志输出

- 使用 `console.log()` 输出关键步骤日志
- 使用 emoji 标记状态: ✅ ❌ ℹ️
- 日志格式: `[模块名] 操作描述: 结果`

---

## 七、CI/CD 集成

### 7.1 触发条件

| 事件 | 触发测试 | 说明 |
|------|---------|------|
| Push to main/develop | 全量测试 | 代码合并后自动执行 |
| Pull Request | 全量测试 | PR 创建/更新时执行 |
| 手动触发 | 可选测试类型 | 支持选择测试范围 |

### 7.2 测试报告

- **HTML 报告**: `frontend/playwright-report/index.html`
- **JSON 报告**: `frontend/test-results/results.json`
- **JUnit 报告**: `frontend/test-results/junit.xml`

### 7.3 通知机制

- 测试失败时发送通知（邮件/钉钉/企业微信）
- 包含失败用例列表和错误截图链接

---

## 八、性能优化建议

### 8.1 测试执行优化

| 优化项 | 建议 | 效果 |
|--------|------|------|
| 并行执行 | `workers: undefined` | 减少 50%+ 执行时间 |
| 浏览器复用 | `reuseExistingServer: true` | 减少启动时间 |
| 按需加载 | 仅安装需要的浏览器 | 减少磁盘占用 |

### 8.2 资源管理

- 定期清理 `test-results/` 目录
- 限制截图和录屏保留时间
- 使用 `outputDir` 统一管理输出文件

---

## 九、附录

### 9.1 常用命令

```bash
# 执行全量测试
npm run test:automation

# 执行多浏览器测试
npm run test:multi-browser

# 执行响应式测试
npm run test:responsive

# 执行指定测试文件
npx playwright test test/e2e/specs/core/auth-flow.spec.js

# 执行指定测试用例
npx playwright test -g "用户登录"

# 查看测试报告
npx playwright show-report

# 调试模式
npx playwright test --debug
```

### 9.2 环境变量

| 变量 | 说明 | 默认值 |
|------|------|--------|
| `BASE_URL` | 前端地址 | `http://localhost:5173` |
| `API_URL` | 后端地址 | `http://localhost:8125/api` |
| `CI` | CI 环境标识 | `false` |
| `BROWSERS` | 浏览器配置 | `chromium` |
| `RESPONSIVE` | 响应式测试 | `false` |

### 9.3 参考文档

- [Playwright 官方文档](https://playwright.dev/)
- [Playwright 测试最佳实践](https://playwright.dev/docs/best-practices)
- [Element Plus 组件文档](https://element-plus.org/)

---

## 十、版本历史

| 版本 | 日期 | 修订人 | 修订内容 |
|------|------|--------|---------|
| v1.0 | 2026-05-01 | AI Assistant | 初始版本，建立测试维护规范 |

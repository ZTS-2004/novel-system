# 小说系统 E2E 端到端测试

## 测试场景概览

| 场景 | 文件 | 描述 | 涉及角色 |
|-----|------|------|---------|
| 场景一 | `scenario1-user-flow.spec.js` | 用户注册→登录→充值→购买 | 用户 ↔ 系统 |
| 场景二 | `scenario2-author-apply.spec.js` | 用户申请作者→管理员审核 | 用户 → 管理员 |
| 场景三 | `scenario3-novel-review.spec.js` | 作者发布小说→管理员审核 | 作者 ↔ 管理员 |
| 场景四 | `scenario4-full-chain.spec.js` | 完整创作消费链 | 作者 ↔ 管理员 ↔ 用户 |

## 前置条件

### 1. 安装依赖

```bash
cd frontend
npm install
npx playwright install chromium
```

### 2. 启动后端服务

确保 MySQL 和 Redis 已启动，后端服务运行在 `http://localhost:8080`

### 3. 启动前端服务

```bash
cd frontend
npm run dev
```

## 运行测试

### 运行所有 E2E 测试

```bash
cd frontend
npx playwright test
```

### 运行单个场景

```bash
npx playwright test scenario1-user-flow.spec.js
npx playwright test scenario2-author-apply.spec.js
npx playwright test scenario3-novel-review.spec.js
npx playwright test scenario4-full-chain.spec.js
```

### 运行特定测试用例

```bash
npx playwright test --grep "步骤1"
```

### 打开 Playwright UI 模式

```bash
npx playwright test --ui
```

### 查看测试报告

```bash
npx playwright show-report
```

## 测试设计

### 场景一：用户注册→登录→充值→购买

**流程**：
```
注册 → 登录 → 查看余额 → 充值(100元) → 确认充值
→ 浏览小说 → 查看详情 → 收藏 → 购买章节
→ 查看阅读历史 → 查看已购小说 → 验证余额变化 → 退出
```

**验证点**：
- [x] 用户注册成功
- [x] 登录后 token 有效
- [x] 充值后余额增加
- [x] 可购买小说章节
- [x] 已购章节可阅读
- [x] 购买后余额扣减

### 场景二：用户申请成为作者→管理员审核

**流程**：
```
普通用户注册 → 申请成为作者 → 管理员登录
→ 查看待审核申请 → 审核通过 → 验证用户角色变更
→ 验证作者中心入口
```

**验证点**：
- [x] 用户可提交作者申请
- [x] 管理员可看到申请列表
- [x] 管理员可审核通过/拒绝
- [x] 用户角色正确变更

### 场景三：作者发布小说→管理员审核

**流程**：
```
作者登录 → 创建小说 → 填写信息 → 提交
→ 管理员登录 → 审核页面 → 查看待审核 → 审核通过
→ 批量审核 → 查看审核记录
```

**验证点**：
- [x] 作者可创建小说
- [x] 小说提交后状态为待审核
- [x] 管理员可审核小说
- [x] 审核后小说状态更新
- [x] 批量审核功能正常

### 场景四：完整创作消费链

**流程**：
```
作者 → 创建小说 → 创建章节 → 提交
管理员 → 审核小说 → 审核章节
用户 → 登录 → 浏览 → 充值 → 购买章节 → 阅读
作者 → 查看收益 → 管理员 → 查看订单
```

**验证点**：
- [x] 完整创作到消费的闭环
- [x] 三种角色的交互
- [x] 收益记录正确生成
- [x] 订单数据完整

## 测试数据

测试使用以下默认账号（定义在 `utils/TestHelper.js`）：

| 角色 | 用户名 | 密码 | 说明 |
|-----|--------|------|------|
| 管理员 | admin | admin123 | 系统管理员 |
| 作者 | author1 | password123 | 已认证作者 |
| 普通用户 | reader1 | password123 | 普通读者 |

## 注意事项

1. **测试隔离**：测试会创建随机用户名，避免数据冲突
2. **顺序依赖**：场景四依赖场景三创建的测试数据
3. **超时设置**：页面跳转等待超时时间为 10 秒
4. **失败重试**：CI 环境会自动重试 2 次
5. **截图/视频**：失败时会自动保存截图和视频到 `test-results/`

## 自定义配置

修改 `playwright.config.js` 可调整：

- `baseURL`: 目标测试地址
- `retries`: 失败重试次数
- `workers`: 并行 workers 数量
- `reporter`: 测试报告格式

## 报告输出

- HTML 报告：`test-results/playwright-report/index.html`
- 控制台输出：实时显示测试进度
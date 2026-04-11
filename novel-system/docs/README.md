# 墨韵书阁系统设计图表集

## 📋 图表清单

本目录包含符合学术论文标准的完整系统设计图表，基于项目实际代码和数据库结构生成。

### 1️⃣ 系统用例图
**文件**: `01-system-use-case-diagram.puml`

**内容**:
- **参与者**: 游客、普通用户、作者、管理员
- **核心用例**: 
  - 认证授权: 注册/登录/JWT认证
  - 小说阅读: 浏览/搜索/分类/阅读章节
  - 互动社区: 评论/点赞/收藏/通知
  - 交易支付: 充值/购买/订单管理
  - 作者中心: 创作作品/章节编写/收入统计
  - 后台管理: 用户管理/内容审核/订单财务/新闻反馈
- **关系**: include/extend依赖关系清晰标注

### 2️⃣ 系统总体架构图
**文件**: `02-system-architecture-diagram.puml`

**架构层次**(6层):
1. **用户表现层**: Vue3 + Vite5 + Element Plus + ECharts
2. **接入网关层**: Vite开发代理 / Nginx生产代理
3. **应用服务层**: Spring Boot 3.2.5核心
   - Controller控制器层(24个Controller)
   - Service业务逻辑层(20+个Service)
   - Security安全拦截器链(JWT/角色/CSRF/XSS/限流)
   - Exception全局异常处理
4. **数据访问层**: MyBatis-Plus 3.5.6 (30+个Mapper)
5. **数据存储层**: MySQL 8.4.8 + Redis 7.x + 文件系统
6. **外部服务集成**: JWT/AI引擎/Swagger/WebSocket

### 3️⃣ 系统功能模块结构图
**文件**: `03-system-module-structure-diagram.puml`

**7大业务域模块**:
1. **用户认证与权限模块** - 注册登录/信息管理/权限控制
2. **小说阅读核心模块** - 展示/阅读/推荐算法
3. **互动社区模块** - 评论互动/收藏关注/通知消息/新闻资讯/反馈客服
4. **交易支付模块** - 钱包充值/购买交易/订单管理
5. **作者创作中心模块** - 身份申请/作品管理/章节创作/收益管理/数据统计
6. **后台管理系统模块** - 仪表盘/用户管理/内容审核/订单财务/运营管理
7. **基础支撑服务模块** - 文件上传/AI智能/定价策略

**模块间依赖关系**: 完整展示跨模块调用和数据流

### 4️⃣ 系统E-R图(实体关系图)
**文件**: `04-system-er-diagram.puml`

**核心实体(18张表)**:
| 实体 | 表名 | 核心属性 | 关系 |
|------|------|----------|------|
| User | user | id, username, role, balance, status | 1:N关联所有业务表 |
| Novel | novel | id, title, author_id, category, price, status | N:1用户, 1:N章节 |
| Chapter | chapter | id, novel_id, title, content, price, status | N:1小说 |
| Order | order | id, order_no, user_id, amount, status | N:1用户, 关联小说/章节 |
| Purchase | purchase | id, user_id, novel_id, chapter_id, amount | N:1用户, 记录购买行为 |
| Comment | comment | id, novel_id, user_id, parent_id, content | 自引用回复关系 |
| Notification | notification | id, title, content, target_user_id | 关联目标用户 |
| News | news | id, title, content, is_carousel, status | 独立实体 |
| AuthorApply | author_apply | id, user_id, real_name, status | 1:1用户申请 |
| Recharge | recharge | id, user_id, package_id, amount, status | N:1用户, N:1套餐 |

**关系类型**: 一对多(1:N)、自引用(评论回复)、外键约束

### 5️⃣ 核心模块时序图

#### 图5-1: 用户登录认证时序图
**文件**: `05-sequence-diagram-login.puml`
**流程步骤**: 前端校验 → CSRF验证 → 参数校验 → 密码比对 → JWT签发 → 返回Token

#### 图5-2: 小说阅读流程时序图  
**文件**: `06-sequence-diagram-reading.puml`
**三大阶段**: 浏览列表 → 查看详情 → 阅读章节(含权限验证+进度保存)

#### 图5-3: 充值与购买流程时序图
**文件**: `07-sequence-diagram-purchase.puml`
**两大流程**: 账户充值(套餐选择→支付→余额更新) + 小说购买(权限检查→扣费→记录)

#### 图5-4: 作者创作中心时序图
**文件**: `08-sequence-diagram-author.puml`
**五大阶段**: 申请作者身份 → 创建作品 → 上传封面 → 编写章节 → 发布上架

#### 图5-5: 后台管理审核时序图
**文件**: `09-sequence-diagram-admin.puml`
**四大场景**: 管理员登录 → 数据仪表盘 → 小说审核(通过/驳回) → 评论管理(删除)

---

## 🎨 使用方法

### 方法1: VS Code插件渲染
1. 安装VS Code扩展: **"PlantUML"**
2. 打开任意 `.puml` 文件
3. 按 `Alt+D` 预览或导出PNG/SVG/PDF

### 方法2: 在线渲染工具
- **PlantUML Online Server**: http://www.plantuml.com/plantuml/
- **PlantText**: https://www.planttext.com/

### 方法3: 命令行导出高清图片
```bash
# 安装PlantUML (需要Java环境)
# 下载: https://plantuml.com/download.html

# 导出PNG (推荐论文使用, 300dpi)
java -jar plantuml.jar -tpng -charset UTF-8 *.puml

# 导出SVG矢量图 (可无限缩放)
java -jar plantuml.jar -tsvg -charset UTF-8 *.puml

# 导出PDF (适合打印)
java -jar plantuml.jar -tpdf -charset UTF-8 *.puml
```

### 方法4: LaTeX集成 (学术论文推荐)
```latex
% 在LaTeX中使用plantuml包
\usepackage{plantuml}

\begin{plantuml}
@startuml
!include 01-system-use-case-diagram.puml
@enduml
\end{plantuml}
```

---

## 📐 论文排版建议

### 图片尺寸规格
- **用例图**: 宽度16cm, 高度自适应
- **架构图**: 宽度17cm (全页宽), 高度≤23cm
- **模块结构图**: 宽度16cm, 可能需要分页
- **E-R图**: 宽度16cm, 重点突出实体关系
- **时序图**: 宽度14cm, 每个时序图独立一节

### 字体规范
- 中文: Microsoft YaHei (微软雅黑) / SimSun (宋体)
- 英文: Arial / Times New Roman
- 字号: 正文10-11pt, 标题14-16pt

### 配色方案 (学术风格)
- 主色调: 深蓝色 (#2F4F4F) 或深灰色
- 辅助色: 浅蓝/浅绿/浅黄 (区分不同模块)
- 背景: 白色 (#FEFEFE) 或浅灰 (#F5F5F5)
- 避免过于鲜艳的颜色

---

## ✅ 图表质量检查清单

- [x] 所有实体/类/组件名称与实际代码一致
- [x] 属性字段与Entity类定义匹配
- [x] 关系基数(1:N, M:N)准确反映数据库外键
- [x] 时序图消息顺序符合实际API调用流程
- [x] 无乱码 (UTF-8编码)
- [x] 布局工整, 无重叠元素
- [x] 符合UML 2.x规范
- [x] 支持高清矢量导出 (SVG/PNG 300dpi)

---

## 🔗 相关文档

- **后端代码**: `/backend/src/main/java/com/novel/`
- **前端代码**: `/frontend/src/`
- **数据库配置**: `/backend/src/main/resources/application.yml`
- **API接口定义**: `/frontend/src/utils/request.js` (API对象)

---

**生成时间**: 2026-04-11  
**基于版本**: Spring Boot 3.2.5 + Vue3 + MySQL 8.4.8  
**图表标准**: UML 2.x / PlantUML / 学术论文规范
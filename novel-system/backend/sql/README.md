# 数据库文件说明

## 文件列表

### 1. novel_system_schema.sql
- **大小**: 约60KB
- **内容**: 完整的数据库表结构（包含所有表、索引、视图、存储过程）
- **用途**: 在新环境中创建数据库结构

### 2. novel_system_data.sql
- **大小**: 约12MB（已加入.gitignore，不提交到版本控制）
- **内容**: 完整的数据库数据（包含所有表的初始数据和测试数据）
- **用途**: 导入数据到已创建的数据库结构中

## 使用方法

### 方式一：完整导入（结构+数据）

```bash
# 1. 先导入结构
mysql -u root -p123456 < novel_system_schema.sql

# 2. 再导入数据
mysql -u root -p123456 < novel_system_data.sql
```

### 方式二：单条命令导入

```bash
# 如果数据文件中包含CREATE DATABASE语句，可以直接导入
mysql -u root -p123456 novel_system < novel_system_schema.sql
mysql -u root -p123456 novel_system < novel_system_data.sql
```

### 方式三：使用MySQL客户端

```sql
-- 登录MySQL后执行
source d:/code/novel-system/backend/sql/novel_system_schema.sql;
source d:/code/novel-system/backend/sql/novel_system_data.sql;
```

## 注意事项

1. **数据文件不提交到Git**: 由于数据文件较大（约12MB），已加入`.gitignore`，需要手动拷贝或压缩传输
2. **字符集**: 两个文件均使用`utf8mb4`字符集，确保目标MySQL支持
3. **MySQL版本**: 导出自MySQL 8.4.8，建议目标环境使用相同或更高版本
4. **数据库名称**: 默认数据库名为`novel_system`，导入前请确保已创建或文件包含创建语句
5. **权限**: 确保MySQL用户有创建数据库和表的权限

## 数据库信息

- **数据库名**: novel_system
- **MySQL版本**: 8.4.8
- **字符集**: utf8mb4
- **表数量**: 41张表
- **导出时间**: 2026-05-02

## 包含的表

| 序号 | 表名 | 说明 |
|------|------|------|
| 1 | ai_agent | AI客服代理表 |
| 2 | ai_config | AI配置表 |
| 3 | ai_conversation | AI对话表 |
| 4 | ai_knowledge | AI知识库表 |
| 5 | ai_knowledge_category | AI知识分类表 |
| 6 | ai_message | AI消息表 |
| 7 | ai_quick_reply | AI快捷回复表 |
| 8 | ai_transfer_log | AI转接日志表 |
| 9 | author_apply | 作者申请表 |
| 10 | author_income | 作者收益表 |
| 11 | author_monthly_settlement | 作者月度结算表 |
| 12 | author_pricing_config | 作者定价配置表 |
| 13 | chapter | 章节表 |
| 14 | comment_like | 评论点赞表 |
| 15 | favorite | 收藏表 |
| 16 | feedback | 反馈表 |
| 17 | feedback_log | 反馈日志表 |
| 18 | monthly_ticket | 月票表 |
| 19 | monthly_ticket_grant | 月票发放表 |
| 20 | news | 新闻公告表 |
| 21 | notification | 通知表 |
| 22 | novel | 小说表 |
| 23 | novel_completion_apply | 小说完结申请表 |
| 24 | order | 订单表 |
| 25 | platform_income | 平台收益表 |
| 26 | platform_wallet | 平台钱包表 |
| 27 | pricing_config | 定价配置表 |
| 28 | pricing_strategy | 定价策略表 |
| 29 | purchase | 购买记录表 |
| 30 | rating | 评分表 |
| 31 | reading_history | 阅读历史表 |
| 32 | recharge | 充值订单表 |
| 33 | recharge_package | 充值套餐表 |
| 34 | review | 审核表 |
| 35 | subscription | 订阅表 |
| 36 | user | 用户表 |
| 37 | user_monthly_ticket | 用户月票表 |
| 38 | vip_member | VIP会员表 |
| 39 | vip_package | VIP套餐表 |
| 40 | withdrawal | 提现表 |

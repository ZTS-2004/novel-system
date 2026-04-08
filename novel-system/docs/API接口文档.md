# 墨韵书阁 - RESTful API 接口文档

> **项目名称**：墨韵书阁（Novel System）
> **API版本**：v1.0
> **基础URL**：`http://localhost:8088/api`
> **更新日期**：2026-04-08
> **协议**：HTTP/HTTPS (JSON)

---

## 一、接口概览

### 1.1 通用说明

#### 认证方式
```
Authorization: Bearer {jwt_token}
```

#### 统一响应格式
```json
{
    "code": 200,           // 状态码：200成功, 400参数错误, 401未认证, 403无权限, 404不存在, 500服务器错误
    "message": "操作成功",   // 提示信息
    "data": {},             // 业务数据（可选）
    "timestamp": 1712547200000,  // 时间戳
    "requestId": "uuid"     // 请求追踪ID（可选）
}
```

#### 分页响应格式
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "records": [],      // 数据列表
        "total": 100,       // 总记录数
        "page": 1,          // 当前页码
        "size": 20          // 每页大小
    }
}
```

#### 状态码规范
| 状态码 | 说明 | 使用场景 |
|--------|------|---------|
| 200 | 成功 | GET/PUT请求正常 |
| 201 | 创建成功 | POST创建资源 |
| 204 | 无内容 | DELETE/PUT无返回体 |
| 400 | 参数错误 | 校验失败 |
| 401 | 未登录/Token过期 | 需要认证 |
| 403 | 无权限 | 角色权限不足 |
| 404 | 资源不存在 | ID无效 |
| 409 | 冲突 | 重复操作 |
| 410 | 已删除 | 资源已被删除 |
| 422 | 业务异常 | 自定义业务错误 |
| 429 | 请求频繁 | 触发限流 |
| 500 | 服务器内部错误 | 未捕获异常 |

### 1.2 接口统计

| 模块 | 接口数量 | 认证要求 |
|------|---------|---------|
| 用户认证 | 8 | 混合 |
| 小说浏览 | 12 | 公开为主 |
| 章节阅读 | 6 | 登录 |
| 评论互动 | 10 | 登录 |
| 收藏书架 | 5 | 登录 |
| 月票系统 | 7 | 登录 |
| 评分系统 | 2 | 登录 |
| 支付充值 | 4 | 登录 |
| 个人中心 | 7 | 登录 |
| 消息通知 | 8 | 登录 |
| 作者中心 | 18 | AUTHOR |
| 管理后台 | 58 | ADMIN |
| AI客服 | 8 | 登录 |
| 客服系统 | 8 | 登录 |
| 反馈系统 | 3 | 登录 |
| 文件上传 | 3 | 登录 |
| **合计** | **~160** | - |

---

## 二、用户认证模块（Auth）

### 2.1 用户注册

**POST** `/api/users/register`

**权限**：公开

**请求体**：
```json
{
    "username": "testuser",        // 必填，2-20字符，支持字母数字下划线中文
    "password": "123456"            // 必填，6-50字符
}
```

**响应** `201`：
```json
{
    "code": 201,
    "message": "资源创建成功",
    "data": {
        "token": "eyJhbGciOiJIUzI1NiJ9...",
        "user": {
            "id": 1,
            "username": "testuser",
            "role": "USER",
            "avatar": null
        }
    },
    "timestamp": 1712547200000
}
```

**校验规则**：
- username：非空，2-20字符，正则 `^[a-zA-Z0-9_\u4e00-\u9fa5]+$`
- password：非空，6-50字符

---

### 2.2 用户登录

**POST** `/api/users/login`

**权限**：公开

**请求体**：
```json
{
    "username": "testuser",
    "password": "123456"
}
```

**响应** `200`：
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "token": "eyJhbGciOiJIUzI1NiJ9...",
        "user": {
            "id": 1,
            "username": "testuser",
            "role": "USER",
            "avatar": "/upload/avatars/avatar_1.jpg"
        }
    }
}
```

---

### 2.3 管理员登录

**POST** `/api/admin/login`

**权限**：公开

**请求体**：
```json
{
    "username": "admin",
    "password": "admin123"
}
```

**响应** `200`：同用户登录格式

**特殊说明**：
- 仅 role=ADMIN 的用户可使用此接口
- Token有效期8小时（普通用户24小时）

---

### 2.4 获取当前用户信息

**GET** `/api/users/me`

**权限**：需登录（JWT）

**请求头**：
```
Authorization: Bearer {token}
```

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "id": 1,
        "username": "testuser",
        "phone": "13800138000",
        "email": "test@example.com",
        "role": "USER",
        "avatar": "/upload/avatars/avatar_1.jpg",
        "penName": null,
        "signature": null,
        "gender": 1,
        "createTime": "2026-01-01T00:00:00"
    }
}
```

---

### 2.5 修改密码

**PUT** `/api/users/password`

**权限**：需登录

**请求体**：
```json
{
    "oldPassword": "123456",       // 必填，当前密码
    "newPassword": "newpass123"    // 必填，新密码6-50字符
}
```

**响应** `204`：无内容

---

### 2.6 更新个人资料

**PUT** `/api/users/me/profile`

**权限**：需登录

**请求体**：
```json
{
    "nickname": "昵称修改",
    "email": "new@example.com",
    "phone": "13900139000",
    "gender": 1,                  // 0-未知 1-男 2-女
    "signature": "这是我的个性签名"
}
```

**响应** `204`：无内容

---

### 2.7 修改笔名

**PUT** `/api/users/me/pen-name`

**权限**：需登录

**请求体**：
```json
{
    "penName": "墨染青山"         // 笔名不能为空
}
```

**响应** `204` 或 `400`（笔名为空时）

---

### 2.8 刷新Token

**POST** `/api/users/refresh-token`

**权限**：需登录（但允许Token即将过期时调用）

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "token": "eyJhbGciOiJIUzI1NiJ9...",
        "user": { ... }
    }
}
```

---

## 三、小说浏览模块（Novel）

### 3.1 小说列表（分页）

**GET** `/api/novels`

**权限**：公开

**查询参数**：

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|-------|------|
| page | Integer | 否 | 1 | 页码 |
| size | Integer | 否 | 20 | 每页条数（最大100） |
| category | String | 否 | - | 分类筛选 |

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "records": [
            {
                "id": 1,
                "title": "斗破苍穹",
                "cover": "/upload/covers/1.jpg",
                "category": "玄幻",
                "authorName": "天蚕土豆",
                "intro": "这里是天才少年萧炎的故事...",
                "wordCount": 5300000,
                "chapterCount": 1648,
                "isCompleted": 0,
                "isVip": 1,
                "readCount": 999999,
                "rating": 4.8,
                "lastChapterTitle": "第1648章 大结局",
                "lastUpdateTime": "2026-04-07T10:00:00",
                "isFavorited": false,
                "isSubscribed": false
            }
        ],
        "total": 100,
        "page": 1,
        "size": 20
    }
}
```

**缓存策略**：第一页结果缓存5分钟（Redis）

---

### 3.2 小说详情

**GET** `/api/novels/{id}`

**权限**：公开

**路径参数**：
- `id`：小说ID（Long）

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "id": 1,
        "title": "斗破苍穹",
        "cover": "/upload/covers/1.jpg",
        "category": "玄幻",
        "intro": "详细简介...",
        "authorName": "天蚕土豆",
        "authorId": 10,
        "wordCount": 5300000,
        "chapterCount": 1648,
        "status": 2,
        "isSigned": 1,
        "isCompleted": 0,
        "isVip": 1,
        "readCount": 999999,
        "collectCount": 50000,
        "recommendCount": 30000,
        "monthlyTicketCount": 88888,
        "rating": 4.8,
        "ratingCount": 12560,
        "lastChapterTitle": "第1648章 大结局",
        "lastUpdateTime": "2026-04-07T10:00:00",
        "createTime": "2025-01-01T00:00:00",
        "isFavorited": true,          // 需登录才有值
        "isSubscribed": true,         // 需登录才有值
        "myRating": 5                 // 需登录才有值，未评分为0
    }
}
```

---

### 3.3 上架检查

**GET** `/api/novels/{id}/check-shelve`

**权限**：公开（作者用）

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "canShelve": true,
        "reason": "",
        "chapterCount": 5,           // 当前章节数
        "requiredChapterCount": 3,   // 要求最少章节数
        "approvedChapterCount": 5    // 已审核通过章节数
    }
}
```

---

### 3.4 热门小说排行

**GET** `/api/novels/hot`

**权限**：公开

**查询参数**：
- `limit`：返回数量，默认10，最大50

**响应** `200`：
```json
{
    "code": 200,
    "data": [
        {
            "id": 1,
            "title": "斗破苍穹",
            "cover": "/upload/covers/1.jpg",
            "category": "玄幻",
            "authorName": "天蚕土豆",
            "readCount": 999999,
            "rating": 4.8
        }
    ]
}
```

---

### 3.5 新书上架

**GET** `/api/novels/new`

**权限**：公开

**查询参数**：
- `limit`：返回数量，默认10

**响应** `200`：同热门格式，按创建时间倒序

---

### 3.6 最近更新

**GET** `/api/novels/recent`

**权限**：公开

**查询参数**：
- `limit`：返回数量，默认10

**响应** `200`：
```json
{
    "code": 200,
    "data": [
        {
            "id": 1,
            "title": "斗破苍穹",
            "cover": "/upload/covers/1.jpg",
            "authorName": "天蚕土豆",
            "lastChapterTitle": "第1648章 大结局",
            "lastUpdateTime": "2026-04-07T10:00:00"
        }
    ]
}
```

---

### 3.7 分类列表

**GET** `/api/categories`

**权限**：公开

**响应** `200`：
```json
{
    "code": 200,
    "data": ["玄幻", "都市", "言情", "科幻", "悬疑", "历史", "军事", "游戏", "体育", "灵异"]
}
```

---

### 3.8 搜索小说

**GET** `/api/search`

**权限**：公开

**查询参数**：

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|-------|------|
| keyword | String | 否 | "" | 搜索关键词 |
| page | Integer | 否 | 1 | 页码 |
| size | Integer | 否 | 20 | 每页条数 |

**响应** `200`：分页格式，匹配标题/作者/分类

---

### 3.9 相似推荐

**GET** `/api/novels/{id}/similar`

**权限**：公开

**路径参数**：
- `id`：小说ID

**查询参数**：
- `limit`：返回数量，默认5

**响应** `200`：返回同分类的其他小说

---

## 四、章节阅读模块（Chapter）

### 4.1 章节目录

**GET** `/api/novels/{novelId}/chapters`

**权限**：公开

**路径参数**：
- `novelId`：小说ID

**响应** `200`：
```json
{
    "code": 200,
    "data": [
        {
            "id": 101,
            "title": "第一章 陨落的天才",
            "chapterOrder": 1,
            "wordCount": 3200,
            "isFree": 1,
            "price": 0.00,
            "status": 2,
            "publishTime": "2025-01-01T08:00:00"
        },
        {
            "id": 102,
            "title": "第二章 斗气大陆",
            "chapterOrder": 2,
            "wordCount": 2800,
            "isFree": 1,
            "price": 0.00,
            "status": 2,
            "publishTime": "2025-01-02T08:00:00"
        }
    ]
}
```

---

### 4.2 章节内容

**GET** `/api/novels/{novelId}/chapters/{id}`

**权限**：需登录（付费章节）

**路径参数**：
- `novelId`：小说ID
- `id`：章节ID

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "id": 101,
        "novelId": 1,
        "title": "第一章 陨落的天才",
        "content": "<p>章节正文内容，支持HTML格式...</p>",
        "chapterOrder": 1,
        "wordCount": 3200,
        "isFree": 1,
        "isPurchased": true,              // 是否已购买
        "prevChapterId": null,             // 上一章ID
        "nextChapterId": 102,              // 下一章ID
        "novelTitle": "斗破苍穹"           // 小说标题（面包屑）
    }
}
```

**业务逻辑**：
- 免费章节（isFree=1）：可直接阅读
- 付费章节：检查是否已购买，未购买返回提示
- 自动记录阅读历史

---

## 五、购买支付模块（Purchase）

### 5.1 购买章节

**POST** `/api/users/me/purchases`

**权限**：需登录

**请求体**：
```json
{
    "novelId": 1,               // 必填，小说ID
    "chapterId": 105            // 必填，章节ID
}
```

**响应** `201`：
```json
{
    "code": 201,
    "message": "资源创建成功"
}
```

**业务逻辑**：
1. 检查章节是否存在且已发布
2. 检查是否为免费章节（免费无需购买）
3. 检查是否已购买（防重复）
4. 检查余额是否充足
5. 扣减余额（事务操作）
6. 创建购买记录
7. 返回成功

**可能错误**：
- `400`：章节不存在 / 已是免费章节 / 已购买过
- `402`：余额不足（自定义或用400+message）

---

### 5.2 已购小说列表

**GET** `/api/users/me/purchases`

**权限**：需登录

**响应** `200`：
```json
{
    "code": 200,
    "data": [
        {
            "id": 1,
            "title": "斗破苍穹",
            "cover": "/upload/covers/1.jpg",
            "category": "玄幻",
            "authorName": "天蚕土豆"
        }
    ]
}
```

---

### 5.3 购买历史

**GET** `/api/users/me/purchases/history`

**权限**：需登录

**查询参数**：
- page：页码，默认1
- size：每页条数，默认10

**响应** `200`：分页格式的购买记录列表

---

### 5.4 已购章节ID集合

**GET** `/api/users/me/purchases/chapters/{novelId}`

**权限**：需登录

**路径参数**：
- `novelId`：小说ID

**响应** `200`：
```json
{
    "code": 200,
    "data": [101, 102, 103, 104, 105]
}
```

**用途**：前端用于标记哪些章节已购买（显示解锁图标）

---

## 六、评论互动模块（Comment）

### 6.1 发表评论

**POST** `/api/novels/{novelId}/comments`

**权限**：需登录

**路径参数**：
- `novelId`：小说ID

**请求体**：
```json
{
    "content": "这本小说太好看了！强烈推荐！",   // 必填，最多1000字
    "parentId": null                              // 可选，回复评论时传入父评论ID
}
```

**响应** `201`：
```json
{
    "code": 201,
    "message": "资源创建成功"
}
```

**校验规则**：
- content：非空，最长1000字符
- XSS自动过滤

---

### 6.2 评论列表

**GET** `/api/novels/{novelId}/comments`

**权限**：公开

**查询参数**：

| 参数 | 类型 | 默认值 | 说明 |
|------|------|-------|------|
| page | Integer | 1 | 页码 |
| size | Integer | 20 | 每页条数 |
| sort | String | desc | 排序：desc(最新) asc(最早) |

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "records": [
            {
                "id": 1001,
                "userId": 5,
                "userName": "书虫小明",
                "userAvatar": "/upload/avatars/avatar_5.jpg",
                "content": "好看！",
                "likeCount": 28,
                "isLiked": false,            // 当前用户是否点赞
                "parentId": null,
                "replies": [                 // 子回复（前3条）
                    {
                        "id": 1002,
                        "userId": 8,
                        "userName": "读者A",
                        "content": "同意！",
                        "likeCount": 5,
                        "createTime": "2026-04-07T15:30:00"
                    }
                ],
                "replyCount": 10,             // 总回复数
                "createTime": "2026-04-07T14:20:00"
            }
        ],
        "total": 56,
        "page": 1,
        "size": 20
    }
}
```

---

### 6.3 点赞评论

**POST** `/api/novels/{novelId}/comments/{commentId}/like`

**权限**：需登录

**响应** `200`：点赞成功

**幂等性**：重复调用取消点赞

---

### 6.4 取消点赞

**DELETE** `/api/novels/{novelId}/comments/{commentId}/like`

**权限**：需登录

**响应** `200`：取消成功

---

### 6.5 删除评论

**DELETE** `/api/novels/{novelId}/comments/{commentId}`

**权限**：需登录（仅本人或管理员）

**响应** `204`：无内容

---

## 七、收藏书架模块（Favorite）

### 7.1 收藏小说

**POST** `/api/users/me/favorites/{novelId}`

**权限**：需登录

**路径参数**：
- `novelId`：小说ID

**响应** `201`：收藏成功

**幂等性**：重复收藏返回成功（不报错）

---

### 7.2 取消收藏

**DELETE** `/api/users/me/favorites/{novelId}`

**权限**：需登录

**响应** `204`：取消成功

---

### 7.3 查询收藏状态

**GET** `/api/users/me/favorites/{novelId}/status`

**权限**：需登录

**响应** `200`：
```json
{
    "code": 200,
    "data": true    // true=已收藏, false=未收藏
}
```

---

### 7.4 我的书架

**GET** `/api/users/me/favorites`

**权限**：需登录

**查询参数**：
- page、size：分页参数

**响应** `200`：分页格式的小说列表

---

## 八、月票模块（MonthlyTicket）

### 8.1 投月票

**POST** `/api/monthly-tickets/vote`

**权限**：需登录

**请求体**：
```json
{
    "novelId": 1,               // 必填，目标小说ID
    "ticketCount": 1            // 必填，投票数量（1-剩余月票数）
}
```

**响应** `200`：投票成功

**业务规则**：
- 检查本月剩余月票数量
- 检查该小说本月已投数量限制
- 扣减月票额度
- 增加小说月票计数

---

### 8.2 小说月票信息

**GET** `/api/monthly-tickets/novels/{novelId}`

**权限**：公开

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "novelId": 1,
        "novelTitle": "斗破苍穹",
        "monthlyTicketCount": 8888,      // 本月获得总票数
        "myTicketCount": 3,              // 我本月投的票数
        "rank": 5                        // 本月排名
    }
}
```

---

### 8.3 剩余月票

**GET** `/api/monthly-tickets/remaining`

**权限**：需登录

**响应** `200`：
```json
{
    "code": 200,
    "data": 5     // 剩余月票数量
}
```

---

### 8.4 我的月票详情

**GET** `/api/monthly-tickets/my`

**权限**：需登录

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "currentMonth": "2026-04",
        "totalTickets": 10,              // 本月总额度
        "usedTickets": 5,               // 已使用
        "remainingTickets": 5,          // 剩余
        "grantedTickets": 0,            // 管理员发放
        "voteHistory": [                // 本月投票记录
            {
                "novelId": 1,
                "novelTitle": "斗破苍穹",
                "ticketCount": 3,
                "voteTime": "2026-04-05T10:00:00"
            }
        ]
    }
}
```

---

### 8.5 月票排行榜

**GET** `/api/monthly-tickets/rank`

**权限**：公开

**查询参数**：
- yearMonth：月份（YYYY-MM），默认当前月
- limit：返回数量，默认10

**响应** `200`：
```json
{
    "code": 200,
    "data": [
        {
            "rank": 1,
            "novelId": 1,
            "novelTitle": "斗破苍穹",
            "authorName": "天蚕土豆",
            "ticketCount": 15000,
            "cover": "/upload/covers/1.jpg"
        }
    ]
}
```

---

## 九、评分模块（Rating）

### 9.1 为小说评分

**POST** `/api/novels/{novelId}/rating`

**权限**：需登录

**请求体**：
```json
{
    "score": 5     // 必填，1-5整数
}
```

**响应** `200`：评分成功

**校验**：
- score：必填，Min=1, Max=5
- 幂等：重复评分会更新原评分

---

### 9.2 查询我的评分

**GET** `/api/novels/{novelId}/rating`

**权限**：需登录（未登录返回0）

**响应** `200`：
```json
{
    "code": 200,
    "data": 5     // 评分值，未评分为0
}
```

---

## 十、钱包充值模块（Wallet）

### 10.1 充值下单

**POST** `/api/users/me/wallet/recharge`

**权限**：需登录

**请求体**：
```json
{
    "packageId": 1,           // 必填，套餐ID
    "paymentMethod": "BALANCE" // 可选，支付方式
}
```

**响应** `201`：
```json
{
    "code": 201,
    "data": 100.00    // 充值金额（含赠送）
}
```

---

### 10.2 查询余额

**GET** `/api/users/me/wallet/balance`

**权限**：需登录

**响应** `200`：
```json
{
    "code": 200,
    "data": 256.80    // 总余额
}
```

---

### 10.3 余额明细

**GET** `/api/users/me/wallet/balance/detail`

**权限**：需登录

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "balance": 256.80,           // 总余额
        "rechargeBalance": 200.00,   // 充值余额
        "giftBalance": 56.80         // 赠送余额
    }
}
```

---

### 10.4 充值记录

**GET** `/api/users/me/wallet/recharges`

**权限**：需登录

**查询参数**：page, size

**响应** `200`：分页格式的充值记录

---

## 十一、消息通知模块（Notification）

### 11.1 通知列表

**GET** `/api/users/me/notifications`

**权限**：需登录

**查询参数**：
- page, size：分页
- type：类型筛选（SYSTEM/ORDER/COMMENT/AUTHOR...）

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "records": [...],
        "total": 50,
        "unreadCount": 5
    }
}
```

---

### 11.2 未读数量

**GET** `/api/users/me/notifications/unread-count`

**权限**：需登录

**响应** `200`：
```json
{
    "code": 200,
    "data": 5
}
```

---

### 11.3 标记已读

**PATCH** `/api/users/me/notifications/{id}/read`

**权限**：需登录

**响应** `204`

---

### 11.4 全部标记已读

**PATCH** `/api/users/me/notifications/read-all`

**权限**：需登录

**响应** `204`

---

## 十二、作者中心模块（Author）

### 12.1 申请成为作者

**POST** `/api/authors/apply`

**权限**：需登录

**请求体**：
```json
{
    "penName": "墨染青山",     // 必填，笔名
    "reason": "我有丰富的写作经验..."  // 可选，申请理由
}
```

**响应** `201`：申请提交成功

---

### 12.2 查询申请状态

**GET** `/api/authors/apply/status`

**权限**：需登录

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "status": 0,              // 0-待审核 1-通过 2-拒绝
        "penName": "墨染青山",
        "reason": "...",
        "rejectReason": null,     // 拒绝原因
        "handleTime": null,
        "createTime": "2026-04-01T10:00:00"
    }
}
```

---

### 12.3 作者信息

**GET** `/api/authors/me`

**权限**：AUTHOR角色

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "id": 10,
        "username": "author001",
        "penName": "墨染青山",
        "role": "AUTHOR",
        "avatar": "/upload/avatars/avatar_10.jpg",
        "balance": 1580.50,
        "rechargeBalance": 1200.00,
        "giftBalance": 380.50
    }
}
```

---

### 12.4 创建小说

**POST** `/api/authors/novels`

**权限**：AUTHOR角色

**请求体**：
```json
{
    "title": "我的第一部小说",     // 必填
    "category": "玄幻",            // 必填
    "intro": "这是一个关于...",    // 必填
    "price": 0.05,                // 可选，每千字价格
    "isVip": 1                    // 可选，是否VIP
}
```

**响应** `201`：
```json
{
    "code": 201,
    "data": {
        "id": 100,
        "title": "我的第一部小说",
        "status": 0,              // 草稿状态
        ...
    }
}
```

---

### 12.5 我的作品列表

**GET** `/api/authors/novels`

**权限**：AUTHOR角色

**查询参数**：
- page, size：分页
- status：状态筛选（0草稿/1待审/2上线/3下线）

**响应** `200`：分页格式

---

### 12.6 创建章节

**POST** `/api/authors/novels/{novelId}/chapters`

**权限**：AUTHOR角色 + 是该小说作者

**请求体**：
```json
{
    "title": "第一章 开始",        // 必填
    "content": "<p>正文内容...</p>", // 必填，支持HTML
    "isFree": 1                   // 可选，是否免费，默认1
}
```

**响应** `201`：
```json
{
    "code": 201,
    "data": {
        "id": 1001,
        "title": "第一章 开始",
        "chapterOrder": 1,
        "status": 1,              // 待审核
        ...
    }
}
```

---

### 12.7 申请上架

**PUT** `/api/authors/novels/{novelId}/shelve`

**权限**：AUTHOR角色

**前置条件**：
- 至少有3个已审核通过的章节
- 小说当前状态为草稿或下线

**响应** `200`：提交审核成功

---

## 十三、管理后台模块（Admin）

> ⚠️ 以下所有接口需要 **ADMIN** 角色权限

### 13.1 数据看板

#### 仪表盘统计
**GET** `/api/admin/stats`

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "totalUsers": 12580,
        "totalNovels": 356,
        "todayNewUsers": 128,
        "todayNewNovels": 12,
        "totalRevenue": 158900.00,
        "pendingReviews": {
            "novels": 8,
            "chapters": 23,
            "authorApplies": 3
        }
    }
}
```

#### 菜单未读数
**GET** `/api/admin/menu/unread-count`

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "novelAudit": 8,
        "chapterAudit": 23,
        "commentManage": 5,
        "authorApply": 3,
        "orderManage": 2,
        "feedbackManage": 10
    }
}
```

---

### 13.2 内容审核

#### 待审小说列表
**GET** `/api/admin/reviews/novels`

**查询参数**：page, size

#### 审核小说
**POST** `/api/admin/reviews/novels/{id}`

**请求体**：
```json
{
    "result": 1,              // 1-通过 0-驳回
    "reason": ""              // 驳回原因（必填当result=0）
}
```

#### 待审章节列表
**GET** `/api/admin/reviews/chapters`

**查询参数**：page, size, keyword（搜索标题）, status

#### 审核章节
**POST** `/api/admin/reviews/chapters/{id}`

**请求体**：同小说审核

#### 下线违规章节
**PATCH** `/api/admin/chapters/{id}/offline`

**请求体**：
```json
{
    "reason": "涉及敏感内容",
    "operatorId": 1
}
```

---

### 13.3 用户管理

#### 用户列表
**GET** `/api/admin/users`

**查询参数**：
- page, size
- keyword：搜索用户名/手机号
- roleFilter：按角色筛选（USER/AUTHOR/ADMIN）

#### 启禁用户
**PATCH** `/api/admin/users/{id}/status`

**参数**：status（0禁用 1启用）

#### 修改角色
**PATCH** `/api/admin/users/{id}/role`

**请求体**：
```json
{
    "role": "AUTHOR"
}
```

#### 删除用户
**DELETE** `/api/admin/users/{id}`

#### 批量删除
**DELETE** `/api/admin/users`

**请求体**：`[1, 2, 3]` （用户ID数组）

---

### 13.4 小说管理

#### 全部小说
**GET** `/api/admin/novels`

**查询参数**：page, size, keyword, status, category

#### 强制下线
**PATCH** `/api/admin/novels/{id}/offline`

#### 恢复上线
**PATCH** `/api/admin/novels/{id}/online`

#### 修改封面
**PATCH** `/api/admin/novels/{id}/cover`

**请求体**：
```json
{
    "cover": "/upload/covers/new_cover.jpg"
}
```

#### 删除小说
**DELETE** `/api/admin/novels/{id}`

#### 批量删除
**DELETE** `/api/admin/novels`

**请求体**：`[1, 2, 3]`

---

### 13.5 订单管理

#### 购买订单列表
**GET** `/api/admin/purchases`

**查询参数**：page, size, username, novelTitle

#### 高级搜索
**GET** `/api/admin/purchases/search`

**查询参数**：
- orderNo：订单号
- username：用户名
- novelTitle：小说名
- keyword：综合关键词
- minAmount/maxAmount：金额范围
- startDate/endDate：时间范围
- status：订单状态

#### 订单退款
**POST** `/api/admin/purchases/{id}/refund`

**参数**：reason（退款原因）

---

### 13.6 财务管理

#### 充值记录
**GET** `/api/admin/recharges`

**查询参数**：page, size, username, status, sortBy, sortOrder

#### 提现申请列表
**GET** `/api/admin/withdrawals`

**查询参数**：page, size

#### 审批提现
**PATCH** `/api/admin/withdrawals/{id}`

**参数**：
- approved：true/false
- reason：驳回原因（可选）

---

### 13.7 反馈管理

#### 反馈列表
**GET** `/api/admin/feedbacks`

**查询参数**：page, size

#### 处理反馈
**POST** `/api/admin/feedbacks/{id}/handle`

**请求体**：
```json
{
    "result": "已解决",
    "handlerName": "管理员A"
}
```

---

## 十四、文件上传模块（Upload）

### 14.1 上传头像

**POST** `/api/upload/avatar`

**权限**：需登录

**Content-Type**：multipart/form-data

**请求参数**：
- file：图片文件（jpg/png/jpeg，最大5MB）

**响应** `201`：
```json
{
    "code": 201,
    "data": "/upload/avatars/avatar_1_20260408120000.jpg"
}
```

---

### 14.2 上传小说封面

**POST** `/api/upload/cover`

**权限**：需登录（AUTHOR或ADMIN）

**请求参数**：file

**响应** `201`：返回封面URL

---

### 14.3 上传反馈截图

**POST** `/api/upload/feedback`

**权限**：需登录

**请求参数**：file

**响应** `201`：返回图片URL

---

## 十五、AI客服模块（AI & Customer Service）

### 15.1 AI对话

**POST** `/api/ai/chat`

**权限**：需登录

**请求体**：
```json
{
    "message": "你好，我想了解如何成为作者？",
    "sessionId": "session_uuid"   // 可选，续传会话
}
```

**响应** `200`：
```json
{
    "code": 200,
    "data": {
        "reply": "您好！成为作者的流程如下...",
        "sessionId": "session_uuid",
        "suggestions": ["如何申请作者", "作者收益说明"]
    }
}
```

---

### 15.2 AI辅助续写（作者功能）

**POST** `/api/ai/expand`

**权限**：AUTHOR角色

**请求体**：
```json
{
    "context": "前文内容...",
    "prompt": "请续写接下来的情节",
    "length": 1000    // 期望字数
}
```

---

## 十六、错误码定义

### 16.1 业务错误码（ErrorCode枚举）

| 错误码 | 名称 | HTTP状态码 | 说明 |
|--------|------|-----------|------|
| 400 | BAD_REQUEST | 400 | 参数错误 |
| 401 | UNAUTHORIZED | 401 | 未登录/Token过期 |
| 403 | FORBIDDEN | 403 | 权限不足 |
| 404 | NOT_FOUND | 404 | 资源不存在 |
| 409 | CONFLICT | 409 | 资源冲突（如重复购买） |
| 410 | GONE | 410 | 资源已删除 |
| 422 | VALIDATION_ERROR | 422 | 校验失败 |
| 500 | INTERNAL_ERROR | 500 | 服务器内部错误 |

### 16.2 常见错误示例

**参数校验失败**：
```json
{
    "code": 400,
    "message": "用户名长度需在2-20个字符之间",
    "timestamp": 1712547200000
}
```

**未登录**：
```json
{
    "code": 401,
    "message": "未登录",
    "timestamp": 1712547200000
}
```

**Token过期**：
```json
{
    "code": 401,
    "message": "Token已过期",
    "timestamp": 1712547200000
}
```

**余额不足**：
```json
{
    "code": 400,
    "message": "余额不足，当前余额：10.00，需要：15.00",
    "timestamp": 1712547200000
}
```

**权限不足**：
```json
{
    "code": 403,
    "message": "无权限访问",
    "timestamp": 1712547200000
}
```

---

## 十七、接口调用示例（cURL）

### 17.1 完整登录流程

```bash
# 1. 注册
curl -X POST http://localhost:8088/api/users/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456"}'

# 2. 登录获取Token
curl -X POST http://localhost:8088/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456"}'

# 响应中获取 token 字段

# 3. 使用Token访问受保护接口
curl -X GET http://localhost:8088/api/users/me \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

### 17.2 购买章节完整流程

```bash
# 1. 查看小说目录
curl -X GET "http://localhost:8088/api/novels/1/chapters"

# 2. 购买第5章
curl -X POST http://localhost:8088/api/users/me/purchases \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{"novelId":1,"chapterId":105}'

# 3. 阅读已购章节
curl -X GET "http://localhost:8088/api/novels/1/chapters/105" \
  -H "Authorization: Bearer {token}"
```

### 17.3 管理员审核流程

```bash
# 1. 管理员登录
curl -X POST http://localhost:8088/api/admin/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 2. 查看待审小说
curl -X GET "http://localhost:8088/api/admin/reviews/novels?page=1&size=20" \
  -H "Authorization: Bearer {admin_token}"

# 3. 通过审核
curl -X POST "http://localhost:8088/api/admin/reviews/novels/100" \
  -H "Authorization: Bearer {admin_token}" \
  -H "Content-Type: application/json" \
  -d '{"result":1,"reason":""}'
```

---

## 十八、限流策略

### 18.1 限流配置

| 请求类型 | 限制 | 时间窗口 |
|---------|------|---------|
| 普通请求 | 120次/分钟 | 1分钟滑动窗口 |
| 登录/注册 | 5次/分钟 | 防暴力破解 |
| 敏感操作（钱包/订单） | 30次/分钟 | 防刷单 |

### 18.2 限流响应

触发限流时返回 `HTTP 429`：
```json
{
    "code": 429,
    "message": "请求过于频繁，请稍后再试",
    "timestamp": 1712547200000
}
```

---

## 十九、WebSocket接口（实时通信）

### 19.1 连接地址
```
ws://localhost:8088/ws?token={jwt_token}
```

### 19.2 消息格式
```json
{
    "type": "NOTIFICATION",       // 消息类型
    "action": "NEW",              // 动作
    "data": { ... }               // 消息内容
}
```

### 19.3 支持的消息类型
| type | 说明 | 触发场景 |
|------|------|---------|
| NOTIFICATION | 新通知 | 系统推送、评论回复等 |
| COMMENT | 新评论 | 有人评论了我关注的小说 |
| ORDER | 订单变更 | 支付成功、退款等 |
| READER_COUNT | 在线人数 | 实时统计（可选） |

---

## 二十、版本变更记录

| 版本 | 日期 | 变更内容 |
|------|------|---------|
| v1.0.0 | 2026-04-08 | 初始版本，覆盖全部160+接口 |

---

> **文档维护人**：后端架构师  
> **最后更新**：2026-04-08  
> **关联文档**：《需求功能清单》、《数据库设计说明书》

# 小说系统 RESTful API 接口文档

## 一、接口规范

### 1.1 基本规范
- **Base URL**: `/api`
- **认证方式**: JWT Bearer Token
- **Content-Type**: `application/json`（除文件上传外）

### 1.2 HTTP 方法对应 CRUD 操作
| 方法 | 用途 | 幂等性 |
|------|------|--------|
| GET | 查询资源 | 幂等 |
| POST | 创建资源 | 非幂等 |
| PUT | 完整更新资源 | 幂等 |
| PATCH | 部分更新资源 | 幂等 |
| DELETE | 删除资源 | 幂等 |

### 1.3 资源命名规范
- 使用名词复数形式: `/users`, `/novels`, `/chapters`
- 嵌套资源: `/novels/{novelId}/chapters`
- 特殊操作使用子资源: `/users/me/favorites`

---

## 二、统一响应格式

### 2.1 成功响应
```json
{
  "code": 200,
  "message": "操作成功",
  "data": { },
  "timestamp": 1678901234567
}
```

### 2.2 创建资源成功 (201)
```json
{
  "code": 201,
  "message": "资源创建成功",
  "data": { },
  "timestamp": 1678901234567
}
```

### 2.3 无返回内容 (204)
```json
{
  "code": 204,
  "message": "操作成功",
  "timestamp": 1678901234567
}
```

---

## 三、错误码体系

### 3.1 通用错误码
| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 201 | 资源创建成功 |
| 204 | 操作成功，无返回内容 |
| 400 | 请求参数错误 |
| 401 | 未登录或登录已过期 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 422 | 数据验证失败 |
| 500 | 服务器内部错误 |

### 3.2 业务错误码
| 错误码 | 说明 |
|--------|------|
| 1001 | 用户名或密码错误 |
| 1002 | 用户已被禁用 |
| 1003 | Token已过期 |
| 1004 | Token无效 |
| 1005 | 用户不存在 |
| 1006 | 用户名已存在 |
| 2001 | 小说不存在 |
| 2002 | 小说已下架 |
| 2003 | 小说待审核 |
| 3001 | 章节不存在 |
| 3002 | 章节已下架 |
| 3003 | 章节待审核 |
| 4001 | 余额不足 |
| 4002 | 购买失败 |
| 4003 | 充值失败 |
| 4004 | 提现申请已提交 |
| 4005 | 可提现余额不足 |
| 5001 | 作者资格未审核通过 |
| 5002 | 作者申请待审核 |
| 5003 | 作者申请被拒绝 |
| 5004 | 该小说不属于当前作者 |
| 6001 | 已收藏该小说 |
| 6002 | 未收藏该小说 |
| 7001 | 评论不存在 |
| 7002 | 无权删除该评论 |
| 8001 | AI服务暂时不可用 |
| 8002 | AI扩写失败 |
| 9001 | 文件上传失败 |
| 9002 | 文件类型不允许 |
| 9003 | 文件大小超出限制 |

---

## 四、认证接口

### 4.1 用户注册
```
POST /api/users/register
```
**请求体**:
```json
{
  "username": "string",
  "password": "string",
  "email": "string (可选)"
}
```
**响应** (201):
```json
{
  "code": 201,
  "message": "资源创建成功",
  "data": {
    "token": "jwt_token_string",
    "user": {
      "id": 1,
      "username": "testuser",
      "role": "USER"
    }
  }
}
```

### 4.2 用户登录
```
POST /api/users/login
```
**请求体**:
```json
{
  "username": "string",
  "password": "string"
}
```
**响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "jwt_token_string",
    "user": {
      "id": 1,
      "username": "testuser",
      "role": "USER"
    }
  }
}
```

### 4.3 获取当前用户
```
GET /api/users/me
```
**请求头**: `Authorization: Bearer {token}`
**响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "role": "USER",
    "balance": 100.00
  }
}
```

### 4.4 修改密码
```
PUT /api/users/password
```
**请求头**: `Authorization: Bearer {token}`
**请求体**:
```json
{
  "oldPassword": "string",
  "newPassword": "string"
}
```
**响应** (204): 无返回内容

---

## 五、小说相关接口

### 5.1 获取小说列表
```
GET /api/novels
```
**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页数量，默认20 |
| category | string | 否 | 分类筛选 |

**响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "小说标题",
        "authorName": "作者名",
        "intro": "小说简介",
        "coverUrl": "封面URL",
        "category": "玄幻",
        "price": 10,
        "readCount": 1000,
        "status": 1
      }
    ],
    "total": 100,
    "page": 1,
    "size": 20
  }
}
```

### 5.2 获取小说详情
```
GET /api/novels/{id}
```
**响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "title": "小说标题",
    "authorName": "作者名",
    "authorId": 1,
    "intro": "小说简介",
    "coverUrl": "封面URL",
    "category": "玄幻",
    "price": 10,
    "readCount": 1000,
    "wordCount": 500000,
    "status": 1,
    "rating": 4.5,
    "chapterCount": 100,
    "isPurchased": false,
    "isFavorite": false
  }
}
```

### 5.3 获取热门小说
```
GET /api/novels/hot
```
**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| limit | int | 否 | 返回数量，默认10 |

### 5.4 获取最新小说
```
GET /api/novels/new
```
**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| limit | int | 否 | 返回数量，默认10 |

### 5.5 获取最近更新
```
GET /api/novels/recent
```
**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| limit | int | 否 | 返回数量，默认10 |

### 5.6 获取小说章节列表
```
GET /api/novels/{novelId}/chapters
```
**响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "title": "第一章",
      "chapterOrder": 1,
      "wordCount": 3000,
      "price": 5,
      "status": 1,
      "createTime": "2024-01-01T00:00:00Z"
    }
  ]
}
```

### 5.7 获取章节内容
```
GET /api/novels/{novelId}/chapters/{id}
```
**响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "title": "第一章 觉醒",
    "content": "章节内容...",
    "wordCount": 3000,
    "price": 5,
    "isPurchased": true,
    "novelId": 1,
    "novelTitle": "小说标题",
    "prevChapterId": null,
    "nextChapterId": 2
  }
}
```

---

## 六、评论接口

### 6.1 获取小说评论
```
GET /api/novels/{novelId}/comments
```
**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页数量，默认10 |

### 6.2 添加评论
```
POST /api/novels/{novelId}/comments
```
**请求头**: `Authorization: Bearer {token}`
**请求体**:
```json
{
  "content": "评论内容"
}
```

### 6.3 删除评论
```
DELETE /api/novels/{novelId}/comments/{id}
```
**请求头**: `Authorization: Bearer {token}`

### 6.4 点赞评论
```
POST /api/novels/{novelId}/comments/{id}/like
```

---

## 七、评分接口

### 7.1 获取用户评分
```
GET /api/novels/{novelId}/rating
```
**响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": 5
}
```

### 7.2 评分
```
POST /api/novels/{novelId}/rating?score=5
```
**请求头**: `Authorization: Bearer {token}`

---

## 八、收藏接口

### 8.1 添加收藏
```
POST /api/users/me/favorites/{novelId}
```
**请求头**: `Authorization: Bearer {token}`

### 8.2 取消收藏
```
DELETE /api/users/me/favorites/{novelId}
```
**请求头**: `Authorization: Bearer {token}`

### 8.3 检查收藏状态
```
GET /api/users/me/favorites/{novelId}/status
```

### 8.4 获取收藏列表
```
GET /api/users/me/favorites
```
**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页数量，默认20 |

---

## 九、阅读历史接口

### 9.1 保存阅读进度
```
POST /api/users/me/history
```
**请求头**: `Authorization: Bearer {token}`
**请求体**:
```json
{
  "novelId": 1,
  "chapterId": 1,
  "chapterOrder": 1,
  "progress": 50
}
```

### 9.2 获取阅读历史
```
GET /api/users/me/history
```

### 9.3 获取特定小说阅读进度
```
GET /api/users/me/history/{novelId}
```

---

## 十、购买接口

### 10.1 购买小说
```
POST /api/users/me/purchases
```
**请求头**: `Authorization: Bearer {token}`
**请求体**:
```json
{
  "novelId": 1
}
```

### 10.2 获取已购小说列表
```
GET /api/users/me/purchases
```

### 10.3 获取购买历史
```
GET /api/users/me/purchases/history
```

---

## 十一、钱包接口

### 11.1 充值
```
POST /api/users/me/wallet/recharge
```
**请求头**: `Authorization: Bearer {token}`
**请求体**:
```json
{
  "amount": 100
}
```

### 11.2 获取余额
```
GET /api/users/me/wallet/balance
```

### 11.3 获取充值记录
```
GET /api/users/me/wallet/recharges
```

---

## 十二、作者接口

### 12.1 申请成为作者
```
POST /api/authors/apply
```
**请求头**: `Authorization: Bearer {token}`
**请求体**:
```json
{
  "reason": "申请理由"
}
```

### 12.2 获取申请状态
```
GET /api/authors/apply/status
```

### 12.3 创建小说
```
POST /api/authors/novels
```
**请求体**:
```json
{
  "title": "小说标题",
  "intro": "小说简介",
  "category": "玄幻",
  "price": 10
}
```

### 12.4 获取我的小说列表
```
GET /api/authors/novels
```

### 12.5 获取小说详情
```
GET /api/authors/novels/{id}
```

### 12.6 更新小说
```
PUT /api/authors/novels/{id}
```

### 12.7 删除小说
```
DELETE /api/authors/novels/{id}
```

### 12.8 创建章节
```
POST /api/authors/novels/{novelId}/chapters
```
**请求体**:
```json
{
  "title": "章节标题",
  "content": "章节内容"
}
```

### 12.9 获取我的章节列表
```
GET /api/authors/novels/{novelId}/chapters
```

### 12.10 获取章节详情
```
GET /api/authors/chapters/{id}
```

### 12.11 更新章节
```
PUT /api/authors/chapters/{id}
```

### 12.12 删除章节
```
DELETE /api/authors/chapters/{id}
```

### 12.13 调整章节顺序
```
PUT /api/authors/novels/{novelId}/chapters/order
```
**请求体**:
```json
[1, 3, 2, 4]
```

### 12.14 获取作者统计
```
GET /api/authors/stats
```

---

## 十三、收益接口

### 13.1 获取收益统计
```
GET /api/authors/me/income/stats
```

### 13.2 获取收益记录
```
GET /api/authors/me/income/records
```

### 13.3 申请提现
```
POST /api/authors/me/income/withdrawals
```
**请求体**:
```json
{
  "amount": 100,
  "bankName": "银行名称",
  "bankAccount": "银行账号",
  "realName": "真实姓名"
}
```

### 13.4 获取提现申请列表
```
GET /api/authors/me/income/withdrawals
```

### 13.5 获取提现历史
```
GET /api/authors/me/income/withdrawals/history
```

---

## 十四、通知接口

### 14.1 获取通知列表
```
GET /api/users/me/notifications
```

### 14.2 获取未读数量
```
GET /api/users/me/notifications/unread-count
```

### 14.3 标记单条已读
```
PATCH /api/users/me/notifications/{id}/read
```

### 14.4 标记全部已读
```
PATCH /api/users/me/notifications/read-all
```

### 14.5 删除通知
```
DELETE /api/users/me/notifications/{id}
```

### 14.6 获取通知详情
```
GET /api/users/me/notifications/{id}
```

---

## 十五、搜索接口

### 15.1 搜索小说
```
GET /api/search
```
**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| keyword | string | 是 | 搜索关键词 |
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页数量，默认20 |

---

## 十六、分类接口

### 16.1 获取全部分类
```
GET /api/categories
```
**响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": ["玄幻", "都市", "穿越", "科幻", "仙侠", "历史", "言情", "悬疑"]
}
```

---

## 十七、上传接口

### 17.1 上传小说封面
```
POST /api/upload/cover
```
**请求头**: `Authorization: Bearer {token}`
**表单字段**: `file` (图片文件)

### 17.2 上传用户头像
```
POST /api/upload/avatar
```
**请求头**: `Authorization: Bearer {token}`
**表单字段**: `file` (图片文件)

---

## 十八、AI接口

### 18.1 智能扩写
```
POST /api/ai/expand
```
**请求头**: `Authorization: Bearer {token}`
**请求体**:
```json
{
  "originalText": "原始文本",
  "maxLength": 500,
  "style": "小说"
}
```

---

## 十九、管理员接口

### 19.1 管理员登录
```
POST /api/admin/login
```
**请求体**:
```json
{
  "username": "admin",
  "password": "11111"
}
```

### 19.2 获取仪表盘统计
```
GET /api/admin/stats
```

### 19.3 获取待审核小说列表
```
GET /api/admin/reviews/novels
```

### 19.4 审核小说
```
POST /api/admin/reviews/novels/{id}
```
**请求体**:
```json
{
  "approved": true,
  "reason": "审核备注"
}
```

### 19.5 获取待审核章节列表
```
GET /api/admin/reviews/chapters
```

### 19.6 审核章节
```
POST /api/admin/reviews/chapters/{id}
```

### 19.7 获取用户列表
```
GET /api/admin/users
```

### 19.8 更新用户状态
```
PATCH /api/admin/users/{id}/status?status=0
```

### 19.9 更新用户角色
```
PATCH /api/admin/users/{id}/role
```
**请求体**:
```json
{
  "role": "AUTHOR"
}
```

### 19.10 获取全部小说列表
```
GET /api/admin/novels
```

### 19.11 下架小说
```
PATCH /api/admin/novels/{id}/offline
```

### 19.12 删除小说
```
DELETE /api/admin/novels/{id}
```

### 19.13 审批作者申请
```
POST /api/admin/author-applies/{userId}/approve
```

### 19.14 获取作者申请列表
```
GET /api/admin/author-applies
```

### 19.15 审核作者申请
```
POST /api/admin/author-applies/{id}/review?approved=true&rejectReason=
```

### 19.16 获取充值记录
```
GET /api/admin/recharges
```

### 19.17 获取购买记录
```
GET /api/admin/purchases
```

### 19.18 获取提现申请列表
```
GET /api/admin/withdrawals
```

### 19.19 审批提现
```
PATCH /api/admin/withdrawals/{id}?approved=true&reason=
```

---

## 二十、错误响应示例

### 400 Bad Request
```json
{
  "code": 400,
  "message": "请求参数错误",
  "timestamp": 1678901234567
}
```

### 401 Unauthorized
```json
{
  "code": 401,
  "message": "未登录或登录已过期",
  "timestamp": 1678901234567
}
```

### 403 Forbidden
```json
{
  "code": 403,
  "message": "无权限访问",
  "timestamp": 1678901234567
}
```

### 404 Not Found
```json
{
  "code": 404,
  "message": "资源不存在",
  "timestamp": 1678901234567
}
```

### 422 Validation Error
```json
{
  "code": 422,
  "message": "用户名不能为空",
  "timestamp": 1678901234567
}
```

### 500 Internal Error
```json
{
  "code": 500,
  "message": "服务器内部错误",
  "timestamp": 1678901234567
}
```

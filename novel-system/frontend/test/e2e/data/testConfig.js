export default {
  testUsers: {
    admin: {
      username: 'admin',
      password: 'admin123',
      role: 'ADMIN',
      description: '超级管理员'
    },
    author: {
      username: 'author_test',
      password: '123456',
      role: 'AUTHOR',
      description: '测试作者'
    },
    user: {
      username: 'testuser',
      password: '123456',
      role: 'USER',
      description: '测试用户'
    }
  },
  testSettings: {
    timeout: 30000,
    retries: 0,
    screenshotOnFailure: true,
    videoOnFailure: true,
    traceOnFailure: true
  },
  apiEndpoints: {
    guest: [
      { method: 'GET', path: '/api/novels', name: '小说列表' },
      { method: 'GET', path: '/api/categories', name: '分类列表' },
      { method: 'GET', path: '/api/novels/:id', name: '小说详情' },
      { method: 'GET', path: '/api/novels/:id/chapters', name: '章节列表' },
      { method: 'GET', path: '/api/recommendations/hot', name: '热门推荐' },
      { method: 'GET', path: '/api/news', name: '新闻列表' }
    ],
    user: [
      { method: 'POST', path: '/api/auth/login', name: '用户登录' },
      { method: 'POST', path: '/api/auth/register', name: '用户注册' },
      { method: 'GET', path: '/api/user/info', name: '用户信息' },
      { method: 'PUT', path: '/api/user/update', name: '更新用户信息' },
      { method: 'POST', path: '/api/recharge', name: '充值' },
      { method: 'GET', path: '/api/vip/packages', name: 'VIP套餐' },
      { method: 'POST', path: '/api/vip/purchase', name: '购买VIP' },
      { method: 'GET', path: '/api/orders', name: '订单列表' },
      { method: 'POST', path: '/api/novels/:id/purchase', name: '购买小说' },
      { method: 'GET', path: '/api/favorites', name: '收藏列表' },
      { method: 'POST', path: '/api/favorites', name: '添加收藏' },
      { method: 'DELETE', path: '/api/favorites/:id', name: '取消收藏' },
      { method: 'GET', path: '/api/reading-history', name: '阅读历史' },
      { method: 'POST', path: '/api/feedback', name: '提交反馈' },
      { method: 'GET', path: '/api/notifications', name: '通知列表' }
    ],
    author: [
      { method: 'POST', path: '/api/author/apply', name: '作者申请' },
      { method: 'GET', path: '/api/author/status', name: '作者状态' },
      { method: 'GET', path: '/api/author/novels', name: '我的作品' },
      { method: 'POST', path: '/api/author/novels', name: '创建小说' },
      { method: 'PUT', path: '/api/author/novels/:id', name: '编辑小说' },
      { method: 'DELETE', path: '/api/author/novels/:id', name: '删除小说' },
      { method: 'GET', path: '/api/author/novels/:id/chapters', name: '章节列表' },
      { method: 'POST', path: '/api/author/novels/:id/chapters', name: '创建章节' },
      { method: 'PUT', path: '/api/author/chapters/:id', name: '编辑章节' },
      { method: 'GET', path: '/api/author/earnings', name: '收益统计' },
      { method: 'POST', path: '/api/author/withdraw', name: '申请提现' },
      { method: 'GET', path: '/api/ai/assistant', name: 'AI创作助手' }
    ],
    admin: [
      { method: 'POST', path: '/api/auth/login', name: '管理员登录' },
      { method: 'GET', path: '/api/admin/users', name: '用户列表' },
      { method: 'PUT', path: '/api/admin/users/:id/status', name: '禁用/启用用户' },
      { method: 'PUT', path: '/api/admin/users/:id/role', name: '分配角色' },
      { method: 'GET', path: '/api/admin/novels/pending', name: '待审核小说' },
      { method: 'PUT', path: '/api/admin/novels/:id/review', name: '审核小说' },
      { method: 'GET', path: '/api/admin/feedbacks', name: '反馈列表' },
      { method: 'PUT', path: '/api/admin/feedbacks/:id/reply', name: '回复反馈' },
      { method: 'GET', path: '/api/admin/news', name: '新闻列表' },
      { method: 'POST', path: '/api/admin/news', name: '发布新闻' },
      { method: 'PUT', path: '/api/admin/news/:id', name: '编辑新闻' },
      { method: 'DELETE', path: '/api/admin/news/:id', name: '删除新闻' },
      { method: 'GET', path: '/api/admin/orders', name: '订单列表' },
      { method: 'GET', path: '/api/admin/finance', name: '财务统计' },
      { method: 'GET', path: '/api/admin/ai-config', name: 'AI客服配置' }
    ]
  }
}
-- AI客服会话表
CREATE TABLE IF NOT EXISTS ai_conversation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    session_id VARCHAR(64) NOT NULL COMMENT '会话唯一标识',
    status TINYINT DEFAULT 0 COMMENT '会话状态: 0-进行中, 1-已关闭, 2-已转人工',
    intent_type VARCHAR(32) DEFAULT 'OTHER' COMMENT '意图类型: CONSULT-咨询, COMPLAINT-投诉, SUGGESTION-建议, TRANSFER-转接, OTHER-其他',
    source VARCHAR(16) DEFAULT 'USER' COMMENT '来源: USER-用户, AI-AI客服, AGENT-人工客服',
    agent_id BIGINT COMMENT '分配的客服ID',
    start_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '会话开始时间',
    end_time DATETIME COMMENT '会话结束时间',
    rating TINYINT COMMENT '用户评分 1-5',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_session_id (session_id),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI客服会话表';

-- AI客服消息表
CREATE TABLE IF NOT EXISTS ai_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    conversation_id BIGINT NOT NULL COMMENT '会话ID',
    sender_type VARCHAR(16) NOT NULL COMMENT '发送者类型: USER-用户, AI-AI客服, AGENT-人工客服, SYSTEM-系统',
    content TEXT NOT NULL COMMENT '消息内容(加密存储)',
    encrypted TINYINT DEFAULT 1 COMMENT '是否加密: 0-否, 1-是',
    message_type VARCHAR(32) DEFAULT 'TEXT' COMMENT '消息类型: TEXT-文本, IMAGE-图片, TRANSFER-转接提示, QUICK_REPLY-快捷回复, VOICE-语音',
    metadata JSON COMMENT '附加信息: {transferReason, quickReplyId, etc}',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_conversation_id (conversation_id),
    INDEX idx_created_time (created_time),
    FOREIGN KEY (conversation_id) REFERENCES ai_conversation(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI客服消息表';

-- AI知识库分类表
CREATE TABLE IF NOT EXISTS ai_knowledge_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI知识库分类表';

-- AI知识库表
CREATE TABLE IF NOT EXISTS ai_knowledge (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT COMMENT '分类ID',
    question VARCHAR(500) NOT NULL COMMENT '标准问题',
    question_keywords VARCHAR(500) COMMENT '问题关键词(逗号分隔)',
    answer TEXT NOT NULL COMMENT '标准答案',
    similar_questions VARCHAR(1000) COMMENT '相似问题(JSON数组)',
    priority INT DEFAULT 0 COMMENT '优先级',
    hit_count INT DEFAULT 0 COMMENT '命中次数',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category_id (category_id),
    INDEX idx_status (status),
    INDEX idx_priority (priority),
    FULLTEXT idx_question (question, question_keywords)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI知识库表';

-- AI快捷回复表
CREATE TABLE IF NOT EXISTS ai_quick_reply (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    keyword VARCHAR(100) NOT NULL COMMENT '关键词',
    content VARCHAR(500) NOT NULL COMMENT '回复内容',
    category VARCHAR(50) DEFAULT 'COMMON' COMMENT '分类: COMMON-通用, ACCOUNT-账号, PAYMENT-支付, NOVEL-小说',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_keyword (keyword),
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI快捷回复表';

-- AI人工客服表
CREATE TABLE IF NOT EXISTS ai_agent (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID(关联user表)',
    agent_name VARCHAR(50) NOT NULL COMMENT '客服名称',
    avatar VARCHAR(255) COMMENT '客服头像',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-离线, 1-在线, 2-忙碌',
    max_conversations INT DEFAULT 10 COMMENT '最大接待会话数',
    current_conversations INT DEFAULT 0 COMMENT '当前接待数',
    total_served INT DEFAULT 0 COMMENT '总服务会话数',
    avg_rating DECIMAL(3,2) DEFAULT 5.00 COMMENT '平均评分',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI人工客服表';

-- AI客服转接记录表
CREATE TABLE IF NOT EXISTS ai_transfer_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    conversation_id BIGINT NOT NULL COMMENT '会话ID',
    from_source VARCHAR(16) NOT NULL COMMENT '转接来源: AI, AGENT',
    to_source VARCHAR(16) NOT NULL COMMENT '转接目标: AI, AGENT',
    transfer_reason VARCHAR(255) COMMENT '转接原因',
    agent_id BIGINT COMMENT '分配的人工客服ID',
    transfer_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_conversation_id (conversation_id),
    INDEX idx_agent_id (agent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI客服转接记录表';

-- 初始化知识库分类
INSERT INTO ai_knowledge_category (name, parent_id, sort_order, status) VALUES
('账号问题', 0, 1, 1),
('充值支付', 0, 2, 1),
('小说阅读', 0, 3, 1),
('作者相关', 0, 4, 1),
('活动规则', 0, 5, 1);

-- 初始化知识库数据
INSERT INTO ai_knowledge (category_id, question, question_keywords, answer, similar_questions, priority, hit_count, status) VALUES
-- 账号问题
(1, '如何注册账号', '注册,账号,开户,申请', '欢迎注册墨韵书阁！注册步骤如下：\n1. 点击首页右上角"注册"按钮\n2. 填写用户名（6-20位字母或数字）\n3. 设置密码（至少6位）\n4. 确认密码\n5. 点击"立即注册"完成\n\n注册过程中遇到问题可联系人工客服。', '["怎么注册","如何开户","新用户怎么注册","注册不了怎么办"]', 10, 0, 1),
(1, '如何修改密码', '密码,修改,更换,找回', '修改密码有两种方式：\n\n【已登录状态】\n1. 进入"个人中心"\n2. 点击"修改密码"\n3. 输入原密码和新密码\n4. 确认修改\n\n【忘记密码】\n1. 点击登录页"忘记密码"\n2. 输入注册邮箱/手机号\n3. 获取验证码\n4. 设置新密码\n\n如有问题请联系人工客服。', '["忘记密码怎么办","密码丢了","密码忘了","密码找回"]', 10, 0, 1),
(1, '账号被冻结怎么办', '冻结,封号,禁用,登录不了', '账号被冻结可能有以下原因：\n1. 连续登录失败过多\n2. 违反平台规则\n3. 异常行为检测\n\n解决方法：\n1. 点击"联系客服"提交申诉\n2. 提供账号信息和冻结原因\n3. 等待审核（1-3个工作日）\n\n如有疑问请联系人工客服。', '["账号登录不了","账号被封了","为什么账号不能用","封号了怎么处理"]', 8, 0, 1),

-- 充值支付
(2, '如何充值书币', '充值,充值书币,充值金额,付费', '充值书币步骤：\n1. 登录账号\n2. 进入"个人中心"-"我的钱包"\n3. 点击"充值"\n4. 选择充值金额（10/50/100/200元等）\n5. 选择支付方式（微信/支付宝/银行卡）\n6. 完成支付\n\n充值比例：1元=10书币\n\n如有支付问题请联系人工客服。', '["怎么充值","书币怎么充值","如何付费","充值不到账怎么办"]', 10, 0, 1),
(2, '充值未到账怎么办', '充值不到账,未到账,充值失败', '如果充值未到账，请按以下步骤处理：\n\n1. 检查支付是否成功（查看支付记录）\n2. 等待5-10分钟后刷新页面\n3. 退出重新登录\n\n仍未到账？\n1. 保留支付凭证截图\n2. 提供订单号和充值金额\n3. 联系人工客服处理\n\n一般1-24小时内处理。', '["充值没到账","支付了但没收到书币","充值卡充值不到账"]', 9, 0, 1),
(2, '如何申请退款', '退款,退钱,返还', '退款政策说明：\n\n【虚拟商品】\n虚拟商品一经购买不支持退款，包括：\n- 已购买的小说章节\n- 已使用的书币\n- 已兑换的道具\n\n【异常情况】\n如因系统原因导致的充值异常，可申请退款：\n1. 联系人工客服\n2. 提供相关凭证\n3. 审核通过后退款\n\n如有疑问请联系人工客服。', '["可以退钱吗","书币能退吗","充值能退款吗"]', 7, 0, 1),

-- 小说阅读
(3, '如何阅读付费章节', '阅读,付费章节,购买章节,看小说', '阅读付费章节方法：\n\n【书币购买】\n1. 点击想要阅读的章节\n2. 如需购买，点击"购买此章"（一般10书币/章）\n3. 确认支付后即可阅读\n\n【会员优惠】\n开通月度会员可享受折扣：\n- 月度会员：15元/月\n- 年度会员：150元/年\n\n【免费章节】\n部分小说设有免费章节，可直接阅读。', '["怎么解锁章节","付费章节怎么买","看小说要钱吗"]', 10, 0, 1),
(3, '如何搜索小说', '搜索,找书,查找小说,书名', '搜索小说方法：\n\n【首页搜索】\n1. 点击首页顶部搜索框\n2. 输入小说名称/作者名/关键词\n3. 点击搜索或按回车\n\n【分类浏览】\n1. 点击分类标签（玄幻/都市/仙侠等）\n2. 浏览该分类下的小说\n\n【排行榜】\n点击"热门榜"或"新书榜"发现好书。', '["怎么找书","如何查找小说","搜不到想看的书"]', 9, 0, 1),
(3, '如何加入书架', '书架,收藏,加入书架,收藏小说', '加入书架方法：\n\n【收藏小说】\n1. 进入小说详情页\n2. 点击"加入书架"按钮\n3. 提示"已加入书架"即成功\n\n【查看书架】\n1. 进入"个人中心"\n2. 点击"我的书架"\n3. 可查看所有收藏的小说\n\n书架数据云端同步，换设备也不会丢失。', '["怎么收藏小说","收藏的小说在哪","书架在哪"]', 8, 0, 1),

-- 作者相关
(4, '如何申请成为作者', '作者,申请作者,成为作者,创作', '申请成为作者步骤：\n\n1. 登录账号\n2. 进入"作者中心"\n3. 点击"申请成为作者"\n4. 填写作者申请资料：\n   - 笔名（2-20字符）\n   - 擅长类型\n   - 个人简介\n5. 提交申请\n6. 等待审核（1-3个工作日）\n\n审核通过后即可发布作品。', '["怎么成为作者","作者怎么申请","如何写小说赚钱"]', 9, 0, 1),
(4, '如何发布小说', '发布,上传,发布章节,写小说', '发布小说步骤：\n\n【创建作品】\n1. 进入作者中心\n2. 点击"创建作品"\n3. 填写小说信息：\n   - 书名、简介、分类\n   - 上传封面\n4. 提交审核\n\n【发布章节】\n1. 进入作品管理\n2. 点击"发布章节"\n3. 填写章节内容和标题\n4. 提交发布\n\n审核通过后即可上线。', '["怎么上传小说","章节怎么发布","如何开始创作"]', 8, 0, 1),

-- 活动规则
(5, '有哪些优惠活动', '活动,优惠,打折,福利', '平台常驻活动：\n\n【新用户福利】\n新用户注册送100书币\n\n【月度会员】\n15元/月，享受：\n- 付费章节8折\n- 专属会员标识\n- 优先阅读新书\n\n【签到有礼】\n每日签到送书币，连续签到额外奖励\n\n【节日活动】\n节假日会有专属活动，关注首页公告。', '["最近有什么活动","有什么福利","打折活动"]', 8, 0, 1),
(5, '月票是什么', '月票,投票,打赏', '月票说明：\n\n【月票获取】\n- 月度会员每月赠送3张月票\n- 签到可额外获得月票\n\n【月票用途】\n为你喜欢的小说投月票，帮助作者上榜\n\n【月票规则】\n- 每部作品每周最多投5张月票\n- 月票数据每周日凌晨重置\n\n感谢您的支持！', '["怎么给作者投票","月票怎么获得","月票有什么用"]', 7, 0, 1);

-- 初始化快捷回复
INSERT INTO ai_quick_reply (keyword, content, category, sort_order, status) VALUES
('你好', '您好！我是墨韵书阁智能客服，很高兴为您服务~有什么可以帮到您的吗？', 'COMMON', 1, 1),
('在吗', '您好！我在的~请问有什么问题需要咨询呢？', 'COMMON', 2, 1),
('人工', '好的，我为您转接人工客服，请稍候...', 'COMMON', 3, 1),
('充值', '关于充值问题：您可以在"个人中心"-"我的钱包"中进行充值，1元=10书币，充值比例很高哦~', 'PAYMENT', 1, 1),
('退款', '关于退款：虚拟商品一经购买不支持退款，但如果是系统异常导致的充值问题，可以联系人工客服处理。', 'PAYMENT', 2, 1),
('注册', '注册很简单！点击首页"注册"按钮，填写用户名和密码即可。用户名需要6-20位字母或数字组合。', 'ACCOUNT', 1, 1),
('密码', '修改密码：进入"个人中心"-"修改密码"，输入原密码和新密码即可。如忘记密码，可点击登录页"忘记密码"找回。', 'ACCOUNT', 2, 1),
('阅读', '阅读付费章节需要使用书币购买，1元=10书币。开通会员可享受8折优惠哦~', 'NOVEL', 1, 1),
('作者', '想成为作者？进入"作者中心"申请成为作者，审核通过后即可发布作品啦~', 'NOVEL', 2, 1);
package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.common.enums.ConversationStatusEnum;
import com.novel.dto.ChatMessage;
import com.novel.dto.ChatRequest;
import com.novel.entity.*;
import com.novel.mapper.*;
import com.novel.service.CustomerService;
import com.novel.utils.AesEncryptUtil;
import com.novel.utils.RedisCacheUtil;
import com.novel.vo.ChatResponse;
import com.novel.vo.ConversationVO;
import com.novel.vo.MessageVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl implements CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerServiceImpl.class);

    @Autowired
    private AiConversationMapper conversationMapper;

    @Autowired
    private AiMessageMapper messageMapper;

    @Autowired
    private AiKnowledgeMapper knowledgeMapper;

    @Autowired
    private AiKnowledgeCategoryMapper categoryMapper;

    @Autowired
    private AiQuickReplyMapper quickReplyMapper;

    @Autowired
    private AiAgentMapper agentMapper;

    @Autowired
    private AiTransferLogMapper transferLogMapper;

    @Autowired
    private RedisCacheUtil redisCacheUtil;

    @Autowired
    private AesEncryptUtil aesEncryptUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String CONTEXT_KEY_PREFIX = "ai:context:";
    private static final String SESSION_KEY_PREFIX = "ai:session:";
    private static final int CONTEXT_EXPIRE_MINUTES = 30;
    private static final int MAX_HISTORY_SIZE = 20;

    /**
     * 同义词映射表：用于关键词匹配的语义扩展
     * key为标准词，value为其同义词列表
     */
    private static final Map<String, List<String>> SYNONYM_MAP = new HashMap<>();

    static {
        // 账号安全相关同义词
        SYNONYM_MAP.put("注册", Arrays.asList("注册账号", "新用户", "创建账号", "申请账号", "开户", "注册一个"));
        SYNONYM_MAP.put("登录", Arrays.asList("登入", "登陆", "进入", "进入系统", "怎么进", "无法登录", "登录不了"));
        SYNONYM_MAP.put("密码", Arrays.asList("密码问题", "改密码", "修改密码", "重置密码", "忘记密码", "找回密码", "密码丢了", "密码错误"));
        SYNONYM_MAP.put("冻结", Arrays.asList("封号", "封禁", "限制", "锁定", "账号异常", "被冻结", "被封了"));

        // 充值支付相关同义词
        SYNONYM_MAP.put("充值", Arrays.asList("充值书币", "充钱", "充值书币", "买书币", "如何充值", "怎么充值", "充值方式"));
        SYNONYM_MAP.put("支付", Arrays.asList("付款", "付费", "购买", "买单", "支付方式", "付款方式"));
        SYNONYM_MAP.put("退款", Arrays.asList("退钱", "退费", "退回", "返还", "退款政策", "能退吗", "可以退款"));
        SYNONYM_MAP.put("书币", Arrays.asList("币", "虚拟币", "阅读币", "点币", "余额", "账户余额"));

        // 小说搜索推荐相关同义词
        SYNONYM_MAP.put("搜索", Arrays.asList("查找", "找书", "寻找", "搜书", "搜一下", "如何搜索", "怎么找", "找不到"));
        SYNONYM_MAP.put("推荐", Arrays.asList("推荐书", "好书推荐", "看什么", "有什么好看的", "热门书籍", "排行榜", "榜单"));
        SYNONYM_MAP.put("分类", Arrays.asList("类型", "类别", "题材", "种类", "什么类型", "分类浏览"));
        SYNONYM_MAP.put("作者", Arrays.asList("作家", "写手", "笔名", "作者名字", "哪个作者写的"));

        // 阅读相关同义词
        SYNONYM_MAP.put("阅读", Arrays.asList("看书", "读书", "阅读章节", "看书本", "读小说"));
        SYNONYM_MAP.put("章节", Arrays.asList("章", "回", "最新章节", "更新", "下一章", "上一章"));
        SYNONYM_MAP.put("购买", Arrays.asList("买", "订阅", "付费阅读", "花钱", "消费"));
        SYNONYM_MAP.put("书架", Arrays.asList("收藏", "收藏夹", "我的书架", "加入书架", "书单", "追更"));
        SYNONYM_MAP.put("历史", Arrays.asList("阅读记录", "看过什么", "最近阅读", "浏览历史", "阅读进度"));

        // 作者入驻相关同义词
        SYNONYM_MAP.put("作者入驻", Arrays.asList("成为作者", "申请作者", "写小说", "发布作品", "创作", "投稿", "签约"));
        SYNONYM_MAP.put("审核", Arrays.asList("审核时间", "审核通过", "审核不通过", "等待审核", "多久审核"));
        SYNONYM_MAP.put("创作规范", Arrays.asList("写作要求", "发布规则", "内容规范", "写作标准", "作品要求"));

        // 会员体系相关同义词
        SYNONYM_MAP.put("会员", Arrays.asList("VIP", "vip", "会员权益", "会员价格", "开通会员", "会员特权", "会员卡"));
        SYNONYM_MAP.put("优惠", Arrays.asList("折扣", "打折", "促销", "活动", "省钱", "便宜", "特价"));
    }

    /**
     * FAQ知识库：高频问题及其标准回答（至少25个）
     */
    private static final List<FAQEntry> FAQ_KNOWLEDGE_BASE = new ArrayList<>();

    static {
        // ===== 账号安全问题（6个）=====
        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("如何注册", "注册流程", "怎么注册账号", "注册步骤"),
                "📝 **注册账号流程**\n\n" +
                "1️⃣ 点击首页右上角「注册」按钮\n" +
                "2️⃣ 填写用户名（6-20位字母或数字组合）\n" +
                "3️⃣ 设置登录密码（至少8位，建议包含字母+数字）\n" +
                "4️⃣ 确认密码后点击「立即注册」\n" +
                "5️⃣ 注册成功后自动登录，即可开始使用\n\n" +
                "💡 **提示**：\n• 用户名一旦设置不可更改，请谨慎选择\n• 建议使用常用邮箱或手机号作为用户名便于记忆",
                "ACCOUNT_REGISTER"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("如何登录", "登录方法", "登录不了", "无法登录", "登录失败"),
                "🔐 **登录问题解决方案**\n\n" +
                "**正常登录**：输入用户名和密码即可登录\n\n" +
                "**登录失败常见原因**：\n• 密码错误 → 请检查大小写是否正确\n• 账号未激活 → 请查看邮箱/短信验证链接\n• 账号被冻结 → 联系客服解冻\n• 网络问题 → 刷新页面或更换网络\n\n" +
                "**忘记密码？** → 可通过「忘记密码」功能重置\n\n" +
                "如多次尝试仍无法登录，请联系人工客服协助处理~",
                "ACCOUNT_LOGIN"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("忘记密码", "找回密码", "密码重置", "密码丢失", "改密码", "修改密码"),
                "🔑 **密码重置指南**\n\n" +
                "**方法一：自助重置**\n1. 在登录页点击「忘记密码」\n2. 输入注册时使用的用户名\n3. 选择验证方式（邮箱/手机）\n4. 输入收到的验证码\n5. 设置新密码（8位以上）\n6. 完成重置\n\n" +
                "**方法二：联系客服**\n如无法自助重置，可联系人工客服核实身份后协助处理\n\n" +
                "⚠️ **安全提示**：\n• 新密码请勿与旧密码相同\n• 建议定期更换密码保障安全",
                "ACCOUNT_PASSWORD"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("账号冻结", "账号封禁", "账号异常", "被封号", "解冻", "解除封禁"),
                "⚠️ **账号冻结说明**\n\n" +
                "**常见冻结原因**：\n• 违反平台用户协议\n• 发布违规内容\n• 恶意刷分/刷票行为\n• 多次举报核实属实\n• 长期异常操作\n\n" +
                "**解冻流程**：\n1. 登录后查看冻结原因提示\n2. 如认为误判 → 点击「申诉」提交证明材料\n3. 等待客服审核（1-3个工作日）\n4. 审核通过后自动解冻\n\n" +
                "如需紧急处理，可输入\"转人工\"联系在线客服~",
                "ACCOUNT_FREEZE"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("账号安全", "保护账号", "防盗号", "安全设置", "账号被盗"),
                "🛡️ **账号安全防护指南**\n\n" +
                "**基础安全措施**：\n✅ 设置复杂密码（8位以上+字母数字符号混合）\n✅ 定期更换密码（建议每3个月一次）\n✅ 不在公共设备上保存密码\n✅ 不点击不明链接或扫描可疑二维码\n\n" +
                "**发现账号被盗怎么办？**\n1. 立即修改密码\n2. 检查账户余额和订单记录\n3. 联系客服冻结账号并报案\n4. 配合平台调查取证\n\n" +
                "平台承诺：绝不会以任何理由索要您的密码！",
                "ACCOUNT_SECURITY"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("注销账号", "删除账号", "销户", "注销流程"),
                "🗑️ **账号注销说明**\n\n" +
                "**注销前请注意**：\n⚠️ 注销后以下数据将永久删除且无法恢复：\n• 个人信息及阅读记录\n• 书架中的所有收藏\n• 已购买的章节和书币余额\n• 作者账号及作品数据\n\n" +
                "**注销流程**：\n1. 进入「个人中心」→「账号设置」\n2. 找到「注销账号」选项\n3. 阅读并确认注销须知\n4. 输入密码进行身份验证\n5. 确认注销（有7天冷静期可撤销）\n\n" +
                "如有疑问，请先咨询后再操作~",
                "ACCOUNT_DELETE"
        ));

        // ===== 充值支付流程（5个）=====
        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("如何充值", "充值方式", "充值步骤", "怎么充值书币", "充值书币"),
                "💰 **充值书币指南**\n\n" +
                "**充值渠道**：\n• 微信支付（推荐）\n• 支付宝\n• 银行卡快捷支付\n\n" +
                "**充值步骤**：\n1. 点击头像进入「个人中心」\n2. 选择「我的钱包」→「充值中心」\n3. 选择或输入充值金额\n4. 选择支付方式完成付款\n5. 充值成功后书币即时到账\n\n" +
                "💎 **充值比例**：1元 = 10书币\n" +
                "🎁 **会员专享**：开通会员后购书享8折优惠！",
                "RECHARGE_METHOD"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("书币比例", "兑换比例", "多少钱", "书币价格", "1元多少书币"),
                "💵 **书币价格体系**\n\n" +
                "**基础汇率**：1元人民币 = 10书币\n\n" +
                "**充值档位参考**：\n• 10元 = 100书币\n• 50元 = 500书币（赠送20书币）\n• 100元 = 1000书币（赠送60书币）\n• 200元 = 2000书币（赠送150书币）\n• 500元 = 5000书币（赠送500书币）\n\n" +
                "💡 充值金额越大，赠送越多哦！\n" +
                "👑 会员用户额外享受购书8折优惠",
                "BOOK_COIN_RATE"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("退款政策", "如何退款", "能退款吗", "退钱", "退款流程", "充值错了"),
                "💸 **退款政策说明**\n\n" +
                "**一般原则**：\n⚠️ 根据国家相关规定，虚拟商品一经购买不支持无理由退款\n\n" +
                "**可申请退款的情况**：\n✅ 系统故障导致重复扣款\n✅ 支付成功但书币未到账（超过24小时）\n✅ 被盗刷且有证据证明\n✅ 平台活动规则变更导致的差价\n\n" +
                "**退款流程**：\n1. 进入「个人中心」→「订单记录」\n2. 选择对应订单点击「申请售后」\n3. 填写退款原因并上传凭证\n4. 等待审核（3-5个工作日）\n5. 审核通过后原路退回\n\n" +
                "特殊情况请输入\"转人工\"咨询客服~",
                "REFUND_POLICY"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("支付失败", "支付不了", "扣款成功但没到账", "支付异常", "付款问题"),
                "❌ **支付问题排查**\n\n" +
                "**支付失败常见原因**：\n• 银行卡余额不足\n• 银行卡已过期或被冻结\n• 网络不稳定导致超时\n• 支付限额超出\n• 浏览器兼容性问题\n\n" +
                "**扣款成功但未到账**：\n一般情况下10分钟内到账，如超过30分钟未到账：\n1. 请不要重复支付\n2. 截图保留支付凭证\n3. 联系客服提供订单号查询\n4. 我们会在24小时内补发到账\n\n" +
                "紧急情况请直接输入\"转人工\"~",
                "PAYMENT_ISSUE"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("发票", "开发票", "电子发票", "报销凭证", "索取发票"),
                "🧾 **发票服务说明**\n\n" +
                "**开票条件**：\n• 单笔充值金额≥100元可申请电子发票\n• 仅支持开具增值税普通发票\n\n" +
                "**开票流程**：\n1. 进入「个人中心」→「我的订单」\n2. 选择需要开票的订单\n3. 点击「申请发票」\n4. 填写发票抬头和税号\n5. 提交后1-3个工作日内发送至邮箱\n\n" +
                "**注意事项**：\n• 发票抬头一旦提交不可修改\n• 电子发票与纸质发票具有同等法律效力\n• 如需纸质发票需承担邮寄费用",
                "INVOICE"
        ));

        // ===== 小说搜索推荐（4个）=====
        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("如何搜索", "搜索小说", "找书", "找不到书", "搜索功能", "搜索技巧"),
                "🔍 **小说搜索全攻略**\n\n" +
                "**基础搜索**：\n在首页顶部搜索框输入关键词即可\n\n" +
                "**支持搜索的内容**：\n• 📖 小说名称（支持模糊匹配）\n• ✍️ 作者名称\n• 🔤 关键词/标签（如：玄幻、都市）\n• 📚 主角名字\n\n" +
                "**高级筛选**：\n搜索结果页可按以下维度筛选：\n• 分类（玄幻/都市/言情/科幻等20+类）\n• 字数范围\n• 更新状态（连载/完结）\n• 排序方式（热度/最新/字数）\n\n" +
                "💡 **搜索技巧**：输入越精确结果越准确，建议用书名+作者组合搜索~",
                "SEARCH_NOVEL"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("推荐小说", "好书推荐", "看什么", "有什么好看", "热门小说", "排行榜"),
                "📚 **热门小说推荐**\n\n" +
                "**获取推荐的途径**：\n\n" +
                "1️⃣ **首页排行榜**：实时更新的热度榜单\n   • 全站热榜 | 新书榜 | 完结榜 | 收藏榜\n\n" +
                "2️⃣ **个性化推荐**：根据您的阅读偏好智能推荐\n   • 「发现」页面 → 「猜你喜欢」\n\n" +
                "3️⃣ **分类浏览**：按类型探索优质作品\n   • 玄幻奇幻 | 都市言情 | 历史军事 | 科幻灵异\n\n" +
                "4️⃣ **编辑推荐**：精选优质新作和经典佳作\n\n" +
                "💬 告诉我您喜欢的类型，我可以给您更具体的推荐！",
                "NOVEL_RECOMMEND"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("小说分类", "有哪些分类", "类型介绍", "题材分类", "分类大全"),
                "📂 **小说分类一览**\n\n" +
                "**男频主要分类**：\n• 🐉 **玄幻**：修仙炼道、异世大陆\n• 🏙️ **都市**：现代都市、商战职场\n• ⚔️ **历史**：穿越架空、历史传记\n• 🚀 **科幻**：未来科技、星际冒险\n• 👻 **灵异**：悬疑惊悚、灵异鬼怪\n• 🎮 **游戏**：网游竞技、系统流\n• 🏀 **体育**：竞技体育、篮球足球\n\n" +
                "**女频主要分类**：\n• 💕 **现代言情**：甜宠虐恋、豪门总裁\n• 🏰 **古代言情**：宫廷宅斗、种田经商\n• ✨ **玄幻言情**：仙侠奇缘、穿越重生\n• 💼 **职场励志**：职场奋斗、女性成长\n\n" +
                "想了解某个具体分类的热门作品吗？告诉我您感兴趣的类型~",
                "NOVEL_CATEGORY"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("按作者搜索", "找作者", "作者作品", "某作者的书", "关注作者"),
                "✍️ **按作者查找作品**\n\n" +
                "**搜索方式**：\n1. 在搜索框直接输入作者名称\n2. 结果页会显示该作者的所有作品\n3. 点击作者头像可进入作者主页\n\n" +
                "**作者主页包含**：\n• 📊 作者基本信息（简介、创作天数）\n• 📚 作品列表（按热度排序）\n• 📈 更新动态（最新章节通知）\n• 💬 读者评论互动区\n\n" +
                "**关注作者**：\n点击「关注」按钮后，作品更新时会收到推送通知，不错过任何精彩内容！\n\n" +
                "您可以告诉我想找哪位作者的作品~",
                "AUTHOR_SEARCH"
        ));

        // ===== 阅读相关（4个）=====
        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("购买章节", "付费章节", "怎么看付费", "订阅章节", "花书币"),
                "📖 **付费章节阅读指南**\n\n" +
                "**哪些章节需要付费**：\n• 通常每部小说的前100-200章免费\n• 后续章节为VIP付费章节\n• 具体以详情页标注为准\n\n" +
                "**购买步骤**：\n1. 打开小说详情页\n2. 点击要阅读的章节\n3. 系统提示所需书币数量\n4. 确认购买（支持单章/批量购买）\n5. 支付成功后立即解锁阅读\n\n" +
                "**费用参考**：\n• 单章约3-5书币（约0.3-0.5元）\n• 批量购买有折扣优惠\n• 👑 会员享8折优惠\n\n" +
                "💡 已购章节永久有效，随时可重新阅读~",
                "BUY_CHAPTER"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("书架管理", "加入书架", "收藏小说", "我的书架", "书架容量", "书架满了"),
                "📚 **书架功能详解**\n\n" +
                "**加入书架**：\n在小说详情页点击「加书架」按钮即可\n\n" +
                "**查看书架**：\n「个人中心」→「我的书架」（支持分组管理）\n\n" +
                "**书架容量**：\n• 普通用户：最多收藏50本书\n• VIP会员：最多收藏200本书\n• 超出容量需清理后才能添加新书\n\n" +
                "**书架功能**：\n✅ 追踪更新提醒（有新章节推送通知）\n✅ 记录阅读进度（下次打开自动定位）\n✅ 快速访问（无需再次搜索）\n✅ 分类整理（可创建自定义分组）\n\n" +
                "💡 把正在追的小说加入书架，再也不怕错过更新啦~",
                "BOOKSHELF_MANAGE"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("阅读历史", "阅读记录", "看过什么", "最近阅读", "继续阅读"),
                "📜 **阅读历史功能**\n\n" +
                "**查看阅读历史**：\n「个人中心」→「阅读历史」\n\n" +
                "**记录内容包括**：\n• 📖 最近阅读的小说列表\n• 📍 最后阅读的章节位置\n• ⏱️ 阅读时间统计\n• 📅 阅读日期记录\n\n" +
                "**便捷功能**：\n✅ 一键继续上次阅读位置\n✅ 清除历史记录（保护隐私）\n✅ 同步多设备阅读进度\n✅ 导出阅读报告（年度总结）\n\n" +
                "**数据保留**：\n阅读历史默认保留180天，超过期限自动清除。VIP会员可延长至365天。",
                "READING_HISTORY"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("下载离线", "离线阅读", "下载章节", "没有网络", "缓存阅读"),
                "📥 **离线阅读功能**\n\n" +
                "**支持离线阅读的场景**：\n✅ 已下载的章节可在无网络环境下阅读\n✅ 支持批量下载后续章节\n\n" +
                "**下载方法**：\n1. 进入小说详情页\n2. 点击「下载」按钮\n3. 选择下载范围（最近N章/全部已购章节）\n4. 等待下载完成（显示进度条）\n5. 断网后进入「离线书架」即可阅读\n\n" +
                "**注意事项**：\n• 仅限已购买/免费的章节可下载\n• 下载内容占用手机存储空间\n• 下载后有效期30天（到期需重新下载）\n• VIP会员下载不限次数和存储空间\n\n" +
                "💡 建议在有WiFi时提前下载，通勤路上畅快阅读~",
                "OFFLINE_READING"
        ));

        // ===== 作者入驻流程（3个）=====
        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("成为作者", "申请作者", "作者入驻", "写小说", "发布作品", "如何成为作者"),
                "✍️ **作者入驻全攻略**\n\n" +
                "**申请条件**：\n✅ 年满18周岁\n✅ 完成实名认证\n✅ 无严重违规记录\n✅ 具备基本文字创作能力\n\n" +
                "**申请流程**：\n1. 登录账号 → 进入「作者中心」\n2. 点击「申请成为作者」\n3. 填写作者资料：\n   • 笔名（唯一性，不可更改）\n   • 作者简介（展示给读者）\n   • 创作方向（擅长类型）\n   • 联系方式（用于审核沟通）\n4. 提交申请并等待审核\n5. 审核通过后获得作者权限\n\n" +
                "**审核时间**：通常1-3个工作日\n\n" +
                "准备好开始您的创作之旅了吗？",
                "AUTHOR_APPLICATION"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("审核时间", "多久审核", "审核通过", "审核不通过", "作者审核状态"),
                "⏰ **作者审核说明**\n\n" +
                "**审核周期**：\n• 正常情况：1-3个工作日\n• 高峰期（活动期间）：可能延长至5个工作日\n• 加急通道：VIP会员可申请优先审核（24小时内）\n\n" +
                "**审核内容**：\n• 身份信息真实性\n• 笔名是否符合规范（不得侵权、违规）\n• 申请资料完整性\n\n" +
                "**审核结果通知**：\n✅ 通过 → 系统消息 + 邮件通知\n❌ 不通过 → 说明原因 + 可重新申请\n\n" +
                "**加速审核技巧**：\n• 资料填写完整详细\n• 附上过往作品链接（如有）\n• 保持联系方式畅通\n\n" +
                "超过5个工作日未收到结果？输入\"转人工\"查询~",
                "AUTHOR_REVIEW"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("创作规范", "写作要求", "发布规则", "内容规范", "作品要求", "写作标准"),
                "📜 **创作规范指南**\n\n" +
                "**基本要求**：\n• 每章字数：建议2000-3000字（最少不低于1000字）\n• 更新频率：建议每日至少1章（保持活跃度）\n• 内容原创：严禁抄袭、洗稿、搬运他人作品\n\n" +
                "**禁止内容**（会导致作品下架/封号）：\n❌ 违法违规内容（涉黄涉暴、政治敏感）\n❌ 侵犯版权（抄袭、同人未经授权）\n❌ 广告营销（软文推广、引流外链）\n❌ 低质灌水（大量无意义内容凑字数）\n\n" +
                "**鼓励方向**：\n✅ 积极正能量主题\n✅ 创新独特的故事情节\n✅ 与读者良性互动\n✅ 持续稳定更新\n\n" +
                "**收益机制**：\n作品产生收益后按比例分成，具体见「作者协议」。\n\n" +
                "详细规则请查阅「创作者中心」→「创作规范」完整版~",
                "CREATION_RULES"
        ));

        // ===== 会员体系（3个）=====
        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("会员权益", "VIP特权", "会员有什么用", "会员好处", "会员功能"),
                "👑 **会员专属权益**\n\n" +
                "**核心特权**：\n\n" +
                "💰 **购书优惠**\n• 全站购书8折优惠（节省20%）\n• 会员专享折扣活动\n• 生日月双倍积分\n\n" +
                "📚 **阅读体验升级**\n• 书架容量提升至200本（普通用户50本）\n• 优先阅读最新章节（抢先看）\n• 去除广告干扰\n• 高级阅读模式（护眼/夜间/自定义字体）\n\n" +
                "🎁 **独家福利**\n• 每月赠送100书币\n• 会员专属书籍免费读\n• 参与限量活动资格\n• 专属客服通道（优先响应）\n\n" +
                "📊 **数据服务**\n• 阅读历史保留365天\n• 详细阅读数据分析\n• 年度阅读报告定制\n\n" +
                "开通即享全部权益，物超所值！",
                "MEMBER_BENEFITS"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("会员价格", "VIP价格", "会员多少钱", "开通费用", "会员套餐"),
                "💎 **会员价格方案**\n\n" +
                "**套餐选择**：\n\n" +
                "🌟 **月度会员** - 18元/月\n• 适合尝鲜体验\n• 自动续费可取消\n\n" +
                "⭐ **季度会员** - 45元/季（原价54元，省9元）\n• 性价比之选\n• 相当于15元/月\n\n" +
                "🌙 **年度会员** - 148元/年（原价216元，省68元）\n• 最划算方案！相当于12.3元/月\n• 赠送2个月会员时长\n• 额外赠送500书币\n\n" +
                "**支付方式**：微信/支付宝/银行卡\n\n" +
                "**优惠活动**：\n• 新用户首月半价（9元体验）\n• 老用户续费享95折\n• 双11/618大促期间更低\n\n" +
                "💡 建议：长期阅读用户首选年卡，最省！",
                "MEMBER_PRICE"
        ));

        FAQ_KNOWLEDGE_BASE.add(new FAQEntry(
                Arrays.asList("开通会员", "如何开通会员", "会员开通方式", "买会员", "升级会员"),
                "🎯 **开通会员教程**\n\n" +
                "**开通步骤**：\n\n" +
                "1️⃣ **进入会员页面**\n   方式一：点击首页「开通VIP」横幅\n   方式二：「个人中心」→「会员中心」\n\n" +
                "2️⃣ **选择套餐**\n   根据需求选择月卡/季卡/年卡\n   （年卡最划算，强烈推荐！）\n\n" +
                "3️⃣ **确认订单**\n   选择支付方式（微信/支付宝/银行卡）\n\n" +
                "4️⃣ **完成支付**\n   支付成功后会员即刻生效\n\n" +
                "**生效说明**：\n✅ 即时生效，无需等待\n✅ 自动续费可随时取消\n✅ 到期前7天会提醒续费\n✅ 支持多人共享家庭版（另收费）\n\n" +
                "有任何问题欢迎咨询~",
                "MEMBER_OPEN"
        ));
    }

    /**
     * FAQ实体类
     */
    private static class FAQEntry {
        /** 问题关键词列表（用于匹配） */
        private List<String> keywords;
        /** 标准回答内容 */
        private String answer;
        /** 所属分类标识 */
        private String category;

        public FAQEntry(List<String> keywords, String answer, String category) {
            this.keywords = keywords;
            this.answer = answer;
            this.category = category;
        }

        public List<String> getKeywords() { return keywords; }
        public String getAnswer() { return answer; }
        public String getCategory() { return category; }
    }

    @Override
    @Transactional
    public ChatResponse chat(ChatRequest request, Long userId) {
        String sessionId = request.getSessionId();
        String userMessage = request.getMessage();

        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = startSession(userId);
        }

        AiConversation conversation = getOrCreateConversation(sessionId, userId);

        if (conversation.getStatus() == ConversationStatusEnum.TRANSFERRED.getCode()) {
            return buildResponse(sessionId, "当前会话已转接至人工客服，请稍候...", "TRANSFER", null, false);
        }

        saveMessage(conversation.getId(), "USER", userMessage, "TEXT", null);

        String intent = detectIntent(userMessage);
        conversation.setIntentType(intent);
        conversationMapper.updateById(conversation);

        if (shouldTransfer(userMessage, intent)) {
            return handleTransfer(sessionId, userId, conversation, userMessage);
        }

        // 获取上下文历史用于多轮对话理解
        List<ChatMessage> contextHistory = getContextHistory(sessionId, userId, 10);

        // 使用增强版的智能回复（支持上下文）
        String response = getEnhancedSmartResponse(userMessage, sessionId, contextHistory);

        List<String> quickReplies = getQuickReplies(userMessage);
        boolean canTransfer = true;

        saveMessage(conversation.getId(), "AI", response, "TEXT", null);

        updateContext(sessionId, userMessage, response);

        return buildResponse(sessionId, response, "TEXT", quickReplies, canTransfer);
    }

    @Override
    @Transactional
    public String startSession(Long userId) {
        String sessionId = UUID.randomUUID().toString().replace("-", "");

        AiConversation conversation = new AiConversation();
        conversation.setUserId(userId);
        conversation.setSessionId(sessionId);
        conversation.setStatus(ConversationStatusEnum.ACTIVE.getCode());
        conversation.setIntentType("OTHER");
        conversation.setSource("USER");
        conversation.setStartTime(LocalDateTime.now());
        conversation.setCreatedTime(LocalDateTime.now());
        conversation.setUpdatedTime(LocalDateTime.now());
        conversationMapper.insert(conversation);

        String welcome = "您好！我是墨韵书阁智能客服，很高兴为您服务~\n\n" +
                "我可以帮您解答以下问题：\n" +
                "📚 账号问题（注册、登录、密码、安全、冻结）\n" +
                "💰 充值支付（充值方式、书币比例、退款政策、发票）\n" +
                "📖 小说阅读（搜索推荐、购买章节、书架管理、阅读历史）\n" +
                "✍️ 作者相关（入驻申请、审核时间、创作规范）\n" +
                "👑 会员体系（会员权益、价格方案、开通方式）\n\n" +
                "请输入您的问题，我会尽力为您解答。如需人工客服，请输入\"转人工\"。";

        saveMessage(conversation.getId(), "AI", welcome, "TEXT", null);

        return sessionId;
    }

    @Override
    public List<ConversationVO> getUserConversations(Long userId) {
        LambdaQueryWrapper<AiConversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiConversation::getUserId, userId)
                .orderByDesc(AiConversation::getCreatedTime)
                .last("LIMIT 50");

        List<AiConversation> conversations = conversationMapper.selectList(wrapper);

        return conversations.stream().map(conv -> {
            ConversationVO vo = new ConversationVO();
            vo.setId(conv.getId());
            vo.setSessionId(conv.getSessionId());
            vo.setStatus(conv.getStatus());
            vo.setIntentType(conv.getIntentType());
            vo.setSource(conv.getSource());
            vo.setStartTime(conv.getStartTime());
            vo.setEndTime(conv.getEndTime());
            vo.setRating(conv.getRating());

            LambdaQueryWrapper<AiMessage> msgWrapper = new LambdaQueryWrapper<>();
            msgWrapper.eq(AiMessage::getConversationId, conv.getId());
            vo.setMessageCount(messageMapper.selectCount(msgWrapper).intValue());

            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<MessageVO> getConversationMessages(String sessionId, Long userId) {
        AiConversation conversation = getConversationBySessionId(sessionId, userId);
        if (conversation == null) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<AiMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiMessage::getConversationId, conversation.getId())
                .orderByAsc(AiMessage::getCreatedTime);

        List<AiMessage> messages = messageMapper.selectList(wrapper);

        return messages.stream().map(msg -> {
            MessageVO vo = new MessageVO();
            vo.setId(msg.getId());
            vo.setConversationId(msg.getConversationId());
            vo.setSenderType(msg.getSenderType());
            vo.setContent(msg.getEncrypted() == 1 ? aesEncryptUtil.decrypt(msg.getContent()) : msg.getContent());
            vo.setMessageType(msg.getMessageType());
            vo.setMetadata(msg.getMetadata());
            vo.setCreatedTime(msg.getCreatedTime());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean closeSession(String sessionId, Long userId) {
        AiConversation conversation = getConversationBySessionId(sessionId, userId);
        if (conversation == null) {
            return false;
        }

        conversation.setStatus(ConversationStatusEnum.CLOSED.getCode());
        conversation.setEndTime(LocalDateTime.now());
        conversationMapper.updateById(conversation);

        redisCacheUtil.delete(CONTEXT_KEY_PREFIX + sessionId);
        redisCacheUtil.delete(SESSION_KEY_PREFIX + sessionId);

        return true;
    }

    @Override
    @Transactional
    public boolean transferToAgent(String sessionId, Long userId, String reason) {
        AiConversation conversation = getConversationBySessionId(sessionId, userId);
        if (conversation == null || conversation.getStatus() == ConversationStatusEnum.TRANSFERRED.getCode()) {
            return false;
        }

        AiAgent availableAgent = findAvailableAgent();
        if (availableAgent == null) {
            saveMessage(conversation.getId(), "SYSTEM",
                    "当前无人工客服在线，请稍后再试或输入您的问题，AI客服将持续为您服务。",
                    "TEXT", null);
            return false;
        }

        conversation.setStatus(ConversationStatusEnum.TRANSFERRED.getCode());
        conversation.setSource("AGENT");
        conversationMapper.updateById(conversation);

        AiTransferLog transferLog = new AiTransferLog();
        transferLog.setConversationId(conversation.getId());
        transferLog.setFromSource("AI");
        transferLog.setToSource("AGENT");
        transferLog.setTransferReason(reason != null ? reason : "用户主动请求转人工");
        transferLog.setAgentId(availableAgent.getId());
        transferLog.setTransferTime(LocalDateTime.now());
        transferLogMapper.insert(transferLog);

        availableAgent.setCurrentConversations(availableAgent.getCurrentConversations() + 1);
        agentMapper.updateById(availableAgent);

        String transferMsg = "正在为您转接人工客服，请稍候...\n" +
                "客服 " + availableAgent.getAgentName() + " 将为您服务。";
        saveMessage(conversation.getId(), "SYSTEM", transferMsg, "TRANSFER", null);

        return true;
    }

    @Override
    @Transactional
    public boolean rateConversation(String sessionId, Long userId, Integer rating) {
        AiConversation conversation = getConversationBySessionId(sessionId, userId);
        if (conversation == null || rating < 1 || rating > 5) {
            return false;
        }

        conversation.setRating(rating);
        conversationMapper.updateById(conversation);

        if (conversation.getStatus() == 2 && conversation.getAgentId() != null) {
            AiAgent agent = agentMapper.selectById(conversation.getAgentId());
            if (agent != null) {
                int totalRatings = agent.getTotalServed();
                double currentAvg = agent.getAvgRating().doubleValue();
                double newAvg = (currentAvg * totalRatings + rating) / (totalRatings + 1);
                agent.setAvgRating(java.math.BigDecimal.valueOf(newAvg));
                agent.setTotalServed(totalRatings + 1);
                agentMapper.updateById(agent);
            }
        }

        return true;
    }

    @Override
    public List<ChatMessage> getContextHistory(String sessionId, Long userId, int limit) {
        String cacheKey = CONTEXT_KEY_PREFIX + sessionId;
        List<ChatMessage> cached = redisCacheUtil.get(cacheKey, new TypeReference<List<ChatMessage>>() {});

        if (cached != null && !cached.isEmpty()) {
            int size = Math.min(limit, cached.size());
            return cached.subList(Math.max(0, cached.size() - size), cached.size());
        }

        List<MessageVO> messages = getConversationMessages(sessionId, userId);
        List<ChatMessage> history = messages.stream()
                .map(m -> {
                    ChatMessage cm = new ChatMessage();
                    cm.setRole(m.getSenderType().equals("USER") ? "user" : "assistant");
                    cm.setContent(m.getContent());
                    cm.setTimestamp((long) m.getCreatedTime().toString().hashCode());
                    return cm;
                })
                .collect(Collectors.toList());

        return history;
    }

    @Override
    public String detectIntent(String message) {
        if (message == null || message.trim().isEmpty()) {
            return "OTHER";
        }

        String lowerMsg = message.toLowerCase();

        if (containsAny(lowerMsg, "投诉", "举报", "被骗", "欺诈", "违规", "太差", "失望", "坑")) {
            return "COMPLAINT";
        }

        if (containsAny(lowerMsg, "建议", "希望", "能不能", "应该", "改进", "优化", "增加", "希望增加")) {
            return "SUGGESTION";
        }

        if (containsAny(lowerMsg, "转人工", "人工客服", "真人", "人工", "我要投诉", "找客服", "人工服务")) {
            return "TRANSFER";
        }

        if (containsAny(lowerMsg, "如何", "怎么", "是什么", "请问", "查询", "多少钱", "哪里", "帮助")) {
            return "CONSULT";
        }

        return "OTHER";
    }

    /**
     * 增强版智能回复方法（支持多轮对话上下文）
     *
     * @param message       用户消息
     * @param sessionId     会话ID
     * @param contextHistory 对话历史上下文
     * @return 智能回复内容
     */
    private String getEnhancedSmartResponse(String message, String sessionId, List<ChatMessage> contextHistory) {
        if (message == null || message.trim().isEmpty()) {
            return "抱歉，我没有理解您的问题。请您重新描述一下~";
        }

        String lowerMsg = message.toLowerCase().trim();

        try {
            // 1. 问候语匹配
            String greetingResponse = matchGreeting(message);
            if (greetingResponse != null && !greetingResponse.isEmpty()) {
                return greetingResponse;
            }

            // 2. 多轮对话上下文理解（基于历史对话判断意图）
            String contextResponse = understandContext(message, contextHistory);
            if (contextResponse != null && !contextResponse.isEmpty()) {
                return contextResponse;
            }

            // 3. FAQ知识库匹配（使用优化的模糊匹配算法）
            String faqResponse = matchFAQWithFuzzyMatching(lowerMsg);
            if (faqResponse != null && !faqResponse.contains("抱歉，我没能完全理解")) {
                return faqResponse;
            }

            // 4. 数据库知识库匹配
            try {
                String dbResponse = matchKnowledge(message);
                if (dbResponse != null && !dbResponse.contains("抱歉，我没能完全理解")) {
                    return dbResponse;
                }
            } catch (Exception e) {
                log.warn("数据库查询异常，使用内置回复: {}", e.getMessage());
            }

            // 5. 增强版fallback回复
            String fallbackResponse = generateEnhancedFallbackResponse(message, contextHistory);
            return fallbackResponse;

        } catch (Exception e) {
            log.error("智能回复异常: {}", e.getMessage(), e);
            return "抱歉，服务暂时繁忙，请稍后再试。或者您可以尝试咨询：\n• 如何注册账号\n• 如何充值书币\n• 如何成为作者\n• 会员有哪些权益\n• 如何搜索小说";
        }
    }

    /**
     * 多轮对话上下文理解
     * 基于sessionId记录的对话历史，分析用户当前问题的上下文意图
     *
     * @param currentMessage 当前用户消息
     * @param history        对话历史
     * @return 基于上下文的回复，若无上下文关联则返回null
     */
    private String understandContext(String currentMessage, List<ChatMessage> history) {
        if (history == null || history.size() < 2) {
            return null; // 历史消息不足，无法进行上下文理解
        }

        String lowerCurrent = currentMessage.toLowerCase().trim();

        // 获取最近的几轮对话用于上下文分析
        int recentCount = Math.min(history.size(), 6); // 取最近3轮对话
        List<ChatMessage> recentMessages = history.subList(history.size() - recentCount, history.size());

        // 分析上下文场景
        StringBuilder contextTopic = new StringBuilder();
        for (ChatMessage msg : recentMessages) {
            if ("assistant".equals(msg.getRole())) {
                contextTopic.append(msg.getContent()).append(" ");
            }
        }

        String contextStr = contextTopic.toString().toLowerCase();

        // 场景1：之前讨论过充值，现在问价格/比例
        if ((contextStr.contains("充值") || contextStr.contains("书币"))
                && (containsAny(lowerCurrent, "多少钱", "价格", "多少", "比例", "汇率", "几块"))) {
            return "💵 **关于书币价格**\n\n" +
                    "基础汇率：**1元 = 10书币**\n\n" +
                    "**充值档位参考**：\n• 10元 = 100书币\n• 50元 = 500书币（送20书币）\n• 100元 = 1000书币（送60书币）\n• 200元 = 2000书币（送150书币）\n\n" +
                    "💰 充值越多赠送越多！\n" +
                    "👑 会员还可享受购书8折优惠哦~\n\n" +
                    "需要了解其他充值相关问题吗？";
        }

        // 场景2：之前讨论过注册，现在问登录/密码问题
        if ((contextStr.contains("注册") || contextStr.contains("账号"))
                && (containsAny(lowerCurrent, "登录", "密码", "进去", "登不上去"))) {
            return "🔐 **登录相关问题**\n\n" +
                    "**登录方式**：使用注册时的用户名和密码登录\n\n" +
                    "**常见问题解决**：\n• 忘记密码 → 点击「忘记密码」通过验证码重置\n• 密码错误 → 检查大小写是否正确\n• 账号异常 → 可能被临时冻结，联系客服处理\n\n" +
                    "如需进一步帮助，请告诉我具体情况~";
        }

        // 场景3：之前讨论过作者入驻，现在问审核/创作问题
        if ((contextStr.contains("作者") || contextStr.contains("入驻") || contextStr.contains("写小说"))
                && (containsAny(lowerCurrent, "审核", "多久", "通过", "不通过", "创作", "规范", "要求"))) {
            return "⏰ **作者审核与创作规范**\n\n" +
                    "**审核时间**：\n• 正常情况：1-3个工作日\n• 高峰期：可能延长至5个工作日\n• VIP会员：可申请优先审核（24小时内）\n\n" +
                    "**基本创作要求**：\n• 每章建议2000-3000字\n• 每日至少更新1章\n• 内容必须原创，严禁抄袭\n\n" +
                    "详细规范请查阅「创作者中心」→「创作规范」\n\n" +
                    "还有其他问题吗？";
        }

        // 场景4：之前讨论过会员，现在问价格/开通/权益细节
        if (contextStr.contains("会员")
                && (containsAny(lowerCurrent, "多少钱", "价格", "开通", "怎么买", "权益", "特权", "有什么用"))) {
            return "👑 **会员详细信息**\n\n" +
                    "**价格方案**：\n• 月卡：18元/月\n• 季卡：45元/季（省9元）\n• 年卡：148元/年（省68元，最划算！）\n\n" +
                    "**核心权益**：\n✅ 购书8折优惠\n✅ 书架容量200本\n✅ 每月赠送100书币\n✅ 优先阅读最新章节\n✅ 去除广告干扰\n\n" +
                    "**开通方式**：「个人中心」→「会员中心」→选择套餐→支付\n\n" +
                    "需要了解更多吗？";
        }

        // 场景5：之前讨论过小说搜索，现在问具体类型/推荐
        if ((contextStr.contains("搜索") || contextStr.contains("找书") || contextStr.contains("推荐"))
                && (containsAny(lowerCurrent, "玄幻", "都市", "言情", "科幻", "类型", "分类", "哪种"))) {
            return "📚 **小说分类推荐**\n\n" +
                    "**热门分类**：\n• 🐉 **玄幻**：修仙炼道、异世大陆（代表作：《斗破苍穹》类）\n• 🏙️ **都市**：现代都市、商战职场\n• 💕 **言情**：甜宠虐恋、穿越重生\n• ⚔️ **历史**：穿越架空、历史传记\n• 🚀 **科幻**：未来科技、星际冒险\n\n" +
                    "告诉我您感兴趣的类型，我可以给您更具体的推荐~";
        }

        // 场景6：追问式回答（"那...呢"、"还有呢"、"然后呢"）
        if (containsAny(lowerCurrent, "那.*呢", "还有呢", "然后呢", "其他的", "还有什么")
                || lowerCurrent.matches(".*(呢|呢？|吗|吗？)$")) {
            return generateFollowUpResponse(contextStr, currentMessage);
        }

        // 场景7：确认/否定式回答（"好的"、"是的"、"不是"、"不想"）
        if (containsAny(lowerCurrent, "好的", "好的吧", "嗯", "行", "可以", "是的", "对", "没错")) {
            return "好的！如果您还有其他问题，随时可以问我~\n\n" +
                    "或者您可以咨询：\n• 如何充值书币\n• 如何成为作者\n• 会员有哪些权益\n• 如何搜索小说";
        }

        if (containsAny(lowerCurrent, "不是", "不想", "不要", "算了", "没关系", "不用了")) {
            return "好的，没问题~\n\n" +
                    "如果之后有任何需要帮助的地方，随时回来找我哦！\n\n" +
                    "祝您阅读愉快！📖";
        }

        return null; // 无法从上下文推断意图
    }

    /**
     * 生成追问式回复（基于上下文话题）
     */
    private String generateFollowUpResponse(String contextStr, String currentMessage) {
        if (contextStr.contains("充值") || contextStr.contains("书币")) {
            return "💰 **更多充值相关信息**：\n\n" +
                    "• **退款政策**：虚拟商品一般不支持退款，特殊情况除外\n" +
                    "• **发票服务**：单笔充值≥100元可申请电子发票\n" +
                    "• **支付方式**：支持微信/支付宝/银行卡\n" +
                    "• **到账时间**：支付成功后即时到账（最长不超过10分钟）\n\n" +
                    "还想了解充值的其他方面吗？";
        }

        if (contextStr.contains("会员")) {
            return "👑 **更多会员相关信息**：\n\n" +
                    "• **续费优惠**：老用户续费享95折\n" +
                    "• **取消续费**：自动续费可随时在设置中取消\n" +
                    "• **家庭版**：支持多人共享（另收费）\n" +
                    "• **新用户福利**：首月仅需9元体验\n\n" +
                    "还需要了解会员的其他方面吗？";
        }

        if (contextStr.contains("作者") || contextStr.contains("创作")) {
            return "✍️ **更多作者相关信息**：\n\n" +
                    "• **收益分成**：作品产生收益后按比例分配\n" +
                    "• **数据统计**：后台提供详细的阅读数据报表\n" +
                    "• **读者互动**：支持与读者在评论区互动\n" +
                    "• **签约机会**：优秀作品可获得平台签约\n\n" +
                    "还有其他问题吗？";
        }

        if (contextStr.contains("阅读") || contextStr.contains("小说") || contextStr.contains("书")) {
            return "📖 **更多阅读相关信息**：\n\n" +
                    "• **离线下载**：支持下载已购章节离线阅读\n" +
                    "• **阅读设置**：可调整字体、背景色、亮度等\n" +
                    "• **夜间模式**：护眼夜间阅读模式\n" +
                    "• **书签功能**：支持添加书签标记精彩段落\n\n" +
                    "还想了解其他阅读功能吗？";
        }

        // 默认追问回复
        return "好的，我来为您提供更多信息~\n\n" +
                "您可以继续询问：\n• 相关问题的细节\n• 其他功能的使用方法\n• 常见问题的解决方案\n\n" +
                "或者直接描述您的新问题，我会尽力解答！";
    }

    /**
     * 使用优化的模糊匹配算法匹配FAQ知识库
     * 支持同义词识别和模糊匹配
     *
     * @param userQuestion 用户问题（小写）
     * @return 匹配到的FAQ回答，若未匹配返回null
     */
    private String matchFAQWithFuzzyMatching(String userQuestion) {
        if (userQuestion == null || userQuestion.trim().isEmpty()) {
            return null;
        }

        // 预处理用户问题
        String processedQuestion = preprocessText(userQuestion);

        FAQEntry bestMatch = null;
        double bestScore = 0.0;

        for (FAQEntry faq : FAQ_KNOWLEDGE_BASE) {
            double score = calculateFuzzyMatchScore(processedQuestion, faq);
            if (score > bestScore) {
                bestScore = score;
                bestMatch = faq;
            }
        }

        // 设置匹配阈值（考虑同义词扩展后适当降低阈值）
        if (bestMatch != null && bestScore >= 35.0) {
            log.info("FAQ匹配成功: 问题='{}', 分类={}, 分数={}", userQuestion, bestMatch.getCategory(), bestScore);
            return bestMatch.getAnswer();
        }

        return null;
    }

    /**
     * 文本预处理（去除特殊字符、标准化）
     */
    private String preprocessText(String text) {
        if (text == null) return "";
        // 去除标点符号和特殊字符，统一空格
        return text.replaceAll("[,，。！？！?、；：\\u201c\\u201d\\u2018\\u2019【】《》（）\\[\\]{}]", " ")
                     .replaceAll("\\s+", " ")
                     .trim()
                     .toLowerCase();
    }

    /**
     * 计算模糊匹配分数（支持同义词扩展）
     * 匹配算法：
     * 1. 关键词完全匹配（权重40%）
     * 2. 同义词匹配（权重30%）
     * 3. 子串包含匹配（权重20%）
     * 4. 编辑距离相似度（权重10%）
     *
     * @param processedQuestion 预处理后的用户问题
     * @param faq               FAQ条目
     * @return 匹配分数（0-100）
     */
    private double calculateFuzzyMatchScore(String processedQuestion, FAQEntry faq) {
        double score = 0.0;

        // 1. 关键词完全匹配检测
        for (String keyword : faq.getKeywords()) {
            String processedKeyword = preprocessText(keyword);
            if (!processedKeyword.isEmpty()) {
                if (processedQuestion.equals(processedKeyword)) {
                    score += 90; // 完全匹配高分
                } else if (processedQuestion.contains(processedKeyword)) {
                    score += 70; // 包含匹配
                } else if (processedKeyword.contains(processedQuestion)) {
                    score += 50; // 反向包含
                }
            }
        }

        // 2. 同义词扩展匹配
        double synonymScore = calculateSynonymMatchScore(processedQuestion, faq.getKeywords());
        score += synonymScore * 0.6; // 同义词匹配权重

        // 3. 分词后的词汇匹配
        String[] questionWords = processedQuestion.split("\\s+");
        int matchedWordCount = 0;
        for (String word : questionWords) {
            if (word.length() >= 2) {
                for (String keyword : faq.getKeywords()) {
                    if (preprocessText(keyword).contains(word)) {
                        matchedWordCount++;
                        break;
                    }
                }
            }
        }
        // 词汇匹配得分（最高30分）
        score += Math.min(matchedWordCount * 8, 30);

        // 4. 编辑距离相似度（针对短文本）
        if (processedQuestion.length() <= 20) {
            for (String keyword : faq.getKeywords()) {
                String kw = preprocessText(keyword);
                if (kw.length() <= 25) {
                    double similarity = calculateSimilarity(processedQuestion, kw);
                    if (similarity > 0.6) {
                        score += similarity * 40;
                        break;
                    }
                }
            }
        }

        return Math.min(score, 100); // 最高100分
    }

    /**
     * 计算同义词匹配分数
     * 通过同义词映射表扩展匹配范围
     */
    private double calculateSynonymMatchScore(String question, List<String> keywords) {
        double score = 0.0;

        // 遍历同义词映射表
        for (Map.Entry<String, List<String>> entry : SYNONYM_MAP.entrySet()) {
            String standardWord = entry.getKey();
            List<String> synonyms = entry.getValue();

            // 检查问题是否包含标准词或其同义词
            boolean questionContainsSynonym = false;
            if (question.contains(standardWord)) {
                questionContainsSynonym = true;
            } else {
                for (String syn : synonyms) {
                    if (question.contains(syn.toLowerCase())) {
                        questionContainsSynonym = true;
                        break;
                    }
                }
            }

            // 如果问题包含该词簇中的某个词，检查关键词是否也相关
            if (questionContainsSynonym) {
                for (String keyword : keywords) {
                    String processedKw = preprocessText(keyword);
                    // 检查关键词是否属于同一同义词簇
                    if (processedKw.contains(standardWord) ||
                            standardWord.contains(processedKw.replace(" ", ""))) {
                        score += 35; // 同义词匹配加分
                    } else {
                        // 检查关键词的同义词
                        for (String syn : synonyms) {
                            if (processedKw.contains(syn.toLowerCase())) {
                                score += 25;
                                break;
                            }
                        }
                    }
                }
            }
        }

        return score;
    }

    /**
     * 计算两个字符串的相似度（基于编辑距离）
     * 返回值范围：0.0 - 1.0
     */
    private double calculateSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null) return 0.0;
        if (s1.equals(s2)) return 1.0;
        if (s1.length() == 0 || s2.length() == 0) return 0.0;

        int maxLength = Math.max(s1.length(), s2.length());
        if (maxLength > 20) {
            // 长文本使用简化计算
            int commonChars = 0;
            for (char c : s1.toCharArray()) {
                if (s2.indexOf(c) >= 0) commonChars++;
            }
            return (double) commonChars / maxLength;
        }

        // 短文本使用编辑距离
        int editDistance = computeEditDistance(s1, s2);
        return 1.0 - (double) editDistance / maxLength;
    }

    /**
     * 计算编辑距离（Levenshtein Distance）
     */
    private int computeEditDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];

        for (int i = 0; i <= s1.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= s2.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.min(Math.min(dp[i - 1][j], dp[i][j - 1]), dp[i - 1][j - 1]) + 1;
                }
            }
        }

        return dp[s1.length()][s2.length()];
    }

    private String matchGreeting(String message) {
        if (message == null || message.trim().isEmpty()) {
            return null;
        }
        String lowerMsg = message.toLowerCase().trim();

        if (containsAny(lowerMsg, "你好", "您好", "hi", "hello", "嗨", "在吗", "在嘛", "你好啊", "您好啊")) {
            return "您好！很高兴为您服务~\n\n" +
                   "我可以帮您解答以下问题：\n" +
                   "📚 账号问题（注册、登录、密码、安全、冻结）\n" +
                   "💰 充值支付（充值方式、书币比例、退款政策、发票）\n" +
                   "📖 小说阅读（搜索推荐、购买章节、书架管理、阅读历史）\n" +
                   "✍️ 作者相关（入驻申请、审核时间、创作规范）\n" +
                   "👑 会员体系（会员权益、价格方案、开通方式）\n\n" +
                   "请直接输入您想了解的问题，我会尽力为您解答！";
        }

        if (containsAny(lowerMsg, "谢谢", "感谢", "多谢", "谢啦", "谢谢啦")) {
            return "不客气！很高兴能帮到您~\n\n如果您还有其他问题，随时可以问我哦！\n\n" +
                   "常见问题快速入口：\n• 如何充值书币\n• 如何成为作者\n• 会员有哪些权益\n• 如何搜索小说";
        }

        if (containsAny(lowerMsg, "再见", "拜拜", "bye", "下次见", "走了")) {
            return "再见！祝您阅读愉快~ 🌸\n\n如有其他问题，随时欢迎回来咨询！\n\n" +
                   "💡 小贴士：您可以将本次会话中的重要信息截图保存哦~";
        }

        return null;
    }

    @Override
    public String matchKnowledge(String question) {
        if (question == null || question.trim().isEmpty()) {
            return "抱歉，我没有理解您的问题。请您重新描述一下，或者输入\"转人工\"联系人工客服。";
        }

        String lowerQuestion = question.toLowerCase().replaceAll("[,，。！？！?]", " ");

        LambdaQueryWrapper<AiKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiKnowledge::getStatus, 1)
                .orderByDesc(AiKnowledge::getPriority)
                .last("LIMIT 50");

        List<AiKnowledge> knowledgeList = knowledgeMapper.selectList(wrapper);

        AiKnowledge bestMatch = null;
        int bestScore = 0;

        for (AiKnowledge knowledge : knowledgeList) {
            // 使用增强版评分算法（支持同义词）
            int score = calculateEnhancedMatchScore(lowerQuestion, knowledge);
            if (score > bestScore) {
                bestScore = score;
                bestMatch = knowledge;
            }
        }

        if (bestMatch != null && bestScore >= 30) {
            bestMatch.setHitCount(bestMatch.getHitCount() + 1);
            knowledgeMapper.updateById(bestMatch);

            if (bestScore < 60 && bestMatch.getSimilarQuestions() != null) {
                try {
                    List<String> similar = objectMapper.readValue(bestMatch.getSimilarQuestions(),
                            new TypeReference<List<String>>() {});
                    if (!similar.isEmpty() && Math.random() < 0.3) {
                        return bestMatch.getAnswer() + "\n\n💡 您是否还想了解：" + similar.get(0) + "？";
                    }
                } catch (Exception ignored) {
                }
            }

            return bestMatch.getAnswer();
        }

        return generateFallbackResponse(question);
    }

    /**
     * 增强版匹配评分算法（支持同义词扩展）
     */
    private int calculateEnhancedMatchScore(String question, AiKnowledge knowledge) {
        int score = calculateMatchScore(question, knowledge);

        // 额外的同义词匹配加分
        String lowerKeyword = (knowledge.getQuestionKeywords() != null ?
                knowledge.getQuestionKeywords().toLowerCase() : "");
        String[] keywords = lowerKeyword.split("[,，\\s]+");

        for (String kw : keywords) {
            if (!kw.trim().isEmpty()) {
                // 检查同义词
                List<String> synonyms = SYNONYM_MAP.get(kw.trim());
                if (synonyms != null) {
                    for (String syn : synonyms) {
                        if (question.contains(syn.toLowerCase())) {
                            score += 15; // 同义词匹配加分
                            break;
                        }
                    }
                }

                // 反向检查：问题中的词是否是关键词的同义词
                for (Map.Entry<String, List<String>> entry : SYNONYM_MAP.entrySet()) {
                    if (entry.getValue().stream().anyMatch(s -> kw.contains(s) || s.contains(kw))) {
                        if (question.contains(entry.getKey())) {
                            score += 10;
                        }
                    }
                }
            }
        }

        return Math.min(score, 100);
    }

    @Override
    public List<String> getQuickReplies(String keyword) {
        List<AiQuickReply> allReplies = quickReplyMapper.selectList(
                new LambdaQueryWrapper<AiQuickReply>()
                        .eq(AiQuickReply::getStatus, 1)
                        .orderByAsc(AiQuickReply::getSortOrder)
        );

        List<String> result = allReplies.stream()
                .map(AiQuickReply::getKeyword)
                .filter(k -> k != null)
                .limit(5)
                .collect(Collectors.toList());
        return result;
    }

    private AiConversation getOrCreateConversation(String sessionId, Long userId) {
        LambdaQueryWrapper<AiConversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiConversation::getSessionId, sessionId)
                .eq(AiConversation::getUserId, userId);
        AiConversation conversation = conversationMapper.selectOne(wrapper);

        if (conversation == null) {
            conversation = new AiConversation();
            conversation.setUserId(userId);
            conversation.setSessionId(sessionId);
            conversation.setStatus(ConversationStatusEnum.ACTIVE.getCode());
            conversation.setIntentType("OTHER");
            conversation.setSource("USER");
            conversation.setStartTime(LocalDateTime.now());
            conversation.setCreatedTime(LocalDateTime.now());
            conversation.setUpdatedTime(LocalDateTime.now());
            conversationMapper.insert(conversation);
        }

        return conversation;
    }

    private AiConversation getConversationBySessionId(String sessionId, Long userId) {
        LambdaQueryWrapper<AiConversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiConversation::getSessionId, sessionId)
                .eq(AiConversation::getUserId, userId);
        return conversationMapper.selectOne(wrapper);
    }

    private void saveMessage(Long conversationId, String senderType, String content,
                            String messageType, String metadata) {
        String encryptedContent = aesEncryptUtil.encrypt(content);

        AiMessage message = new AiMessage();
        message.setConversationId(conversationId);
        message.setSenderType(senderType);
        message.setContent(encryptedContent);
        message.setEncrypted(1);
        message.setMessageType(messageType != null ? messageType : "TEXT");
        message.setMetadata(metadata);
        message.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    private void updateContext(String sessionId, String userMessage, String aiResponse) {
        String cacheKey = CONTEXT_KEY_PREFIX + sessionId;

        List<ChatMessage> context = redisCacheUtil.get(cacheKey, new TypeReference<List<ChatMessage>>() {});
        if (context == null) {
            context = new ArrayList<>();
        }

        ChatMessage userMsg = new ChatMessage();
        userMsg.setRole("user");
        userMsg.setContent(userMessage);
        userMsg.setTimestamp(System.currentTimeMillis());
        context.add(userMsg);

        ChatMessage aiMsg = new ChatMessage();
        aiMsg.setRole("assistant");
        aiMsg.setContent(aiResponse);
        aiMsg.setTimestamp(System.currentTimeMillis());
        context.add(aiMsg);

        while (context.size() > MAX_HISTORY_SIZE * 2) {
            context.remove(0);
        }

        redisCacheUtil.set(cacheKey, context, CONTEXT_EXPIRE_MINUTES, TimeUnit.MINUTES);
    }

    private boolean shouldTransfer(String message, String intent) {
        if ("TRANSFER".equals(intent)) {
            return true;
        }

        if (message != null) {
            String lowerMsg = message.toLowerCase();
            if (containsAny(lowerMsg, "转人工", "人工客服", "真人", "我要投诉", "非常不满意",
                    "严重问题", "紧急", "必须人工")) {
                return true;
            }
        }

        return false;
    }

    private ChatResponse handleTransfer(String sessionId, Long userId,
                                       AiConversation conversation, String userMessage) {
        String reason = "用户请求转人工: " + userMessage;
        boolean transferred = transferToAgent(sessionId, userId, reason);

        if (transferred) {
            return buildResponse(sessionId,
                    "好的，正在为您转接人工客服，请稍候...",
                    "TRANSFER", null, false);
        } else {
            return buildResponse(sessionId,
                    "抱歉，当前无人工客服在线。您的的问题已记录，我们会尽快处理。\n" +
                            "您可以继续描述您的问题，AI客服将尽力为您解答。",
                    "TEXT", getQuickReplies(null), true);
        }
    }

    private AiAgent findAvailableAgent() {
        LambdaQueryWrapper<AiAgent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiAgent::getStatus, 1)
                .orderByAsc(AiAgent::getCurrentConversations)
                .orderByDesc(AiAgent::getAvgRating)
                .last("LIMIT 1");

        List<AiAgent> agents = agentMapper.selectList(wrapper);
        for (AiAgent agent : agents) {
            if (agent.getCurrentConversations() < agent.getMaxConversations()) {
                return agent;
            }
        }
        return null;
    }

    private int calculateMatchScore(String question, AiKnowledge knowledge) {
        int score = 0;

        String lowerQuestion = question.toLowerCase();
        String lowerKeyword = (knowledge.getQuestionKeywords() != null ?
                knowledge.getQuestionKeywords().toLowerCase() : "");
        String lowerQ = knowledge.getQuestion().toLowerCase();

        String[] keywords = lowerKeyword.split("[,，\\s]+");
        for (String kw : keywords) {
            if (!kw.trim().isEmpty() && lowerQuestion.contains(kw.trim())) {
                score += 25;
            }
        }

        if (lowerQuestion.contains(lowerQ) || lowerQ.contains(lowerQuestion)) {
            score += 40;
        }

        String[] qWords = lowerQuestion.split("\\s+");
        int matchedWords = 0;
        for (String word : qWords) {
            if (word.length() > 2 && (lowerQ.contains(word) || lowerKeyword.contains(word))) {
                matchedWords++;
            }
        }
        score += Math.min(matchedWords * 10, 30);

        try {
            if (knowledge.getSimilarQuestions() != null) {
                List<String> similar = objectMapper.readValue(knowledge.getSimilarQuestions(),
                        new TypeReference<List<String>>() {});
                for (String sim : similar) {
                    if (sim.toLowerCase().contains(lowerQuestion) ||
                            lowerQuestion.contains(sim.toLowerCase())) {
                        score += 15;
                        break;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        return score;
    }

    /**
     * 增强版Fallback回复机制
     * 当无法匹配到明确答案时，提供更智能的建议和引导
     *
     * @param question      用户原始问题
     * @param contextHistory 对话历史（可为null）
     * @return 智能引导回复
     */
    private String generateEnhancedFallbackResponse(String question, List<ChatMessage> contextHistory) {
        // 基于问题内容的智能推测
        String lowerQuestion = question.toLowerCase();

        // 尝试识别用户可能想问的方向
        String detectedCategory = detectUserIntentCategory(lowerQuestion);
        StringBuilder response = new StringBuilder();

        if (detectedCategory != null) {
            response.append("💭 我猜测您可能想了解关于「").append(detectedCategory).append("」的问题，但我没能找到确切的答案。\n\n");
        } else {
            response.append(getRandomPoliteOpening());
            response.append("\n\n");
        }

        // 提供针对性的建议
        response.append("**您可以尝试以下方式**：\n\n");
        response.append("1️⃣ **换个说法**：用更简洁的关键词提问\n");
        response.append("2️⃣ **选择分类**：告诉我您想了解的具体方面\n");
        response.append("3️⃣ **转人工服务**：输入\"转人工\"联系专业客服\n\n");

        // 根据推测的分类提供相关热点问题
        response.append("**🔥 您可能想了解这些热门问题**：\n\n");

        List<String> suggestions = generateContextAwareSuggestions(detectedCategory, contextHistory);
        for (int i = 0; i < suggestions.size(); i++) {
            response.append("• ").append(suggestions.get(i)).append("\n");
        }

        response.append("\n💡 **温馨提示**：您可以直接复制上面的问题发送给我，我会给出详细解答！");

        return response.toString();
    }

    /**
     * 检测用户问题可能所属的分类
     */
    private String detectUserIntentCategory(String question) {
        // 账号相关
        if (containsAny(question, "账号", "注册", "登录", "密码", "用户", "冻结", "封号", "安全", "注销")) {
            return "账号安全";
        }
        // 充值支付相关
        if (containsAny(question, "充值", "支付", "付款", "钱", "退款", "书币", "发票", "余额", "花费")) {
            return "充值支付";
        }
        // 小说阅读相关
        if (containsAny(question, "小说", "书", "阅读", "看书", "章节", "购买", "订阅", "书架", "收藏", "历史", "下载")) {
            return "小说阅读";
        }
        // 作者相关
        if (containsAny(question, "作者", "写", "创作", "发布", "投稿", "入驻", "签约", "审核", "作品")) {
            return "作者入驻";
        }
        // 会员相关
        if (containsAny(question, "会员", "VIP", "vip", "权益", "特权", "优惠", "折扣", "开通")) {
            return "会员体系";
        }
        // 搜索推荐相关
        if (containsAny(question, "搜索", "找", "推荐", "好看", "热门", "排行", "分类", "类型")) {
            return "搜索推荐";
        }

        return null;
    }

    /**
     * 生成感知上下文的建议列表
     */
    private List<String> generateContextAwareSuggestions(String detectedCategory, List<ChatMessage> contextHistory) {
        List<String> suggestions = new ArrayList<>();

        // 基于检测到的分类提供建议
        if ("账号安全".equals(detectedCategory)) {
            suggestions.addAll(Arrays.asList(
                    "如何注册新账号？",
                    "忘记密码怎么找回？",
                    "账号被冻结如何解冻？",
                    "如何保护账号安全？",
                    "如何注销账号？"
            ));
        } else if ("充值支付".equals(detectedCategory)) {
            suggestions.addAll(Arrays.asList(
                    "如何充值书币？",
                    "书币的兑换比例是多少？",
                    "充值后可以退款吗？",
                    "如何申请发票？",
                    "支付失败了怎么办？"
            ));
        } else if ("小说阅读".equals(detectedCategory)) {
            suggestions.addAll(Arrays.asList(
                    "如何搜索想看的小说？",
                    "付费章节如何购买？",
                    "书架满了怎么办？",
                    "如何查看阅读历史？",
                    "支持离线下载阅读吗？"
            ));
        } else if ("作者入驻".equals(detectedCategory)) {
            suggestions.addAll(Arrays.asList(
                    "如何申请成为作者？",
                    "作者审核需要多久？",
                    "创作有哪些规范要求？",
                    "作者如何获得收益？",
                    "作品发布后如何推广？"
            ));
        } else if ("会员体系".equals(detectedCategory)) {
            suggestions.addAll(Arrays.asList(
                    "会员有哪些特权？",
                    "会员价格是多少？",
                    "如何开通会员？",
                    "会员可以退款吗？",
                    "会员到期后续费有优惠吗？"
            ));
        } else if ("搜索推荐".equals(detectedCategory)) {
            suggestions.addAll(Arrays.asList(
                    "如何搜索小说？",
                    "有哪些热门小说推荐？",
                    "小说都有哪些分类？",
                    "如何按作者搜索作品？",
                    "排行榜怎么看？"
            ));
        } else {
            // 默认通用建议
            suggestions.addAll(Arrays.asList(
                    "如何注册账号？",
                    "如何充值书币？",
                    "如何成为作者？",
                    "会员有哪些权益？",
                    "如何搜索小说？"
            ));
        }

        // 如果有上下文历史，避免重复建议已经讨论过的内容
        if (contextHistory != null && !contextHistory.isEmpty()) {
            Set<String> discussedTopics = extractDiscussedTopics(contextHistory);
            suggestions.removeIf(s -> discussedTopics.stream().anyMatch(topic -> s.toLowerCase().contains(topic)));
        }

        // 限制返回数量
        return suggestions.subList(0, Math.min(suggestions.size(), 5));
    }

    /**
     * 从对话历史中提取已讨论的话题
     */
    private Set<String> extractDiscussedTopics(List<ChatMessage> history) {
        Set<String> topics = new HashSet<>();
        for (ChatMessage msg : history) {
            String content = msg.getContent().toLowerCase();
            if (content.contains("注册")) topics.add("注册");
            if (content.contains("充值")) topics.add("充值");
            if (content.contains("作者")) topics.add("作者");
            if (content.contains("会员")) topics.add("会员");
            if (content.contains("搜索")) topics.add("搜索");
            if (content.contains("密码")) topics.add("密码");
            if (content.contains("退款")) topics.add("退款");
            if (content.contains("书架")) topics.add("书架");
        }
        return topics;
    }

    /**
     * 随机礼貌开场白
     */
    private String getRandomPoliteOpening() {
        List<String> openings = Arrays.asList(
                "抱歉，我没能完全理解您的问题。",
                "关于这个问题，让我来帮您查找相关信息...",
                "感谢您的提问，我来为您解答~",
                "好的，我来帮您看看这个问题..."
        );
        return openings.get(new Random().nextInt(openings.size()));
    }

    /**
     * 旧版Fallback回复（保留向后兼容）
     */
    private String generateFallbackResponse(String question) {
        return generateEnhancedFallbackResponse(question, null);
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private ChatResponse buildResponse(String sessionId, String message, String messageType,
                                       List<String> quickReplies, boolean canTransfer) {
        ChatResponse response = new ChatResponse();
        response.setSessionId(sessionId);
        response.setMessage(message);
        response.setMessageType(messageType != null ? messageType : "TEXT");
        response.setIntentType(detectIntent(message));
        response.setCanTransfer(canTransfer);
        response.setTimestamp(LocalDateTime.now());

        if (quickReplies != null && !quickReplies.isEmpty()) {
            List<ChatResponse.QuickReply> replies = quickReplies.stream()
                    .map(kw -> {
                        ChatResponse.QuickReply qr = new ChatResponse.QuickReply();
                        qr.setKeyword(kw);
                        return qr;
                    })
                    .collect(Collectors.toList());
            response.setQuickReplies(replies);
        }

        return response;
    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.novel.vo.AgentVO> getAgentList(int page, int size, Integer status) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<AiAgent> pageParam =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        LambdaQueryWrapper<AiAgent> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(AiAgent::getStatus, status);
        }
        wrapper.orderByDesc(AiAgent::getAvgRating);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<AiAgent> result = agentMapper.selectPage(pageParam, wrapper);

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.novel.vo.AgentVO> voPage =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size, result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toAgentVO).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public com.novel.vo.AgentVO getAgentDetail(Long agentId) {
        AiAgent agent = agentMapper.selectById(agentId);
        if (agent == null) return null;
        return toAgentVO(agent);
    }

    @Override
    public boolean updateAgentStatus(Long agentId, Integer status) {
        AiAgent agent = agentMapper.selectById(agentId);
        if (agent == null) return false;
        agent.setStatus(status);
        agent.setUpdatedTime(LocalDateTime.now());
        if (status == ConversationStatusEnum.ACTIVE.getCode()) {
            agent.setCurrentConversations(0);
        }
        agentMapper.updateById(agent);
        return true;
    }

    @Override
    @Transactional
    public boolean agentTakeover(Long agentId, com.novel.dto.AgentTakeoverDTO dto) {
        AiConversation conversation = conversationMapper.selectOne(
                new LambdaQueryWrapper<AiConversation>().eq(AiConversation::getSessionId, dto.getSessionId()));
        if (conversation == null || conversation.getStatus() == ConversationStatusEnum.TRANSFERRED.getCode()) {
            return false;
        }

        AiAgent agent = agentMapper.selectById(agentId);
        if (agent == null || agent.getStatus() != ConversationStatusEnum.ACTIVE.getCode()) {
            return false;
        }
        if (agent.getCurrentConversations() >= agent.getMaxConversations()) {
            return false;
        }

        conversation.setStatus(ConversationStatusEnum.TRANSFERRED.getCode());
        conversation.setAgentId(agentId);
        conversation.setSource("AGENT");
        conversationMapper.updateById(conversation);

        AiTransferLog transferLog = new AiTransferLog();
        transferLog.setConversationId(conversation.getId());
        transferLog.setFromSource("AI");
        transferLog.setToSource("AGENT");
        transferLog.setTransferReason(dto.getReason() != null ? dto.getReason() : "人工客服主动接管");
        transferLog.setAgentId(agentId);
        transferLog.setTransferTime(LocalDateTime.now());
        transferLogMapper.insert(transferLog);

        agent.setCurrentConversations(agent.getCurrentConversations() + 1);
        agentMapper.updateById(agent);

        saveMessage(conversation.getId(), "SYSTEM",
                "客服 " + agent.getAgentName() + " 已接管您的会话，将为您提供专属服务。",
                "TRANSFER", null);

        return true;
    }

    @Override
    @Transactional
    public boolean agentSendMessage(Long agentId, String sessionId, String content) {
        AiConversation conversation = conversationMapper.selectOne(
                new LambdaQueryWrapper<AiConversation>().eq(AiConversation::getSessionId, sessionId));
        if (conversation == null) return false;
        if (!agentId.equals(conversation.getAgentId())) return false;

        saveMessage(conversation.getId(), "AGENT", content, "TEXT", null);
        return true;
    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.novel.vo.ConversationVO> getAgentConversations(
            Long agentId, int page, int size, Integer status) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<AiConversation> pageParam =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        LambdaQueryWrapper<AiConversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiConversation::getAgentId, agentId);
        if (status != null) {
            wrapper.eq(AiConversation::getStatus, status);
        }
        wrapper.orderByDesc(AiConversation::getUpdatedTime);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<AiConversation> result = conversationMapper.selectPage(pageParam, wrapper);

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.novel.vo.ConversationVO> voPage =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size, result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toConversationVO).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    @Transactional
    public boolean submitSatisfaction(String sessionId, Long userId, com.novel.dto.SatisfactionDTO dto) {
        AiConversation conversation = getConversationBySessionId(sessionId, userId);
        if (conversation == null) return false;

        conversation.setRating(dto.getRating());
        conversationMapper.updateById(conversation);

        if (conversation.getAgentId() != null) {
            AiAgent agent = agentMapper.selectById(conversation.getAgentId());
            if (agent != null) {
                int totalServed = agent.getTotalServed();
                double currentAvg = agent.getAvgRating().doubleValue();
                double newAvg = (currentAvg * totalServed + dto.getRating()) / (totalServed + 1);
                agent.setAvgRating(java.math.BigDecimal.valueOf(newAvg));
                agent.setTotalServed(totalServed + 1);
                agentMapper.updateById(agent);
            }
        }

        if (dto.getComment() != null && !dto.getComment().trim().isEmpty()) {
            saveMessage(conversation.getId(), "USER",
                    "[满意度反馈] 评分:" + dto.getRating() + "星 " + (dto.getTags() != null ? "标签:" + dto.getTags() + " " : "")
                            + dto.getComment(),
                    "FEEDBACK", null);
        }

        return true;
    }

    @Override
    public com.novel.vo.ServiceQualityVO getServiceQuality(String startDate, String endDate) {
        LambdaQueryWrapper<AiConversation> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(AiConversation::getCreatedTime, java.time.LocalDate.parse(startDate).atStartOfDay());
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(AiConversation::getCreatedTime, java.time.LocalDate.parse(endDate).atTime(23, 59, 59));
        }

        List<AiConversation> conversations = conversationMapper.selectList(wrapper);
        long total = conversations.size();
        long aiCount = conversations.stream().filter(c -> "AI".equals(c.getSource())).count();
        long agentCount = conversations.stream().filter(c -> "AGENT".equals(c.getSource())).count();

        long aiResolved = conversations.stream()
                .filter(c -> "AI".equals(c.getSource()) && c.getStatus() == ConversationStatusEnum.CLOSED.getCode() && c.getRating() != null && c.getRating() >= 4)
                .count();
        long transferred = conversations.stream()
                .filter(c -> c.getAgentId() != null)
                .count();

        double aiResolutionRate = aiCount > 0 ? (double) aiResolved / aiCount * 100 : 0;
        double transferRate = total > 0 ? (double) transferred / total * 100 : 0;

        java.math.BigDecimal avgAiRating = java.math.BigDecimal.ZERO;
        java.math.BigDecimal avgAgentRating = java.math.BigDecimal.ZERO;
        java.math.BigDecimal overallRating = java.math.BigDecimal.ZERO;

        java.util.OptionalDouble aiRatings = conversations.stream()
                .filter(c -> "AI".equals(c.getSource()) && c.getRating() != null)
                .mapToInt(AiConversation::getRating)
                .average();
        if (aiRatings.isPresent()) {
            avgAiRating = java.math.BigDecimal.valueOf(aiRatings.getAsDouble());
        }

        java.util.OptionalDouble agentRatings = conversations.stream()
                .filter(c -> "AGENT".equals(c.getSource()) && c.getRating() != null)
                .mapToInt(AiConversation::getRating)
                .average();
        if (agentRatings.isPresent()) {
            avgAgentRating = java.math.BigDecimal.valueOf(agentRatings.getAsDouble());
        }

        java.util.OptionalDouble allRatings = conversations.stream()
                .filter(c -> c.getRating() != null)
                .mapToInt(AiConversation::getRating)
                .average();
        if (allRatings.isPresent()) {
            overallRating = java.math.BigDecimal.valueOf(allRatings.getAsDouble());
        }

        long satisfactionCount = conversations.stream()
                .filter(c -> c.getRating() != null && c.getRating() >= 4)
                .count();

        return com.novel.vo.ServiceQualityVO.builder()
                .totalConversations(total)
                .aiConversations(aiCount)
                .agentConversations(agentCount)
                .aiResolutionRate(Math.round(aiResolutionRate * 100.0) / 100.0)
                .transferRate(Math.round(transferRate * 100.0) / 100.0)
                .avgAiRating(avgAiRating.setScale(2, java.math.RoundingMode.HALF_UP))
                .avgAgentRating(avgAgentRating.setScale(2, java.math.RoundingMode.HALF_UP))
                .overallRating(overallRating.setScale(2, java.math.RoundingMode.HALF_UP))
                .avgResponseTime(0)
                .totalSatisfaction(satisfactionCount)
                .build();
    }

    private com.novel.vo.AgentVO toAgentVO(AiAgent agent) {
        return com.novel.vo.AgentVO.builder()
                .id(agent.getId())
                .userId(agent.getUserId())
                .agentName(agent.getAgentName())
                .avatar(agent.getAvatar())
                .status(agent.getStatus())
                .maxConversations(agent.getMaxConversations())
                .currentConversations(agent.getCurrentConversations())
                .totalServed(agent.getTotalServed())
                .avgRating(agent.getAvgRating())
                .createdTime(agent.getCreatedTime())
                .build();
    }

    private com.novel.vo.ConversationVO toConversationVO(AiConversation c) {
        com.novel.vo.ConversationVO vo = new com.novel.vo.ConversationVO();
        vo.setSessionId(c.getSessionId());
        vo.setStatus(c.getStatus());
        vo.setIntentType(c.getIntentType());
        vo.setSource(c.getSource());
        vo.setRating(c.getRating());
        vo.setStartTime(c.getStartTime());
        vo.setEndTime(c.getEndTime());
        return vo;
    }
}

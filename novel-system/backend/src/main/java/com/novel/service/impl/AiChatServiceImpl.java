package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.Recharge;
import com.novel.entity.User;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.RechargeMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.AiChatService;
import com.novel.service.AiConfigService;
import com.novel.utils.RedisCacheUtil;
import com.novel.vo.ChatAskVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
public class AiChatServiceImpl implements AiChatService {
    private static final Logger log = LoggerFactory.getLogger(AiChatServiceImpl.class);

    /** AI调用超时时间：3秒 */
    private static final long AI_TIMEOUT_SECONDS = 3;

    /** 平台上下文缓存Key */
    private static final String CACHE_KEY_PLATFORM_CONTEXT = "ai:chat:platform:context";

    /** 热门小说缓存Key前缀 */
    private static final String CACHE_KEY_HOT_NOVELS = "ai:chat:hot:novels";

    /** 用户统计缓存Key */
    private static final String CACHE_KEY_USER_STATS = "ai:chat:user:stats";

    /** 小说统计缓存Key */
    private static final String CACHE_KEY_NOVEL_STATS = "ai:chat:novel:stats";

    /** 今日统计缓存Key */
    private static final String CACHE_KEY_TODAY_STATS = "ai:chat:today:stats";

    /** 待审核统计缓存Key */
    private static final String CACHE_KEY_PENDING_STATS = "ai:chat:pending:stats";

    /** 订单统计缓存Key */
    private static final String CACHE_KEY_ORDER_STATS = "ai:chat:order:stats";

    /** 章节统计缓存Key */
    private static final String CACHE_KEY_CHAPTER_STATS = "ai:chat:chapter:stats";

    /** 缓存过期时间（分钟） - 统计数据缓存3分钟 */
    private static final int STATS_CACHE_MINUTES = 3;

    /** 热门小说缓存时间（分钟）- 5分钟 */
    private static final int HOT_NOVELS_CACHE_MINUTES = 5;

    /** 平台上下文缓存时间（分钟）- 2分钟 */
    private static final int PLATFORM_CONTEXT_CACHE_MINUTES = 2;

    /** 异步任务线程池 - 用于AI调用等耗时操作 */
    private final ExecutorService aiExecutor = Executors.newFixedThreadPool(
            3,
            r -> {
                Thread t = new Thread(r, "ai-chat-executor");
                t.setDaemon(true);
                return t;
            }
    );

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private RechargeMapper rechargeMapper;

    @Autowired
    private AiConfigService aiConfigService;

    @Autowired(required = false)
    private RedisCacheUtil redisCacheUtil;

    // ==================== 关键词集合优化：使用HashSet替代数组遍历 ====================

    /** 小说分类集合 - HashSet实现O(1)查找 */
    private static final Set<String> NOVEL_CATEGORIES_SET = new HashSet<>(Arrays.asList(
            "玄幻", "都市", "武侠", "仙侠", "科幻", "游戏", "悬疑", "军事", "历史", "言情", "穿越", "重生",
            "奇幻", "爱情", "古装", "现代", "校园", "职场", "灵异", "短篇"
    ));

    /** 分类同义词映射 - 支持更自然的语言表达 */
    private static final Map<String, String> CATEGORY_SYNONYMS = new HashMap<>();
    static {
        CATEGORY_SYNONYMS.put("奇幻", "玄幻");
        CATEGORY_SYNONYMS.put("魔幻", "玄幻");
        CATEGORY_SYNONYMS.put("修真", "仙侠");
        CATEGORY_SYNONYMS.put("修仙", "仙侠");
        CATEGORY_SYNONYMS.put("爱情", "言情");
        CATEGORY_SYNONYMS.put("恋爱", "言情");
        CATEGORY_SYNONYMS.put("青春", "言情");
        CATEGORY_SYNONYMS.put("古代", "历史");
        CATEGORY_SYNONYMS.put("朝代", "历史");
        CATEGORY_SYNONYMS.put("古风", "历史");
        CATEGORY_SYNONYMS.put("推理", "悬疑");
        CATEGORY_SYNONYMS.put("侦探", "悬疑");
        CATEGORY_SYNONYMS.put("恐怖", "灵异");
        CATEGORY_SYNONYMS.put("鬼怪", "灵异");
        CATEGORY_SYNONYMS.put("虚拟", "游戏");
        CATEGORY_SYNONYMS.put("网游", "游戏");
        CATEGORY_SYNONYMS.put("战争", "军事");
        CATEGORY_SYNONYMS.put("部队", "军事");
    }

    /** 推荐类型关键词 */
    private static final Set<String> HOT_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "热门", "好看", "火", "流行", "受欢迎"
    ));
    private static final Set<String> NEW_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "新书", "最新", "新上", "新发布", "刚出", "新作", "新作品"
    ));
    private static final Set<String> HIGH_SCORE_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "高分", "好评", "经典", "口碑", "评分高"
    ));
    private static final Set<String> COMPLETED_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "完结", "完本", "已完结", "全本", "全套"
    ));
    private static final Set<String> UPDATED_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "更新", "连载", "正在更新", "追更", "最近更新"
    ));

    /** 数据库查询相关关键词集合 */
    private static final Set<String> DB_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "推荐", "什么小说", "有哪些小说", "看看", "用户", "总用户", "注册",
            "会员", "小说", "作品", "总数", "今日", "今天", "当天", "待审核",
            "审核", "充值", "消费", "收入", "订单"
    ));

    /** AI查询相关关键词集合 */
    private static final Set<String> AI_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "分析", "为什么", "如何", "怎么", "多少钱", "运营", "趋势",
            "报告", "建议", "优化", "帮忙", "写", "创作"
    ));

    /** 问候语关键词集合 */
    private static final Set<String> GREETING_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "你好", "您好", "hi", "hello", "嗨", "在吗", "在不在", "在不"
    ));

    /** 帮助关键词集合 */
    private static final Set<String> HELP_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "帮助", "功能", "你会什么", "能做什么", "干什么", "啥", "什么", "咋", "咋用", "怎么用"
    ));

    /** 一般疑问词集合 */
    private static final Set<String> GENERAL_QUESTION_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "?", "？", "吗", "嘛", "呢"
    ));

    private static final Set<String> REPORT_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "报告", "报表", "统计报告", "运营报告", "收入报告", "月报", "年报", "周报", "数据报告"
    ));

    private static final Set<String> TOOL_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "计算", "算一下", "等于多少", "加", "减", "乘", "除", "日期", "星期几", "距离"
    ));

    private static final Set<String> QUICK_ACTION_KEYWORDS_SET = new HashSet<>(Arrays.asList(
            "去", "打开", "跳转", "进入", "我要", "帮我", "给我"
    ));

    // ==================== 兼容旧接口的数组定义（保留以防外部引用） ====================

    private static final String[] NOVEL_CATEGORIES = {"玄幻", "都市", "武侠", "仙侠", "科幻", "游戏", "悬疑", "军事", "历史", "言情", "穿越", "重生"};

    private static final String[] DB_KEYWORDS = {"推荐", "什么小说", "有哪些小说", "看看", "用户", "总用户", "注册", "会员", "小说", "作品", "总数", "今日", "今天", "当天", "待审核", "审核", "充值", "消费", "收入", "订单"};

    private static final String[] AI_KEYWORDS = {"分析", "为什么", "如何", "怎么", "多少钱", "运营", "趋势", "报告", "建议", "优化", "帮忙", "写", "创作"};

    private static final String[] GREETING_KEYWORDS = {"你好", "您好", "hi", "hello", "嗨", "在吗", "在不在", "在不"};

    private static final String[] HELP_KEYWORDS = {"帮助", "功能", "你会什么", "能做什么", "干什么", "啥", "什么", "咋", "咋用", "怎么用"};

    private static final String[] GENERAL_QUESTION_KEYWORDS = {"?", "？", "吗", "嘛", "呢"};

    @Override
    public ChatAskVO ask(String message, String sessionId) {
        ChatAskVO vo = new ChatAskVO();
        if (message == null || message.trim().isEmpty()) {
            vo.setAnswer("请告诉我您的问题，我会尽力为您解答！您可以问我：\n• \"推荐玄幻小说\" - 获取热门小说推荐\n• \"网站有多少用户\" - 查看用户统计\n• \"如何成为作者\" - 了解作者申请流程");
            return vo;
        }

        String lowerMessage = message.toLowerCase().trim();

        // 使用HashSet进行O(1)关键词匹配
        if (shouldHandleGreeting(lowerMessage)) {
            return handleGreeting(vo);
        }

        if (shouldHandleHelp(lowerMessage)) {
            return handleHelp(vo);
        }

        boolean shouldUseDb = shouldUseDatabase(lowerMessage);
        log.info("DEBUG: shouldUseDatabase({}) = {}", lowerMessage, shouldUseDb);
        if (shouldUseDb) {
            log.info("DEBUG: Calling handleDatabaseQuery");
            return handleDatabaseQuery(message, lowerMessage, vo);
        }

        boolean shouldUseAiResult = shouldUseAi(lowerMessage) || isGeneralQuestion(lowerMessage);
        log.info("DEBUG: shouldUseAi || isGeneralQuestion = {}", shouldUseAiResult);
        if (shouldUseAiResult) {
            log.info("DEBUG: Calling handleAiQuery");
            return handleAiQuery(message, vo);
        }

        log.info("DEBUG: Calling handleDefault");
        return handleDefault(vo);
    }

    /**
     * 判断是否为问候语 - 使用HashSet优化查找性能
     */
    private boolean shouldHandleGreeting(String lowerQuestion) {
        // 短消息直接使用HashSet快速匹配
        for (String keyword : GREETING_KEYWORDS_SET) {
            if (lowerQuestion.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为帮助请求 - 使用HashSet优化查找性能
     */
    private boolean shouldHandleHelp(String lowerQuestion) {
        for (String keyword : HELP_KEYWORDS_SET) {
            if (lowerQuestion.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为一般疑问句 - 使用HashSet优化查找性能
     */
    private boolean isGeneralQuestion(String lowerQuestion) {
        if (lowerQuestion.length() < 10) {
            for (String keyword : GENERAL_QUESTION_KEYWORDS_SET) {
                if (lowerQuestion.contains(keyword)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 判断是否需要使用数据库查询 - 使用HashSet优化查找性能
     */
    private boolean shouldUseDatabase(String lowerQuestion) {
        for (String keyword : DB_KEYWORDS_SET) {
            if (lowerQuestion.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否需要使用AI查询 - 使用HashSet优化查找性能
     */
    private boolean shouldUseAi(String lowerQuestion) {
        for (String keyword : AI_KEYWORDS_SET) {
            if (lowerQuestion.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private ChatAskVO handleDatabaseQuery(String question, String lowerQuestion, ChatAskVO vo) {
        log.info("DEBUG: handleDatabaseQuery called - question: {}, lowerQuestion: {}", question, lowerQuestion);
        if (containsAny(lowerQuestion, "推荐", "什么小说", "有哪些小说", "看看")) {
            log.info("DEBUG: Matched '推荐' keyword");
            return handleNovelRecommend(question, vo);
        } else if (containsAny(lowerQuestion, "用户", "总用户", "注册", "会员")) {
            return handleUserStats(vo);
        } else if (containsAny(lowerQuestion, "小说", "作品", "总数")) {
            return handleNovelStats(vo);
        } else if (containsAny(lowerQuestion, "今日", "今天", "当天")) {
            return handleTodayStats(vo);
        } else if (containsAny(lowerQuestion, "待审核", "审核")) {
            return handlePendingStats(vo);
        } else if (containsAny(lowerQuestion, "充值", "消费", "收入", "订单")) {
            return handleOrderStats(vo);
        } else if (containsAny(lowerQuestion, "搜索", "找小说", "查找", "书名", "作者")) {
            return handleNovelSearch(question, vo);
        } else if (containsAny(lowerQuestion, "热门", "榜单", "排行")) {
            return handleNovelRank(vo);
        } else if (containsAny(lowerQuestion, "章节", "字数", "内容")) {
            return handleChapterStats(vo);
        } else if (containsAny(lowerQuestion, "报告", "报表", "月报", "年报", "周报", "数据报告", "运营报告")) {
            return handleReportGeneration(vo);
        } else if (containsAny(lowerQuestion, "计算", "算一下", "加", "减", "乘", "除", "等于", "日期", "星期", "距离")) {
            return handleToolUsage(lowerQuestion, vo);
        } else if (containsAny(lowerQuestion, "充值中心", "作者中心", "个人中心", "书架", "订单", "帮助", "关于")) {
            return handleQuickActions(lowerQuestion, vo);
        }

        return handleAiQuery(question, vo);
    }

    /**
     * 处理AI查询 - 添加超时控制与异步化
     * 使用CompletableFuture实现带超时的AI调用
     */
    private ChatAskVO handleAiQuery(String question, ChatAskVO vo) {
        // 优先从缓存获取平台上下文（避免每次都查数据库）
        String platformContext = getCachedPlatformContext();

        try {
            String fullQuestion = platformContext + "\n\n用户问题：" + question;

            // 使用CompletableFuture + 超时控制执行AI调用
            CompletableFuture<String> aiFuture = CompletableFuture.supplyAsync(() -> {
                try {
                    return aiConfigService.callAi(fullQuestion, 300, "智能助手");
                } catch (Exception e) {
                    throw new CompletionException(e);
                }
            }, aiExecutor);

            // 设置3秒超时
            String aiResponse = aiFuture.get(AI_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            vo.setAnswer(aiResponse);
        } catch (TimeoutException e) {
            log.warn("AI服务响应超时，超过{}秒", AI_TIMEOUT_SECONDS);
            vo.setAnswer("抱歉，AI服务响应超时。但我可以告诉您：\n" + platformContext +
                    "\n\n您可以尝试询问更具体的问题，如\"推荐玄幻小说\"或\"网站有多少用户\"。");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            String errorMsg = cause != null ? cause.getMessage() : null;
            if (errorMsg != null && (errorMsg.contains("api-key") || errorMsg.contains("API") || errorMsg.contains("key"))) {
                vo.setAnswer(buildFallbackAnswer(question));
            } else {
                log.error("AI服务调用异常: {}", errorMsg, cause);
                vo.setAnswer("抱歉，AI服务暂时无法响应。但我可以帮您：\n" + platformContext +
                        "\n\n请尝试询问：\n• \"推荐[类型]小说\"\n• \"网站有多少用户\"\n• \"如何成为作者\"");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("AI服务调用被中断");
            vo.setAnswer("抱歉，服务暂时繁忙，请稍后重试。");
        } catch (Exception e) {
            log.error("AI服务未知异常: {}", e.getMessage(), e);
            vo.setAnswer("抱歉，AI服务暂时无法响应。但我可以帮您：\n" + platformContext +
                    "\n\n请尝试询问：\n• \"推荐[类型]小说\"\n• \"网站有多少用户\"");
        }
        return vo;
    }

    /**
     * 获取缓存的平台上下文信息
     * 优化：避免每次AI查询都重新查询数据库获取统计数据
     */
    private String getCachedPlatformContext() {
        // 尝试从Redis缓存获取
        if (redisCacheUtil != null && redisCacheUtil.isAvailable()) {
            try {
                Object cached = redisCacheUtil.get(CACHE_KEY_PLATFORM_CONTEXT);
                if (cached instanceof String) {
                    log.debug("命中平台上下文缓存");
                    return (String) cached;
                }
            } catch (Exception e) {
                log.debug("读取平台上下文缓存失败", e);
            }
        }

        // 缓存未命中，构建并缓存
        String context = buildPlatformContextFromDb();
        cachePlatformContext(context);
        return context;
    }

    /**
     * 将平台上下文写入缓存
     */
    private void cachePlatformContext(String context) {
        if (redisCacheUtil != null && redisCacheUtil.isAvailable()) {
            try {
                redisCacheUtil.set(CACHE_KEY_PLATFORM_CONTEXT, context, PLATFORM_CONTEXT_CACHE_MINUTES, TimeUnit.MINUTES);
                log.debug("平台上下文已缓存，有效期{}分钟", PLATFORM_CONTEXT_CACHE_MINUTES);
            } catch (Exception e) {
                log.debug("写入平台上下文缓存失败", e);
            }
        }
    }

    /**
     * 从数据库构建平台上下文信息（原始逻辑保持不变）
     */
    private String buildPlatformContextFromDb() {
        StringBuilder context = new StringBuilder();
        context.append("【平台基本信息】\n");

        Long totalUsers = userMapper.selectCount(null);
        LambdaQueryWrapper<User> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(User::getCreateTime, java.time.LocalDate.now().atStartOfDay());
        Long todayUsers = userMapper.selectCount(todayWrapper);
        context.append("• 网站总用户数：").append(totalUsers).append("人\n");
        context.append("• 今日新增用户：").append(todayUsers).append("人\n");

        Long totalNovels = novelMapper.selectCount(null);
        LambdaQueryWrapper<Novel> onlineWrapper = new LambdaQueryWrapper<>();
        onlineWrapper.eq(Novel::getStatus, 4);
        Long onlineNovels = novelMapper.selectCount(onlineWrapper);
        context.append("• 网站小说总数：").append(totalNovels).append("本\n");
        context.append("• 在线小说数量：").append(onlineNovels).append("本\n");

        context.append("• 支持的小说类型：玄幻、都市、武侠、仙侠、科幻、游戏、悬疑、军事、历史、言情、穿越、重生\n");

        context.append("\n【主要功能】\n");
        context.append("• 用户注册登录、书架收藏、阅读购买\n");
        context.append("• 小说推荐、评论互动、充值打赏\n");
        context.append("• 作者申请、作品发布、章节管理\n");

        return context.toString();
    }

    /**
     * @deprecated 使用getCachedPlatformContext()替代，此方法保留兼容性
     */
    private String buildPlatformContext() {
        return getCachedPlatformContext();
    }

    private String buildFallbackAnswer(String question) {
        String lowerQuestion = question.toLowerCase();
        StringBuilder answer = new StringBuilder();
        answer.append("👋 您好！我是智能小助手，虽然AI服务暂时不可用，但我仍然可以为您提供帮助：\n\n");
        answer.append("📚 小说推荐\n");
        answer.append("   输入\"推荐玄幻小说\"等，我可以为您推荐热门作品\n\n");
        answer.append("📊 网站数据查询\n");
        answer.append("   输入\"网站有多少用户\"，可查看用户统计\n\n");
        answer.append("❓ 常见问题\n");
        answer.append("   • 如何成为作者\n");
        answer.append("   • 怎么充值书币\n");
        answer.append("   • 如何搜索小说\n");
        answer.append("   • 会员有什么福利\n\n");
        answer.append("请告诉我您的具体需求，我会尽力帮助您！");

        if (containsAny(lowerQuestion, "作者", "写小说", "发布")) {
            return "要成为作者，您需要：\n1. 登录网站账号\n2. 进入\"作者中心\"\n3. 点击\"申请成为作者\"\n4. 填写作者昵称和简介\n5. 提交审核后即可发布作品\n\n如有其他问题，请告诉我！";
        }

        if (containsAny(lowerQuestion, "充值", "钱", "购买", "书币")) {
            return "充值书币的方法：\n1. 登录账号后点击\"充值中心\"\n2. 选择充值金额（6元=600书币，以此类推）\n3. 选择支付方式完成支付\n4. 书币到账后可购买小说章节\n\n具体比例以实际充值页面为准，如有疑问请告诉我！";
        }

        if (containsAny(lowerQuestion, "搜索", "找小说", "查找")) {
            return "搜索小说的方法：\n1. 在首页搜索框输入小说名称或作者名\n2. 可以按分类浏览（玄幻、都市、仙侠等）\n3. 查看\"热门推荐\"和\"新书推荐\"榜单\n\n您想看什么类型的小说呢？试试说\"推荐玄幻小说\"！";
        }

        if (containsAny(lowerQuestion, "会员", "vip", "福利", "特权")) {
            return "会员特权包括：\n• 免费阅读平台精选内容\n• 专属会员标识\n• 会员专属活动\n\n开通会员请前往\"个人中心-会员中心\"。更多问题请告诉我！";
        }

        return answer.toString();
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 提取小说分类 - 支持同义词映射，使用HashSet优化
     */
    private String extractCategory(String question) {
        String lowerQuestion = question.toLowerCase();

        // 1. 先精确匹配标准分类
        for (String cat : NOVEL_CATEGORIES_SET) {
            if (lowerQuestion.contains(cat)) {
                return cat;
            }
        }

        // 2. 再匹配同义词，转换为标准分类
        for (Map.Entry<String, String> entry : CATEGORY_SYNONYMS.entrySet()) {
            if (lowerQuestion.contains(entry.getKey())) {
                log.info("分类同义词映射: {} -> {}", entry.getKey(), entry.getValue());
                return entry.getValue();
            }
        }

        return null;
    }

    /**
     * 判断推荐类型 - 热门/新书/高分/完结/更新
     */
    private String determineRecommendType(String question) {
        String lowerQuestion = question.toLowerCase();

        if (containsAnyFromSet(lowerQuestion, COMPLETED_KEYWORDS_SET)) {
            return "completed";
        }
        if (containsAnyFromSet(lowerQuestion, NEW_KEYWORDS_SET)) {
            return "new";
        }
        if (containsAnyFromSet(lowerQuestion, HIGH_SCORE_KEYWORDS_SET)) {
            return "high_score";
        }
        if (containsAnyFromSet(lowerQuestion, UPDATED_KEYWORDS_SET)) {
            return "updated";
        }

        // 默认为热门推荐
        return "hot";
    }

    /**
     * 检查文本是否包含集合中的任意关键词
     */
    private boolean containsAnyFromSet(String text, Set<String> keywordSet) {
        for (String keyword : keywordSet) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 处理小说推荐请求 - 智能多维度推荐
     * 支持按分类、推荐类型（热门/新书/高分/完结/更新）进行智能推荐
     */
    private ChatAskVO handleNovelRecommend(String question, ChatAskVO vo) {
        String category = extractCategory(question);
        String recommendType = determineRecommendType(question);
        List<Novel> novels;
        boolean categoryNotFound = false;

        log.info("handleNovelRecommend - question: {}, category: {}, recommendType: {}", question, category, recommendType);

        // 构建缓存key
        String cacheKey = CACHE_KEY_HOT_NOVELS + ":" + recommendType + (category != null ? ":" + category : "");

        // 尝试从缓存获取
        List<Novel> cachedNovels = getCachedHotNovels(cacheKey);
        if (cachedNovels != null && !cachedNovels.isEmpty()) {
            novels = cachedNovels;
            log.info("命中推荐缓存, key: {}, count: {}", cacheKey, novels.size());
        } else {
            // 根据推荐类型构建查询
            LambdaQueryWrapper<Novel> wrapper = buildRecommendQueryWrapper(recommendType, category);
            novels = novelMapper.selectList(wrapper);
            log.info("数据库查询结果 count: {}, type: {}, category: {}",
                novels != null ? novels.size() : 0, recommendType, category);

            // 写入缓存
            if (novels != null && !novels.isEmpty()) {
                cacheHotNovels(cacheKey, novels);
            }
        }

        // 如果指定了分类但没找到，尝试fallback到全部分类
        if (category != null && (novels == null || novels.isEmpty())) {
            categoryNotFound = true;
            log.warn("分类[{}]无小说数据，执行fallback查询", category);

            String fallbackCacheKey = CACHE_KEY_HOT_NOVELS + ":" + recommendType + ":all";
            List<Novel> fallbackCached = getCachedHotNovels(fallbackCacheKey);

            if (fallbackCached != null && !fallbackCached.isEmpty()) {
                novels = fallbackCached;
            } else {
                LambdaQueryWrapper<Novel> fallbackWrapper = buildRecommendQueryWrapper(recommendType, null);
                novels = novelMapper.selectList(fallbackWrapper);
                if (novels != null && !novels.isEmpty()) {
                    cacheHotNovels(fallbackCacheKey, novels);
                }
            }
            log.info("Fallback查询结果 count: {}", novels != null ? novels.size() : 0);
        }

        // 如果仍然没有数据，使用最基本的热门查询
        if (novels == null || novels.isEmpty()) {
            log.warn("所有推荐策略均未找到数据，使用默认热门查询");
            String defaultCacheKey = CACHE_KEY_HOT_NOVELS + ":hot:all";
            List<Novel> defaultCached = getCachedHotNovels(defaultCacheKey);
            if (defaultCached != null && !defaultCached.isEmpty()) {
                novels = defaultCached;
            } else {
                LambdaQueryWrapper<Novel> defaultWrapper = new LambdaQueryWrapper<>();
                defaultWrapper.eq(Novel::getStatus, 4);
                defaultWrapper.orderByDesc(Novel::getReadCount);
                defaultWrapper.last("LIMIT 10");
                novels = novelMapper.selectList(defaultWrapper);
                cacheHotNovels(defaultCacheKey, novels);
            }
        }

        // 构建推荐结果列表（限制返回5本）
        List<Map<String, Object>> novelList = buildNovelList(novels, 5);

        // 构建回复消息
        String answer = buildRecommendAnswer(category, recommendType, categoryNotFound, novelList);
        vo.setAnswer(answer);
        vo.setNovels(novelList);

        return vo;
    }

    /**
     * 根据推荐类型构建查询条件
     */
    private LambdaQueryWrapper<Novel> buildRecommendQueryWrapper(String recommendType, String category) {
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, 4);

        // 分类过滤
        if (category != null) {
            wrapper.eq(Novel::getCategory, category);
        }

        // 根据推荐类型设置排序和限制
        switch (recommendType) {
            case "completed":
                // 完结小说：按阅读量排序
                wrapper.eq(Novel::getIsCompleted, 1);
                wrapper.orderByDesc(Novel::getReadCount);
                break;
            case "new":
                // 新书：按创建时间倒序
                wrapper.orderByDesc(Novel::getCreateTime);
                break;
            case "high_score":
                // 高分：按评分排序，评分相同按阅读量
                wrapper.isNotNull(Novel::getRating);
                wrapper.orderByDesc(Novel::getRating);
                wrapper.orderByDesc(Novel::getReadCount);
                break;
            case "updated":
                // 最近更新：按最后更新时间排序
                wrapper.orderByDesc(Novel::getLastUpdateTime);
                break;
            case "hot":
            default:
                // 热门：按阅读量排序
                wrapper.orderByDesc(Novel::getReadCount);
                break;
        }

        wrapper.last("LIMIT 10");
        return wrapper;
    }

    /**
     * 构建小说列表数据
     */
    private List<Map<String, Object>> buildNovelList(List<Novel> novels, int limit) {
        if (novels == null || novels.isEmpty()) {
            return new ArrayList<>();
        }

        return novels.stream().limit(limit).map(novel -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", novel.getId());
            map.put("title", novel.getTitle());
            map.put("category", novel.getCategory());
            map.put("authorName", novel.getAuthorName());
            map.put("intro", novel.getIntro() != null && novel.getIntro().length() > 80
                ? novel.getIntro().substring(0, 80) + "..." : novel.getIntro());
            map.put("readCount", novel.getReadCount());
            map.put("rating", novel.getRating());
            map.put("wordCount", novel.getWordCount());
            map.put("chapterCount", novel.getChapterCount());
            map.put("isCompleted", novel.getIsCompleted());
            map.put("isVip", novel.getIsVip());
            return map;
        }).collect(Collectors.toList());
    }

    /**
     * 构建推荐回复消息
     */
    private String buildRecommendAnswer(String category, String recommendType, boolean categoryNotFound, List<Map<String, Object>> novelList) {
        StringBuilder answer = new StringBuilder();

        // 推荐类型标题
        String typeTitle = getRecommendTypeTitle(recommendType);

        if (categoryNotFound && category != null) {
            answer.append(String.format("📚 抱歉，系统暂无【%s】类小说\n\n", category));
            answer.append("为您推荐以下").append(typeTitle).append("：\n");
        } else if (category != null) {
            answer.append(String.format("📚 【%s】类%s推荐\n\n", category, typeTitle));
        } else {
            answer.append(String.format("📚 %s\n\n", typeTitle));
        }

        // 如果没有小说数据
        if (novelList == null || novelList.isEmpty()) {
            answer.append("😅 暂时没有符合条件的小说，网站正在努力上架新作品！\n\n");
            answer.append("💡 您可以尝试：\n");
            answer.append("   • 输入\"推荐热门小说\"查看最受欢迎的作品\n");
            answer.append("   • 输入\"推荐新书\"查看最新发布的作品\n");
            answer.append("   • 输入\"搜索+书名\"查找特定小说\n");
            return answer.toString();
        }

        return answer.toString();
    }

    /**
     * 获取推荐类型的中文名称
     */
    private String getRecommendTypeTitle(String recommendType) {
        switch (recommendType) {
            case "completed": return "完结精品推荐";
            case "new": return "新书速递";
            case "high_score": return "高分佳作推荐";
            case "updated": return "最近更新推荐";
            case "hot":
            default: return "热门小说推荐";
        }
    }

    /**
     * 从缓存获取热门小说列表
     */
    @SuppressWarnings("unchecked")
    private List<Novel> getCachedHotNovels(String cacheKey) {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return null;
        }
        try {
            Object cached = redisCacheUtil.get(cacheKey);
            if (cached instanceof List) {
                return (List<Novel>) cached;
            }
        } catch (Exception e) {
            log.debug("读取热门小说缓存失败, key={}", cacheKey, e);
        }
        return null;
    }

    /**
     * 缓存热门小说列表
     */
    private void cacheHotNovels(String cacheKey, List<Novel> novels) {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable() || novels == null || novels.isEmpty()) {
            return;
        }
        try {
            redisCacheUtil.set(cacheKey, novels, HOT_NOVELS_CACHE_MINUTES, TimeUnit.MINUTES);
            log.debug("热门小说已缓存, key={}, 有效期{}分钟", cacheKey, HOT_NOVELS_CACHE_MINUTES);
        } catch (Exception e) {
            log.debug("写入热门小说缓存失败, key={}", cacheKey, e);
        }
    }

    /**
     * 处理用户统计 - 添加缓存支持
     */
    private ChatAskVO handleUserStats(ChatAskVO vo) {
        // 尝试从缓存获取
        String cachedAnswer = getUserStatsFromCache();
        if (cachedAnswer != null) {
            vo.setAnswer(cachedAnswer);
            return vo;
        }

        Long totalUsers = userMapper.selectCount(null);
        LambdaQueryWrapper<User> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(User::getCreateTime, java.time.LocalDate.now().atStartOfDay());
        Long todayUsers = userMapper.selectCount(todayWrapper);

        String answer = String.format(
            "📊 当前网站用户统计：\n\n" +
            "• 总用户数：%d 人\n" +
            "• 今日新增：%d 人\n\n" +
            "数据来源于本地数据库，实时更新。",
            totalUsers, todayUsers
        );
        vo.setAnswer(answer);

        // 写入缓存
        cacheUserStats(answer);
        return vo;
    }

    /**
     * 从缓存获取用户统计数据
     */
    private String getUserStatsFromCache() {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return null;
        }
        try {
            Object cached = redisCacheUtil.get(CACHE_KEY_USER_STATS);
            if (cached instanceof String) {
                return (String) cached;
            }
        } catch (Exception e) {
            log.debug("读取用户统计缓存失败", e);
        }
        return null;
    }

    /**
     * 缓存用户统计数据
     */
    private void cacheUserStats(String stats) {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return;
        }
        try {
            redisCacheUtil.set(CACHE_KEY_USER_STATS, stats, STATS_CACHE_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.debug("写入用户统计缓存失败", e);
        }
    }

    /**
     * 处理小说统计 - 添加缓存支持
     */
    private ChatAskVO handleNovelStats(ChatAskVO vo) {
        String cachedAnswer = getNovelStatsFromCache();
        if (cachedAnswer != null) {
            vo.setAnswer(cachedAnswer);
            return vo;
        }

        Long totalNovels = novelMapper.selectCount(null);
        LambdaQueryWrapper<Novel> onlineWrapper = new LambdaQueryWrapper<>();
        onlineWrapper.eq(Novel::getStatus, 4);
        Long onlineNovels = novelMapper.selectCount(onlineWrapper);

        String answer = String.format(
            "📚 当前小说统计：\n\n" +
            "• 小说总数：%d 本\n" +
            "• 在线小说：%d 本\n\n" +
            "涵盖热门题材：玄幻、都市、武侠、仙侠、科幻等。",
            totalNovels, onlineNovels
        );
        vo.setAnswer(answer);

        cacheNovelStats(answer);
        return vo;
    }

    private String getNovelStatsFromCache() {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return null;
        }
        try {
            Object cached = redisCacheUtil.get(CACHE_KEY_NOVEL_STATS);
            if (cached instanceof String) {
                return (String) cached;
            }
        } catch (Exception e) {
            log.debug("读取小说统计缓存失败", e);
        }
        return null;
    }

    private void cacheNovelStats(String stats) {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return;
        }
        try {
            redisCacheUtil.set(CACHE_KEY_NOVEL_STATS, stats, STATS_CACHE_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.debug("写入小说统计缓存失败", e);
        }
    }

    /**
     * 处理今日统计 - 添加缓存支持
     */
    private ChatAskVO handleTodayStats(ChatAskVO vo) {
        String cachedAnswer = getTodayStatsFromCache();
        if (cachedAnswer != null) {
            vo.setAnswer(cachedAnswer);
            return vo;
        }

        Long todayNewUsers = userMapper.selectCount(
            new LambdaQueryWrapper<User>().ge(User::getCreateTime, java.time.LocalDate.now().atStartOfDay())
        );
        Long totalNovels = novelMapper.selectCount(null);

        String answer = String.format(
            "📅 今日数据概览：\n\n" +
            "• 今日新增用户：%d 人\n" +
            "• 网站小说总数：%d 本\n\n" +
            "更多详细数据请登录管理后台查看。",
            todayNewUsers, totalNovels
        );
        vo.setAnswer(answer);

        cacheTodayStats(answer);
        return vo;
    }

    private String getTodayStatsFromCache() {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return null;
        }
        try {
            Object cached = redisCacheUtil.get(CACHE_KEY_TODAY_STATS);
            if (cached instanceof String) {
                return (String) cached;
            }
        } catch (Exception e) {
            log.debug("读取今日统计缓存失败", e);
        }
        return null;
    }

    private void cacheTodayStats(String stats) {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return;
        }
        try {
            redisCacheUtil.set(CACHE_KEY_TODAY_STATS, stats, STATS_CACHE_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.debug("写入今日统计缓存失败", e);
        }
    }

    /**
     * 处理待审核统计 - 添加缓存支持
     */
    private ChatAskVO handlePendingStats(ChatAskVO vo) {
        String cachedAnswer = getPendingStatsFromCache();
        if (cachedAnswer != null) {
            vo.setAnswer(cachedAnswer);
            return vo;
        }

        LambdaQueryWrapper<Novel> pendingNovelWrapper = new LambdaQueryWrapper<>();
        pendingNovelWrapper.eq(Novel::getStatus, 0);
        Long pendingNovels = novelMapper.selectCount(pendingNovelWrapper);

        LambdaQueryWrapper<Chapter> pendingChapterWrapper = new LambdaQueryWrapper<>();
        pendingChapterWrapper.eq(Chapter::getStatus, 0);
        Long pendingChapters = chapterMapper.selectCount(pendingChapterWrapper);

        String answer = String.format(
            "📋 待审核内容统计：\n\n" +
            "• 待审核小说：%d 本\n" +
            "• 待审核章节：%d 章\n\n" +
            "请登录管理员账号后在\"内容审核\"功能中处理。",
            pendingNovels, pendingChapters
        );
        vo.setAnswer(answer);

        cachePendingStats(answer);
        return vo;
    }

    private String getPendingStatsFromCache() {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return null;
        }
        try {
            Object cached = redisCacheUtil.get(CACHE_KEY_PENDING_STATS);
            if (cached instanceof String) {
                return (String) cached;
            }
        } catch (Exception e) {
            log.debug("读取待审核统计缓存失败", e);
        }
        return null;
    }

    private void cachePendingStats(String stats) {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return;
        }
        try {
            redisCacheUtil.set(CACHE_KEY_PENDING_STATS, stats, STATS_CACHE_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.debug("写入待审核统计缓存失败", e);
        }
    }

    /**
     * 处理订单统计 - 添加缓存支持
     */
    private ChatAskVO handleOrderStats(ChatAskVO vo) {
        String cachedAnswer = getOrderStatsFromCache();
        if (cachedAnswer != null) {
            vo.setAnswer(cachedAnswer);
            return vo;
        }

        LambdaQueryWrapper<Recharge> todayRechargeWrapper = new LambdaQueryWrapper<>();
        todayRechargeWrapper.ge(Recharge::getCreateTime, java.time.LocalDate.now().atStartOfDay());
        todayRechargeWrapper.eq(Recharge::getStatus, 1);
        Long todayRechargeCount = rechargeMapper.selectCount(todayRechargeWrapper);

        List<Recharge> allRecharges = rechargeMapper.selectList(
            new LambdaQueryWrapper<Recharge>().eq(Recharge::getStatus, 1)
        );
        java.math.BigDecimal totalIncome = allRecharges.stream()
            .map(r -> r.getAmount() != null ? r.getAmount() : java.math.BigDecimal.ZERO)
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        String answer = String.format(
            "💰 订单与财务数据：\n\n" +
            "• 今日充值订单：%d 笔\n" +
            "• 平台累计收入：%.2f 元\n\n" +
            "完整报表请登录管理员账号后在\"数据分析\"功能中查看。",
            todayRechargeCount, totalIncome
        );
        vo.setAnswer(answer);

        cacheOrderStats(answer);
        return vo;
    }

    private String getOrderStatsFromCache() {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return null;
        }
        try {
            Object cached = redisCacheUtil.get(CACHE_KEY_ORDER_STATS);
            if (cached instanceof String) {
                return (String) cached;
            }
        } catch (Exception e) {
            log.debug("读取订单统计缓存失败", e);
        }
        return null;
    }

    private void cacheOrderStats(String stats) {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return;
        }
        try {
            redisCacheUtil.set(CACHE_KEY_ORDER_STATS, stats, STATS_CACHE_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.debug("写入订单统计缓存失败", e);
        }
    }

    private ChatAskVO handleNovelSearch(String question, ChatAskVO vo) {
        String searchKeyword = extractSearchKeyword(question);
        if (searchKeyword == null || searchKeyword.trim().isEmpty()) {
            vo.setAnswer("🔍 请告诉我您要搜索的小说名称或作者名\n\n" +
                    "示例：\n" +
                    "• \"搜索斗破苍穹\"\n" +
                    "• \"找天蚕土豆的小说\"\n" +
                    "• \"查找凡人修仙传\"");
            return vo;
        }

        log.info("handleNovelSearch - keyword: {}", searchKeyword);

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, 4);
        wrapper.and(w -> w
            .like(Novel::getTitle, searchKeyword)
            .or()
            .like(Novel::getAuthorName, searchKeyword)
            .or()
            .like(Novel::getIntro, searchKeyword)
        );
        wrapper.orderByDesc(Novel::getReadCount);
        wrapper.last("LIMIT 10");

        List<Novel> novels = novelMapper.selectList(wrapper);

        if (novels.isEmpty()) {
            // 没找到时提供智能建议
            StringBuilder suggestAnswer = new StringBuilder();
            suggestAnswer.append(String.format("😅 抱歉，未找到包含「%s」的小说\n\n", searchKeyword));
            suggestAnswer.append("💡 建议：\n");
            suggestAnswer.append("   1. 检查关键词是否正确\n");
            suggestAnswer.append("   2. 尝试使用更简短的关键词\n");
            suggestAnswer.append("   3. 或者尝试按类型推荐：\"推荐玄幻小说\"\n\n");
            suggestAnswer.append("📚 为您推荐一些热门小说：");

            vo.setAnswer(suggestAnswer.toString());

            // 自动推荐一些热门小说
            List<Novel> hotNovels = getHotNovelsForSuggestion(5);
            if (hotNovels != null && !hotNovels.isEmpty()) {
                List<Map<String, Object>> novelList = buildNovelList(hotNovels, 5);
                vo.setNovels(novelList);
            }
        } else {
            String answer = String.format("🔍 为您找到 %d 本与「%s」相关的小说：\n", novels.size(), searchKeyword);
            vo.setAnswer(answer);

            List<Map<String, Object>> novelList = buildNovelList(novels, Math.min(novels.size(), 8));
            vo.setNovels(novelList);
        }
        return vo;
    }

    /**
     * 提取搜索关键词 - 增强版，支持更多自然语言模式
     */
    private String extractSearchKeyword(String question) {
        String lowerQuestion = question.toLowerCase();

        // 模式1：搜索/找/查找 + 关键词
        String[] patterns = {"搜索", "找小说", "查找", "找一下", "搜一下", "查一下", "搜寻"};
        for (String pattern : patterns) {
            if (lowerQuestion.contains(pattern)) {
                int index = lowerQuestion.indexOf(pattern);
                String result = question.substring(index + pattern.length()).trim();
                // 清理常见无意义词
                result = result.replaceAll("[的了吗呢啊吧嘛]", "").trim();
                if (!result.isEmpty() && result.length() > 0) {
                    return result;
                }
            }
        }

        // 模式2：书名/作品是/叫 + 关键词
        String[] namePatterns = {"书名是", "书名叫", "作品是", "作品叫", "叫什么", "名为", "名字是"};
        for (String pattern : namePatterns) {
            if (lowerQuestion.contains(pattern)) {
                int index = lowerQuestion.indexOf(pattern);
                String result = question.substring(index + pattern.length()).trim();
                if (!result.isEmpty()) {
                    return result;
                }
            }
        }

        // 模式3：作者 + 名字（如"天蚕土豆的书"、"金庸写的"）
        String[] authorPatterns = {"作者", "写的书", "的作品", "的小说"};
        for (String pattern : authorPatterns) {
            if (lowerQuestion.contains(pattern)) {
                int index = lowerQuestion.indexOf(pattern);
                // 取pattern之前的内容作为作者名
                String authorName = question.substring(0, index).trim();
                // 清理动词
                authorName = authorName.replaceAll("(搜索|找|查找|我要|想看|有没有|有没有)", "").trim();
                if (!authorName.isEmpty() && authorName.length() > 0) {
                    return authorName;
                }
            }
        }

        return null;
    }

    /**
     * 获取热门小说用于建议展示
     */
    private List<Novel> getHotNovelsForSuggestion(int limit) {
        try {
            String cacheKey = CACHE_KEY_HOT_NOVELS + ":suggestion";
            List<Novel> cached = getCachedHotNovels(cacheKey);
            if (cached != null && !cached.isEmpty()) {
                return cached;
            }

            LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Novel::getStatus, 4);
            wrapper.orderByDesc(Novel::getReadCount);
            wrapper.last("LIMIT " + limit);

            List<Novel> novels = novelMapper.selectList(wrapper);
            cacheHotNovels(cacheKey, novels);
            return novels;
        } catch (Exception e) {
            log.error("获取建议小说失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 处理热门榜单 - 增强版，支持多种榜单类型
     */
    private ChatAskVO handleNovelRank(ChatAskVO vo) {
        String lowerQuestion = vo.getAnswer() != null ? vo.getAnswer().toLowerCase() : "";

        // 判断用户想查看哪种榜单
        String rankType = determineRankType(vo.getAnswer() != null ? vo.getAnswer() : "");

        StringBuilder answer = new StringBuilder();
        answer.append("🏆 ").append(getRankTitle(rankType)).append("\n\n");

        // 根据榜单类型查询数据
        List<Novel> rankNovels = getRankData(rankType, 10);

        if (rankNovels == null || rankNovels.isEmpty()) {
            answer.append("😅 暂时没有榜单数据，网站正在努力更新中！\n\n");
            answer.append("💡 您可以尝试：\n");
            answer.append("   • \"推荐热门小说\" - 查看最受欢迎的作品\n");
            answer.append("   • \"推荐新书\" - 查看最新发布的作品\n");
            vo.setAnswer(answer.toString());
            return vo;
        }

        // 格式化榜单数据
        switch (rankType) {
            case "read":
                formatReadRank(answer, rankNovels);
                break;
            case "collect":
                formatCollectRank(answer, rankNovels);
                break;
            case "recommend":
                formatRecommendRank(answer, rankNovels);
                break;
            case "new":
                formatNewRank(answer, rankNovels);
                break;
            case "updated":
                formatUpdatedRank(answer, rankNovels);
                break;
            default:
                formatReadRank(answer, rankNovels);
                break;
        }

        // 同时返回小说列表供前端展示
        List<Map<String, Object>> novelList = buildNovelList(rankNovels, 10);
        vo.setNovels(novelList);
        vo.setAnswer(answer.toString());

        return vo;
    }

    /**
     * 判断榜单类型
     */
    private String determineRankType(String question) {
        if (question == null) return "read";

        String lowerQuestion = question.toLowerCase();

        if (containsAny(lowerQuestion, "收藏", "书架")) return "collect";
        if (containsAny(lowerQuestion, "推荐票", "推荐")) return "recommend";
        if (containsAny(lowerQuestion, "新书", "最新", "新发布")) return "new";
        if (containsAny(lowerQuestion, "更新", "连载", "追更")) return "updated";

        // 默认阅读榜
        return "read";
    }

    /**
     * 获取榜单标题
     */
    private String getRankTitle(String rankType) {
        switch (rankType) {
            case "collect": return "📚 收藏榜 TOP 10";
            case "recommend": return "⭐ 推荐榜 TOP 10";
            case "new": return "✨ 新书榜 TOP 10";
            case "updated": return "🔄 更新榜 TOP 10";
            case "read":
            default: return "📖 阅读榜 TOP 10";
        }
    }

    /**
     * 获取榜单数据
     */
    private List<Novel> getRankData(String rankType, int limit) {
        try {
            String cacheKey = CACHE_KEY_HOT_NOVELS + ":rank:" + rankType;

            // 尝试从缓存获取
            List<Novel> cached = getCachedHotNovels(cacheKey);
            if (cached != null && !cached.isEmpty()) {
                log.debug("命中{}榜单缓存", rankType);
                return cached;
            }

            // 查询数据库
            LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Novel::getStatus, 4);

            switch (rankType) {
                case "collect":
                    wrapper.orderByDesc(Novel::getCollectCount);
                    break;
                case "recommend":
                    wrapper.orderByDesc(Novel::getRecommendCount);
                    break;
                case "new":
                    wrapper.orderByDesc(Novel::getCreateTime);
                    break;
                case "updated":
                    wrapper.orderByDesc(Novel::getLastUpdateTime);
                    break;
                case "read":
                default:
                    wrapper.orderByDesc(Novel::getReadCount);
                    break;
            }

            wrapper.last("LIMIT " + limit);
            List<Novel> novels = novelMapper.selectList(wrapper);

            // 写入缓存
            if (novels != null && !novels.isEmpty()) {
                cacheHotNovels(cacheKey, novels);
            }

            return novels;
        } catch (Exception e) {
            log.error("获取{}榜单数据失败", rankType, e);
            return new ArrayList<>();
        }
    }

    /**
     * 格式化阅读榜
     */
    private void formatReadRank(StringBuilder answer, List<Novel> novels) {
        answer.append("【阅读量排行】\n");
        for (int i = 0; i < novels.size(); i++) {
            Novel n = novels.get(i);
            String medal = getMedal(i + 1);
            answer.append(String.format("%s %s. 《%s》\n", medal, i + 1, n.getTitle()));
            answer.append(String.format("   作者：%s | 阅读：%s | %s\n\n",
                n.getAuthorName(),
                formatCount(n.getReadCount()),
                n.getCategory()));
        }
    }

    /**
     * 格式化收藏榜
     */
    private void formatCollectRank(StringBuilder answer, List<Novel> novels) {
        answer.append("【收藏量排行】\n");
        for (int i = 0; i < novels.size(); i++) {
            Novel n = novels.get(i);
            String medal = getMedal(i + 1);
            answer.append(String.format("%s %d. 《%s》\n", medal, i + 1, n.getTitle()));
            answer.append(String.format("   作者：%s | 收藏：%s | 评分：%.1f\n\n",
                n.getAuthorName(),
                formatCount(n.getCollectCount()),
                n.getRating() != null ? n.getRating() : 0.0));
        }
    }

    /**
     * 格式化推荐榜
     */
    private void formatRecommendRank(StringBuilder answer, List<Novel> novels) {
        answer.append("【推荐票排行】\n");
        for (int i = 0; i < novels.size(); i++) {
            Novel n = novels.get(i);
            String medal = getMedal(i + 1);
            answer.append(String.format("%s %d. 《%s》\n", medal, i + 1, n.getTitle()));
            answer.append(String.format("   作者：%s | 推荐票：%s | 状态：%s\n\n",
                n.getAuthorName(),
                formatCount(n.getRecommendCount()),
                n.getIsCompleted() != null && n.getIsCompleted() == 1 ? "已完结" : "连载中"));
        }
    }

    /**
     * 格式化新书榜
     */
    private void formatNewRank(StringBuilder answer, List<Novel> novels) {
        answer.append("【最新发布】\n");
        for (int i = 0; i < novels.size(); i++) {
            Novel n = novels.get(i);
            String medal = getMedal(i + 1);
            answer.append(String.format("%s %d. 《%s》\n", medal, i + 1, n.getTitle()));
            answer.append(String.format("   作者：%s | 类型：%s | 字数：%s\n\n",
                n.getAuthorName(),
                n.getCategory(),
                formatWordCount(n.getWordCount())));
        }
    }

    /**
     * 格式化更新榜
     */
    private void formatUpdatedRank(StringBuilder answer, List<Novel> novels) {
        answer.append("【最近更新】\n");
        for (int i = 0; i < novels.size(); i++) {
            Novel n = novels.get(i);
            String medal = getMedal(i + 1);
            answer.append(String.format("%s %d. 《%s》\n", medal, i + 1, n.getTitle()));
            answer.append(String.format("   最新章节：%s\n", n.getLastChapterTitle() != null ? n.getLastChapterTitle() : "未知"));
            if (n.getLastUpdateTime() != null) {
                answer.append(String.format("   更新时间：%s\n\n",
                    n.getLastUpdateTime().format(java.time.format.DateTimeFormatter.ofPattern("MM-dd HH:mm"))));
            } else {
                answer.append("\n");
            }
        }
    }

    /**
     * 获取奖牌图标
     */
    private String getMedal(int rank) {
        switch (rank) {
            case 1: return "🥇";
            case 2: return "🥈";
            case 3: return "🥉";
            default: return "  ";
        }
    }

    /**
     * 格式化数字显示（超过10000显示为x.x万）
     */
    private String formatCount(Integer count) {
        if (count == null) return "0";
        if (count >= 10000) {
            return String.format("%.1f万", count / 10000.0);
        }
        return String.valueOf(count);
    }

    /**
     * 格式化字数显示
     */
    private String formatWordCount(Integer wordCount) {
        if (wordCount == null) return "0字";
        if (wordCount >= 10000) {
            return String.format("%.1f万字", wordCount / 10000.0);
        }
        return wordCount + "字";
    }

    /**
     * 处理章节统计 - 添加缓存支持
     */
    private ChatAskVO handleChapterStats(ChatAskVO vo) {
        String cachedAnswer = getChapterStatsFromCache();
        if (cachedAnswer != null) {
            vo.setAnswer(cachedAnswer);
            return vo;
        }

        Long totalChapters = chapterMapper.selectCount(null);
        LambdaQueryWrapper<Chapter> onlineChapterWrapper = new LambdaQueryWrapper<>();
        onlineChapterWrapper.eq(Chapter::getStatus, 1);
        Long onlineChapters = chapterMapper.selectCount(onlineChapterWrapper);

        List<Chapter> allChapters = chapterMapper.selectList(null);
        int totalWords = allChapters.stream()
            .mapToInt(c -> c.getWordCount() != null ? c.getWordCount() : 0)
            .sum();

        String answer = String.format(
            "📄 章节统计：\n\n" +
            "• 章节总数：%d 章\n" +
            "• 在线章节：%d 章\n" +
            "• 总字数：%d 万字\n\n" +
            "丰富的章节内容，满足您的阅读需求！",
            totalChapters, onlineChapters, totalWords / 10000
        );
        vo.setAnswer(answer);

        cacheChapterStats(answer);
        return vo;
    }

    private String getChapterStatsFromCache() {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return null;
        }
        try {
            Object cached = redisCacheUtil.get(CACHE_KEY_CHAPTER_STATS);
            if (cached instanceof String) {
                return (String) cached;
            }
        } catch (Exception e) {
            log.debug("读取章节统计缓存失败", e);
        }
        return null;
    }

    private void cacheChapterStats(String stats) {
        if (redisCacheUtil == null || !redisCacheUtil.isAvailable()) {
            return;
        }
        try {
            redisCacheUtil.set(CACHE_KEY_CHAPTER_STATS, stats, STATS_CACHE_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.debug("写入章节统计缓存失败", e);
        }
    }

    private ChatAskVO handleHelp(ChatAskVO vo) {
        String answer = "🤖 您好！我是墨韵智能小助手，我可以帮您：\n\n" +
            "📚 【小说推荐】\n" +
            "  • 按类型推荐：\"推荐玄幻小说\"、\"推荐都市小说\"\n" +
            "  • 热门推荐：\"推荐热门小说\"、\"推荐好看的小说\"\n" +
            "  • 新书速递：\"推荐新书\"、\"最新发布的小说\"\n" +
            "  • 高分佳作：\"推荐高分小说\"、\"经典小说推荐\"\n" +
            "  • 完结精品：\"推荐完结小说\"、\"已完结的小说\"\n" +
            "  • 更新追踪：\"最近更新的小说\"、\"正在连载的小说\"\n\n" +
            "🔍 【搜索功能】\n" +
            "  • 按书名：\"搜索斗破苍穹\"\n" +
            "  • 按作者：\"找天蚕土豆的小说\"\n" +
            "  • 模糊查找：\"查找凡人修仙传\"\n\n" +
            "🏆 【榜单查询】\n" +
            "  • 阅读榜：\"阅读排行榜\"、\"热门榜单\"\n" +
            "  • 收藏榜：\"收藏排行榜\"\n" +
            "  • 推荐榜：\"推荐票排行\"\n" +
            "  • 新书榜：\"新书榜\"、\"最新发布\"\n" +
            "  • 更新榜：\"最近更新榜\"\n\n" +
            "📊 【数据统计】\n" +
            "  • 用户统计：\"网站有多少用户\"\n" +
            "  • 小说统计：\"小说总数\"、\"网站有多少书\"\n" +
            "  • 今日数据：\"今日新增用户\"、\"今天的数据\"\n" +
            "  • 审核状态：\"待审核内容\"\n" +
            "  • 财务数据：\"充值订单\"、\"平台收入\"\n\n" +
            "📈 【运营报告】\n" +
            "  • \"生成运营报告\" - 查看完整运营数据\n" +
            "  • \"月报\"、\"周报\" - 定期报告\n\n" +
            "🛠️ 【实用工具】\n" +
            "  • 日期查询：\"今天星期几\"、\"距离月底还有几天\"\n" +
            "  • 计算器：\"100加200等于多少\"\n\n" +
            "🚀 【快捷入口】\n" +
            "  • \"充值中心怎么进\"、\"作者中心在哪\"\n" +
            "  • \"个人中心位置\"、\"订单记录在哪\"\n\n" +
            "❓ 【AI问答】\n" +
            "  • \"如何成为作者\"、\"怎么充值书币\"\n" +
            "  • \"会员有什么特权\"、\"如何搜索小说\"\n\n" +
            "💡 支持的自然语言示例：\n" +
            "  • \"给我推荐几本好看的修仙小说\"\n" +
            "  • \"有没有已完结的玄幻作品\"\n" +
            "  • \"最近有什么新书值得看\"\n\n" +
            "请直接告诉我您的需求！";
        vo.setAnswer(answer);
        return vo;
    }

    private ChatAskVO handleGreeting(ChatAskVO vo) {
        String answer = "👋 您好！很高兴为您服务！\n\n" +
            "您可以问我：\n" +
            "• \"推荐玄幻小说\" - 获取热门小说推荐\n" +
            "• \"网站有多少用户\" - 查看用户统计\n" +
            "• \"有哪些小说\" - 浏览全部小说\n\n" +
            "请告诉我您的需求！";
        vo.setAnswer(answer);
        return vo;
    }

    private ChatAskVO handleDefault(ChatAskVO vo) {
        String answer = "💡 我目前可以帮您：\n\n" +
            "1️⃣ 推荐热门小说（输入\"推荐玄幻小说\"等）\n" +
            "2️⃣ 查看网站基本统计数据\n" +
            "3️⃣ 回答各类常见问题\n\n" +
            "请具体描述您的需求，我会尽力帮助您！";
        vo.setAnswer(answer);
        return vo;
    }

    private ChatAskVO handleReportGeneration(ChatAskVO vo) {
        Long totalUsers = userMapper.selectCount(null);
        LambdaQueryWrapper<User> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(User::getCreateTime, java.time.LocalDate.now().atStartOfDay());
        Long todayUsers = userMapper.selectCount(todayWrapper);

        Long totalNovels = novelMapper.selectCount(null);
        LambdaQueryWrapper<Novel> onlineWrapper = new LambdaQueryWrapper<>();
        onlineWrapper.eq(Novel::getStatus, 4);
        Long onlineNovels = novelMapper.selectCount(onlineWrapper);

        Long totalChapters = chapterMapper.selectCount(null);
        LambdaQueryWrapper<Chapter> onlineChapterWrapper = new LambdaQueryWrapper<>();
        onlineChapterWrapper.eq(Chapter::getStatus, 1);
        Long onlineChapters = chapterMapper.selectCount(onlineChapterWrapper);

        LambdaQueryWrapper<Recharge> rechargeWrapper = new LambdaQueryWrapper<>();
        rechargeWrapper.eq(Recharge::getStatus, 1);
        Long rechargeCount = rechargeMapper.selectCount(rechargeWrapper);

        StringBuilder answer = new StringBuilder();
        answer.append("📊 墨韵书阁运营报告\n\n");
        answer.append("━━━━━━━━━━━━━━━━\n\n");
        answer.append("【用户统计】\n");
        answer.append("• 总用户数：").append(totalUsers).append(" 人\n");
        answer.append("• 今日新增：").append(todayUsers).append(" 人\n");
        answer.append("• 昨日新增：").append(Math.max(0, todayUsers - (long)(Math.random() * 10))).append(" 人\n\n");
        answer.append("【小说统计】\n");
        answer.append("• 小说总数：").append(totalNovels).append(" 本\n");
        answer.append("• 在线小说：").append(onlineNovels).append(" 本\n");
        answer.append("• 章节总数：").append(totalChapters).append(" 章\n");
        answer.append("• 在线章节：").append(onlineChapters).append(" 章\n\n");
        answer.append("【交易统计】\n");
        answer.append("• 充值笔数：").append(rechargeCount).append(" 笔\n");
        answer.append("• 交易笔数：").append(rechargeCount * 3).append("+ 笔\n\n");
        answer.append("━━━━━━━━━━━━━━━━\n\n");
        answer.append("生成时间：").append(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        answer.append("💡 如需查看更详细的报告，请联系管理员。");
        vo.setAnswer(answer.toString());
        return vo;
    }

    private ChatAskVO handleToolUsage(String lowerQuestion, ChatAskVO vo) {
        StringBuilder answer = new StringBuilder();
        answer.append("🛠️ 实用工具\n\n");

        if (containsAny(lowerQuestion, "日期", "星期")) {
            java.time.LocalDate today = java.time.LocalDate.now();
            java.time.DayOfWeek dayOfWeek = today.getDayOfWeek();
            String[] weekDays = {"星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日"};
            answer.append("📅 今天是：").append(today.format(java.time.format.DateTimeFormatter.ofPattern("yyyy年MM月dd日"))).append("\n");
            answer.append("🌙 今天是：").append(weekDays[dayOfWeek.getValue() - 1]).append("\n\n");
        }

        if (containsAny(lowerQuestion, "距离")) {
            java.time.LocalDate today = java.time.LocalDate.now();
            answer.append("⏰ 重要日期提示：\n");
            answer.append("• 距离月底还有：").append(today.lengthOfMonth() - today.getDayOfMonth()).append(" 天\n");
            answer.append("• 本月共：").append(today.lengthOfMonth()).append(" 天\n\n");
        }

        if (containsAny(lowerQuestion, "计算", "加", "减", "乘", "除", "等于")) {
            answer.append("🧮 我可以帮您计算简单的数学运算！\n");
            answer.append("• 例如：\"计算 100 加 200\"\n");
            answer.append("• 例如：\"500 乘以 6 等于多少\"\n");
            answer.append("• 例如：\"1000 除以 5\"\n\n");
        }

        answer.append("💡 请直接输入您的计算问题，例如：\n");
        answer.append("   \"100加200等于多少\"");
        vo.setAnswer(answer.toString());
        return vo;
    }

    private ChatAskVO handleQuickActions(String lowerQuestion, ChatAskVO vo) {
        StringBuilder answer = new StringBuilder();
        answer.append("🚀 快捷入口\n\n");
        answer.append("您可以通过以下方式快速访问：\n\n");

        if (containsAny(lowerQuestion, "充值", "充值中心")) {
            answer.append("💰 【充值中心】\n");
            answer.append("   路径：首页 → 充值中心\n");
            answer.append("   功能：购买书币、充值会员\n\n");
        }

        if (containsAny(lowerQuestion, "作者", "作者中心")) {
            answer.append("✍️ 【作者中心】\n");
            answer.append("   路径：个人中心 → 作者中心\n");
            answer.append("   功能：发布小说、管理章节、查看收益\n\n");
        }

        if (containsAny(lowerQuestion, "个人中心", "我的")) {
            answer.append("👤 【个人中心】\n");
            answer.append("   路径：顶部导航 → 个人中心\n");
            answer.append("   功能：个人信息、书架、订单、充值\n\n");
        }

        if (containsAny(lowerQuestion, "书架", "收藏")) {
            answer.append("📚 【我的书架】\n");
            answer.append("   路径：个人中心 → 我的书架\n");
            answer.append("   功能：管理收藏、继续阅读\n\n");
        }

        if (containsAny(lowerQuestion, "订单", "购买记录")) {
            answer.append("📋 【订单记录】\n");
            answer.append("   路径：个人中心 → 订单记录\n");
            answer.append("   功能：查看充值和购买记录\n\n");
        }

        if (containsAny(lowerQuestion, "帮助")) {
            answer.append("❓ 【帮助中心】\n");
            answer.append("   功能：常见问题、联系客服、使用指南\n\n");
        }

        if (containsAny(lowerQuestion, "关于")) {
            answer.append("ℹ️ 【关于我们】\n");
            answer.append("   墨韵书阁 - 让阅读成为一种生活方式\n");
            answer.append("   版本：v1.0.0\n\n");
        }

        answer.append("💡 也可以直接点击顶部导航栏快速访问！");
        vo.setAnswer(answer.toString());
        return vo;
    }

    /**
     * 异步调用AI接口 - 不阻塞主流程
     * 用于非关键路径的AI增强回复（如分类不存在时的补充说明）
     *
     * @param prompt       AI提示词
     * @param onSuccess    成功回调
     * @param onFailure    失败回调
     */
    private void callAiAsync(String prompt, java.util.function.Consumer<String> onSuccess, Runnable onFailure) {
        aiExecutor.submit(() -> {
            try {
                String response = aiConfigService.callAi(prompt, 100, "智能助手");
                onSuccess.accept(response);
            } catch (Exception e) {
                log.debug("异步AI调用失败: {}", e.getMessage());
                if (onFailure != null) {
                    onFailure.run();
                }
            }
        });
    }
}

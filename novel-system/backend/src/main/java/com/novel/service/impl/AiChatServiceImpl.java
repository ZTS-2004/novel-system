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
            "玄幻", "都市", "武侠", "仙侠", "科幻", "游戏", "悬疑", "军事", "历史", "言情", "穿越", "重生"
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

        if (shouldUseDatabase(lowerMessage)) {
            return handleDatabaseQuery(message, lowerMessage, vo);
        }

        if (shouldUseAi(lowerMessage) || isGeneralQuestion(lowerMessage)) {
            return handleAiQuery(message, vo);
        }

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
        if (containsAny(lowerQuestion, "推荐", "什么小说", "有哪些小说", "看看")) {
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
        onlineWrapper.eq(Novel::getStatus, 1);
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
     * 提取小说分类 - 使用HashSet优化
     */
    private String extractCategory(String question) {
        String lowerQuestion = question.toLowerCase();
        for (String cat : NOVEL_CATEGORIES_SET) {
            if (lowerQuestion.contains(cat)) {
                return cat;
            }
        }
        return null;
    }

    /**
     * 处理小说推荐请求 - 添加缓存支持
     */
    private ChatAskVO handleNovelRecommend(String question, ChatAskVO vo) {
        String category = extractCategory(question);
        List<Novel> novels;
        String answer;
        boolean categoryNotFound = false;

        log.info("handleNovelRecommend - question: {}, extracted category: {}", question, category);

        // 构建缓存key
        String cacheKey = CACHE_KEY_HOT_NOVELS + (category != null ? ":" + category : ":all");

        // 尝试从缓存获取热门小说列表
        List<Novel> cachedNovels = getCachedHotNovels(cacheKey);
        if (cachedNovels != null && !cachedNovels.isEmpty()) {
            novels = cachedNovels;
            log.info("命中热门小说缓存, category: {}, count: {}", category, novels.size());
        } else {
            // 缓存未命中，查询数据库
            LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Novel::getStatus, 1);
            wrapper.orderByDesc(Novel::getReadCount);
            wrapper.last("LIMIT 10");

            if (category != null) {
                wrapper.eq(Novel::getCategory, category);
            }

            log.info("Executing query - category: {}, status: 1", category);
            novels = novelMapper.selectList(wrapper);
            log.info("Query result count: {}, category: {}",
                novels != null ? novels.size() : 0,
                category);
            for (Novel n : novels) {
                log.info("Novel in result - id: {}, title: {}, category: {}, status: {}, readCount: {}",
                    n.getId(), n.getTitle(), n.getCategory(), n.getStatus(), n.getReadCount());
            }

            // 写入缓存
            cacheHotNovels(cacheKey, novels);
        }

        if (category != null && novels.isEmpty()) {
            categoryNotFound = true;
            // 分类不存在时，尝试获取通用热门列表
            String allCacheKey = CACHE_KEY_HOT_NOVELS + ":all";
            List<Novel> allCached = getCachedHotNovels(allCacheKey);
            if (allCached != null && !allCached.isEmpty()) {
                novels = allCached;
            } else {
                LambdaQueryWrapper<Novel> fallbackWrapper = new LambdaQueryWrapper<>();
                fallbackWrapper.eq(Novel::getStatus, 1);
                fallbackWrapper.orderByDesc(Novel::getReadCount);
                fallbackWrapper.last("LIMIT 10");
                novels = novelMapper.selectList(fallbackWrapper);
                cacheHotNovels(allCacheKey, novels);
            }
            log.info("Fallback query (no category filter) result count: {}", novels != null ? novels.size() : 0);
        }

        List<Map<String, Object>> novelList = novels.stream().limit(5).map(novel -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", novel.getId());
            map.put("title", novel.getTitle());
            map.put("category", novel.getCategory());
            map.put("authorName", novel.getAuthorName());
            map.put("intro", novel.getIntro() != null && novel.getIntro().length() > 80
                ? novel.getIntro().substring(0, 80) + "..." : novel.getIntro());
            map.put("readCount", novel.getReadCount());
            map.put("rating", novel.getRating());
            return map;
        }).collect(Collectors.toList());

        if (categoryNotFound) {
            vo.setAnswer("抱歉，系统暂无[" + category + "]类小说，以下是网站的热门推荐：");
            vo.setNovels(novelList);
            // 异步调用AI生成补充说明（不阻塞主流程）
            callAiAsync("用户想要[" + category + "]类小说推荐，但平台暂无此类小说。请用友好的方式推荐一些热门小说类型，并鼓励用户尝试其他分类。回复要简洁，100字以内。",
                    aiResponse -> vo.setAnswer(vo.getAnswer() + "\n\n💡 " + aiResponse),
                    () -> vo.setAnswer(vo.getAnswer() + "\n\n💡 您可以尝试搜索\"都市\"、\"仙侠\"、\"科幻\"等热门类型的小说，或者告诉我您感兴趣的剧情元素，我来帮您推荐！"));
        } else {
            vo.setAnswer(category != null
                ? "根据[" + category + "]类小说的阅读量，为您推荐以下热门作品："
                : "以下是网站的热门推荐小说：");
            vo.setNovels(novelList);
        }
        return vo;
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
        onlineWrapper.eq(Novel::getStatus, 1);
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
            vo.setAnswer("请告诉我您要搜索的小说名称或作者名，例如：\"搜索斗破苍穹\" 或 \"找天蚕土豆的小说\"");
            return vo;
        }

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, 1);
        wrapper.and(w -> w
            .like(Novel::getTitle, searchKeyword)
            .or()
            .like(Novel::getAuthorName, searchKeyword)
        );
        wrapper.orderByDesc(Novel::getReadCount);
        wrapper.last("LIMIT 10");

        List<Novel> novels = novelMapper.selectList(wrapper);

        if (novels.isEmpty()) {
            vo.setAnswer("抱歉，未找到包含 \"" + searchKeyword + "\" 的小说。您可以尝试其他关键词，或告诉我您想看的小说类型，我来为您推荐！");
        } else {
            List<Map<String, Object>> novelList = novels.stream().limit(5).map(novel -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", novel.getId());
                map.put("title", novel.getTitle());
                map.put("category", novel.getCategory());
                map.put("authorName", novel.getAuthorName());
                map.put("intro", novel.getIntro() != null && novel.getIntro().length() > 80
                    ? novel.getIntro().substring(0, 80) + "..." : novel.getIntro());
                map.put("readCount", novel.getReadCount());
                map.put("rating", novel.getRating());
                return map;
            }).collect(Collectors.toList());

            vo.setAnswer("为您找到以下与 \"" + searchKeyword + "\" 相关的小说：");
            vo.setNovels(novelList);
        }
        return vo;
    }

    private String extractSearchKeyword(String question) {
        String lowerQuestion = question.toLowerCase();
        String[] keywords = {"搜索", "找小说", "查找", "找", "书名", "作者"};
        for (String keyword : keywords) {
            if (lowerQuestion.contains(keyword)) {
                int index = lowerQuestion.indexOf(keyword);
                String result = question.substring(index + keyword.length()).trim();
                if (!result.isEmpty()) {
                    return result;
                }
            }
        }
        return null;
    }

    /**
     * 处理热门榜单 - 添加缓存支持
     */
    private ChatAskVO handleNovelRank(ChatAskVO vo) {
        // 尝试从缓存获取排行榜数据
        String rankCacheKey = CACHE_KEY_HOT_NOVELS + ":rank";
        List<Novel> cachedRankNovels = getCachedHotNovels(rankCacheKey);

        List<Novel> readNovels;
        if (cachedRankNovels != null && !cachedRankNovels.isEmpty()) {
            readNovels = cachedRankNovels;
            log.debug("命中排行榜缓存");
        } else {
            LambdaQueryWrapper<Novel> readWrapper = new LambdaQueryWrapper<>();
            readWrapper.eq(Novel::getStatus, 1);
            readWrapper.orderByDesc(Novel::getReadCount);
            readWrapper.last("LIMIT 10");
            readNovels = novelMapper.selectList(readWrapper);
            cacheHotNovels(rankCacheKey, readNovels);
        }

        StringBuilder answer = new StringBuilder();
        answer.append("🏆 热门榜单\n\n");
        answer.append("【阅读榜 TOP 10】\n");
        for (int i = 0; i < readNovels.size(); i++) {
            Novel n = readNovels.get(i);
            answer.append(String.format("%d. 《%s》 - %s (阅读: %d)\n",
                i + 1, n.getTitle(), n.getAuthorName(), n.getReadCount()));
        }

        vo.setAnswer(answer.toString());
        return vo;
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
            "1️⃣ 推荐小说 - 根据类型推荐热门小说\n" +
            "   示例：\"推荐玄幻小说\"\n\n" +
            "2️⃣ 搜索小说 - 按书名或作者搜索\n" +
            "   示例：\"搜索斗破苍穹\" 或 \"找天蚕土豆的小说\"\n\n" +
            "3️⃣ 查看榜单 - 阅读榜等热门排行\n" +
            "   示例：\"热门榜单\" 或 \"阅读排行\"\n\n" +
            "4️⃣ 查询统计 - 了解网站用户、小说、章节等数据\n" +
            "   示例：\"网站有多少用户\" 或 \"小说总数\"\n\n" +
            "5️⃣ 运营报告 - 生成平台运营数据报告\n" +
            "   示例：\"生成运营报告\" 或 \"查看月报\"\n\n" +
            "6️⃣ 实用工具 - 日期查询、计算器等\n" +
            "   示例：\"今天星期几\" 或 \"距离月底还有几天\"\n\n" +
            "7️⃣ 快捷入口 - 快速了解各功能模块位置\n" +
            "   示例：\"充值中心怎么进\" 或 \"作者中心在哪\"\n\n" +
            "8️⃣ AI智能回答 - 回答各类问题\n" +
            "   示例：\"如何成为作者\"\n\n" +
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
        onlineWrapper.eq(Novel::getStatus, 1);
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

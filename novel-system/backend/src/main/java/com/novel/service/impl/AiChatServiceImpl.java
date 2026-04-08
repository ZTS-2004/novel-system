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
import com.novel.vo.ChatAskVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiChatServiceImpl implements AiChatService {
    private static final Logger log = LoggerFactory.getLogger(AiChatServiceImpl.class);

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

    private boolean shouldHandleGreeting(String lowerQuestion) {
        for (String keyword : GREETING_KEYWORDS) {
            if (lowerQuestion.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private boolean shouldHandleHelp(String lowerQuestion) {
        for (String keyword : HELP_KEYWORDS) {
            if (lowerQuestion.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private boolean isGeneralQuestion(String lowerQuestion) {
        if (lowerQuestion.length() < 10) {
            for (String keyword : GENERAL_QUESTION_KEYWORDS) {
                if (lowerQuestion.contains(keyword)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean shouldUseDatabase(String lowerQuestion) {
        for (String keyword : DB_KEYWORDS) {
            if (lowerQuestion.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private boolean shouldUseAi(String lowerQuestion) {
        for (String keyword : AI_KEYWORDS) {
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
        } else if (containsAny(lowerQuestion, "月票", "热门", "榜单", "排行")) {
            return handleNovelRank(vo);
        } else if (containsAny(lowerQuestion, "章节", "字数", "内容")) {
            return handleChapterStats(vo);
        }

        return handleAiQuery(question, vo);
    }

    private ChatAskVO handleAiQuery(String question, ChatAskVO vo) {
        String platformContext = buildPlatformContext();

        try {
            String fullQuestion = platformContext + "\n\n用户问题：" + question;
            String aiResponse = aiConfigService.callAi(fullQuestion, 300, "智能助手");
            vo.setAnswer(aiResponse);
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            if (errorMsg != null && (errorMsg.contains("api-key") || errorMsg.contains("API") || errorMsg.contains("key"))) {
                vo.setAnswer(buildFallbackAnswer(question));
            } else if (errorMsg != null && errorMsg.contains("超时")) {
                vo.setAnswer("抱歉，AI服务响应超时。但我可以告诉您：\n" + platformContext + "\n\n您可以尝试询问更具体的问题，如\"推荐玄幻小说\"或\"网站有多少用户\"。");
            } else {
                vo.setAnswer("抱歉，AI服务暂时无法响应。但我可以帮您：\n" + platformContext + "\n\n请尝试询问：\n• \"推荐[类型]小说\"\n• \"网站有多少用户\"\n• \"如何成为作者\"");
            }
        }
        return vo;
    }

    private String buildPlatformContext() {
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
        context.append("• 月票投票、会员福利、活动优惠\n");

        return context.toString();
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
            return "会员特权包括：\n• 免费阅读平台精选内容\n• 专属会员标识\n• 更多月票投票机会\n• 会员专属活动\n\n开通会员请前往\"个人中心-会员中心\"。更多问题请告诉我！";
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

    private String extractCategory(String question) {
        String lowerQuestion = question.toLowerCase();
        for (String cat : NOVEL_CATEGORIES) {
            if (lowerQuestion.contains(cat)) {
                return cat;
            }
        }
        return null;
    }

    private ChatAskVO handleNovelRecommend(String question, ChatAskVO vo) {
        String category = extractCategory(question);
        List<Novel> novels;
        String answer;
        boolean categoryNotFound = false;

        log.info("handleNovelRecommend - question: {}, extracted category: {}", question, category);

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

        if (category != null && novels.isEmpty()) {
            categoryNotFound = true;
            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Novel::getStatus, 1);
            wrapper.orderByDesc(Novel::getReadCount);
            wrapper.last("LIMIT 10");
            novels = novelMapper.selectList(wrapper);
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
            try {
                String aiResponse = aiConfigService.callAi(
                    "用户想要[" + category + "]类小说推荐，但平台暂无此类小说。请用友好的方式推荐一些热门小说类型，并鼓励用户尝试其他分类。回复要简洁，100字以内。",
                    100, "智能助手"
                );
                vo.setAnswer(vo.getAnswer() + "\n\n💡 " + aiResponse);
            } catch (Exception e) {
                vo.setAnswer(vo.getAnswer() + "\n\n💡 您可以尝试搜索\"都市\"、\"仙侠\"、\"科幻\"等热门类型的小说，或者告诉我您感兴趣的剧情元素，我来帮您推荐！");
            }
        } else {
            vo.setAnswer(category != null
                ? "根据[" + category + "]类小说的阅读量，为您推荐以下热门作品："
                : "以下是网站的热门推荐小说：");
            vo.setNovels(novelList);
        }
        return vo;
    }

    private ChatAskVO handleUserStats(ChatAskVO vo) {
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
        return vo;
    }

    private ChatAskVO handleNovelStats(ChatAskVO vo) {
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
        return vo;
    }

    private ChatAskVO handleTodayStats(ChatAskVO vo) {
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
        return vo;
    }

    private ChatAskVO handlePendingStats(ChatAskVO vo) {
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
        return vo;
    }

    private ChatAskVO handleOrderStats(ChatAskVO vo) {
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
        return vo;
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

    private ChatAskVO handleNovelRank(ChatAskVO vo) {
        LambdaQueryWrapper<Novel> ticketWrapper = new LambdaQueryWrapper<>();
        ticketWrapper.eq(Novel::getStatus, 1);
        ticketWrapper.orderByDesc(Novel::getMonthlyTicketCount);
        ticketWrapper.last("LIMIT 5");
        List<Novel> ticketNovels = novelMapper.selectList(ticketWrapper);

        LambdaQueryWrapper<Novel> readWrapper = new LambdaQueryWrapper<>();
        readWrapper.eq(Novel::getStatus, 1);
        readWrapper.orderByDesc(Novel::getReadCount);
        readWrapper.last("LIMIT 5");
        List<Novel> readNovels = novelMapper.selectList(readWrapper);

        StringBuilder answer = new StringBuilder();
        answer.append("🏆 热门榜单\n\n");
        answer.append("【月票榜】\n");
        for (int i = 0; i < ticketNovels.size(); i++) {
            Novel n = ticketNovels.get(i);
            answer.append(String.format("%d. 《%s》 - %s (月票: %d)\n",
                i + 1, n.getTitle(), n.getAuthorName(), n.getMonthlyTicketCount()));
        }

        answer.append("\n【阅读榜】\n");
        for (int i = 0; i < readNovels.size(); i++) {
            Novel n = readNovels.get(i);
            answer.append(String.format("%d. 《%s》 - %s (阅读: %d)\n",
                i + 1, n.getTitle(), n.getAuthorName(), n.getReadCount()));
        }

        vo.setAnswer(answer.toString());
        return vo;
    }

    private ChatAskVO handleChapterStats(ChatAskVO vo) {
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
        return vo;
    }

    private ChatAskVO handleHelp(ChatAskVO vo) {
        String answer = "🤖 您好！我是智能小助手，我可以帮您：\n\n" +
            "1️⃣ 推荐小说 - 根据类型推荐热门小说\n" +
            "   示例：\"推荐玄幻小说\"\n\n" +
            "2️⃣ 搜索小说 - 按书名或作者搜索\n" +
            "   示例：\"搜索斗破苍穹\" 或 \"找天蚕土豆的小说\"\n\n" +
            "3️⃣ 查看榜单 - 月票榜、阅读榜等热门排行\n" +
            "   示例：\"热门榜单\" 或 \"月票排行\"\n\n" +
            "4️⃣ 查询统计 - 了解网站用户、小说、章节等数据\n" +
            "   示例：\"网站有多少用户\" 或 \"小说总数\"\n\n" +
            "5️⃣ AI智能回答 - 回答各类问题\n" +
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
}

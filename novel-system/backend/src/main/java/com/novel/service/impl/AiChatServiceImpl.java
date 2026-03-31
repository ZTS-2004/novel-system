package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.entity.Novel;
import com.novel.entity.User;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.AiChatService;
import com.novel.vo.ChatAskVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiChatServiceImpl implements AiChatService {

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public ChatAskVO ask(String question) {
        ChatAskVO vo = new ChatAskVO();
        String lowerQuestion = question.toLowerCase();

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
        } else if (containsAny(lowerQuestion, "帮助", "功能", "你会什么", "能做什么")) {
            return handleHelp(vo);
        } else if (containsAny(lowerQuestion, "你好", "您好", "hi", "hello")) {
            return handleGreeting(vo);
        }

        return handleDefault(vo);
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
        String[] categories = {"玄幻", "都市", "武侠", "仙侠", "科幻", "游戏", "悬疑", "军事", "历史", "言情", "穿越", "重生"};
        String lowerQuestion = question.toLowerCase();
        for (String cat : categories) {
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

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, 1);
        wrapper.orderByDesc(Novel::getReadCount);
        wrapper.last("LIMIT 10");

        if (category != null) {
            wrapper.eq(Novel::getCategory, category);
            novels = novelMapper.selectList(wrapper);
            if (novels.isEmpty()) {
                wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(Novel::getStatus, 1);
                wrapper.orderByDesc(Novel::getReadCount);
                wrapper.last("LIMIT 10");
                novels = novelMapper.selectList(wrapper);
                answer = "抱歉，系统暂无[" + category + "]类小说，以下是网站的热门推荐：";
            } else {
                answer = "根据[" + category + "]类小说的阅读量，为您推荐以下热门作品：";
            }
        } else {
            novels = novelMapper.selectList(wrapper);
            answer = "以下是网站的热门推荐小说：";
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

        vo.setAnswer(answer);
        vo.setNovels(novelList);
        return vo;
    }

    private ChatAskVO handleUserStats(ChatAskVO vo) {
        Long totalUsers = userMapper.selectCount(null);
        LambdaQueryWrapper<User> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(User::getCreateTime, java.time.LocalDate.now().atStartOfDay());
        Long todayUsers = userMapper.selectCount(todayWrapper);

        String answer = String.format(
            "当前网站用户统计：\n" +
            "- 总用户数：%d 人\n" +
            "- 今日新增：%d 人\n" +
            "- 用户数据仅供参考，实际数以管理系统为准",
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
            "当前小说统计：\n" +
            "- 小说总数：%d 本\n" +
            "- 在线小说：%d 本\n" +
            "- 包含各类题材：玄幻、都市、武侠、仙侠等",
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
            "今日数据概览：\n" +
            "- 今日新增用户：%d 人\n" +
            "- 网站小说总数：%d 本",
            todayNewUsers, totalNovels
        );
        vo.setAnswer(answer);
        return vo;
    }

    private ChatAskVO handlePendingStats(ChatAskVO vo) {
        String answer = "待审核内容需登录管理员账号后在\"数据分析\"功能中查看。";
        vo.setAnswer(answer);
        return vo;
    }

    private ChatAskVO handleOrderStats(ChatAskVO vo) {
        String answer = "订单与财务数据需登录管理员账号后在\"数据分析\"功能中查看。";
        vo.setAnswer(answer);
        return vo;
    }

    private ChatAskVO handleHelp(ChatAskVO vo) {
        String answer = "您好！我是智能小助手，我可以帮您：\n\n" +
            "1. 推荐小说：根据类型推荐热门小说，如输入\"推荐玄幻小说\"\n" +
            "2. 查询统计：了解网站用户、小说等基本统计数据\n" +
            "3. 解答疑问：回答关于网站使用的问题\n\n" +
            "请直接告诉我您的需求！";
        vo.setAnswer(answer);
        return vo;
    }

    private ChatAskVO handleGreeting(ChatAskVO vo) {
        String answer = "您好！我是智能小助手，很高兴为您服务！\n\n" +
            "您可以问我：\n" +
            "- \"推荐玄幻小说\" - 获取热门小说推荐\n" +
            "- \"网站有多少用户\" - 查看用户统计\n" +
            "- \"有哪些小说\" - 浏览全部小说\n\n" +
            "请告诉我您的需求！";
        vo.setAnswer(answer);
        return vo;
    }

    private ChatAskVO handleDefault(ChatAskVO vo) {
        String answer = "您好，我目前可以帮您：\n\n" +
            "1. 推荐热门小说（输入\"推荐玄幻小说\"等）\n" +
            "2. 查看网站基本统计数据\n" +
            "3. 解答常见问题\n\n" +
            "请具体描述您的需求，我会尽力帮助您！";
        vo.setAnswer(answer);
        return vo;
    }
}

package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@Getter
@AllArgsConstructor
public enum NotificationTemplateEnum {
    SYSTEM("SYSTEM", "系统通知", "【系统通知】{content}", Map.of("content", "通知内容")),
    PLATFORM_NEWS("PLATFORM_NEWS", "平台公告", "【平台公告】{title}\n{summary}", Map.of("title", "公告标题", "summary", "公告摘要")),
    REVIEW_PASS("REVIEW", "审核通过", "【审核通过】您的作品《{novelName}》已审核通过，快去更新章节吧！", Map.of("novelName", "小说名称")),
    REVIEW_REJECT("REVIEW", "审核拒绝", "【审核拒绝】您的作品《{novelName}》未通过审核，原因：{reason}", Map.of("novelName", "小说名称", "reason", "拒绝原因")),
    AUTHOR_APPLY_SUBMIT("AUTHOR_APPLY", "作者申请提交", "【作者申请】您已提交作者申请，请等待审核。", Map.of()),
    AUTHOR_APPLY_APPROVED("AUTHOR_APPLY", "作者申请通过", "【作者申请通过】恭喜！您已成为作者，快去发布您的第一部作品吧！", Map.of()),
    AUTHOR_APPLY_REJECTED("AUTHOR_APPLY", "作者申请拒绝", "【作者申请拒绝】抱歉，您的作者申请未通过，原因：{reason}", Map.of("reason", "拒绝原因")),
    WITHDRAWAL_SUCCESS("WITHDRAWAL", "提现成功", "【提现成功】您申请的{amount}元已到账，请注意查收。", Map.of("amount", "提现金额")),
    WITHDRAWAL_FAILED("WITHDRAWAL", "提现失败", "【提现失败】您申请的提现失败了，原因：{reason}", Map.of("reason", "失败原因")),
    INCOME_SUBSCRIBE("INCOME", "订阅收益", "【订阅收益】作品《{novelName}》获得{amount}元订阅收益！", Map.of("novelName", "小说名称", "amount", "收益金额")),
    INCOME_MONTHLY_TICKET("INCOME", "月票收益", "【月票收益】作品《{novelName}》获得{count}张月票，收益{amount}元！", Map.of("novelName", "小说名称", "count", "月票数量", "amount", "收益金额")),
    INCOME_REWARD("INCOME", "打赏收益", "【打赏收益】读者对作品《{novelName}》打赏了{amount}元！", Map.of("novelName", "小说名称", "amount", "打赏金额")),
    CHAPTER_UPDATE("CHAPTER_UPDATE", "章节更新", "【章节更新】作品《{novelName}》更新了第{chapterNum}章：{chapterTitle}", Map.of("novelName", "小说名称", "chapterNum", "章节号", "chapterTitle", "章节标题")),
    RATING("RATING", "作品评分", "【作品评分】读者对作品《{novelName}》打出了{score}分！", Map.of("novelName", "小说名称", "score", "评分")),
    FEEDBACK_REPLY("FEEDBACK", "反馈回复", "【反馈回复】您提交的反馈已有新的回复，快去看看吧！", Map.of()),
    COMMENT("COMMENT", "新评论", "【新评论】读者在作品《{novelName}》中评论：{commentContent}", Map.of("novelName", "小说名称", "commentContent", "评论内容")),
    COMMENT_REPLY("COMMENT_REPLY", "评论回复", "【评论回复】读者回复了您的评论：{replyContent}", Map.of("replyContent", "回复内容")),
    COMMENT_LIKE("COMMENT_LIKE", "评论点赞", "【评论点赞】您的评论获得了{count}个赞！", Map.of("count", "点赞数量")),
    SUBSCRIBE("SUBSCRIBE", "新订阅", "【新订阅】读者{username}订阅了您的作品《{novelName}》！", Map.of("username", "用户名", "novelName", "小说名称"));

    private final String type;
    private final String subType;
    private final String template;
    private final Map<String, String> variables;

    public static NotificationTemplateEnum fromTypeAndSubType(String type, String subType) {
        for (NotificationTemplateEnum template : values()) {
            if (template.type.equals(type) && template.subType.equals(subType)) {
                return template;
            }
        }
        return null;
    }

    public String render(Map<String, Object> params) {
        String result = this.template;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String key = entry.getKey();
            Object value = params.get(key);
            if (value != null) {
                result = result.replace("{" + key + "}", value.toString());
            }
        }
        return result;
    }

    public String buildTitle() {
        return this.subType;
    }
}
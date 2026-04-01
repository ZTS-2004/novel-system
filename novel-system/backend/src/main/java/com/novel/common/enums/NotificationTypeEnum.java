package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NotificationTypeEnum {
    SYSTEM("SYSTEM", "系统通知", "SYSTEM", "/user/notifications", "跳转通知列表"),
    PLATFORM_NEWS("PLATFORM_NEWS", "平台公告", "NEWS", "/news/{id}", "跳转新闻详情"),
    REVIEW("REVIEW", "审核通知", "NOVEL", "/author/novels/{novelId}", "跳转作品管理"),
    AUTHOR_APPLY("AUTHOR_APPLY", "作者申请", "AUTHOR", "/user", "跳转个人中心"),
    WITHDRAWAL("WITHDRAWAL", "提现通知", "INCOME", "/user/income", "跳转收益页面"),
    INCOME("INCOME", "收益通知", "INCOME", "/user/income", "跳转收益页面"),
    CHAPTER_UPDATE("CHAPTER_UPDATE", "章节更新", "CHAPTER", "/novel/{novelId}/chapter/{chapterId}", "跳转阅读页"),
    RATING("RATING", "评分通知", "NOVEL", "/novel/{id}", "跳转小说详情"),
    FEEDBACK("FEEDBACK", "反馈回复", "FEEDBACK", "/user/feedback/{id}", "跳转反馈详情"),
    COMMENT("COMMENT", "评论通知", "NOVEL", "/novel/{id}", "跳转小说详情"),
    COMMENT_REPLY("COMMENT_REPLY", "回复通知", "NOVEL", "/novel/{id}", "跳转小说详情"),
    COMMENT_LIKE("COMMENT_LIKE", "点赞通知", "NOVEL", "/novel/{id}", "跳转小说详情"),
    SUBSCRIBE("SUBSCRIBE", "订阅通知", "NOVEL", "/novel/{id}", "跳转小说详情");

    private final String code;
    private final String description;
    private final String relatedType;
    private final String defaultPath;
    private final String pathDescription;

    public static NotificationTypeEnum fromCode(String code) {
        for (NotificationTypeEnum type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    public String getJumpPath(Long relatedId, Long novelId, Long chapterId) {
        String path = this.defaultPath;
        if (relatedId != null) {
            path = path.replace("{id}", relatedId.toString());
        }
        if (novelId != null) {
            path = path.replace("{novelId}", novelId.toString());
        }
        if (chapterId != null) {
            path = path.replace("{chapterId}", chapterId.toString());
        }
        return path;
    }
}

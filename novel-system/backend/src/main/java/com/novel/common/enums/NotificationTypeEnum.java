package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NotificationTypeEnum {
    AUTHOR_APPLY("AUTHOR_APPLY", "作者申请"),
    REVIEW("REVIEW", "审核通知"),
    INCOME("INCOME", "收益通知"),
    SYSTEM("SYSTEM", "系统通知"),
    WITHDRAWAL("WITHDRAWAL", "提现通知"),
    COMMENT("COMMENT", "评论通知"),
    COMMENT_REPLY("COMMENT_REPLY", "评论回复通知"),
    COMMENT_LIKE("COMMENT_LIKE", "评论点赞通知"),
    CHAPTER_UPDATE("CHAPTER_UPDATE", "章节更新通知"),
    RATING("RATING", "评分通知"),
    FEEDBACK("FEEDBACK", "反馈通知");

    private final String code;
    private final String description;

    public static NotificationTypeEnum fromCode(String code) {
        for (NotificationTypeEnum type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}

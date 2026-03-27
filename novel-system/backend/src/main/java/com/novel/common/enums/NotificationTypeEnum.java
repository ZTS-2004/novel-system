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
    RATING("RATING", "评分通知");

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

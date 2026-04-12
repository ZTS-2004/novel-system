package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FeedbackStatusEnum {
    PENDING(0, "待处理"),
    CLASSIFIED(1, "已分类"),
    ASSIGNED(2, "已分派"),
    PROCESSING(3, "处理中"),
    RESOLVED(4, "已解决"),
    USER_CONFIRMING(5, "待用户确认"),
    CONFIRMED(6, "用户已确认"),
    CLOSED(7, "已关闭"),
    REJECTED(8, "已驳回");

    private final int code;
    private final String description;

    public static FeedbackStatusEnum fromCode(Integer code) {
        if (code == null) return null;
        for (FeedbackStatusEnum status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }
}

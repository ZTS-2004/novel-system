package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FeedbackStatusEnum {
    PENDING(0, "待处理"),
    PROCESSING(1, "处理中"),
    RESOLVED(2, "已处理"),
    REJECTED(3, "已驳回");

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

package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FeedbackPriorityEnum {
    URGENT(1, "紧急"),
    NORMAL(2, "普通"),
    LOW(3, "低");

    private final int code;
    private final String description;

    public static FeedbackPriorityEnum fromCode(Integer code) {
        if (code == null) return null;
        for (FeedbackPriorityEnum priority : values()) {
            if (priority.code == code) {
                return priority;
            }
        }
        return null;
    }
}

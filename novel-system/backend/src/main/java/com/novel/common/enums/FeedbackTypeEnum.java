package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FeedbackTypeEnum {
    NOVEL("NOVEL", "小说反馈"),
    CHAPTER("CHAPTER", "章节反馈"),
    COMMENT("COMMENT", "评论反馈"),
    ORDER("ORDER", "订单反馈");

    private final String code;
    private final String description;

    public static FeedbackTypeEnum fromCode(String code) {
        for (FeedbackTypeEnum type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}

package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ChapterStatusEnum {
    CHAPTER_PENDING(0, "待审核"),
    CHAPTER_APPROVED(1, "已通过"),
    CHAPTER_REJECTED(2, "已拒绝"),
    CHAPTER_OFFLINE(3, "已下架");

    private final Integer code;
    private final String description;

    public static ChapterStatusEnum fromCode(Integer code) {
        for (ChapterStatusEnum status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return CHAPTER_PENDING;
    }
}

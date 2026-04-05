package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NovelStatusEnum {
    NOVEL_PENDING(0, "待审核"),
    NOVEL_APPROVED(1, "已通过"),
    NOVEL_REJECTED(2, "已拒绝"),
    NOVEL_DOWN(3, "已下架"),
    NOVEL_ONLINE(4, "已上架");

    private final Integer code;
    private final String description;

    public static NovelStatusEnum fromCode(Integer code) {
        for (NovelStatusEnum status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return NOVEL_PENDING;
    }
}

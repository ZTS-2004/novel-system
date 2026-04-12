package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ReviewStatusEnum {
    PENDING(0, "待审核"),
    APPROVED(1, "已通过"),
    REJECTED(2, "已拒绝"),
    RESUBMITTED(3, "已重提");

    private final int code;
    private final String description;

    public static ReviewStatusEnum fromCode(Integer code) {
        if (code == null) return null;
        for (ReviewStatusEnum status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }
}

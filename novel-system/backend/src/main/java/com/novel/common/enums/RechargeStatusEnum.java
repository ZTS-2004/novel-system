package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 充值订单状态枚举
 */
@Getter
@AllArgsConstructor
public enum RechargeStatusEnum {
    PENDING(0, "待处理"),
    COMPLETED(1, "已完成"),
    CANCELLED(2, "已取消");

    private final int code;
    private final String description;

    public static String getDescription(int code) {
        for (RechargeStatusEnum status : values()) {
            if (status.code == code) {
                return status.description;
            }
        }
        return "未知";
    }
}

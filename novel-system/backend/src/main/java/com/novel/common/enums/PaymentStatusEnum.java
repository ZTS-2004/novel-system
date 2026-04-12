package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentStatusEnum {
    PENDING(0, "待支付"),
    PAYING(1, "支付中"),
    PAID(2, "已支付"),
    FAILED(3, "支付失败"),
    CANCELLED(4, "已取消"),
    REFUNDING(5, "退款中"),
    REFUNDED(6, "已退款"),
    EXPIRED(7, "已过期");

    private final int code;
    private final String description;

    public static PaymentStatusEnum fromCode(Integer code) {
        if (code == null) return null;
        for (PaymentStatusEnum status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }

    public static boolean canTransition(Integer from, Integer to) {
        PaymentStatusEnum fromStatus = fromCode(from);
        PaymentStatusEnum toStatus = fromCode(to);
        if (fromStatus == null || toStatus == null) return false;
        switch (fromStatus) {
            case PENDING:
                return toStatus == PAYING || toStatus == CANCELLED || toStatus == EXPIRED;
            case PAYING:
                return toStatus == PAID || toStatus == FAILED || toStatus == CANCELLED;
            case PAID:
                return toStatus == REFUNDING;
            case FAILED:
                return toStatus == PENDING || toStatus == CANCELLED;
            case REFUNDING:
                return toStatus == REFUNDED || toStatus == PAID;
            default:
                return false;
        }
    }
}

package com.novel.common.enums;

public enum WithdrawalStatusEnum {
    PENDING(0, "待处理"),
    APPROVED(1, "已通过"),
    REJECTED(2, "已拒绝");

    private final int code;
    private final String description;

    WithdrawalStatusEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static WithdrawalStatusEnum fromCode(int code) {
        for (WithdrawalStatusEnum status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }
}
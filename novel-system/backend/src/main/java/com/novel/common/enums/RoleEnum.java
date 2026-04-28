package com.novel.common.enums;

/**
 * 角色枚举类
 */
public enum RoleEnum {
    USER(0, "USER", "普通用户"),
    AUTHOR(1, "AUTHOR", "作者"),
    ADMIN(2, "ADMIN", "管理员");

    private final int value;
    private final String code;
    private final String description;

    RoleEnum(int value, String code, String description) {
        this.value = value;
        this.code = code;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static RoleEnum fromCode(String code) {
        for (RoleEnum role : values()) {
            if (role.code.equals(code)) {
                return role;
            }
        }
        return null;
    }

    public static RoleEnum fromValue(int value) {
        for (RoleEnum role : values()) {
            if (role.value == value) {
                return role;
            }
        }
        return null;
    }
}

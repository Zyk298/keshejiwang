package com.guo.easychat.entity;

/**
 * 用户状态枚举
 */
public enum UserStatus {
    ACTIVE("ACTIVE", "活跃"),
    BANNED("BANNED", "封禁"),
    PENDING("PENDING", "待激活");

    private final String code;
    private final String description;

    UserStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}


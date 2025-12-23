package com.guo.easychat.entity;

public enum FriendRequestStatus {
    PENDING("待处理"),
    ACCEPTED("已接受"),
    REJECTED("已拒绝");

    private final String description;

    FriendRequestStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

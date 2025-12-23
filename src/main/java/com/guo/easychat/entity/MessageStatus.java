package com.guo.easychat.entity;

/**
 * 消息状态枚举
 */
public enum MessageStatus {
    /**
     * 发送中
     */
    SENDING,

    /**
     * 已发送
     */
    SENT,

    /**
     * 已送达
     */
    DELIVERED,

    /**
     * 已读
     */
    READ,

    /**
     * 发送失败
     */
    FAILED
}

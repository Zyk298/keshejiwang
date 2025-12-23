package com.guo.easychat.entity;

import lombok.*;

import java.time.LocalDateTime;

/**
 * 好友请求实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FriendRequest {

    /**
     * 主键
     */
    private Long id;

    /**
     * 发起者用户ID
     */
    private Long fromUserId;

    /**
     * 接收者用户ID
     */
    private Long toUserId;

    /**
     * 请求消息
     */
    private String message;

    /**
     * 请求状态
     */
    private FriendRequestStatus status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}

package com.guo.easychat.dto;

import com.guo.easychat.entity.FriendRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 好友请求 DTO
 * 用于返回好友请求信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FriendRequestDTO {

    /**
     * 请求ID
     */
    private Long requestId;

    /**
     * 发起者用户ID
     */
    private Long fromUserId;

    /**
     * 发起者昵称
     */
    private String fromNickname;

    /**
     * 发起者头像
     */
    private String fromAvatar;

    /**
     * 发起者性别
     */
    private String fromGender;

    /**
     * 发起者城市
     */
    private String fromCity;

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
}

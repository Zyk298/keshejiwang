package com.guo.easychat.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发送好友请求 DTO
 */
@Data
public class SendFriendRequestRequest {

    /**
     * 目标用户ID
     */
    @NotNull(message = "目标用户ID不能为空")
    private Long toUserId;

    /**
     * 请求消息
     */
    @Size(max = 200, message = "请求消息不能超过200字")
    private String message;
}

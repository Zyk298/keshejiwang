package com.guo.easychat.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 处理好友请求 DTO
 */
@Data
public class HandleFriendRequestRequest {

    /**
     * 是否接受请求
     * true=接受, false=拒绝
     */
    @NotNull(message = "操作类型不能为空")
    private Boolean accept;
}

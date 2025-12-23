package com.guo.easychat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 在线状态传输对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OnlineStatusDTO {
    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 在线状态
     */
    private Boolean isOnline;

    /**
     * 最后活跃时间
     */
    private String lastActiveAt;
}

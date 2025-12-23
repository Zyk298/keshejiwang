package com.guo.easychat.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 好友关系实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Friend {

    /**
     * 主键
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 好友ID
     */
    private Long friendId;

    /**
     * 好友备注
     */
    private String remark;

    /**
     * 添加时间
     */
    private LocalDateTime createdAt;
}

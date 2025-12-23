package com.guo.easychat.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 会话成员实体类
 * 管理会话成员信息和未读消息数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversationMember {
    /**
     * 主键
     */
    private Long id;

    /**
     * 会话ID
     */
    private Long conversationId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 未读消息数
     */
    private Integer unreadCount;

    /**
     * 最后已读消息ID
     */
    private Long lastReadMessageId;

    /**
     * 最后阅读时间
     */
    private LocalDateTime lastReadAt;

    /**
     * 加入时间
     */
    private LocalDateTime joinedAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}

package com.guo.easychat.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 会话实体类
 * 用于管理用户之间的聊天会话
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {
    /**
     * 会话ID
     */
    private Long id;

    /**
     * 用户1 ID (较小的ID)
     */
    private Long user1Id;

    /**
     * 用户2 ID (较大的ID)
     */
    private Long user2Id;

    /**
     * 最后一条消息ID
     */
    private Long lastMessageId;

    /**
     * 最后消息时间
     */
    private LocalDateTime lastMessageTime;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 获取对方用户ID
     * 
     * @param currentUserId 当前用户ID
     * @return 对方用户ID
     */
    public Long getOtherUserId(Long currentUserId) {
        if (currentUserId.equals(user1Id)) {
            return user2Id;
        } else if (currentUserId.equals(user2Id)) {
            return user1Id;
        }
        return null;
    }

    /**
     * 检查用户是否在会话中
     * 
     * @param userId 用户ID
     * @return 是否在会话中
     */
    public boolean containsUser(Long userId) {
        return userId.equals(user1Id) || userId.equals(user2Id);
    }
}

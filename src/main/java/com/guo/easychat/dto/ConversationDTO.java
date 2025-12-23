package com.guo.easychat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 会话传输对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversationDTO {
    /**
     * 会话ID
     */
    private Long id;

    /**
     * 对方用户ID
     */
    private Long otherUserId;

    /**
     * 对方用户昵称
     */
    private String otherUserNickname;

    /**
     * 对方用户头像
     */
    private String otherUserAvatar;

    /**
     * 对方在线状态
     */
    private Boolean isOnline;

    /**
     * 最后一条消息内容
     */
    private String lastMessageContent;

    /**
     * 最后消息时间
     */
    private LocalDateTime lastMessageTime;

    /**
     * 未读消息数
     */
    private Integer unreadCount;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}

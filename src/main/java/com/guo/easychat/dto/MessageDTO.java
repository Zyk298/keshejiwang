package com.guo.easychat.dto;

import com.guo.easychat.entity.MessageStatus;
import com.guo.easychat.entity.MessageType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 消息传输对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageDTO {
    /**
     * 消息ID
     */
    private Long id;

    /**
     * 会话ID
     */
    private Long conversationId;

    /**
     * 发送者ID
     */
    private Long senderId;

    /**
     * 发送者昵称
     */
    private String senderNickname;

    /**
     * 发送者头像
     */
    private String senderAvatar;

    /**
     * 接收者ID
     */
    private Long receiverId;

    /**
     * 接收者昵称
     */
    private String receiverNickname;

    /**
     * 接收者头像
     */
    private String receiverAvatar;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息类型
     */
    private MessageType messageType;

    /**
     * 消息状态
     */
    private MessageStatus status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 是否已读
     */
    private Boolean isRead;
}

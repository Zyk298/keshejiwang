package com.guo.easychat.service;

import com.guo.easychat.dto.MessageDTO;
import com.guo.easychat.entity.Message;

import java.util.List;

/**
 * 消息服务接口
 */
public interface MessageService {

    /**
     * 发送消息
     * 
     * @param senderId    发送者ID
     * @param receiverId  接收者ID
     * @param content     消息内容
     * @param messageType 消息类型
     * @return 消息实体
     */
    Message sendMessage(Long senderId, Long receiverId, String content, String messageType);

    /**
     * 获取会话的消息列表
     * 
     * @param conversationId 会话ID
     * @param userId         当前用户ID（用于权限验证）
     * @param page           页码（从1开始）
     * @param pageSize       每页数量
     * @return 消息DTO列表
     */
    List<MessageDTO> getMessageList(Long conversationId, Long userId, Integer page, Integer pageSize);

    /**
     * 标记单条消息为已读
     * 
     * @param messageId 消息ID
     * @param userId    当前用户ID（必须是接收者）
     */
    void markMessageAsRead(Long messageId, Long userId);

    /**
     * 标记会话所有消息为已读
     * 
     * @param conversationId 会话ID
     * @param userId         当前用户ID（接收者）
     */
    void markConversationAsRead(Long conversationId, Long userId);

    /**
     * 撤回消息
     * 
     * @param messageId 消息ID
     * @param userId    当前用户ID（必须是发送者）
     */
    void recallMessage(Long messageId, Long userId);

    /**
     * 获取用户的离线消息
     * 
     * @param userId 用户ID
     * @param limit  限制数量
     * @return 消息DTO列表
     */
    List<MessageDTO> getOfflineMessages(Long userId, Integer limit);

    /**
     * 统计用户的未读消息总数
     * 
     * @param userId 用户ID
     * @return 未读消息总数
     */
    int countUnreadMessages(Long userId);

    /**
     * 统计会话的未读消息数
     * 
     * @param conversationId 会话ID
     * @param userId         用户ID
     * @return 未读消息数
     */
    int countConversationUnreadMessages(Long conversationId, Long userId);

    /**
     * 根据ID查询消息
     * 
     * @param messageId 消息ID
     * @return 消息实体
     */
    Message getMessageById(Long messageId);
}

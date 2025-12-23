package com.guo.easychat.service;

import com.guo.easychat.dto.ConversationDTO;
import com.guo.easychat.entity.Conversation;

import java.util.List;

/**
 * 会话服务接口
 */
public interface ConversationService {

    /**
     * 获取或创建会话
     * 如果两个用户之间已有会话则返回，否则创建新会话
     * 
     * @param userId1 用户1 ID
     * @param userId2 用户2 ID
     * @return 会话实体
     */
    Conversation getOrCreateConversation(Long userId1, Long userId2);

    /**
     * 根据ID查询会话
     * 
     * @param conversationId 会话ID
     * @return 会话实体
     */
    Conversation getConversationById(Long conversationId);

    /**
     * 获取用户的会话列表
     * 
     * @param userId   用户ID
     * @param page     页码（从1开始）
     * @param pageSize 每页数量
     * @return 会话DTO列表
     */
    List<ConversationDTO> getConversationList(Long userId, Integer page, Integer pageSize);

    /**
     * 删除会话
     * 
     * @param conversationId 会话ID
     * @param userId         当前用户ID（用于权限验证）
     */
    void deleteConversation(Long conversationId, Long userId);

    /**
     * 验证用户是否有权限访问会话
     * 
     * @param conversationId 会话ID
     * @param userId         用户ID
     * @return 是否有权限
     */
    boolean hasPermission(Long conversationId, Long userId);

    /**
     * 更新会话最后消息信息
     * 
     * @param conversationId 会话ID
     * @param messageId      消息ID
     */
    void updateLastMessage(Long conversationId, Long messageId);

    /**
     * 统计用户的会话数量
     * 
     * @param userId 用户ID
     * @return 会话数量
     */
    int countConversations(Long userId);
}

package com.guo.easychat.service;

import com.guo.easychat.entity.Message;

/**
 * 消息队列服务接口
 */
public interface MessageQueueService {

    /**
     * 异步保存消息到数据库
     * 
     * @param message 消息对象
     */
    void asyncSaveMessage(Message message);

    /**
     * 异步更新会话最后消息
     * 
     * @param conversationId 会话ID
     * @param messageId      消息ID
     */
    void asyncUpdateConversation(Long conversationId, Long messageId);

    /**
     * 异步更新未读消息数
     * 
     * @param conversationId 会话ID
     * @param userId         用户ID
     * @param increment      增量
     */
    void asyncUpdateUnreadCount(Long conversationId, Long userId, int increment);
}

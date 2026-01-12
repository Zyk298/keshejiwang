package com.guo.easychat.service.impl;

import com.guo.easychat.dto.MessageDTO;
import com.guo.easychat.entity.*;
import com.guo.easychat.exception.BusinessException;
import com.guo.easychat.mapper.ConversationMemberMapper;
import com.guo.easychat.mapper.MessageMapper;
import com.guo.easychat.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息服务实现类（集成 Redis 缓存和 RocketMQ）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;
    private final ConversationMemberMapper conversationMemberMapper;
    private final ConversationService conversationService;
    private final CacheService cacheService;
    private final MessageQueueService messageQueueService;
    private final WebSocketService webSocketService;

    @Override
    @Transactional
    public Message sendMessage(Long senderId, Long receiverId, String content, String messageType) {
        // 1. 验证参数
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException(400, "消息内容不能为空");
        }

        // 2. 获取或创建会话
        Conversation conversation = conversationService.getOrCreateConversation(senderId, receiverId);

        // 3. 创建消息
        Message message = new Message();
        message.setConversationId(conversation.getId());
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content.trim());
        message.setMessageType(MessageType.valueOf(messageType != null ? messageType : "TEXT"));
        message.setStatus(MessageStatus.SENT);

        // 4. 同步保存消息到数据库（保证消息ID生成）
        messageMapper.insert(message);

        // 5. 异步更新会话最后消息（使用 RocketMQ）
        messageQueueService.asyncUpdateConversation(conversation.getId(), message.getId());

        // 6. 异步增加接收者的未读消息数（使用 RocketMQ）
        messageQueueService.asyncUpdateUnreadCount(conversation.getId(), receiverId, 1);

        // 7. 更新缓存中的未读数
        cacheService.incrementUnreadCount(receiverId, conversation.getId(), 1);
        // 删除总未读数缓存，下次查询时重新计算
        cacheService.deleteTotalUnreadCountCache(receiverId);

        // 8. 通过 WebSocket 实时推送消息
        webSocketService.sendToUser(receiverId, "/queue/messages", message);

        log.info("用户 {} 向用户 {} 发送消息, 会话ID: {}, 消息ID: {}",
                senderId, receiverId, conversation.getId(), message.getId());

        return message;
    }

    @Override
    public List<MessageDTO> getMessageList(Long conversationId, Long userId, Integer page, Integer pageSize) {
        // 1. 验证权限
        if (!conversationService.hasPermission(conversationId, userId)) {
            throw new BusinessException(403, "无权访问此会话");
        }

        // 2. 参数验证
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1 || pageSize > 100) {
            pageSize = 50;
        }

        // 3. 计算偏移量
        int offset = (page - 1) * pageSize;

        // 4. 查询消息列表
        return messageMapper.findMessagesByConversationId(conversationId, offset, pageSize);
    }

    @Override
    @Transactional
    public void markMessageAsRead(Long messageId, Long userId) {
        // 1. 查询消息
        Message message = messageMapper.findById(messageId);
        if (message == null) {
            throw new BusinessException(404, "消息不存在");
        }

        // 2. 验证权限（必须是接收者）
        if (!message.getReceiverId().equals(userId)) {
            throw new BusinessException(403, "无权标记此消息");
        }

        // 3. 如果已经是已读状态，直接返回
        if (MessageStatus.READ.equals(message.getStatus())) {
            return;
        }

        // 4. 更新消息状态
        messageMapper.updateStatus(messageId, MessageStatus.READ);

        // 5. 更新会话成员的未读数（减1）
        ConversationMember member = conversationMemberMapper.findByConversationIdAndUserId(
                message.getConversationId(), userId);
        if (member != null && member.getUnreadCount() > 0) {
            conversationMemberMapper.incrementUnreadCount(
                    message.getConversationId(), userId, -1);

            // 更新缓存
            cacheService.incrementUnreadCount(userId, message.getConversationId(), -1);
            cacheService.deleteTotalUnreadCountCache(userId);
        }

        log.info("用户 {} 标记消息 {} 为已读", userId, messageId);
    }

    @Override
    @Transactional
    public void markConversationAsRead(Long conversationId, Long userId) {
        // 1. 验证权限
        if (!conversationService.hasPermission(conversationId, userId)) {
            throw new BusinessException(403, "无权访问此会话");
        }

        // 2. 批量更新消息状态为已读
        messageMapper.markMessagesAsRead(conversationId, userId);

        // 3. 重置未读消息数
        conversationMemberMapper.resetUnreadCount(conversationId, userId, LocalDateTime.now());

        // 4. 更新缓存
        cacheService.cacheUnreadCount(userId, conversationId, 0);
        cacheService.deleteTotalUnreadCountCache(userId);

        log.info("用户 {} 标记会话 {} 所有消息为已读", userId, conversationId);
    }

    @Override
    @Transactional
    public void recallMessage(Long messageId, Long userId) {
        // 1. 查询消息
        Message message = messageMapper.findById(messageId);
        if (message == null) {
            throw new BusinessException(404, "消息不存在");
        }

        // 2. 验证权限（必须是发送者）
        if (!message.getSenderId().equals(userId)) {
            throw new BusinessException(403, "只能撤回自己发送的消息");
        }

        // 3. 验证时间（只能撤回2分钟内的消息）
        LocalDateTime twoMinutesAgo = LocalDateTime.now().minusMinutes(2);
        if (message.getCreatedAt().isBefore(twoMinutesAgo)) {
            throw new BusinessException(400, "只能撤回2分钟内的消息");
        }

        // 4. 删除消息
        messageMapper.deleteById(messageId);

        // 5. 如果消息未读，减少接收者的未读数
        if (!MessageStatus.READ.equals(message.getStatus())) {
            ConversationMember member = conversationMemberMapper.findByConversationIdAndUserId(
                    message.getConversationId(), message.getReceiverId());
            if (member != null && member.getUnreadCount() > 0) {
                conversationMemberMapper.incrementUnreadCount(
                        message.getConversationId(), message.getReceiverId(), -1);

                // 更新缓存
                cacheService.incrementUnreadCount(message.getReceiverId(),
                        message.getConversationId(), -1);
                cacheService.deleteTotalUnreadCountCache(message.getReceiverId());
            }
        }

        log.info("用户 {} 撤回了消息 {}", userId, messageId);
    }

    @Override
    public List<MessageDTO> getOfflineMessages(Long userId, Integer limit) {
        if (limit == null || limit < 1 || limit > 100) {
            limit = 50;
        }
        return messageMapper.findOfflineMessages(userId, limit);
    }

    @Override
    public int countUnreadMessages(Long userId) {
        // 先从缓存获取
        Integer cachedCount = cacheService.getCachedTotalUnreadCount(userId);
        if (cachedCount != null) {
            return cachedCount;
        }

        // 缓存未命中，查询数据库
        int count = messageMapper.countAllUnreadMessages(userId);

        // 缓存结果
        cacheService.cacheTotalUnreadCount(userId, count);

        return count;
    }

    @Override
    public int countConversationUnreadMessages(Long conversationId, Long userId) {
        // 先从缓存获取
        Integer cachedCount = cacheService.getCachedUnreadCount(userId, conversationId);
        if (cachedCount != null) {
            return cachedCount;
        }

        // 缓存未命中，查询数据库
        int count = messageMapper.countUnreadMessages(conversationId, userId);

        // 缓存结果
        cacheService.cacheUnreadCount(userId, conversationId, count);

        return count;
    }

    @Override
    public Message getMessageById(Long messageId) {
        Message message = messageMapper.findById(messageId);
        if (message == null) {
            throw new BusinessException(404, "消息不存在");
        }
        return message;
    }
}

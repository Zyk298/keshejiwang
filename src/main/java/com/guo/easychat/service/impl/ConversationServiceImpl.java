package com.guo.easychat.service.impl;

import com.guo.easychat.dto.ConversationDTO;
import com.guo.easychat.entity.Conversation;
import com.guo.easychat.entity.ConversationMember;
import com.guo.easychat.exception.BusinessException;
import com.guo.easychat.mapper.ConversationMapper;
import com.guo.easychat.mapper.ConversationMemberMapper;
import com.guo.easychat.mapper.FriendMapper;
import com.guo.easychat.service.CacheService;
import com.guo.easychat.service.ConversationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会话服务实现类（集成 Redis 缓存）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {

    private final ConversationMapper conversationMapper;
    private final ConversationMemberMapper conversationMemberMapper;
    private final FriendMapper friendMapper;
    private final CacheService cacheService;

    @Override
    @Transactional
    public Conversation getOrCreateConversation(Long userId1, Long userId2) {
        // 1. 验证不能和自己创建会话
        if (userId1.equals(userId2)) {
            throw new BusinessException(400, "不能和自己创建会话");
        }

        // 2. 验证是否为好友（使用缓存）
        Boolean isFriend = cacheService.getCachedFriendRelation(userId1, userId2);
        if (isFriend == null) {
            // 缓存未命中，查询数据库
            isFriend = friendMapper.isFriend(userId1, userId2) > 0;
            // 缓存结果
            cacheService.cacheFriendRelation(userId1, userId2, isFriend);
        }

        if (!isFriend) {
            throw new BusinessException(403, "只能和好友创建会话");
        }

        // 3. 确保 user1Id < user2Id
        Long user1Id = Math.min(userId1, userId2);
        Long user2Id = Math.max(userId1, userId2);

        // 4. 查询是否已存在会话（使用缓存）
        Conversation conversation = cacheService.getCachedConversation(user1Id, user2Id);
        if (conversation == null) {
            // 缓存未命中，查询数据库
            conversation = conversationMapper.findByUserIds(user1Id, user2Id);
            if (conversation != null) {
                // 缓存结果
                cacheService.cacheConversation(user1Id, user2Id, conversation);
                cacheService.cacheConversationById(conversation.getId(), conversation);
            }
        }

        // 5. 如果不存在则创建
        if (conversation == null) {
            conversation = new Conversation();
            conversation.setUser1Id(user1Id);
            conversation.setUser2Id(user2Id);
            conversationMapper.insert(conversation);

            // 创建会话成员记录
            ConversationMember member1 = new ConversationMember();
            member1.setConversationId(conversation.getId());
            member1.setUserId(user1Id);
            member1.setUnreadCount(0);
            conversationMemberMapper.insert(member1);

            ConversationMember member2 = new ConversationMember();
            member2.setConversationId(conversation.getId());
            member2.setUserId(user2Id);
            member2.setUnreadCount(0);
            conversationMemberMapper.insert(member2);

            // 缓存新创建的会话
            cacheService.cacheConversation(user1Id, user2Id, conversation);
            cacheService.cacheConversationById(conversation.getId(), conversation);

            log.info("创建新会话: 用户 {} 和用户 {}, 会话ID: {}", user1Id, user2Id, conversation.getId());
        }

        return conversation;
    }

    @Override
    public Conversation getConversationById(Long conversationId) {
        // 先从缓存获取
        Conversation conversation = cacheService.getCachedConversationById(conversationId);
        if (conversation == null) {
            // 缓存未命中，查询数据库
            conversation = conversationMapper.findById(conversationId);
            if (conversation == null) {
                throw new BusinessException(404, "会话不存在");
            }
            // 缓存结果
            cacheService.cacheConversationById(conversationId, conversation);
        }
        return conversation;
    }

    @Override
    public List<ConversationDTO> getConversationList(Long userId, Integer page, Integer pageSize) {
        // 参数验证
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1 || pageSize > 100) {
            pageSize = 20;
        }

        // 计算偏移量
        int offset = (page - 1) * pageSize;

        // 查询会话列表（暂不缓存列表，因为列表经常变化）
        return conversationMapper.findConversationsByUserId(userId, offset, pageSize);
    }

    @Override
    @Transactional
    public void deleteConversation(Long conversationId, Long userId) {
        // 1. 验证会话是否存在和权限
        if (!hasPermission(conversationId, userId)) {
            throw new BusinessException(403, "无权删除此会话");
        }

        // 2. 获取会话信息用于删除缓存
        Conversation conversation = getConversationById(conversationId);

        // 3. 删除会话（级联删除会话成员和消息）
        conversationMapper.deleteById(conversationId);

        // 4. 删除缓存
        cacheService.deleteConversationCache(conversation.getUser1Id(), conversation.getUser2Id());
        cacheService.deleteConversationCacheById(conversationId);

        log.info("用户 {} 删除了会话 {}", userId, conversationId);
    }

    @Override
    public boolean hasPermission(Long conversationId, Long userId) {
        Conversation conversation = getConversationById(conversationId);
        return conversation.containsUser(userId);
    }

    @Override
    @Transactional
    public void updateLastMessage(Long conversationId, Long messageId) {
        conversationMapper.updateLastMessage(conversationId, messageId, LocalDateTime.now());

        // 删除会话缓存，下次查询时重新加载
        cacheService.deleteConversationCacheById(conversationId);
    }

    @Override
    public int countConversations(Long userId) {
        return conversationMapper.countByUserId(userId);
    }
}

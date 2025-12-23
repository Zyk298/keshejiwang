package com.guo.easychat.service.impl;

import com.guo.easychat.constant.CacheConstants;
import com.guo.easychat.entity.Conversation;
import com.guo.easychat.service.CacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheServiceImpl implements CacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public void cacheFriendRelation(Long userId, Long friendId, boolean isFriend) {
        String key = CacheConstants.FRIEND_RELATION_PREFIX + userId + ":" + friendId;
        redisTemplate.opsForValue().set(key, isFriend,
                CacheConstants.FRIEND_EXPIRE_SECONDS, TimeUnit.SECONDS);
        log.debug("缓存好友关系: {} -> {}, isFriend: {}", userId, friendId, isFriend);
    }

    @Override
    public Boolean getCachedFriendRelation(Long userId, Long friendId) {
        String key = CacheConstants.FRIEND_RELATION_PREFIX + userId + ":" + friendId;
        Object value = redisTemplate.opsForValue().get(key);
        if (value instanceof Boolean) {
            log.debug("命中好友关系缓存: {} -> {}", userId, friendId);
            return (Boolean) value;
        }
        log.debug("未命中好友关系缓存: {} -> {}", userId, friendId);
        return null;
    }

    @Override
    public void deleteFriendRelationCache(Long userId, Long friendId) {
        String key1 = CacheConstants.FRIEND_RELATION_PREFIX + userId + ":" + friendId;
        String key2 = CacheConstants.FRIEND_RELATION_PREFIX + friendId + ":" + userId;
        redisTemplate.delete(key1);
        redisTemplate.delete(key2);
        log.debug("删除好友关系缓存: {} <-> {}", userId, friendId);
    }

    @Override
    public void cacheConversation(Long user1Id, Long user2Id, Conversation conversation) {
        String key = CacheConstants.CONVERSATION_PREFIX + user1Id + ":" + user2Id;
        redisTemplate.opsForValue().set(key, conversation,
                CacheConstants.CONVERSATION_EXPIRE_SECONDS, TimeUnit.SECONDS);
        log.debug("缓存会话: {} <-> {}, conversationId: {}", user1Id, user2Id, conversation.getId());
    }

    @Override
    public Conversation getCachedConversation(Long user1Id, Long user2Id) {
        String key = CacheConstants.CONVERSATION_PREFIX + user1Id + ":" + user2Id;
        Object value = redisTemplate.opsForValue().get(key);
        if (value instanceof Conversation) {
            log.debug("命中会话缓存: {} <-> {}", user1Id, user2Id);
            return (Conversation) value;
        }
        log.debug("未命中会话缓存: {} <-> {}", user1Id, user2Id);
        return null;
    }

    @Override
    public void cacheConversationById(Long conversationId, Conversation conversation) {
        String key = CacheConstants.CONVERSATION_ID_PREFIX + conversationId;
        redisTemplate.opsForValue().set(key, conversation,
                CacheConstants.CONVERSATION_EXPIRE_SECONDS, TimeUnit.SECONDS);
        log.debug("缓存会话ID: {}", conversationId);
    }

    @Override
    public Conversation getCachedConversationById(Long conversationId) {
        String key = CacheConstants.CONVERSATION_ID_PREFIX + conversationId;
        Object value = redisTemplate.opsForValue().get(key);
        if (value instanceof Conversation) {
            log.debug("命中会话ID缓存: {}", conversationId);
            return (Conversation) value;
        }
        log.debug("未命中会话ID缓存: {}", conversationId);
        return null;
    }

    @Override
    public void deleteConversationCache(Long user1Id, Long user2Id) {
        String key = CacheConstants.CONVERSATION_PREFIX + user1Id + ":" + user2Id;
        redisTemplate.delete(key);
        log.debug("删除会话缓存: {} <-> {}", user1Id, user2Id);
    }

    @Override
    public void deleteConversationCacheById(Long conversationId) {
        String key = CacheConstants.CONVERSATION_ID_PREFIX + conversationId;
        redisTemplate.delete(key);
        log.debug("删除会话ID缓存: {}", conversationId);
    }

    @Override
    public void cacheUnreadCount(Long userId, Long conversationId, int count) {
        String key = CacheConstants.UNREAD_COUNT_PREFIX + userId + ":" + conversationId;
        redisTemplate.opsForValue().set(key, count,
                CacheConstants.CONVERSATION_EXPIRE_SECONDS, TimeUnit.SECONDS);
        log.debug("缓存未读数: userId={}, conversationId={}, count={}", userId, conversationId, count);
    }

    @Override
    public Integer getCachedUnreadCount(Long userId, Long conversationId) {
        String key = CacheConstants.UNREAD_COUNT_PREFIX + userId + ":" + conversationId;
        Object value = redisTemplate.opsForValue().get(key);
        if (value instanceof Integer) {
            return (Integer) value;
        }
        return null;
    }

    @Override
    public void incrementUnreadCount(Long userId, Long conversationId, int increment) {
        String key = CacheConstants.UNREAD_COUNT_PREFIX + userId + ":" + conversationId;
        redisTemplate.opsForValue().increment(key, increment);
        redisTemplate.expire(key, CacheConstants.CONVERSATION_EXPIRE_SECONDS, TimeUnit.SECONDS);
        log.debug("增加未读数: userId={}, conversationId={}, increment={}", userId, conversationId, increment);
    }

    @Override
    public void deleteUnreadCountCache(Long userId, Long conversationId) {
        String key = CacheConstants.UNREAD_COUNT_PREFIX + userId + ":" + conversationId;
        redisTemplate.delete(key);
        log.debug("删除未读数缓存: userId={}, conversationId={}", userId, conversationId);
    }

    @Override
    public void cacheTotalUnreadCount(Long userId, int count) {
        String key = CacheConstants.UNREAD_TOTAL_PREFIX + userId;
        redisTemplate.opsForValue().set(key, count,
                CacheConstants.DEFAULT_EXPIRE_SECONDS, TimeUnit.SECONDS);
        log.debug("缓存总未读数: userId={}, count={}", userId, count);
    }

    @Override
    public Integer getCachedTotalUnreadCount(Long userId) {
        String key = CacheConstants.UNREAD_TOTAL_PREFIX + userId;
        Object value = redisTemplate.opsForValue().get(key);
        if (value instanceof Integer) {
            return (Integer) value;
        }
        return null;
    }

    @Override
    public void deleteTotalUnreadCountCache(Long userId) {
        String key = CacheConstants.UNREAD_TOTAL_PREFIX + userId;
        redisTemplate.delete(key);
        log.debug("删除总未读数缓存: userId={}", userId);
    }
}

package com.guo.easychat.service;

import com.guo.easychat.entity.Conversation;

/**
 * Redis 缓存服务接口
 */
public interface CacheService {

    /**
     * 缓存好友关系
     * 
     * @param userId   用户ID
     * @param friendId 好友ID
     * @param isFriend 是否是好友
     */
    void cacheFriendRelation(Long userId, Long friendId, boolean isFriend);

    /**
     * 获取缓存的好友关系
     * 
     * @param userId   用户ID
     * @param friendId 好友ID
     * @return 是否是好友，null表示缓存未命中
     */
    Boolean getCachedFriendRelation(Long userId, Long friendId);

    /**
     * 删除好友关系缓存
     * 
     * @param userId   用户ID
     * @param friendId 好友ID
     */
    void deleteFriendRelationCache(Long userId, Long friendId);

    /**
     * 缓存会话
     * 
     * @param user1Id      用户1 ID
     * @param user2Id      用户2 ID
     * @param conversation 会话对象
     */
    void cacheConversation(Long user1Id, Long user2Id, Conversation conversation);

    /**
     * 获取缓存的会话
     * 
     * @param user1Id 用户1 ID
     * @param user2Id 用户2 ID
     * @return 会话对象，null表示缓存未命中
     */
    Conversation getCachedConversation(Long user1Id, Long user2Id);

    /**
     * 根据会话ID缓存会话
     * 
     * @param conversationId 会话ID
     * @param conversation   会话对象
     */
    void cacheConversationById(Long conversationId, Conversation conversation);

    /**
     * 根据会话ID获取缓存的会话
     * 
     * @param conversationId 会话ID
     * @return 会话对象，null表示缓存未命中
     */
    Conversation getCachedConversationById(Long conversationId);

    /**
     * 删除会话缓存
     * 
     * @param user1Id 用户1 ID
     * @param user2Id 用户2 ID
     */
    void deleteConversationCache(Long user1Id, Long user2Id);

    /**
     * 删除会话ID缓存
     * 
     * @param conversationId 会话ID
     */
    void deleteConversationCacheById(Long conversationId);

    /**
     * 缓存未读消息数
     * 
     * @param userId         用户ID
     * @param conversationId 会话ID
     * @param count          未读数
     */
    void cacheUnreadCount(Long userId, Long conversationId, int count);

    /**
     * 获取缓存的未读消息数
     * 
     * @param userId         用户ID
     * @param conversationId 会话ID
     * @return 未读数，null表示缓存未命中
     */
    Integer getCachedUnreadCount(Long userId, Long conversationId);

    /**
     * 增加未读消息数
     * 
     * @param userId         用户ID
     * @param conversationId 会话ID
     * @param increment      增量
     */
    void incrementUnreadCount(Long userId, Long conversationId, int increment);

    /**
     * 删除未读消息数缓存
     * 
     * @param userId         用户ID
     * @param conversationId 会话ID
     */
    void deleteUnreadCountCache(Long userId, Long conversationId);

    /**
     * 缓存用户总未读消息数
     * 
     * @param userId 用户ID
     * @param count  总未读数
     */
    void cacheTotalUnreadCount(Long userId, int count);

    /**
     * 获取缓存的用户总未读消息数
     * 
     * @param userId 用户ID
     * @return 总未读数，null表示缓存未命中
     */
    Integer getCachedTotalUnreadCount(Long userId);

    /**
     * 删除用户总未读消息数缓存
     * 
     * @param userId 用户ID
     */
    void deleteTotalUnreadCountCache(Long userId);
}

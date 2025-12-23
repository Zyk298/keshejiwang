package com.guo.easychat.constant;

/**
 * 缓存常量
 */
public class CacheConstants {

    /**
     * 好友关系缓存前缀
     * 格式: friend:relation:{userId}:{friendId}
     */
    public static final String FRIEND_RELATION_PREFIX = "friend:relation:";

    /**
     * 用户好友列表缓存前缀
     * 格式: friend:list:{userId}
     */
    public static final String FRIEND_LIST_PREFIX = "friend:list:";

    /**
     * 会话缓存前缀
     * 格式: conversation:{user1Id}:{user2Id}
     */
    public static final String CONVERSATION_PREFIX = "conversation:";

    /**
     * 会话ID缓存前缀
     * 格式: conversation:id:{conversationId}
     */
    public static final String CONVERSATION_ID_PREFIX = "conversation:id:";

    /**
     * 用户会话列表缓存前缀
     * 格式: conversation:list:{userId}
     */
    public static final String CONVERSATION_LIST_PREFIX = "conversation:list:";

    /**
     * 未读消息数缓存前缀
     * 格式: unread:{userId}:{conversationId}
     */
    public static final String UNREAD_COUNT_PREFIX = "unread:";

    /**
     * 用户总未读消息数缓存前缀
     * 格式: unread:total:{userId}
     */
    public static final String UNREAD_TOTAL_PREFIX = "unread:total:";

    /**
     * 默认缓存过期时间（秒）
     */
    public static final long DEFAULT_EXPIRE_SECONDS = 3600;

    /**
     * 好友关系缓存过期时间（秒）
     */
    public static final long FRIEND_EXPIRE_SECONDS = 3600;

    /**
     * 会话缓存过期时间（秒）
     */
    public static final long CONVERSATION_EXPIRE_SECONDS = 1800;
}

package com.guo.easychat.constant;

/**
 * Redis 常量类
 */
public class RedisConstant {
    
    /**
     * 刷新令牌前缀
     */
    public static final String REFRESH_TOKEN_PREFIX = "refresh_token:";
    
    /**
     * 用户在线状态前缀
     */
    public static final String USER_ONLINE_PREFIX = "user:online:";
    
    /**
     * 刷新令牌过期时间（天）
     */
    public static final int REFRESH_TOKEN_EXPIRE_DAYS = 7;
    
    /**
     * 用户在线状态过期时间（分钟）
     */
    public static final int USER_ONLINE_EXPIRE_MINUTES = 30;
}


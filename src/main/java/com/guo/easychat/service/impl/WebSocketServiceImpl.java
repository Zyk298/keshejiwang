package com.guo.easychat.service.impl;

import com.guo.easychat.service.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * WebSocket 服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketServiceImpl implements WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String ONLINE_USER_PREFIX = "online:user:";
    private static final String SESSION_USER_PREFIX = "session:user:";
    private static final long ONLINE_TIMEOUT = 30; // 30分钟超时

    @Override
    public void userOnline(Long userId, String sessionId) {
        // 1. 存储用户在线状态到 Redis
        String onlineKey = ONLINE_USER_PREFIX + userId;
        redisTemplate.opsForValue().set(onlineKey, sessionId, ONLINE_TIMEOUT, TimeUnit.MINUTES);

        // 2. 存储会话ID到用户ID的映射
        String sessionKey = SESSION_USER_PREFIX + sessionId;
        redisTemplate.opsForValue().set(sessionKey, userId, ONLINE_TIMEOUT, TimeUnit.MINUTES);

        log.info("用户 {} 上线, sessionId: {}", userId, sessionId);
    }

    @Override
    public void userOffline(Long userId, String sessionId) {
        // 1. 删除用户在线状态
        String onlineKey = ONLINE_USER_PREFIX + userId;
        redisTemplate.delete(onlineKey);

        // 2. 删除会话映射
        String sessionKey = SESSION_USER_PREFIX + sessionId;
        redisTemplate.delete(sessionKey);

        log.info("用户 {} 下线, sessionId: {}", userId, sessionId);
    }

    @Override
    public boolean isUserOnline(Long userId) {
        String onlineKey = ONLINE_USER_PREFIX + userId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(onlineKey));
    }

    @Override
    public String getUserSessionId(Long userId) {
        String onlineKey = ONLINE_USER_PREFIX + userId;
        Object sessionId = redisTemplate.opsForValue().get(onlineKey);
        return sessionId != null ? sessionId.toString() : null;
    }

    @Override
    public void sendToUser(Long userId, String destination, Object payload) {
        // Removed explicit isUserOnline check to avoid synchronization issues.
        // Spring's messagingTemplate handles routing, so if no session exists, it just won't be delivered.
        try {
            // 使用 SimpMessagingTemplate 发送消息给指定用户
            // destination 会自动加上 /user/{userId} 前缀
            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    destination,
                    payload);
            log.debug("向用户 {} 发送消息到 {}", userId, destination);
        } catch (Exception e) {
            log.error("向用户 {} 发送消息失败", userId, e);
        }
    }

    @Override
    public void broadcast(String destination, Object payload) {
        try {
            messagingTemplate.convertAndSend(destination, payload);
            log.debug("广播消息到 {}", destination);
        } catch (Exception e) {
            log.error("广播消息失败", e);
        }
    }

    @Override
    public Long getUserIdFromHeader(SimpMessageHeaderAccessor headerAccessor) {
        // 从会话属性中获取用户ID（在握手拦截器中设置）
        Object userId = headerAccessor.getSessionAttributes().get("userId");
        if (userId instanceof Long) {
            return (Long) userId;
        } else if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        } else if (userId != null) {
            try {
                return Long.parseLong(userId.toString());
            } catch (NumberFormatException e) {
                log.error("无法解析用户ID: {}", userId);
            }
        }
        return null;
    }

    @Override
    public int getOnlineUserCount() {
        // 统计在线用户数
        String pattern = ONLINE_USER_PREFIX + "*";
        var keys = redisTemplate.keys(pattern);
        return keys != null ? keys.size() : 0;
    }
}

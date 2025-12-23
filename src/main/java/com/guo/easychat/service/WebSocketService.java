package com.guo.easychat.service;

import org.springframework.messaging.simp.SimpMessageHeaderAccessor;

/**
 * WebSocket 服务接口
 */
public interface WebSocketService {

    /**
     * 用户上线
     * 
     * @param userId    用户ID
     * @param sessionId WebSocket会话ID
     */
    void userOnline(Long userId, String sessionId);

    /**
     * 用户下线
     * 
     * @param userId    用户ID
     * @param sessionId WebSocket会话ID
     */
    void userOffline(Long userId, String sessionId);

    /**
     * 检查用户是否在线
     * 
     * @param userId 用户ID
     * @return 是否在线
     */
    boolean isUserOnline(Long userId);

    /**
     * 获取用户的WebSocket会话ID
     * 
     * @param userId 用户ID
     * @return 会话ID，如果用户不在线则返回null
     */
    String getUserSessionId(Long userId);

    /**
     * 向指定用户发送消息
     * 
     * @param userId      用户ID
     * @param destination 目的地（如 /queue/messages）
     * @param payload     消息内容
     */
    void sendToUser(Long userId, String destination, Object payload);

    /**
     * 广播消息给所有在线用户
     * 
     * @param destination 目的地（如 /topic/online）
     * @param payload     消息内容
     */
    void broadcast(String destination, Object payload);

    /**
     * 从消息头中获取用户ID
     * 
     * @param headerAccessor 消息头访问器
     * @return 用户ID
     */
    Long getUserIdFromHeader(SimpMessageHeaderAccessor headerAccessor);

    /**
     * 获取在线用户数量
     * 
     * @return 在线用户数
     */
    int getOnlineUserCount();
}

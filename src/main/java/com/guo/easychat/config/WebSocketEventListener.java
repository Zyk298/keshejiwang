package com.guo.easychat.config;

import com.guo.easychat.service.OnlineStatusService;
import com.guo.easychat.service.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

/**
 * WebSocket 事件监听器
 * 监听 WebSocket 连接/断开事件
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final WebSocketService webSocketService;
    private final OnlineStatusService onlineStatusService;

    /**
     * 监听 WebSocket 连接成功事件
     */
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        // 从 Session 属性中获取用户ID
        Object userIdObj = null;
        if (headerAccessor.getSessionAttributes() != null) {
            userIdObj = headerAccessor.getSessionAttributes().get("userId");
        } else {
            // 如果直接获取不到，尝试从嵌套的 simpConnectMessage 中获取
            Message<?> connectMessage = (Message<?>) headerAccessor.getHeader("simpConnectMessage");
            if (connectMessage != null) {
                StompHeaderAccessor connectAccessor = StompHeaderAccessor.wrap(connectMessage);
                if (connectAccessor.getSessionAttributes() != null) {
                    userIdObj = connectAccessor.getSessionAttributes().get("userId");
                }
            }
        }

        if (userIdObj != null) {
            try {
                Long userId = Long.parseLong(userIdObj.toString());

                // 用户上线
                webSocketService.userOnline(userId, sessionId);
                onlineStatusService.setUserOnlineStatus(userId, true);

                // 通知好友用户上线
                onlineStatusService.notifyFriendsUserOnline(userId);

                log.info("用户 {} 上线, sessionId: {}", userId, sessionId);
            } catch (NumberFormatException e) {
                log.error("用户ID 转换失败", e);
            }
        } else {
            log.warn("WebSocket 连接成功但未获取到用户ID, sessionId: {}", sessionId);
        }
    }

    /**
     * 监听 WebSocket 断开连接事件
     */
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        // 从 Session 属性中获取用户ID
        Object userIdObj = null;
        if (headerAccessor.getSessionAttributes() != null) {
            userIdObj = headerAccessor.getSessionAttributes().get("userId");
        }

        if (userIdObj != null) {
            try {
                Long userId = Long.parseLong(userIdObj.toString());

                // 用户下线
                webSocketService.userOffline(userId, sessionId);
                onlineStatusService.setUserOnlineStatus(userId, false);

                // 通知好友用户下线
                onlineStatusService.notifyFriendsUserOffline(userId);

                log.info("用户 {} 下线, sessionId: {}", userId, sessionId);
            } catch (NumberFormatException e) {
                log.error("用户ID 转换失败", e);
            }
        } else {
            log.warn("WebSocket 断开连接但未获取到用户ID, sessionId: {}", sessionId);
        }
    }
}

package com.guo.easychat.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.security.Principal;

/**
 * WebSocket 通道拦截器
 * 用于拦截和处理 WebSocket 消息
 */
@Slf4j
@Component
public class WebSocketChannelInterceptor implements ChannelInterceptor {

    /**
     * 在消息发送前拦截
     */
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null) {
            StompCommand command = accessor.getCommand();

            // 处理连接命令
            if (StompCommand.CONNECT.equals(command)) {
                // 从 Session Attributes 中获取 userId (由 HandshakeInterceptor 设置)
                Object userIdObj = accessor.getSessionAttributes().get("userId");
                if (userIdObj != null) {
                    String userId = userIdObj.toString();
                    Principal principal = () -> userId;
                    accessor.setUser(principal);
                    log.info("STOMP CONNECT: 用户 {} 连接 (Principal 已设置)", userId);
                } else {
                    log.warn("STOMP CONNECT: 未找到 userId, 连接可能是匿名的");
                }
            }

            // 处理断开连接命令
            else if (StompCommand.DISCONNECT.equals(command)) {
                Principal user = accessor.getUser();
                if (user != null) {
                    log.info("STOMP DISCONNECT: 用户 {} 断开连接", user.getName());
                }
            }

            // 处理订阅命令
            else if (StompCommand.SUBSCRIBE.equals(command)) {
                Principal user = accessor.getUser();
                String destination = accessor.getDestination();
                if (user != null) {
                    log.debug("STOMP SUBSCRIBE: 用户 {} 订阅 {}", user.getName(), destination);
                }
            }

            // 处理发送消息命令
            else if (StompCommand.SEND.equals(command)) {
                Principal user = accessor.getUser();
                String destination = accessor.getDestination();
                if (user != null) {
                    log.debug("STOMP SEND: 用户 {} 发送消息到 {}", user.getName(), destination);
                }
            }
        }

        return message;
    }

    /**
     * 在消息发送后处理
     */
    @Override
    public void postSend(Message<?> message, MessageChannel channel, boolean sent) {
        // 消息发送后的处理（如果需要）
    }

    /**
     * 发送完成后处理
     */
    @Override
    public void afterSendCompletion(Message<?> message, MessageChannel channel, boolean sent, Exception ex) {
        if (ex != null) {
            log.error("消息发送失败", ex);
        }
    }
}

package com.guo.easychat.controller;

import com.guo.easychat.dto.MessageDTO;
import com.guo.easychat.dto.SendMessageRequest;
import com.guo.easychat.entity.Message;
import com.guo.easychat.service.MessageService;
import com.guo.easychat.service.OnlineStatusService;
import com.guo.easychat.service.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket 消息控制器
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class WebSocketController {

    private final MessageService messageService;
    private final WebSocketService webSocketService;
    private final OnlineStatusService onlineStatusService;

    /**
     * 处理发送消息请求
     * 客户端发送到: /app/chat.sendMessage
     */
    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload SendMessageRequest request,
            SimpMessageHeaderAccessor headerAccessor) {
        try {
            // 1. 获取发送者ID
            Long senderId = webSocketService.getUserIdFromHeader(headerAccessor);
            if (senderId == null) {
                log.error("无法获取发送者ID");
                return;
            }

            // 2. 发送消息
            Message message = messageService.sendMessage(
                    senderId,
                    request.getReceiverId(),
                    request.getContent(),
                    request.getMessageType() != null ? request.getMessageType().name() : "TEXT");

            // 3. 构建消息DTO（简化版，实际应该查询完整信息）
            MessageDTO messageDTO = new MessageDTO();
            messageDTO.setId(message.getId());
            messageDTO.setConversationId(message.getConversationId());
            messageDTO.setSenderId(message.getSenderId());
            messageDTO.setReceiverId(message.getReceiverId());
            messageDTO.setContent(message.getContent());
            messageDTO.setMessageType(message.getMessageType());
            messageDTO.setStatus(message.getStatus());
            messageDTO.setCreatedAt(message.getCreatedAt());

            // 4. 如果接收者在线，推送消息
            if (webSocketService.isUserOnline(request.getReceiverId())) {
                webSocketService.sendToUser(
                        request.getReceiverId(),
                        "/queue/messages",
                        messageDTO);
                log.info("消息已推送给在线用户 {}", request.getReceiverId());
            } else {
                log.info("用户 {} 不在线，消息已保存为离线消息", request.getReceiverId());
            }

            // 5. 给发送者发送确认
            Map<String, Object> confirmation = new HashMap<>();
            confirmation.put("messageId", message.getId());
            confirmation.put("status", "sent");
            confirmation.put("timestamp", message.getCreatedAt());

            webSocketService.sendToUser(
                    senderId,
                    "/queue/notifications",
                    confirmation);

        } catch (Exception e) {
            log.error("发送消息失败", e);
            // 可以发送错误通知给发送者
        }
    }

    /**
     * 处理标记已读请求
     * 客户端发送到: /app/chat.markRead
     */
    @MessageMapping("/chat.markRead")
    public void markRead(@Payload Map<String, Object> request,
            SimpMessageHeaderAccessor headerAccessor) {
        try {
            // 1. 获取用户ID
            Long userId = webSocketService.getUserIdFromHeader(headerAccessor);
            if (userId == null) {
                log.error("无法获取用户ID");
                return;
            }

            // 2. 获取会话ID或消息ID
            Object conversationIdObj = request.get("conversationId");
            Object messageIdObj = request.get("messageId");

            if (conversationIdObj != null) {
                // 标记整个会话为已读
                Long conversationId = Long.parseLong(conversationIdObj.toString());
                messageService.markConversationAsRead(conversationId, userId);
                log.info("用户 {} 标记会话 {} 为已读", userId, conversationId);
            } else if (messageIdObj != null) {
                // 标记单条消息为已读
                Long messageId = Long.parseLong(messageIdObj.toString());
                messageService.markMessageAsRead(messageId, userId);
                log.info("用户 {} 标记消息 {} 为已读", userId, messageId);
            }

        } catch (Exception e) {
            log.error("标记已读失败", e);
        }
    }

    /**
     * 处理正在输入状态
     * 客户端发送到: /app/chat.typing
     */
    @MessageMapping("/chat.typing")
    public void typing(@Payload Map<String, Object> request,
            SimpMessageHeaderAccessor headerAccessor) {
        try {
            // 1. 获取发送者ID
            Long senderId = webSocketService.getUserIdFromHeader(headerAccessor);
            if (senderId == null) {
                return;
            }

            // 2. 获取接收者ID
            Object receiverIdObj = request.get("receiverId");
            if (receiverIdObj == null) {
                return;
            }
            Long receiverId = Long.parseLong(receiverIdObj.toString());

            // 3. 如果接收者在线，通知正在输入状态
            if (webSocketService.isUserOnline(receiverId)) {
                Map<String, Object> typingNotification = new HashMap<>();
                typingNotification.put("userId", senderId);
                typingNotification.put("typing", request.get("typing"));

                webSocketService.sendToUser(
                        receiverId,
                        "/queue/notifications",
                        typingNotification);
            }

        } catch (Exception e) {
            log.error("处理输入状态失败", e);
        }
    }

    /**
     * 处理心跳
     * 客户端发送到: /app/heartbeat
     */
    @MessageMapping("/heartbeat")
    public void heartbeat(SimpMessageHeaderAccessor headerAccessor) {
        try {
            // 1. 获取用户ID
            Long userId = webSocketService.getUserIdFromHeader(headerAccessor);
            if (userId == null) {
                return;
            }

            // 2. 更新最后活跃时间
            onlineStatusService.updateLastActiveTime(userId);

            log.debug("收到用户 {} 的心跳", userId);

        } catch (Exception e) {
            log.error("处理心跳失败", e);
        }
    }
}

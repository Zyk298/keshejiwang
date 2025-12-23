package com.guo.easychat.controller;

import com.guo.easychat.dto.ApiResponse;
import com.guo.easychat.dto.MessageDTO;
import com.guo.easychat.dto.SendMessageRequest;
import com.guo.easychat.entity.Message;
import com.guo.easychat.service.MessageService;
import com.guo.easychat.util.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    /**
     * 获取会话的消息列表
     */
    @GetMapping("/conversation/{conversationId}")
    public ApiResponse<List<MessageDTO>> getMessageList(
            @PathVariable Long conversationId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "50") Integer pageSize) {
        Long userId = UserContext.getUserId();
        List<MessageDTO> messages = messageService.getMessageList(conversationId, userId, page, pageSize);
        return ApiResponse.success("获取成功", messages);
    }

    /**
     * 发送消息（备用REST接口，主要使用WebSocket）
     */
    @PostMapping
    public ApiResponse<Map<String, Object>> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        Long userId = UserContext.getUserId();
        Message message = messageService.sendMessage(
                userId,
                request.getReceiverId(),
                request.getContent(),
                request.getMessageType() != null ? request.getMessageType().name() : "TEXT");
        return ApiResponse.success("发送成功", Map.of("messageId", message.getId()));
    }

    /**
     * 标记单条消息为已读，id为消息id
     */
    @PutMapping("/{id}/read")
    public ApiResponse<Void> markMessageAsRead(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        messageService.markMessageAsRead(id, userId);
        return ApiResponse.success("已标记为已读", null);
    }

    /**
     * 标记会话所有消息为已读
     */
    @PutMapping("/conversation/{conversationId}/read")
    public ApiResponse<Void> markConversationAsRead(@PathVariable Long conversationId) {
        Long userId = UserContext.getUserId();
        messageService.markConversationAsRead(conversationId, userId);
        return ApiResponse.success("已标记为已读", null);
    }

    /**
     * 撤回消息，id为消息id
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> recallMessage(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        messageService.recallMessage(id, userId);
        return ApiResponse.success("消息已撤回", null);
    }

    /**
     * 获取未读消息总数
     */
    @GetMapping("/unread/count")
    public ApiResponse<Map<String, Integer>> getUnreadCount() {
        Long userId = UserContext.getUserId();
        int count = messageService.countUnreadMessages(userId);
        return ApiResponse.success("获取成功", Map.of("count", count));
    }

    /**
     * 获取会话的未读消息数
     */
    @GetMapping("/conversation/{conversationId}/unread/count")
    public ApiResponse<Map<String, Integer>> getConversationUnreadCount(@PathVariable Long conversationId) {
        Long userId = UserContext.getUserId();
        int count = messageService.countConversationUnreadMessages(conversationId, userId);
        return ApiResponse.success("获取成功", Map.of("count", count));
    }

    /**
     * 获取离线消息
     */
    @GetMapping("/offline")
    public ApiResponse<List<MessageDTO>> getOfflineMessages(
            @RequestParam(defaultValue = "50") Integer limit) {
        Long userId = UserContext.getUserId();
        List<MessageDTO> messages = messageService.getOfflineMessages(userId, limit);
        return ApiResponse.success("获取成功", messages);
    }
}

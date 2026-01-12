package com.guo.easychat.controller;

import com.guo.easychat.dto.ApiResponse;
import com.guo.easychat.dto.MessageDTO;
import com.guo.easychat.dto.SendMessageRequest;
import com.guo.easychat.entity.Message;
import com.guo.easychat.service.FileService;
import com.guo.easychat.service.MessageService;
import com.guo.easychat.util.UserContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
    private final FileService fileService;
    private final ObjectMapper objectMapper;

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

    /**
     * 上传文件（用于消息发送）
     */
    @PostMapping("/upload")
    public ApiResponse<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) {
        String fileUrl = fileService.uploadGeneralFile(file, "messages");
        String fileName = file.getOriginalFilename();
        long fileSize = file.getSize();
        String contentType = file.getContentType();
        
        // 判断文件类型
        String messageType = "FILE";
        if (fileName != null) {
            String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
            if (extension.matches("jpg|jpeg|png|gif|webp|bmp")) {
                messageType = "IMAGE";
            }
        }

        // 构造“可直接发送的消息内容”，用于 FILE/IMAGE 消息保存到 DB 并实时推送
        // 前端会解析该 JSON，从而在接收方也能展示文件名/大小，并用正确的文件名下载
        String messageContent;
        try {
            messageContent = objectMapper.writeValueAsString(Map.of(
                    "url", fileUrl,
                    "name", fileName != null ? fileName : "未知文件",
                    "size", fileSize,
                    "contentType", contentType != null ? contentType : ""
            ));
        } catch (Exception e) {
            // 兜底：序列化失败时退回到旧行为，仅发送 URL
            messageContent = fileUrl;
        }
        
        return ApiResponse.success("上传成功", Map.of(
            "fileUrl", fileUrl,
            "fileName", fileName != null ? fileName : "未知文件",
            "fileSize", fileSize,
            "messageType", messageType,
            // 新增字段：前端应优先用它作为 /app/chat.sendMessage 的 content
            "content", messageContent
        ));
    }
}

package com.guo.easychat.controller;

import com.guo.easychat.dto.ApiResponse;
import com.guo.easychat.dto.ConversationDTO;
import com.guo.easychat.service.ConversationService;
import com.guo.easychat.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 会话控制器
 */
@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    /**
     * 获取会话列表
     */
    @GetMapping
    public ApiResponse<List<ConversationDTO>> getConversationList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();
        List<ConversationDTO> conversations = conversationService.getConversationList(userId, page, pageSize);
        return ApiResponse.success("获取成功", conversations);
    }

    /**
     * 获取会话详情
     */
    @GetMapping("/{id}")
    public ApiResponse<ConversationDTO> getConversationDetail(@PathVariable Long id) {
        Long userId = UserContext.getUserId();

        // 验证权限
        if (!conversationService.hasPermission(id, userId)) {
            return ApiResponse.error(403, "无权访问此会话");
        }

        // TODO 这里可以返回更详细的会话信息
        // 目前简化处理，返回基本信息
        return ApiResponse.success("获取成功", null);
    }

    /**
     * 创建会话
     */
    @PostMapping
    public ApiResponse<Map<String, Object>> createConversation(@RequestBody Map<String, Long> request) {
        Long userId = UserContext.getUserId();
        Long otherUserId = request.get("otherUserId");

        if (otherUserId == null) {
            return ApiResponse.error(400, "对方用户ID不能为空");
        }

        var conversation = conversationService.getOrCreateConversation(userId, otherUserId);
        return ApiResponse.success("创建成功", Map.of("conversationId", conversation.getId()));
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteConversation(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        conversationService.deleteConversation(id, userId);
        return ApiResponse.success("删除成功", null);
    }

    /**
     * 统计会话数量
     */
    @GetMapping("/count")
    public ApiResponse<Map<String, Integer>> countConversations() {
        Long userId = UserContext.getUserId();
        int count = conversationService.countConversations(userId);
        return ApiResponse.success("获取成功", Map.of("count", count));
    }
}

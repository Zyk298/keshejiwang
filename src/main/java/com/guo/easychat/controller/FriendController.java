package com.guo.easychat.controller;

import com.guo.easychat.dto.*;
import com.guo.easychat.service.FriendService;
import com.guo.easychat.util.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 好友控制器
 */
@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendController {

    private final FriendService friendService;

    /**
     * 搜索用户
     */
    @PostMapping("/search")
    public ApiResponse<List<ProfileDTO>> searchUsers(@Valid @RequestBody SearchUserRequest request) {
        List<ProfileDTO> users = friendService.searchUsers(
                request.getKeyword(),
                request.getPage(),
                request.getPageSize());
        return ApiResponse.success("搜索成功", users);
    }

    /**
     * 发送好友请求
     */
    @PostMapping("/request")
    public ApiResponse<Void> sendFriendRequest(@Valid @RequestBody SendFriendRequestRequest request) {
        Long userId = UserContext.getUserId();
        friendService.sendFriendRequest(userId, request.getToUserId(), request.getMessage());
        return ApiResponse.success("好友请求已发送", null);
    }

    /**
     * 处理好友请求
     */
    @PutMapping("/request/{id}")
    public ApiResponse<Void> handleFriendRequest(
            @PathVariable Long id,
            @Valid @RequestBody HandleFriendRequestRequest request) {
        Long userId = UserContext.getUserId();
        friendService.handleFriendRequest(id, userId, request.getAccept());
        String message = request.getAccept() ? "已接受好友请求" : "已拒绝好友请求";
        return ApiResponse.success(message, null);
    }

    /**
     * 获取好友列表
     */
    @GetMapping
    public ApiResponse<List<FriendDTO>> getFriendList() {
        Long userId = UserContext.getUserId();
        List<FriendDTO> friends = friendService.getFriendList(userId);
        return ApiResponse.success("获取成功", friends);
    }

    /**
     * 获取收到的好友请求
     */
    @GetMapping("/requests/received")
    public ApiResponse<List<FriendRequestDTO>> getReceivedRequests() {
        Long userId = UserContext.getUserId();
        List<FriendRequestDTO> requests = friendService.getReceivedRequests(userId);
        return ApiResponse.success("获取成功", requests);
    }

    /**
     * 获取发送的好友请求
     */
    @GetMapping("/requests/sent")
    public ApiResponse<List<FriendRequestDTO>> getSentRequests() {
        Long userId = UserContext.getUserId();
        List<FriendRequestDTO> requests = friendService.getSentRequests(userId);
        return ApiResponse.success("获取成功", requests);
    }

    /**
     * 删除好友
     */
    @DeleteMapping("/{friendId}")
    public ApiResponse<Void> deleteFriend(@PathVariable Long friendId) {
        Long userId = UserContext.getUserId();
        friendService.deleteFriend(userId, friendId);
        return ApiResponse.success("已删除好友", null);
    }

    /**
     * 更新好友备注
     */
    @PutMapping("/{friendId}/remark")
    public ApiResponse<Void> updateRemark(
            @PathVariable Long friendId,
            @RequestParam String remark) {
        Long userId = UserContext.getUserId();
        friendService.updateRemark(userId, friendId, remark);
        return ApiResponse.success("备注已更新", null);
    }

    /**
     * 推荐好友
     */
    @GetMapping("/recommend")
    public ApiResponse<List<ProfileDTO>> recommendFriends(
            @RequestParam(defaultValue = "10") Integer limit) {
        Long userId = UserContext.getUserId();
        List<ProfileDTO> recommendations = friendService.recommendFriends(userId, limit);
        return ApiResponse.success("获取成功", recommendations);
    }
}

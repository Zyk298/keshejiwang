package com.guo.easychat.service;

import com.guo.easychat.dto.FriendDTO;
import com.guo.easychat.dto.FriendRequestDTO;
import com.guo.easychat.dto.ProfileDTO;

import java.util.List;

/**
 * 好友服务接口
 */
public interface FriendService {

    /**
     * 搜索用户
     *
     * @param keyword  搜索关键词（昵称/手机号/用户ID）
     * @param page     页码（从1开始）
     * @param pageSize 每页数量
     * @return 用户列表
     */
    List<ProfileDTO> searchUsers(String keyword, Integer page, Integer pageSize);

    /**
     * 发送好友请求
     *
     * @param fromUserId 发起者ID
     * @param toUserId   接收者ID
     * @param message    请求消息
     */
    void sendFriendRequest(Long fromUserId, Long toUserId, String message);

    /**
     * 处理好友请求
     *
     * @param requestId 请求ID
     * @param userId    当前用户ID
     * @param accept    是否接受（true=接受，false=拒绝）
     */
    void handleFriendRequest(Long requestId, Long userId, boolean accept);

    /**
     * 删除好友
     *
     * @param userId   用户ID
     * @param friendId 好友ID
     */
    void deleteFriend(Long userId, Long friendId);

    /**
     * 获取好友列表
     *
     * @param userId 用户ID
     * @return 好友列表
     */
    List<FriendDTO> getFriendList(Long userId);

    /**
     * 获取收到的好友请求
     *
     * @param userId 用户ID
     * @return 好友请求列表
     */
    List<FriendRequestDTO> getReceivedRequests(Long userId);

    /**
     * 获取发送的好友请求
     *
     * @param userId 用户ID
     * @return 好友请求列表
     */
    List<FriendRequestDTO> getSentRequests(Long userId);

    /**
     * 更新好友备注
     *
     * @param userId   用户ID
     * @param friendId 好友ID
     * @param remark   备注
     */
    void updateRemark(Long userId, Long friendId, String remark);

    /**
     * 推荐好友
     *
     * @param userId 用户ID
     * @param limit  推荐数量
     * @return 推荐用户列表
     */
    List<ProfileDTO> recommendFriends(Long userId, Integer limit);
}

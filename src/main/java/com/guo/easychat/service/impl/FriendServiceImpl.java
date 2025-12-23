package com.guo.easychat.service.impl;

import com.guo.easychat.dto.FriendDTO;
import com.guo.easychat.dto.FriendRequestDTO;
import com.guo.easychat.dto.ProfileDTO;
import com.guo.easychat.entity.*;
import com.guo.easychat.exception.BusinessException;
import com.guo.easychat.mapper.FriendMapper;
import com.guo.easychat.mapper.FriendRequestMapper;
import com.guo.easychat.mapper.InterestMapper;
import com.guo.easychat.mapper.ProfileMapper;
import com.guo.easychat.mapper.UserMapper;
import com.guo.easychat.service.CacheService;
import com.guo.easychat.service.FriendService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 好友服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FriendServiceImpl implements FriendService {

    private final FriendMapper friendMapper;
    private final FriendRequestMapper friendRequestMapper;
    private final ProfileMapper profileMapper;
    private final InterestMapper interestMapper;
    private final UserMapper userMapper;
    private final CacheService cacheService;

    @Override
    public List<ProfileDTO> searchUsers(String keyword, Integer page, Integer pageSize) {
        // 参数验证
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }

        // 计算偏移量
        int offset = (page - 1) * pageSize;

        // 执行搜索
        return profileMapper.searchUsers(keyword.trim(), offset, pageSize);
    }

    @Override
    @Transactional
    public void sendFriendRequest(Long fromUserId, Long toUserId, String message) {
        // 1. 验证不能向自己发送请求
        if (fromUserId.equals(toUserId)) {
            throw new BusinessException(400, "不能向自己发送好友请求");
        }

        // 2. 检查目标用户是否存在
        User targetUser = userMapper.findById(toUserId);
        if (targetUser == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 3. 检查是否已经是好友
        if (friendMapper.isFriend(fromUserId, toUserId) > 0) {
            throw new BusinessException(400, "对方已经是你的好友");
        }

        // 4. 检查是否存在待处理的请求
        if (friendRequestMapper.hasPendingRequest(fromUserId, toUserId) > 0) {
            throw new BusinessException(400, "已经发送过好友请求，请等待对方处理");
        }

        // 5. 创建好友请求
        FriendRequest request = FriendRequest.builder()
                .fromUserId(fromUserId)
                .toUserId(toUserId)
                .message(message)
                .status(FriendRequestStatus.PENDING)
                .build();

        friendRequestMapper.insert(request);
        log.info("用户 {} 向用户 {} 发送好友请求", fromUserId, toUserId);
    }

    @Override
    @Transactional
    public void handleFriendRequest(Long requestId, Long userId, boolean accept) {
        // 1. 查询请求
        FriendRequest request = friendRequestMapper.findById(requestId);
        if (request == null) {
            throw new BusinessException(404, "好友请求不存在");
        }

        // 2. 验证权限（只能处理发给自己的请求）
        if (!request.getToUserId().equals(userId)) {
            throw new BusinessException(403, "无权处理此请求");
        }

        // 3. 验证状态
        if (!FriendRequestStatus.PENDING.equals(request.getStatus())) {
            throw new BusinessException(400, "该请求已被处理");
        }

        // 4. 更新请求状态
        FriendRequestStatus newStatus = accept ? FriendRequestStatus.ACCEPTED : FriendRequestStatus.REJECTED;
        friendRequestMapper.updateStatus(requestId, newStatus.name());

        // 5. 如果接受，建立好友关系（双向）
        if (accept) {
            // A -> B
            Friend friend1 = Friend.builder()
                    .userId(request.getFromUserId())
                    .friendId(request.getToUserId())
                    .build();
            friendMapper.insert(friend1);

            // B -> A
            Friend friend2 = Friend.builder()
                    .userId(request.getToUserId())
                    .friendId(request.getFromUserId())
                    .build();
            friendMapper.insert(friend2);

            // 缓存好友关系
            cacheService.cacheFriendRelation(request.getFromUserId(), request.getToUserId(), true);
            cacheService.cacheFriendRelation(request.getToUserId(), request.getFromUserId(), true);

            log.info("用户 {} 接受了用户 {} 的好友请求", userId, request.getFromUserId());
        } else {
            log.info("用户 {} 拒绝了用户 {} 的好友请求", userId, request.getFromUserId());
        }
    }

    @Override
    @Transactional
    public void deleteFriend(Long userId, Long friendId) {
        // 1. 检查是否是好友
        if (friendMapper.isFriend(userId, friendId) == 0) {
            throw new BusinessException(400, "对方不是你的好友");
        }

        // 2. 删除双向关系
        friendMapper.delete(userId, friendId);
        friendMapper.delete(friendId, userId);

        // 3. 删除缓存
        cacheService.deleteFriendRelationCache(userId, friendId);

        log.info("用户 {} 删除了好友 {}", userId, friendId);
    }

    @Override
    public List<FriendDTO> getFriendList(Long userId) {
        return friendMapper.findFriendsByUserId(userId);
    }

    @Override
    public List<FriendRequestDTO> getReceivedRequests(Long userId) {
        // 只查询待处理的请求
        return friendRequestMapper.findReceivedRequests(userId, FriendRequestStatus.PENDING.name());
    }

    @Override
    public List<FriendRequestDTO> getSentRequests(Long userId) {
        // 查询所有发送的请求
        return friendRequestMapper.findSentRequests(userId, null);
    }

    @Override
    @Transactional
    public void updateRemark(Long userId, Long friendId, String remark) {
        // 1. 检查是否是好友
        if (friendMapper.isFriend(userId, friendId) == 0) {
            throw new BusinessException(400, "对方不是你的好友");
        }

        // 2. 更新备注
        friendMapper.updateRemark(userId, friendId, remark);

        log.info("用户 {} 更新了好友 {} 的备注为: {}", userId, friendId, remark);
    }

    @Override
    public List<ProfileDTO> recommendFriends(Long userId, Integer limit) {
        // 1. 获取用户资料
        Profile userProfile = profileMapper.findByUserId(userId);
        if (userProfile == null) {
            log.warn("用户 {} 的资料不存在，无法推荐好友", userId);
            return Collections.emptyList();
        }

        // 2. 获取用户兴趣标签
        List<Interest> userInterests = interestMapper.findByUserId(userId);
        List<Long> interestIds = userInterests.stream()
                .map(interest -> interest.getId().longValue())
                .collect(Collectors.toList());

        // 3. 查询推荐用户（基于兴趣标签和城市）
        List<ProfileDTO> recommendations = profileMapper.findRecommendations(
                userId,
                interestIds.isEmpty() ? null : interestIds,
                userProfile.getCity(),
                limit);

        log.info("为用户 {} 推荐了 {} 个好友", userId, recommendations.size());
        return recommendations;
    }
}

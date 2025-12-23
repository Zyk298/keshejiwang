package com.guo.easychat.service;

import com.guo.easychat.dto.OnlineStatusDTO;

import java.util.List;

/**
 * 在线状态服务接口
 */
public interface OnlineStatusService {

    /**
     * 设置用户在线状态
     * 
     * @param userId   用户ID
     * @param isOnline 是否在线
     */
    void setUserOnlineStatus(Long userId, boolean isOnline);

    /**
     * 获取用户在线状态
     * 
     * @param userId 用户ID
     * @return 是否在线
     */
    boolean getUserOnlineStatus(Long userId);

    /**
     * 批量获取用户在线状态
     * 
     * @param userIds 用户ID列表
     * @return 在线状态DTO列表
     */
    List<OnlineStatusDTO> getBatchOnlineStatus(List<Long> userIds);

    /**
     * 通知好友用户上线
     * 
     * @param userId 用户ID
     */
    void notifyFriendsUserOnline(Long userId);

    /**
     * 通知好友用户下线
     * 
     * @param userId 用户ID
     */
    void notifyFriendsUserOffline(Long userId);

    /**
     * 更新用户最后活跃时间
     * 
     * @param userId 用户ID
     */
    void updateLastActiveTime(Long userId);

    /**
     * 获取用户最后活跃时间
     * 
     * @param userId 用户ID
     * @return 最后活跃时间（时间戳字符串）
     */
    String getLastActiveTime(Long userId);
}

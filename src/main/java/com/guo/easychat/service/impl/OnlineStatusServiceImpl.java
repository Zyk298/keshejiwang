package com.guo.easychat.service.impl;

import com.guo.easychat.dto.OnlineStatusDTO;
import com.guo.easychat.mapper.FriendMapper;
import com.guo.easychat.service.OnlineStatusService;
import com.guo.easychat.service.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 在线状态服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OnlineStatusServiceImpl implements OnlineStatusService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final WebSocketService webSocketService;
    private final FriendMapper friendMapper;

    private static final String ONLINE_STATUS_PREFIX = "status:online:";
    private static final String LAST_ACTIVE_PREFIX = "status:active:";
    private static final long STATUS_TIMEOUT = 30; // 30分钟
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void setUserOnlineStatus(Long userId, boolean isOnline) {
        String key = ONLINE_STATUS_PREFIX + userId;
        if (isOnline) {
            redisTemplate.opsForValue().set(key, true, STATUS_TIMEOUT, TimeUnit.MINUTES);
            updateLastActiveTime(userId);
        } else {
            redisTemplate.delete(key);
        }
        log.debug("设置用户 {} 在线状态: {}", userId, isOnline);
    }

    @Override
    public boolean getUserOnlineStatus(Long userId) {
        String key = ONLINE_STATUS_PREFIX + userId;
        return Boolean.TRUE.equals(redisTemplate.opsForValue().get(key));
    }

    @Override
    public List<OnlineStatusDTO> getBatchOnlineStatus(List<Long> userIds) {
        List<OnlineStatusDTO> result = new ArrayList<>();
        for (Long userId : userIds) {
            OnlineStatusDTO dto = new OnlineStatusDTO();
            dto.setUserId(userId);
            dto.setIsOnline(getUserOnlineStatus(userId));
            dto.setLastActiveAt(getLastActiveTime(userId));
            result.add(dto);
        }
        return result;
    }

    @Override
    public void notifyFriendsUserOnline(Long userId) {
        // 1. 获取用户的好友列表
        List<Long> friendIds = friendMapper.findFriendsByUserId(userId)
                .stream()
                .map(dto -> dto.getUserId())
                .toList();

        // 2. 创建在线状态通知
        OnlineStatusDTO statusDTO = new OnlineStatusDTO();
        statusDTO.setUserId(userId);
        statusDTO.setIsOnline(true);
        statusDTO.setLastActiveAt(LocalDateTime.now().format(FORMATTER));

        // 3. 通知所有在线的好友
        for (Long friendId : friendIds) {
            if (webSocketService.isUserOnline(friendId)) {
                webSocketService.sendToUser(
                        friendId,
                        "/queue/status",
                        statusDTO);
            }
        }

        log.info("通知 {} 个好友用户 {} 上线", friendIds.size(), userId);
    }

    @Override
    public void notifyFriendsUserOffline(Long userId) {
        // 1. 获取用户的好友列表
        List<Long> friendIds = friendMapper.findFriendsByUserId(userId)
                .stream()
                .map(dto -> dto.getUserId())
                .toList();

        // 2. 创建离线状态通知
        OnlineStatusDTO statusDTO = new OnlineStatusDTO();
        statusDTO.setUserId(userId);
        statusDTO.setIsOnline(false);
        statusDTO.setLastActiveAt(LocalDateTime.now().format(FORMATTER));

        // 3. 通知所有在线的好友
        for (Long friendId : friendIds) {
            if (webSocketService.isUserOnline(friendId)) {
                webSocketService.sendToUser(
                        friendId,
                        "/queue/status",
                        statusDTO);
            }
        }

        log.info("通知 {} 个好友用户 {} 下线", friendIds.size(), userId);
    }

    @Override
    public void updateLastActiveTime(Long userId) {
        String key = LAST_ACTIVE_PREFIX + userId;
        String now = LocalDateTime.now().format(FORMATTER);
        redisTemplate.opsForValue().set(key, now, STATUS_TIMEOUT, TimeUnit.MINUTES);
    }

    @Override
    public String getLastActiveTime(Long userId) {
        String key = LAST_ACTIVE_PREFIX + userId;
        Object time = redisTemplate.opsForValue().get(key);
        return time != null ? time.toString() : null;
    }
}

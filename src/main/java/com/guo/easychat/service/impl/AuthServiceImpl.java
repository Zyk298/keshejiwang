package com.guo.easychat.service.impl;

import com.guo.easychat.dto.AuthResponse;
import com.guo.easychat.dto.LoginRequest;
import com.guo.easychat.dto.RegisterRequest;
import com.guo.easychat.entity.User;
import com.guo.easychat.entity.UserStatus;
import com.guo.easychat.exception.BusinessException;
import com.guo.easychat.constant.CommonConstant;
import com.guo.easychat.constant.RedisConstant;
import com.guo.easychat.service.AuthService;
import com.guo.easychat.service.UserService;
import com.guo.easychat.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redisTemplate;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 创建用户
        User user = userService.createUser(request.getAccount(), request.getPassword());
        // 生成令牌
        return generateAuthResponse(user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        // 查找用户
        User user = userService.findByAccount(request.getAccount())
                .orElseThrow(() -> new BusinessException(401, "账号或密码错误"));

        // 检查账号状态
        if (user.getStatus() == UserStatus.BANNED) {
            throw new BusinessException(403, "账号已被封禁");
        }

        // 验证密码
        if (!userService.validatePassword(user, request.getPassword())) {
            throw new BusinessException(401, "账号或密码错误");
        }

        // 生成令牌
        AuthResponse response = generateAuthResponse(user);

        // 设置在线状态
        setUserOnline(user.getId());

        return response;
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        // 验证刷新令牌
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new BusinessException(401, "刷新令牌无效或已过期");
        }

        // 检查刷新令牌是否在 Redis 中
        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        String storedToken = redisTemplate.opsForValue().get(RedisConstant.REFRESH_TOKEN_PREFIX + userId);
        if (storedToken == null || !storedToken.equals(refreshToken)) {
            throw new BusinessException(401, "刷新令牌无效");
        }

        // 获取用户信息
        User user = userService.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));

        // 检查账号状态
        if (user.getStatus() == UserStatus.BANNED) {
            throw new BusinessException(403, "账号已被封禁");
        }

        // 生成新的令牌
        return generateAuthResponse(user);
    }

    @Override
    public void logout(Long userId) {
        // 删除刷新令牌
        redisTemplate.delete(RedisConstant.REFRESH_TOKEN_PREFIX + userId);

        // 清除在线状态
        redisTemplate.delete(RedisConstant.USER_ONLINE_PREFIX + userId);
    }

    /**
     * 生成认证响应
     */
    private AuthResponse generateAuthResponse(User user) {
        String account = user.getPhoneNumber() != null ? user.getPhoneNumber() : user.getEmail();

        // 生成访问令牌和刷新令牌
        String accessToken = jwtUtil.generateAccessToken(user.getId(), account);
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), account);

        // 将刷新令牌存储到 Redis
        redisTemplate.opsForValue().set(
                RedisConstant.REFRESH_TOKEN_PREFIX + user.getId(),
                refreshToken,
                RedisConstant.REFRESH_TOKEN_EXPIRE_DAYS,
                TimeUnit.DAYS);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .account(account)
                .build();
    }

    /**
     * 设置用户在线状态
     */
    private void setUserOnline(Long userId) {
        redisTemplate.opsForValue().set(
                RedisConstant.USER_ONLINE_PREFIX + userId,
                CommonConstant.ONLINE_STATUS,
                RedisConstant.USER_ONLINE_EXPIRE_MINUTES,
                TimeUnit.MINUTES);
    }

    @Override
    public boolean isUserOnline(Long userId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(RedisConstant.USER_ONLINE_PREFIX + userId));
    }
}

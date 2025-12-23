package com.guo.easychat.service;

import com.guo.easychat.dto.AuthResponse;
import com.guo.easychat.dto.LoginRequest;
import com.guo.easychat.dto.RegisterRequest;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 用户注册
     */
    AuthResponse register(RegisterRequest request);
    
    /**
     * 用户登录
     */
    AuthResponse login(LoginRequest request);
    
    /**
     * 刷新令牌
     */
    AuthResponse refreshToken(String refreshToken);
    
    /**
     * 用户登出
     */
    void logout(Long userId);
    
    /**
     * 检查用户是否在线
     */
    boolean isUserOnline(Long userId);
}

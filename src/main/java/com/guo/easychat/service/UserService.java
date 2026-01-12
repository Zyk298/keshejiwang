package com.guo.easychat.service;

import com.guo.easychat.dto.ProfileDTO;
import com.guo.easychat.entity.User;
import com.guo.easychat.entity.UserStatus;

import java.util.List;
import java.util.Optional;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 根据ID查找用户
     */
    Optional<User> findById(Long id);
    
    /**
     * 根据账号（手机号或邮箱）查找用户
     */
    Optional<User> findByAccount(String account);
    
    /**
     * 创建用户
     */
    User createUser(String account, String password);
    
    /**
     * 验证用户密码
     */
    boolean validatePassword(User user, String rawPassword);
    
    /**
     * 更新密码
     */
    void updatePassword(Long userId, String newPassword);
    
    /**
     * 检查账号是否存在
     */
    boolean existsByAccount(String account);
    
    /**
     * 注销账号
     */
    void deleteAccount(Long userId);

    /**
     * 获取所有用户（用于管理员）
     */
    List<User> getAllUsers();

    /**
     * 更新用户状态（用于管理员冻结/解冻账户）
     */
    void updateUserStatus(Long userId, UserStatus status);

}

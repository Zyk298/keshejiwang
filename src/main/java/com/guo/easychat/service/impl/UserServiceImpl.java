package com.guo.easychat.service.impl;

import com.guo.easychat.dto.ProfileDTO;
import com.guo.easychat.entity.Profile;
import com.guo.easychat.entity.User;
import com.guo.easychat.entity.UserStatus;
import com.guo.easychat.exception.BusinessException;
import com.guo.easychat.mapper.ProfileMapper;
import com.guo.easychat.mapper.UserMapper;
import com.guo.easychat.service.UserService;
import com.guo.easychat.util.AccountValidator;
import com.guo.easychat.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 用户服务实现类
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final ProfileMapper profileMapper;
    private final UserMapper userMapper;

    private final PasswordUtil passwordUtil;
    private final AccountValidator accountValidator;

    @Override
    public Optional<User> findById(Long id) {
        User user = userMapper.findById(id);
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<User> findByAccount(String account) {
        return Optional.ofNullable(getUserByAccount(account));
    }

    @Override
    @Transactional
    public User createUser(String account, String password) {
        // 验证账号格式
        validateAccount(account);

        // 检查账号是否已存在
        if (existsByAccount(account)) {
            String accountType = accountValidator.isPhoneNumber(account) ? "手机号" : "邮箱";
            throw new BusinessException(400, "该" + accountType + "已被注册");
        }

        // 创建用户（创建时间和更新时间由 AOP 自动填充）
        User user = buildUser(account, password);
        userMapper.insert(user);
        return user;
    }

    @Override
    public boolean validatePassword(User user, String rawPassword) {
        return passwordUtil.matches(rawPassword, user.getPasswordHash());
    }

    @Override
    @Transactional
    public void updatePassword(Long userId, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setPasswordHash(passwordUtil.encode(newPassword));
        // 更新时间由 AOP 自动填充
        userMapper.update(user);
    }

    @Override
    public boolean existsByAccount(String account) {
        if (accountValidator.isPhoneNumber(account)) {
            return userMapper.existsByPhoneNumber(account) > 0;
        } else if (accountValidator.isEmail(account)) {
            return userMapper.existsByEmail(account) > 0;
        }
        return false;
    }


    @Override
    @Transactional
    public void deleteAccount(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        // 直接删除（硬删除）
        userMapper.deleteById(userId);
    }

    @Override
    public List<User> getAllUsers() {
        return userMapper.findAll();
    }

    @Override
    @Transactional
    public void updateUserStatus(Long userId, UserStatus status) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setStatus(status);
        // 更新时间由 AOP 自动填充
        userMapper.update(user);
    }

    /**
     * 验证账号格式
     */
    private void validateAccount(String account) {
        if (!accountValidator.isValidAccount(account)) {
            throw new BusinessException(400, "账号格式不正确，请输入手机号或邮箱");
        }
    }

    /**
     * 根据账号获取用户
     */
    private User getUserByAccount(String account) {
        // 特殊处理 SuperAdmin 账号（写死的管理员账号）
        if ("SuperAdmin".equals(account)) {
            return userMapper.findByEmail(account);
        }
        
        if (accountValidator.isPhoneNumber(account)) {
            return userMapper.findByPhoneNumber(account);
        } else if (accountValidator.isEmail(account)) {
            return userMapper.findByEmail(account);
        }
        return null;
    }

    /**
     * 构建用户对象
     */
    private User buildUser(String account, String password) {
        User.UserBuilder builder = User.builder()
                .passwordHash(passwordUtil.encode(password))
                .status(UserStatus.ACTIVE);

        // 设置账号类型
        if (accountValidator.isPhoneNumber(account)) {
            builder.phoneNumber(account);
        } else {
            builder.email(account);
        }

        return builder.build();
    }

}

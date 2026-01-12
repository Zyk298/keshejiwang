package com.guo.easychat.service;

import java.util.Map;

/**
 * 用户设置服务接口
 */
public interface UserSettingService {
    /**
     * 获取用户的所有设置
     */
    Map<String, String> getUserSettings(Long userId);

    /**
     * 获取用户单个设置
     */
    String getUserSetting(Long userId, String key);

    /**
     * 设置用户配置
     */
    void setUserSetting(Long userId, String key, String value);

    /**
     * 批量设置用户配置
     */
    void setUserSettings(Long userId, Map<String, String> settings);

    /**
     * 删除用户设置
     */
    void deleteUserSetting(Long userId, String key);
}


package com.guo.easychat.service;

import com.guo.easychat.entity.SystemConfig;

import java.util.List;
import java.util.Map;

/**
 * 系统配置服务接口
 */
public interface SystemConfigService {
    /**
     * 获取所有系统配置
     */
    List<SystemConfig> getAllConfigs();

    /**
     * 根据键获取配置
     */
    SystemConfig getConfigByKey(String key);

    /**
     * 获取配置值
     */
    String getConfigValue(String key);

    /**
     * 设置配置
     */
    void setConfig(String key, String value, String configType, String description);

    /**
     * 批量设置配置
     */
    void setConfigs(Map<String, String> configs);

    /**
     * 删除配置
     */
    void deleteConfig(String key);
}


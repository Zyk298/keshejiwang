package com.guo.easychat.service.impl;

import com.guo.easychat.entity.SystemConfig;
import com.guo.easychat.mapper.SystemConfigMapper;
import com.guo.easychat.service.SystemConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 系统配置服务实现类
 */
@Service
@RequiredArgsConstructor
public class SystemConfigServiceImpl implements SystemConfigService {

    private final SystemConfigMapper systemConfigMapper;

    @Override
    public List<SystemConfig> getAllConfigs() {
        return systemConfigMapper.findAll();
    }

    @Override
    public SystemConfig getConfigByKey(String key) {
        return systemConfigMapper.findByKey(key);
    }

    @Override
    public String getConfigValue(String key) {
        SystemConfig config = systemConfigMapper.findByKey(key);
        return config != null ? config.getConfigValue() : null;
    }

    @Override
    @Transactional
    public void setConfig(String key, String value, String configType, String description) {
        SystemConfig existing = systemConfigMapper.findByKey(key);
        if (existing != null) {
            existing.setConfigValue(value);
            systemConfigMapper.update(existing);
        } else {
            SystemConfig config = new SystemConfig();
            config.setConfigKey(key);
            config.setConfigValue(value);
            config.setConfigType(configType != null ? configType : "STRING");
            config.setDescription(description);
            systemConfigMapper.insert(config);
        }
    }

    @Override
    @Transactional
    public void setConfigs(Map<String, String> configs) {
        configs.forEach((key, value) -> setConfig(key, value, "STRING", null));
    }

    @Override
    @Transactional
    public void deleteConfig(String key) {
        systemConfigMapper.delete(key);
    }
}


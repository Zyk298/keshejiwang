package com.guo.easychat.service.impl;

import com.guo.easychat.entity.UserSetting;
import com.guo.easychat.mapper.UserSettingMapper;
import com.guo.easychat.service.UserSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户设置服务实现类
 */
@Service
@RequiredArgsConstructor
public class UserSettingServiceImpl implements UserSettingService {

    private final UserSettingMapper userSettingMapper;

    @Override
    public Map<String, String> getUserSettings(Long userId) {
        List<UserSetting> settings = userSettingMapper.findByUserId(userId);
        Map<String, String> result = new HashMap<>();
        settings.forEach(s -> result.put(s.getSettingKey(), s.getSettingValue()));
        return result;
    }

    @Override
    public String getUserSetting(Long userId, String key) {
        UserSetting setting = userSettingMapper.findByUserIdAndKey(userId, key);
        return setting != null ? setting.getSettingValue() : null;
    }

    @Override
    @Transactional
    public void setUserSetting(Long userId, String key, String value) {
        UserSetting existing = userSettingMapper.findByUserIdAndKey(userId, key);
        if (existing != null) {
            existing.setSettingValue(value);
            userSettingMapper.update(existing);
        } else {
            UserSetting setting = new UserSetting();
            setting.setUserId(userId);
            setting.setSettingKey(key);
            setting.setSettingValue(value);
            userSettingMapper.insert(setting);
        }
    }

    @Override
    @Transactional
    public void setUserSettings(Long userId, Map<String, String> settings) {
        settings.forEach((key, value) -> setUserSetting(userId, key, value));
    }

    @Override
    @Transactional
    public void deleteUserSetting(Long userId, String key) {
        userSettingMapper.delete(userId, key);
    }
}


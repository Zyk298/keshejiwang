package com.guo.easychat.controller;

import com.guo.easychat.dto.ApiResponse;
import com.guo.easychat.service.UserSettingService;
import com.guo.easychat.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户设置控制器
 */
@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class UserSettingController {

    private final UserSettingService userSettingService;

    /**
     * 获取当前用户的所有设置
     */
    @GetMapping
    public ApiResponse<Map<String, String>> getSettings() {
        Long userId = UserContext.getUserId();
        Map<String, String> settings = userSettingService.getUserSettings(userId);
        return ApiResponse.success("获取成功", settings);
    }

    /**
     * 获取当前用户的单个设置
     */
    @GetMapping("/{key}")
    public ApiResponse<String> getSetting(@PathVariable String key) {
        Long userId = UserContext.getUserId();
        String value = userSettingService.getUserSetting(userId, key);
        return ApiResponse.success("获取成功", value);
    }

    /**
     * 设置当前用户的配置
     */
    @PutMapping("/{key}")
    public ApiResponse<Void> setSetting(@PathVariable String key, @RequestBody Map<String, String> request) {
        Long userId = UserContext.getUserId();
        String value = request.get("value");
        userSettingService.setUserSetting(userId, key, value);
        return ApiResponse.success("设置成功", null);
    }

    /**
     * 批量设置当前用户的配置
     */
    @PutMapping
    public ApiResponse<Void> setSettings(@RequestBody Map<String, String> settings) {
        Long userId = UserContext.getUserId();
        userSettingService.setUserSettings(userId, settings);
        return ApiResponse.success("设置成功", null);
    }

    /**
     * 删除当前用户的设置
     */
    @DeleteMapping("/{key}")
    public ApiResponse<Void> deleteSetting(@PathVariable String key) {
        Long userId = UserContext.getUserId();
        userSettingService.deleteUserSetting(userId, key);
        return ApiResponse.success("删除成功", null);
    }
}


package com.guo.easychat.controller;

import com.guo.easychat.dto.ApiResponse;
import com.guo.easychat.entity.SystemConfig;
import com.guo.easychat.service.SystemConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统配置控制器（需要管理员权限）
 */
@RestController
@RequestMapping("/api/admin/config")
@RequiredArgsConstructor
public class SystemConfigController {

    private final SystemConfigService systemConfigService;

    /**
     * 获取所有系统配置
     */
    @GetMapping
    public ApiResponse<List<SystemConfig>> getAllConfigs() {
        List<SystemConfig> configs = systemConfigService.getAllConfigs();
        return ApiResponse.success("获取成功", configs);
    }

    /**
     * 根据键获取配置
     */
    @GetMapping("/{key}")
    public ApiResponse<SystemConfig> getConfig(@PathVariable String key) {
        SystemConfig config = systemConfigService.getConfigByKey(key);
        return ApiResponse.success("获取成功", config);
    }

    /**
     * 设置配置
     */
    @PutMapping("/{key}")
    public ApiResponse<Void> setConfig(
            @PathVariable String key,
            @RequestBody Map<String, String> request) {
        String value = request.get("value");
        String configType = request.get("configType");
        String description = request.get("description");
        systemConfigService.setConfig(key, value, configType, description);
        return ApiResponse.success("设置成功", null);
    }

    /**
     * 批量设置配置
     */
    @PutMapping
    public ApiResponse<Void> setConfigs(@RequestBody Map<String, String> configs) {
        systemConfigService.setConfigs(configs);
        return ApiResponse.success("设置成功", null);
    }

    /**
     * 删除配置
     */
    @DeleteMapping("/{key}")
    public ApiResponse<Void> deleteConfig(@PathVariable String key) {
        systemConfigService.deleteConfig(key);
        return ApiResponse.success("删除成功", null);
    }
}


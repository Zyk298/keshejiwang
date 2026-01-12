package com.guo.easychat.controller;

import com.guo.easychat.dto.ApiResponse;
import com.guo.easychat.dto.ProfileDTO;
import com.guo.easychat.dto.UpdateProfileRequest;
import com.guo.easychat.service.ProfileService;
import com.guo.easychat.service.UserService;
import com.guo.easychat.util.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 用户资料控制器
 */
@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final UserService userService;

    /**
     * 获取当前用户资料
     */
    @GetMapping("/me")
    public ApiResponse<ProfileDTO> getMyProfile() {
        Long userId = UserContext.getUserId();
        ProfileDTO profile = profileService.getProfile(userId);
        return ApiResponse.success("获取成功", profile);
    }
    
    /**
     * 获取当前用户的账号信息
     */
    @GetMapping("/me/account")
    public ApiResponse<Map<String, String>> getMyAccount() {
        Long userId = UserContext.getUserId();
        return userService.findById(userId)
                .map(user -> {
                    String account = user.getPhoneNumber() != null ? user.getPhoneNumber() : user.getEmail();
                    return ApiResponse.success("获取成功", Map.of("account", account != null ? account : ""));
                })
                .orElse(ApiResponse.error(404, "用户不存在"));
    }

    /**
     * 获取其他用户资料
     */
    @GetMapping("/{userId}")
    public ApiResponse<ProfileDTO> getUserProfile(@PathVariable Long userId) {
        ProfileDTO profile = profileService.getProfile(userId);
        return ApiResponse.success("获取成功", profile);
    }

    /**
     * 更新当前用户资料
     */
    @PutMapping("/me")
    public ApiResponse<ProfileDTO> updateMyProfile(@Valid @RequestBody UpdateProfileRequest request) {
        Long userId = UserContext.getUserId();
        ProfileDTO profile = profileService.updateProfile(userId, request);
        return ApiResponse.success("更新成功", profile);
    }

    /**
     * 上传照片
     */
    @PostMapping("/photo")
    public ApiResponse<String> uploadPhoto(@RequestParam("file") MultipartFile file) {
        Long userId = UserContext.getUserId();
        String photoUrl = profileService.uploadPhoto(userId, file);
        return ApiResponse.success("上传成功", photoUrl);
    }

    /**
     * 删除照片
     */
    @DeleteMapping("/photo")
    public ApiResponse<Void> deletePhoto(@RequestParam String photoUrl) {
        Long userId = UserContext.getUserId();
        profileService.deletePhoto(userId, photoUrl);
        return ApiResponse.success("删除成功", null);
    }
}

package com.guo.easychat.service;

import com.guo.easychat.dto.ProfileDTO;
import com.guo.easychat.dto.UpdateProfileRequest;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户资料服务接口
 */
public interface ProfileService {

    /**
     * 获取用户资料
     * 
     * @param userId 用户ID
     * @return 用户资料DTO
     */
    ProfileDTO getProfile(Long userId);

    /**
     * 更新用户资料
     * 
     * @param userId  用户ID
     * @param request 更新请求
     * @return 更新后的用户资料
     */
    ProfileDTO updateProfile(Long userId, UpdateProfileRequest request);

    /**
     * 上传照片
     * 
     * @param userId 用户ID
     * @param file   照片文件
     * @return 照片URL
     */
    String uploadPhoto(Long userId, MultipartFile file);

    /**
     * 删除照片
     * 
     * @param userId   用户ID
     * @param photoUrl 照片URL
     */
    void deletePhoto(Long userId, String photoUrl);
}

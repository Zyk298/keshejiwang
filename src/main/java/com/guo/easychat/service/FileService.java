package com.guo.easychat.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务接口
 */
public interface FileService {

    /**
     * 上传文件
     * 
     * @param file      文件
     * @param directory 目录（如 "photos", "avatars"）
     * @return 文件访问URL
     */
    String uploadFile(MultipartFile file, String directory);

    /**
     * 删除文件
     * 
     * @param fileUrl 文件URL
     */
    void deleteFile(String fileUrl);

    /**
     * 验证图片文件
     * 
     * @param file 文件
     */
    void validateImageFile(MultipartFile file);

    /**
     * 上传通用文件（支持各种文件类型）
     * 
     * @param file      文件
     * @param directory 目录（如 "files", "documents"）
     * @return 文件访问URL
     */
    String uploadGeneralFile(MultipartFile file, String directory);

    /**
     * 验证通用文件
     * 
     * @param file 文件
     */
    void validateGeneralFile(MultipartFile file);
}

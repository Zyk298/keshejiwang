package com.guo.easychat.service.impl;

import com.guo.easychat.exception.BusinessException;
import com.guo.easychat.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件服务实现类
 */
@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Value("${file.upload.path:d:/uploads/easychat/}")
    private String uploadPath;

    @Value("${file.upload.base-url:http://localhost:8080/uploads/}")
    private String baseUrl;

    @Override
    public String uploadFile(MultipartFile file, String directory) {
        // 验证文件
        validateImageFile(file);

        try {
            // 创建目录
            String dirPath = uploadPath + directory + "/";
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String filename = UUID.randomUUID().toString() + extension;

            // 保存文件
            Path filePath = Paths.get(dirPath + filename);
            Files.write(filePath, file.getBytes());

            // 返回访问URL
            String fileUrl = baseUrl + directory + "/" + filename;
            log.info("文件上传成功: {}", fileUrl);
            return fileUrl;

        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException(500, "文件上传失败");
        }
    }

    @Override
    public void deleteFile(String fileUrl) {
        try {
            // 从URL提取文件路径
            String relativePath = fileUrl.replace(baseUrl, "");
            Path filePath = Paths.get(uploadPath + relativePath);

            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("文件删除成功: {}", fileUrl);
            }
        } catch (IOException e) {
            log.error("文件删除失败: {}", fileUrl, e);
            throw new BusinessException(500, "文件删除失败");
        }
    }

    @Override
    public void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "文件不能为空");
        }

        // 检查文件大小（最大 10MB）
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new BusinessException(400, "文件大小不能超过 10MB");
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException(400, "只能上传图片文件");
        }

        // 检查文件扩展名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new BusinessException(400, "文件名无效");
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!extension.matches("jpg|jpeg|png|gif|webp")) {
            throw new BusinessException(400, "只支持 JPG、PNG、GIF、WEBP 格式的图片");
        }
    }

    @Override
    public String uploadGeneralFile(MultipartFile file, String directory) {
        // 验证文件
        validateGeneralFile(file);

        try {
            // 创建目录
            String dirPath = uploadPath + directory + "/";
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 生成唯一文件名（保留原始文件名）
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                : "";
            String filename = UUID.randomUUID().toString() + extension;

            // 保存文件
            Path filePath = Paths.get(dirPath + filename);
            Files.write(filePath, file.getBytes());

            // 返回访问URL
            String fileUrl = baseUrl + directory + "/" + filename;
            log.info("文件上传成功: {}", fileUrl);
            return fileUrl;

        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException(500, "文件上传失败");
        }
    }

    @Override
    public void validateGeneralFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "文件不能为空");
        }

        // 检查文件大小（最大 50MB）
        if (file.getSize() > 50 * 1024 * 1024) {
            throw new BusinessException(400, "文件大小不能超过 50MB");
        }

        // 检查文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new BusinessException(400, "文件名无效");
        }

        // 检查危险文件扩展名
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        String[] dangerousExtensions = {"exe", "bat", "cmd", "com", "pif", "scr", "vbs", "js", "jar"};
        for (String dangerous : dangerousExtensions) {
            if (extension.equals(dangerous)) {
                throw new BusinessException(400, "不允许上传可执行文件");
            }
        }
    }
}

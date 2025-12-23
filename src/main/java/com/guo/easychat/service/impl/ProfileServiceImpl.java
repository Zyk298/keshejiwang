package com.guo.easychat.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.guo.easychat.dto.ProfileDTO;
import com.guo.easychat.dto.UpdateProfileRequest;
import com.guo.easychat.entity.Interest;
import com.guo.easychat.entity.Profile;
import com.guo.easychat.exception.BusinessException;
import com.guo.easychat.mapper.InterestMapper;
import com.guo.easychat.mapper.ProfileMapper;
import com.guo.easychat.service.FileService;
import com.guo.easychat.service.ProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户资料服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final ProfileMapper profileMapper;
    private final InterestMapper interestMapper;
    private final FileService fileService;
    private final ObjectMapper objectMapper;

    @Override
    public ProfileDTO getProfile(Long userId) {
        // 查询资料
        Profile profile = profileMapper.findByUserId(userId);
        if (profile == null) {
            throw new BusinessException(404, "用户资料不存在");
        }

        // 查询兴趣标签
        List<Interest> interests = interestMapper.findByUserId(userId);
        List<String> interestNames = interests.stream()
                .map(Interest::getName)
                .collect(Collectors.toList());

        // 解析照片JSON
        List<String> photos = parsePhotosJson(profile.getPhotos());

        // 提取第一张照片作为头像
        String avatar = photos.isEmpty() ? null : photos.get(0);

        // 构建DTO
        return ProfileDTO.builder()
                .userId(profile.getUserId())
                .nickname(profile.getNickname())
                .avatar(avatar)
                .gender(profile.getGender())
                .dateOfBirth(profile.getDateOfBirth())
                .city(profile.getCity())
                .bio(profile.getBio())
                .photos(photos)
                .interests(interestNames)
                .build();
    }

    @Override
    @Transactional
    public ProfileDTO updateProfile(Long userId, UpdateProfileRequest request) {
        Profile profile = profileMapper.findByUserId(userId);

        if (profile == null) {
            // 创建新资料
            profile = Profile.builder()
                    .userId(userId)
                    .nickname(request.getNickname())
                    .gender(request.getGender())
                    .dateOfBirth(request.getDateOfBirth())
                    .city(request.getCity())
                    .bio(request.getBio())
                    .photos("[]")
                    .build();
            profileMapper.insert(profile);
        } else {
            // 更新资料
            profile.setNickname(request.getNickname());
            profile.setGender(request.getGender());
            profile.setDateOfBirth(request.getDateOfBirth());
            profile.setCity(request.getCity());
            profile.setBio(request.getBio());
            profileMapper.updateSelective(profile);
        }

        // 更新兴趣标签
        if (request.getInterests() != null) {
            updateInterests(userId, request.getInterests());
        }

        return getProfile(userId);
    }

    @Override
    @Transactional
    public String uploadPhoto(Long userId, MultipartFile file) {
        // 上传文件
        String photoUrl = fileService.uploadFile(file, "photos");

        // 更新资料中的照片列表
        Profile profile = profileMapper.findByUserId(userId);
        if (profile == null) {
            throw new BusinessException(404, "请先完善基本资料");
        }

        List<String> photos = parsePhotosJson(profile.getPhotos());

        // 限制最多9张照片
        if (photos.size() >= 9) {
            fileService.deleteFile(photoUrl);
            throw new BusinessException(400, "最多只能上传9张照片");
        }

        photos.add(photoUrl);
        profile.setPhotos(toPhotosJson(photos));
        profileMapper.updateSelective(profile);

        return photoUrl;
    }

    @Override
    @Transactional
    public void deletePhoto(Long userId, String photoUrl) {
        Profile profile = profileMapper.findByUserId(userId);
        if (profile == null) {
            throw new BusinessException(404, "用户资料不存在");
        }

        List<String> photos = parsePhotosJson(profile.getPhotos());
        if (!photos.remove(photoUrl)) {
            throw new BusinessException(400, "照片不存在");
        }

        // 删除文件
        fileService.deleteFile(photoUrl);

        // 更新资料
        profile.setPhotos(toPhotosJson(photos));
        profileMapper.updateSelective(profile);
    }

    /**
     * 更新用户兴趣标签
     */
    private void updateInterests(Long userId, List<String> interestNames) {
        // 删除旧的兴趣
        interestMapper.deleteUserInterests(userId);

        // 添加新的兴趣
        for (String name : interestNames) {
            Interest interest = interestMapper.findByName(name);
            if (interest == null) {
                // 创建新标签
                interest = Interest.builder()
                        .name(name)
                        .category("用户自定义")
                        .build();
                interestMapper.insert(interest);
            }
            interestMapper.addUserInterest(userId, interest.getId());
        }
    }

    /**
     * 解析照片JSON
     */
    private List<String> parsePhotosJson(String photosJson) {
        if (photosJson == null || photosJson.isEmpty() || "[]".equals(photosJson)) {
            return new ArrayList<>();
        }

        try {
            return objectMapper.readValue(photosJson, new TypeReference<List<String>>() {
            });
        } catch (JsonProcessingException e) {
            log.error("解析照片JSON失败: {}", photosJson, e);
            return new ArrayList<>();
        }
    }

    /**
     * 转换为照片JSON
     */
    private String toPhotosJson(List<String> photos) {
        try {
            return objectMapper.writeValueAsString(photos);
        } catch (JsonProcessingException e) {
            log.error("转换照片JSON失败", e);
            return "[]";
        }
    }
}

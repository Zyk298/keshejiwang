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
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final ProfileMapper profileMapper;
    private final InterestMapper interestMapper;
    private final FileService fileService;
    private final ObjectMapper objectMapper;
    private final StringRedisTemplate stringRedisTemplate;

    private static final String TEMP_AVATAR_KEY_PREFIX = "temp_avatar:";

    @Override
    public ProfileDTO getProfile(Long userId) {
        Profile profile = profileMapper.findByUserId(userId);
        if (profile == null) {
            throw new BusinessException(404, "用户资料不存在");
        }

        List<Interest> interests = interestMapper.findByUserId(userId);
        List<String> interestNames = interests.stream().map(Interest::getName).collect(Collectors.toList());
        List<String> photos = parsePhotosJson(profile.getPhotos());
        String avatar = photos.isEmpty() ? null : photos.get(0);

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
        String tempAvatarKey = TEMP_AVATAR_KEY_PREFIX + userId;
        String tempAvatarUrl = stringRedisTemplate.opsForValue().get(tempAvatarKey);

        if (profile == null) {
            List<String> photos = new ArrayList<>();
            if (tempAvatarUrl != null) {
                photos.add(tempAvatarUrl);
                stringRedisTemplate.delete(tempAvatarKey);
            }
            profile = Profile.builder()
                    .userId(userId)
                    .nickname(request.getNickname())
                    .gender(request.getGender())
                    .dateOfBirth(request.getDateOfBirth())
                    .city(request.getCity())
                    .bio(request.getBio())
                    .photos(toPhotosJson(photos))
                    .build();
            profileMapper.insert(profile);
        } else {
            profile.setNickname(request.getNickname());
            profile.setGender(request.getGender());
            profile.setDateOfBirth(request.getDateOfBirth());
            profile.setCity(request.getCity());
            profile.setBio(request.getBio());

            if (tempAvatarUrl != null) {
                List<String> photos = parsePhotosJson(profile.getPhotos());
                if (!photos.contains(tempAvatarUrl)) {
                    photos.add(0, tempAvatarUrl);
                }
                profile.setPhotos(toPhotosJson(photos));
                stringRedisTemplate.delete(tempAvatarKey);
            }
            profileMapper.updateSelective(profile);
        }

        if (request.getInterests() != null) {
            updateInterests(userId, request.getInterests());
        }

        return getProfile(userId);
    }

    @Override
    @Transactional
    public String uploadPhoto(Long userId, MultipartFile file) {
        String photoUrl = fileService.uploadFile(file, "photos");
        Profile profile = profileMapper.findByUserId(userId);

        if (profile != null) {
            List<String> photos = parsePhotosJson(profile.getPhotos());
            if (photos.size() >= 9) {
                fileService.deleteFile(photoUrl);
                throw new BusinessException(400, "最多只能上传9张照片");
            }
            photos.add(photoUrl);
            profile.setPhotos(toPhotosJson(photos));
            profileMapper.updateSelective(profile);
        } else {
            String tempKey = TEMP_AVATAR_KEY_PREFIX + userId;
            stringRedisTemplate.opsForValue().set(tempKey, photoUrl, 10, TimeUnit.MINUTES);
        }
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
        fileService.deleteFile(photoUrl);
        profile.setPhotos(toPhotosJson(photos));
        profileMapper.updateSelective(profile);
    }

    private void updateInterests(Long userId, List<String> interestNames) {
        interestMapper.deleteUserInterests(userId);
        if(interestNames.isEmpty()) return;

        for (String name : interestNames) {
            Interest interest = interestMapper.findByName(name);
            if (interest == null) {
                interest = Interest.builder().name(name).category("用户自定义").build();
                interestMapper.insert(interest);
            }
            interestMapper.addUserInterest(userId, interest.getId());
        }
    }

    private List<String> parsePhotosJson(String photosJson) {
        if (photosJson == null || photosJson.isEmpty() || "[]".equals(photosJson)) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(photosJson, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            log.error("解析照片JSON失败: {}", photosJson, e);
            return new ArrayList<>();
        }
    }

    private String toPhotosJson(List<String> photos) {
        try {
            return objectMapper.writeValueAsString(photos);
        } catch (JsonProcessingException e) {
            log.error("转换照片JSON失败", e);
            return "[]";
        }
    }
}
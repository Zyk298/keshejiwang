package com.guo.easychat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * 用户资料 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileDTO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL（photos的第一张）
     */
    private String avatar;

    /**
     * 性别
     */
    private String gender;

    /**
     * 出生日期
     */
    private LocalDate dateOfBirth;

    /**
     * 所在城市
     */
    private String city;

    /**
     * 自我介绍
     */
    private String bio;

    /**
     * 照片URL列表（包含头像）
     */
    private List<String> photos;

    /**
     * 兴趣标签列表
     */
    private List<String> interests;
}

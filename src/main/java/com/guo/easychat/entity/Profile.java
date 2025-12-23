package com.guo.easychat.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户资料实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Profile {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 性别 (MALE, FEMALE, OTHER)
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
     * 照片URL列表（JSON格式存储）
     */
    private String photos;

    /**
     * 上次活跃时间
     */
    private LocalDateTime lastActiveAt;
}

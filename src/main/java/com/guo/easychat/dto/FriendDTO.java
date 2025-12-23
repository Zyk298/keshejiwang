package com.guo.easychat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 好友信息 DTO
 * 用于返回好友列表信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FriendDTO {

    /**
     * 好友用户ID
     */
    private Long userId;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 性别
     */
    private String gender;

    /**
     * 所在城市
     */
    private String city;

    /**
     * 好友备注
     */
    private String remark;

    /**
     * 成为好友的时间
     */
    private LocalDateTime friendSince;
}

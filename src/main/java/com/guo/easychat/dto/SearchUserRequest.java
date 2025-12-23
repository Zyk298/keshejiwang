package com.guo.easychat.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 搜索用户请求 DTO
 */
@Data
public class SearchUserRequest {

    /**
     * 搜索关键词（昵称/手机号/用户ID）
     */
    @NotBlank(message = "搜索关键词不能为空")
    private String keyword;

    /**
     * 页码（从1开始）
     */
    private Integer page = 1;

    /**
     * 每页数量
     */
    private Integer pageSize = 20;
}

package com.guo.easychat.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求 DTO
 */
@Data
public class LoginRequest {
    
    @NotBlank(message = "手机号或邮箱不能为空")
    private String account; // 手机号或邮箱
    
    @NotBlank(message = "密码不能为空")
    private String password;
}


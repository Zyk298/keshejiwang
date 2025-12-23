package com.guo.easychat.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 更新用户资料请求 DTO
 */
@Data
public class UpdateProfileRequest {

    @NotBlank(message = "昵称不能为空")
    @Size(min = 2, max = 50, message = "昵称长度必须在2-50之间")
    private String nickname;

    @Pattern(regexp = "MALE|FEMALE|OTHER", message = "性别必须是MALE、FEMALE或OTHER")
    private String gender;

    @Past(message = "出生日期必须是过去的日期")
    private LocalDate dateOfBirth;

    @Size(max = 50, message = "城市名称不能超过50个字符")
    private String city;

    @Size(max = 500, message = "个人简介不能超过500个字符")
    private String bio;

    @Size(max = 10, message = "最多添加10个兴趣标签")
    private List<String> interests;
}

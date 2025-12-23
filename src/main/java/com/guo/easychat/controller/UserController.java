package com.guo.easychat.controller;

import com.guo.easychat.dto.ApiResponse;
import com.guo.easychat.dto.ProfileDTO;
import com.guo.easychat.service.UserService;
import com.guo.easychat.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 注销账号
     */
    @DeleteMapping("/delete")
    public ApiResponse deleteAccount() {
        Long userId = UserContext.getUserId();
        if (userId != null) {
            userService.deleteAccount(userId);
        }
        return ApiResponse.success("账号注销成功", null);
    }


}

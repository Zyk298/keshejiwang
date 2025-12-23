package com.guo.easychat.controller;

import com.guo.easychat.dto.ApiResponse;
import com.guo.easychat.dto.AuthResponse;
import com.guo.easychat.dto.LoginRequest;
import com.guo.easychat.dto.PasswordResetRequest;
import com.guo.easychat.dto.RegisterRequest;
import com.guo.easychat.exception.BusinessException;
import com.guo.easychat.service.AuthService;
import com.guo.easychat.service.CaptchaService;
import com.guo.easychat.service.UserService;
import com.guo.easychat.util.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final CaptchaService captchaService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ApiResponse.success("注册成功", response);
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ApiResponse.success("登录成功", response);
    }

    /**
     * 刷新令牌
     */
    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refreshToken(@RequestHeader("Refresh-Token") String refreshToken) {
        AuthResponse response = authService.refreshToken(refreshToken);
        return ApiResponse.success("令牌刷新成功", response);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        Long userId = UserContext.getUserId();
        if (userId != null) {
            authService.logout(userId);
        }
        return ApiResponse.success("登出成功", null);
    }

    /**
     * 发送验证码
     */
    @PostMapping("/captcha/send")
    public ApiResponse<Void> sendCaptcha(@RequestParam String account) {
        captchaService.sendCaptcha(account);
        return ApiResponse.success("验证码已发送", null);
    }

    /**
     * 重置密码
     */
    @PostMapping("/password/reset")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody PasswordResetRequest request) {
        // 验证验证码
        if (!captchaService.verifyCaptcha(request.getAccount(), request.getCaptcha())) {
            throw new BusinessException(400, "验证码错误或已过期");
        }

        // 查找用户并重置密码
        userService.findByAccount(request.getAccount())
                .ifPresentOrElse(
                        user -> {
                            userService.updatePassword(user.getId(), request.getNewPassword());
                            captchaService.removeCaptcha(request.getAccount());
                        },
                        () -> {
                            throw new BusinessException(404, "账号不存在");
                        });

        return ApiResponse.success("密码重置成功", null);
    }
}

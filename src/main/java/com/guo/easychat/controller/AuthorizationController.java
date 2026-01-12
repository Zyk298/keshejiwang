package com.guo.easychat.controller;

import com.guo.easychat.dto.ApiResponse;
import com.guo.easychat.dto.UserListDTO;
import com.guo.easychat.entity.Permission;
import com.guo.easychat.entity.Role;
import com.guo.easychat.entity.User;
import com.guo.easychat.entity.UserStatus;
import com.guo.easychat.service.AuthorizationService;
import com.guo.easychat.service.UserService;
import com.guo.easychat.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 授权管理控制器（需要管理员权限）
 */
@RestController
@RequestMapping("/api/admin/authorization")
@RequiredArgsConstructor
public class AuthorizationController {

    private final AuthorizationService authorizationService;
    private final UserService userService;

    /**
     * 获取当前用户的角色
     */
    @GetMapping("/my-roles")
    public ApiResponse<List<Role>> getMyRoles() {
        Long userId = UserContext.getUserId();
        List<Role> roles = authorizationService.getUserRoles(userId);
        return ApiResponse.success("获取成功", roles);
    }

    /**
     * 获取当前用户的权限
     */
    @GetMapping("/my-permissions")
    public ApiResponse<List<Permission>> getMyPermissions() {
        Long userId = UserContext.getUserId();
        List<Permission> permissions = authorizationService.getUserPermissions(userId);
        return ApiResponse.success("获取成功", permissions);
    }

    /**
     * 获取所有角色
     */
    @GetMapping("/roles")
    public ApiResponse<List<Role>> getAllRoles() {
        List<Role> roles = authorizationService.getAllRoles();
        return ApiResponse.success("获取成功", roles);
    }

    /**
     * 获取所有权限
     */
    @GetMapping("/permissions")
    public ApiResponse<List<Permission>> getAllPermissions() {
        List<Permission> permissions = authorizationService.getAllPermissions();
        return ApiResponse.success("获取成功", permissions);
    }

    /**
     * 为用户分配角色
     */
    @PostMapping("/users/{userId}/roles")
    public ApiResponse<Void> assignRole(@PathVariable Long userId, @RequestBody Map<String, Long> request) {
        Long roleId = request.get("roleId");
        authorizationService.assignRole(userId, roleId);
        return ApiResponse.success("分配成功", null);
    }

    /**
     * 移除用户角色
     */
    @DeleteMapping("/users/{userId}/roles/{roleId}")
    public ApiResponse<Void> removeRole(@PathVariable Long userId, @PathVariable Long roleId) {
        authorizationService.removeRole(userId, roleId);
        return ApiResponse.success("移除成功", null);
    }

    /**
     * 获取指定用户的角色
     */
    @GetMapping("/users/{userId}/roles")
    public ApiResponse<List<Role>> getUserRoles(@PathVariable Long userId) {
        List<Role> roles = authorizationService.getUserRoles(userId);
        return ApiResponse.success("获取成功", roles);
    }

    /**
     * 获取所有用户列表（用于管理员）
     */
    @GetMapping("/users")
    public ApiResponse<List<UserListDTO>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        List<UserListDTO> userList = users.stream().map(user -> {
            String account = user.getPhoneNumber() != null ? user.getPhoneNumber() : user.getEmail();
            return UserListDTO.builder()
                    .id(user.getId())
                    .account(account != null ? account : "")
                    .status(user.getStatus() != null ? user.getStatus().name() : "")
                    .createdAt(user.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
        return ApiResponse.success("获取成功", userList);
    }

    /**
     * 更新用户状态（冻结/解冻账户）
     */
    @PutMapping("/users/{userId}/status")
    public ApiResponse<Void> updateUserStatus(@PathVariable Long userId, @RequestBody Map<String, String> request) {
        String status = request.get("status");
        if (status == null) {
            return ApiResponse.error(400, "状态不能为空");
        }
        
        try {
            UserStatus userStatus = UserStatus.valueOf(status.toUpperCase());
            userService.updateUserStatus(userId, userStatus);
            return ApiResponse.success("更新成功", null);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, "无效的状态值");
        }
    }
}


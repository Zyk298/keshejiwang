package com.guo.easychat.service;

import com.guo.easychat.entity.Permission;
import com.guo.easychat.entity.Role;

import java.util.List;

/**
 * 授权管理服务接口
 */
public interface AuthorizationService {
    /**
     * 获取用户的所有角色
     */
    List<Role> getUserRoles(Long userId);

    /**
     * 获取用户的所有权限
     */
    List<Permission> getUserPermissions(Long userId);

    /**
     * 检查用户是否有指定权限
     */
    boolean hasPermission(Long userId, String permissionCode);

    /**
     * 检查用户是否有指定角色
     */
    boolean hasRole(Long userId, String roleCode);

    /**
     * 为用户分配角色
     */
    void assignRole(Long userId, Long roleId);

    /**
     * 移除用户角色
     */
    void removeRole(Long userId, Long roleId);

    /**
     * 获取所有角色
     */
    List<Role> getAllRoles();

    /**
     * 获取所有权限
     */
    List<Permission> getAllPermissions();

    /**
     * 为角色分配权限
     */
    void assignPermissionToRole(Long roleId, Long permissionId);

    /**
     * 移除角色权限
     */
    void removePermissionFromRole(Long roleId, Long permissionId);
}


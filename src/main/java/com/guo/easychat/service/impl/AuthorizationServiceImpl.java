package com.guo.easychat.service.impl;

import com.guo.easychat.entity.Permission;
import com.guo.easychat.entity.Role;
import com.guo.easychat.mapper.PermissionMapper;
import com.guo.easychat.mapper.RoleMapper;
import com.guo.easychat.service.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 授权管理服务实现类
 */
@Service
@RequiredArgsConstructor
public class AuthorizationServiceImpl implements AuthorizationService {

    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;

    @Override
    public List<Role> getUserRoles(Long userId) {
        return roleMapper.findByUserId(userId);
    }

    @Override
    public List<Permission> getUserPermissions(Long userId) {
        return permissionMapper.findByUserId(userId);
    }

    @Override
    public boolean hasPermission(Long userId, String permissionCode) {
        List<Permission> permissions = getUserPermissions(userId);
        return permissions.stream()
                .anyMatch(p -> p.getPermissionCode().equals(permissionCode));
    }

    @Override
    public boolean hasRole(Long userId, String roleCode) {
        List<Role> roles = getUserRoles(userId);
        return roles.stream()
                .anyMatch(r -> r.getRoleCode().equals(roleCode));
    }

    @Override
    @Transactional
    public void assignRole(Long userId, Long roleId) {
        roleMapper.assignRole(userId, roleId);
    }

    @Override
    @Transactional
    public void removeRole(Long userId, Long roleId) {
        roleMapper.removeRole(userId, roleId);
    }

    @Override
    public List<Role> getAllRoles() {
        return roleMapper.findAll();
    }

    @Override
    public List<Permission> getAllPermissions() {
        return permissionMapper.findAll();
    }

    @Override
    @Transactional
    public void assignPermissionToRole(Long roleId, Long permissionId) {
        // 需要创建 t_role_permission 的 Mapper
        // 这里简化处理，实际应该调用 RolePermissionMapper
    }

    @Override
    @Transactional
    public void removePermissionFromRole(Long roleId, Long permissionId) {
        // 需要创建 t_role_permission 的 Mapper
        // 这里简化处理，实际应该调用 RolePermissionMapper
    }
}


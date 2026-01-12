package com.guo.easychat.mapper;

import com.guo.easychat.entity.Permission;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 权限Mapper
 */
@Mapper
public interface PermissionMapper {
    @Select("SELECT * FROM t_permission")
    List<Permission> findAll();

    @Select("SELECT DISTINCT p.* FROM t_permission p " +
            "INNER JOIN t_role_permission rp ON p.id = rp.permission_id " +
            "INNER JOIN t_user_role ur ON rp.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId}")
    List<Permission> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM t_permission WHERE permission_code = #{code}")
    Permission findByCode(@Param("code") String code);
}


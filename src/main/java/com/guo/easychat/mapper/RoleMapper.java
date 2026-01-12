package com.guo.easychat.mapper;

import com.guo.easychat.entity.Role;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 角色Mapper
 */
@Mapper
public interface RoleMapper {
    @Select("SELECT * FROM t_role ORDER BY id")
    @Results({
            @Result(property = "roleName", column = "role_name"),
            @Result(property = "roleCode", column = "role_code"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at")
    })
    List<Role> findAll();

    @Select("SELECT r.* FROM t_role r INNER JOIN t_user_role ur ON r.id = ur.role_id WHERE ur.user_id = #{userId}")
    @Results({
            @Result(property = "roleName", column = "role_name"),
            @Result(property = "roleCode", column = "role_code"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at")
    })
    List<Role> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM t_role WHERE id = #{id}")
    @Results({
            @Result(property = "roleName", column = "role_name"),
            @Result(property = "roleCode", column = "role_code"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at")
    })
    Role findById(@Param("id") Long id);

    @Insert("INSERT INTO t_user_role (user_id, role_id) VALUES (#{userId}, #{roleId})")
    void assignRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    @Delete("DELETE FROM t_user_role WHERE user_id = #{userId} AND role_id = #{roleId}")
    void removeRole(@Param("userId") Long userId, @Param("roleId") Long roleId);
}


package com.guo.easychat.mapper;

import com.guo.easychat.annotation.AutoFill;
import com.guo.easychat.entity.User;
import com.guo.easychat.util.OperationType;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户 Mapper 接口
 */
@Mapper
public interface UserMapper {

        /**
         * 根据ID查找用户
         */
        @Select("SELECT id, phone_number, email, password_hash, status, created_at, updated_at " +
                        "FROM t_user WHERE id = #{id}")
        @Results({
                        @Result(property = "phoneNumber", column = "phone_number"),
                        @Result(property = "email", column = "email"),
                        @Result(property = "passwordHash", column = "password_hash"),
                        @Result(property = "status", column = "status"),
                        @Result(property = "createdAt", column = "created_at"),
                        @Result(property = "updatedAt", column = "updated_at")
        })
        User findById(@Param("id") Long id);

        /**
         * 根据手机号查找用户
         */
        @Select("SELECT id, phone_number, email, password_hash, status, created_at, updated_at " +
                        "FROM t_user WHERE phone_number = #{phoneNumber}")
        @Results({
                        @Result(property = "phoneNumber", column = "phone_number"),
                        @Result(property = "email", column = "email"),
                        @Result(property = "passwordHash", column = "password_hash"),
                        @Result(property = "status", column = "status"),
                        @Result(property = "createdAt", column = "created_at"),
                        @Result(property = "updatedAt", column = "updated_at")
        })
        User findByPhoneNumber(@Param("phoneNumber") String phoneNumber);

        /**
         * 根据邮箱查找用户
         */
        @Select("SELECT id, phone_number, email, password_hash, status, created_at, updated_at " +
                        "FROM t_user WHERE email = #{email}")
        @Results({
                        @Result(property = "phoneNumber", column = "phone_number"),
                        @Result(property = "email", column = "email"),
                        @Result(property = "passwordHash", column = "password_hash"),
                        @Result(property = "status", column = "status"),
                        @Result(property = "createdAt", column = "created_at"),
                        @Result(property = "updatedAt", column = "updated_at")
        })
        User findByEmail(@Param("email") String email);

        /**
         * 检查手机号是否存在
         */
        @Select("SELECT COUNT(1) FROM t_user WHERE phone_number = #{phoneNumber}")
        int existsByPhoneNumber(@Param("phoneNumber") String phoneNumber);

        /**
         * 检查邮箱是否存在
         */
        @Select("SELECT COUNT(1) FROM t_user WHERE email = #{email}")
        int existsByEmail(@Param("email") String email);

        /**
         * 插入用户
         */
        @AutoFill(OperationType.INSERT)
        @Insert("INSERT INTO t_user (phone_number, email, password_hash, status, created_at, updated_at) " +
                        "VALUES (#{phoneNumber}, #{email}, #{passwordHash}, #{status}, #{createdAt}, #{updatedAt})")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        int insert(User user);

        /**
         * 更新用户
         */
        @AutoFill(OperationType.UPDATE)
        int update(User user);

        /**
         * 根据ID删除用户
         */
        @Delete("DELETE FROM t_user WHERE id = #{id}")
        int deleteById(@Param("id") Long id);

        /**
         * 获取所有用户（不包含密码哈希）
         */
        @Select("SELECT id, phone_number, email, status, created_at, updated_at " +
                        "FROM t_user ORDER BY id")
        @Results({
                        @Result(property = "phoneNumber", column = "phone_number"),
                        @Result(property = "email", column = "email"),
                        @Result(property = "status", column = "status"),
                        @Result(property = "createdAt", column = "created_at"),
                        @Result(property = "updatedAt", column = "updated_at")
        })
        List<User> findAll();
}
package com.guo.easychat.mapper;

import com.guo.easychat.annotation.AutoFill;
import com.guo.easychat.dto.ProfileDTO;
import com.guo.easychat.entity.Profile;
import org.apache.ibatis.annotations.*;

import java.util.List;

import static com.guo.easychat.util.OperationType.INSERT;

/**
 * 用户资料 Mapper
 * 规则：简单SQL使用注解，动态SQL使用XML
 */
@Mapper
public interface ProfileMapper {

        /**
         * 根据用户ID查找资料（简单查询 - 注解）
         */
        @Select("SELECT * FROM t_profile WHERE user_id = #{userId}")
        @Results(id = "profileResultMap", value = {
                        @Result(property = "userId", column = "user_id"),
                        @Result(property = "dateOfBirth", column = "date_of_birth"),
                        @Result(property = "lastActiveAt", column = "last_active_at")
        })
        Profile findByUserId(@Param("userId") Long userId);

        /**
         * 插入用户资料（简单插入 - 注解）
         */
        @Insert("INSERT INTO t_profile (user_id, nickname, gender, date_of_birth, city, bio, photos) " +
                        "VALUES (#{userId}, #{nickname}, #{gender}, #{dateOfBirth}, #{city}, #{bio}, #{photos})")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        int insert(Profile profile);

        /**
         * 更新用户资料（动态SQL - XML实现）
         * 只更新非空字段
         */
        int updateSelective(Profile profile);

        /**
         * 删除用户资料（简单删除 - 注解）
         */
        @Delete("DELETE FROM t_profile WHERE user_id = #{userId}")
        int deleteByUserId(@Param("userId") Long userId);

        /**
         * 检查用户资料是否存在（简单查询 - 注解）
         */
        @Select("SELECT COUNT(*) FROM t_profile WHERE user_id = #{userId}")
        int existsByUserId(@Param("userId") Long userId);

        /**
         * 搜索用户（动态SQL - XML实现）
         * 支持按昵称、手机号、用户ID搜索
         */
        List<ProfileDTO> searchUsers(
                        @Param("keyword") String keyword,
                        @Param("offset") int offset,
                        @Param("limit") int limit);

        /**
         * 推荐好友（动态SQL - XML实现）
         * 基于兴趣标签和城市推荐
         */
        List<ProfileDTO> findRecommendations(
                        @Param("userId") Long userId,
                        @Param("interestIds") List<Long> interestIds,
                        @Param("city") String city,
                        @Param("limit") Integer limit);
}

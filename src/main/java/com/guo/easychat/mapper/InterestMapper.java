package com.guo.easychat.mapper;

import com.guo.easychat.entity.Interest;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 兴趣标签 Mapper
 */
@Mapper
public interface InterestMapper {

    /**
     * 获取用户的所有兴趣标签
     */
    @Select("SELECT i.* FROM t_interest i " +
            "JOIN t_user_interest ui ON i.id = ui.interest_id " +
            "WHERE ui.user_id = #{userId}")
    List<Interest> findByUserId(@Param("userId") Long userId);

    /**
     * 根据名称查找标签
     */
    @Select("SELECT * FROM t_interest WHERE name = #{name}")
    Interest findByName(@Param("name") String name);

    /**
     * 插入新标签
     */
    @Insert("INSERT INTO t_interest (name, category) VALUES (#{name}, #{category})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Interest interest);

    /**
     * 添加用户兴趣关联
     */
    @Insert("INSERT IGNORE INTO t_user_interest (user_id, interest_id) VALUES (#{userId}, #{interestId})")
    int addUserInterest(@Param("userId") Long userId, @Param("interestId") Integer interestId);

    /**
     * 删除用户所有兴趣
     */
    @Delete("DELETE FROM t_user_interest WHERE user_id = #{userId}")
    int deleteUserInterests(@Param("userId") Long userId);

    /**
     * 删除用户特定兴趣
     */
    @Delete("DELETE FROM t_user_interest WHERE user_id = #{userId} AND interest_id = #{interestId}")
    int deleteUserInterest(@Param("userId") Long userId, @Param("interestId") Integer interestId);
}

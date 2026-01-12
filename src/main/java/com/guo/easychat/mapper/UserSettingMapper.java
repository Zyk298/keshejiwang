package com.guo.easychat.mapper;

import com.guo.easychat.entity.UserSetting;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户设置Mapper
 */
@Mapper
public interface UserSettingMapper {
    @Select("SELECT * FROM t_user_setting WHERE user_id = #{userId}")
    List<UserSetting> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM t_user_setting WHERE user_id = #{userId} AND setting_key = #{key}")
    UserSetting findByUserIdAndKey(@Param("userId") Long userId, @Param("key") String key);

    @Insert("INSERT INTO t_user_setting (user_id, setting_key, setting_value) VALUES (#{userId}, #{settingKey}, #{settingValue})")
    void insert(UserSetting setting);

    @Update("UPDATE t_user_setting SET setting_value = #{settingValue}, updated_at = NOW() WHERE user_id = #{userId} AND setting_key = #{settingKey}")
    void update(UserSetting setting);

    @Delete("DELETE FROM t_user_setting WHERE user_id = #{userId} AND setting_key = #{key}")
    void delete(@Param("userId") Long userId, @Param("key") String key);
}


package com.guo.easychat.mapper;

import com.guo.easychat.entity.SystemConfig;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 系统配置Mapper
 */
@Mapper
public interface SystemConfigMapper {
    @Select("SELECT * FROM t_system_config")
    List<SystemConfig> findAll();

    @Select("SELECT * FROM t_system_config WHERE config_key = #{key}")
    SystemConfig findByKey(@Param("key") String key);

    @Insert("INSERT INTO t_system_config (config_key, config_value, config_type, description) VALUES (#{configKey}, #{configValue}, #{configType}, #{description})")
    void insert(SystemConfig config);

    @Update("UPDATE t_system_config SET config_value = #{configValue}, updated_at = NOW() WHERE config_key = #{configKey}")
    void update(SystemConfig config);

    @Delete("DELETE FROM t_system_config WHERE config_key = #{key}")
    void delete(@Param("key") String key);
}


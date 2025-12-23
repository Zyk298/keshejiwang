package com.guo.easychat.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis 配置类
 */
@Configuration
@MapperScan("com.guo.easychat.mapper")
public class MyBatisConfig {
    // MyBatis 配置已在 application.yml 中完成
}


package com.guo.easychat.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    
    private String secret;
    
    private Long expiration; // 访问令牌过期时间（毫秒）
    
    private Long refreshExpiration; // 刷新令牌过期时间（毫秒）
}


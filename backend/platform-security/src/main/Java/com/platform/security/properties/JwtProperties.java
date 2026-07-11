package com.platform.security.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * JWT 密钥
     */
    private String secret = "mySecretKeyForJwtTokenGeneration1234567890";

    /**
     * JWT 过期时间（毫秒），默认 24 小时
     */
    private Long expiration = 86400000L;

    /**
     * JWT 认证头
     */
    private String header = "Authorization";

    /**
     * JWT 认证头前缀
     */
    private String prefix = "Bearer ";
}
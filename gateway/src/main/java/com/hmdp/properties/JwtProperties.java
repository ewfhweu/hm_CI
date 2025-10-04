package com.hmdp.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    // 访问令牌密钥
    private String accessSecretKey;
    // 刷新令牌密钥
    private String refreshSecretKey;
    // 访问令牌过期时间(毫秒)
    private Long accessTokenExpire;
    // 刷新令牌过期时间(毫秒)
    private Long refreshTokenExpire;
}

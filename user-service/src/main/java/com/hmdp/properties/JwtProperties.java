package com.hmdp.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT双token配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    // ------------------- 访问令牌配置 -------------------
    // 访问令牌密钥（独立密钥，与刷新令牌区分）
    private String accessSecretKey;
    // 访问令牌过期时间（毫秒，建议30分钟：30*60*1000=1800000）
    private Long accessTtl;

    // ------------------- 刷新令牌配置 -------------------
    // 刷新令牌密钥（独立密钥，安全性要求更高）
    private String refreshSecretKey;
    // 刷新令牌过期时间（毫秒，建议7天：7*24*60*60*1000=604800000）
    private Long refreshTtl;
}
package com.hmdp.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "auth")
public class AuthProperties {
    // 不需要认证的路径
    private List<String> excludePaths;
    // 刷新令牌的路径
    private String refreshTokenPath = "/auth/refresh-token";
}

package com.hmdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TokenDTO {
    // 访问令牌
    private String accessToken;
    // 刷新令牌
    private String refreshToken;
    // 访问令牌过期时间(秒)
    private Long accessTokenExpireTime;
    // 刷新令牌过期时间(秒)
    private Long refreshTokenExpireTime;
}

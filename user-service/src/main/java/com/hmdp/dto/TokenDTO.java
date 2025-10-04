package com.hmdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JWT双令牌传输对象
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TokenDTO {
    // 访问令牌（短期有效，如30分钟）
    private String accessToken;
    // 刷新令牌（长期有效，如7天）
    private String refreshToken;
    // 访问令牌过期时间（秒，给前端做过期提醒）
    private Long accessExpire;
    // 刷新令牌过期时间（秒，给前端做过期提醒）
    private Long refreshExpire;
}
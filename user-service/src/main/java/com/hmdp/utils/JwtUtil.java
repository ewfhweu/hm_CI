package com.hmdp.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import com.hmdp.exception.UnauthorizedException;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Map;

public class JwtUtil {

    /**
     * 生成JWT令牌
     * @param secretKey 密钥（accessSecretKey 或 refreshSecretKey）
     * @param ttl 过期时间（毫秒）
     * @param claims 自定义声明
     * @return JWT令牌
     */
    public static String createJWT(String secretKey, long ttl, Map<String, Object> claims) {
        // 生成密钥（HS256算法要求密钥至少32位）
        Key key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        // 构建JWT
        return Jwts.builder()
                .setClaims(claims) // 自定义声明
                .setIssuedAt(new Date()) // 签发时间
                .setExpiration(new Date(System.currentTimeMillis() + ttl)) // 过期时间
                .signWith(key, SignatureAlgorithm.HS256) // 签名算法
                .compact();
    }

    /**
     * 解析JWT令牌
     * @param secretKey 对应令牌的密钥
     * @param token JWT令牌
     * @return 解析后的声明（包含userId等信息）
     */
    public static Map<String, Object> parseJWT(String secretKey, String token) {
        try {
            Key key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            // 移除过期时间和签发时间（可选，前端无需这些信息）
            claims.remove("exp");
            claims.remove("iat");
            return claims;
        } catch (Exception e) {
            // 令牌无效（过期、篡改、密钥不匹配）
            throw new UnauthorizedException("令牌无效或已过期");
        }
    }
}
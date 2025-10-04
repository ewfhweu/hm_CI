package com.hmdp.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import com.hmdp.exception.UnauthorizedException;
import com.hmdp.dto.TokenDTO;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

public class JwtUtil {

    /**
     * 生成双令牌
     * @param accessSecret 访问令牌密钥
     * @param refreshSecret 刷新令牌密钥
     * @param accessExpire 访问令牌过期时间(毫秒)
     * @param refreshExpire 刷新令牌过期时间(毫秒)
     * @param claims 自定义声明
     * @return TokenDTO 包含两种令牌的对象
     */
    public TokenDTO generateTokens(String accessSecret, String refreshSecret,
                                   long accessExpire, long refreshExpire,
                                   Map<String, Object> claims) {
        // 生成访问令牌
        String accessToken = generateToken(accessSecret, accessExpire, claims);
        // 生成刷新令牌
        String refreshToken = generateToken(refreshSecret, refreshExpire, claims);

        return new TokenDTO(
                accessToken,
                refreshToken,
                accessExpire / 1000,
                refreshExpire / 1000
        );
    }

    /**
     * 生成单个令牌
     */
    public String generateToken(String secret, long expire, Map<String, Object> claims) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expire);

        Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expirationDate)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析访问令牌
     */
    public Claims parseAccessToken(String accessSecret, String token) {
        return parseToken(accessSecret, token);
    }

    /**
     * 解析刷新令牌
     */
    public Claims parseRefreshToken(String refreshSecret, String token) {
        return parseToken(refreshSecret, token);
    }

    /**
     * 解析令牌通用方法
     */
    private Claims parseToken(String secret, String token) {
        try {
            Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

            Jws<Claims> claimsJws = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);

            return claimsJws.getBody();
        } catch (Exception e) {
            throw new UnauthorizedException("令牌无效或已过期");
        }
    }

    /**
     * 从令牌中获取指定声明
     */
    public <T> T getClaimFromToken(String secret, String token, Function<Claims, T> claimsResolver) {
        final Claims claims = parseToken(secret, token);
        return claimsResolver.apply(claims);
    }

    /**
     * 检查令牌是否过期
     */
    public boolean isTokenExpired(String secret, String token) {
        final Date expiration = getClaimFromToken(secret, token, Claims::getExpiration);
        return expiration.before(new Date());
    }
}

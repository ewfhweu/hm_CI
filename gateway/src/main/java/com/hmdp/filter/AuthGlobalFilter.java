package com.hmdp.filter;

import com.hmdp.dto.TokenDTO;
import com.hmdp.exception.UnauthorizedException;
import com.hmdp.properties.AuthProperties;
import com.hmdp.properties.JwtProperties;
import com.hmdp.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
@EnableConfigurationProperties({AuthProperties.class, JwtProperties.class})
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final AuthProperties authProperties;
    private final JwtProperties jwtProperties;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();
    private JwtUtil jwtUtil;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().toString();

        // 1.判断是否是刷新令牌的请求
        if (isRefreshTokenPath(path)) {
            return handleRefreshToken(exchange, chain);
        }

        // 2.判断是否不需要拦截
        if (isExclude(path)) {
            return chain.filter(exchange);
        }

        // 3.获取并验证access token
        String accessToken = getTokenFromHeader(request, "access-token");
        if (accessToken == null) {
            return handleUnauthorized(exchange, "访问令牌不存在");
        }

        try {
            // 4.解析access token
            Claims claims = jwtUtil.parseAccessToken(jwtProperties.getAccessSecretKey(), accessToken);

            // 5.传递用户信息到下游服务
            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("user-id", claims.get("userId").toString())
                    .header("username", claims.get("username").toString())
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        } catch (UnauthorizedException e) {
            return handleUnauthorized(exchange, e.getMessage());
        }
    }

    /**
     * 处理刷新令牌逻辑
     */
    private Mono<Void> handleRefreshToken(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String refreshToken = getTokenFromHeader(request, "refresh-token");

        if (refreshToken == null) {
            return handleUnauthorized(exchange, "刷新令牌不存在");
        }

        try {
            // 验证刷新令牌
            Claims claims = jwtUtil.parseRefreshToken(jwtProperties.getRefreshSecretKey(), refreshToken);

            // 生成新的双令牌
            TokenDTO newTokens = jwtUtil.generateTokens(
                    jwtProperties.getAccessSecretKey(),
                    jwtProperties.getRefreshSecretKey(),
                    jwtProperties.getAccessTokenExpire(),
                    jwtProperties.getRefreshTokenExpire(),
                    claims
            );

            // 将新令牌放入响应头
            ServerHttpResponse response = exchange.getResponse();
            response.getHeaders().add("access-token", newTokens.getAccessToken());
            response.getHeaders().add("refresh-token", newTokens.getRefreshToken());

            return chain.filter(exchange);
        } catch (UnauthorizedException e) {
            return handleUnauthorized(exchange, "刷新令牌无效，请重新登录");
        }
    }

    /**
     * 从请求头获取令牌
     */
    private String getTokenFromHeader(ServerHttpRequest request, String tokenType) {
        List<String> headers = request.getHeaders().get(tokenType);
        if (headers != null && !headers.isEmpty()) {
            return headers.get(0);
        }
        return null;
    }

    /**
     * 处理未授权响应
     */
    private Mono<Void> handleUnauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setRawStatusCode(401);
        response.getHeaders().add("Content-Type", "application/json");
        String json = "{\"code\":401,\"message\":\"" + message + "\"}";
        return response.writeWith(Mono.just(response.bufferFactory().wrap(json.getBytes())));
    }

    /**
     * 判断是否是刷新令牌的路径
     */
    private boolean isRefreshTokenPath(String path) {
        return antPathMatcher.match(authProperties.getRefreshTokenPath(), path);
    }

    /**
     * 判断是否是排除的路径
     */
    private boolean isExclude(String path) {
        for (String pathPattern : authProperties.getExcludePaths()) {
            if (antPathMatcher.match(pathPattern, path)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}

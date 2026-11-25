package com.homework.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT（JSON Web Token）工具类
 * <p>
 * 负责 JWT Token 的生成、验证和信息提取。
 * 系统使用 JWT 实现无状态的用户身份认证：
 * 1. 用户登录成功后，服务端生成包含用户信息的 JWT Token 返回给前端
 * 2. 前端在后续请求的 Authorization 头中携带此 Token
 * 3. 服务端拦截器验证 Token 的合法性和有效期，提取用户信息
 * </p>
 * <p>
 * Token 结构（Payload 部分）：
 * - userId: 用户 ID
 * - username: 用户名
 * - roleKey: 角色标识（admin/teacher/student）
 * - iat: 签发时间
 * - exp: 过期时间
 * </p>
 * <p>
 * 使用 HMAC-SHA256 算法进行签名，密钥和过期时间从 application.yml 中读取。
 * </p>
 *
 * @author homework
 */
@Slf4j
@Component
public class JwtUtil {

    /** JWT 签名密钥字符串（从配置文件注入） */
    @Value("${jwt.secret}")
    private String secret;

    /** Token 有效期（毫秒，从配置文件注入） */
    @Value("${jwt.expiration}")
    private long expiration;

    /** HMAC-SHA 签名密钥对象（初始化后不可变） */
    private SecretKey secretKey;

    /**
     * 初始化签名密钥
     * <p>
     * 在 Bean 初始化完成后（@PostConstruct），将配置文件中的密钥字符串
     * 转换为 HMAC-SHA 算法所需的 SecretKey 对象。
     * </p>
     */
    @PostConstruct
    public void init() {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 JWT Token
     * <p>
     * 将用户信息（ID、用户名、角色）作为自定义声明（Claims）写入 Token，
     * 设置签发时间和过期时间，使用 HS256 算法签名。
     * </p>
     *
     * @param userId   用户 ID
     * @param username 用户名
     * @param roleKey  角色标识（admin/teacher/student）
     * @return 生成的 JWT Token 字符串
     */
    public String generateToken(Long userId, String username, String roleKey) {
        // 构建自定义声明（Claims）
        Map<String, Object> claims = new HashMap<>(4);
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("roleKey", roleKey);

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setClaims(claims)                              // 设置自定义声明
                .setSubject(username)                           // 设置主题（用户名）
                .setIssuedAt(now)                               // 设置签发时间
                .setExpiration(expiryDate)                      // 设置过期时间
                .signWith(secretKey, SignatureAlgorithm.HS256)  // 使用 HS256 算法签名
                .compact();                                     // 生成紧凑格式的 Token 字符串
    }

    /**
     * 验证 JWT Token 并返回声明信息
     * <p>
     * 解析 Token 并验证签名和有效期。如果 Token 合法且未过期，
     * 返回包含用户信息的 Claims 对象；否则返回 null。
     * </p>
     *
     * @param token JWT Token 字符串
     * @return Claims 对象（包含用户信息），验证失败返回 null
     */
    public Claims validateToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(secretKey)    // 设置验证签名的密钥
                    .build()
                    .parseClaimsJws(token)       // 解析并验证 Token
                    .getBody();                  // 获取 Claims（声明信息）
        } catch (Exception e) {
            log.error("JWT Token 验证失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从 Token 中提取用户 ID
     *
     * @param token JWT Token 字符串
     * @return 用户 ID，提取失败返回 null
     */
    public Long getUserId(String token) {
        Claims claims = validateToken(token);
        if (claims != null) {
            return Long.valueOf(claims.get("userId").toString());
        }
        return null;
    }

    /**
     * 从 Token 中提取用户名
     *
     * @param token JWT Token 字符串
     * @return 用户名，提取失败返回 null
     */
    public String getUsername(String token) {
        Claims claims = validateToken(token);
        if (claims != null) {
            return claims.get("username").toString();
        }
        return null;
    }

    /**
     * 从 Token 中提取角色标识
     *
     * @param token JWT Token 字符串
     * @return 角色标识（admin/teacher/student），提取失败返回 null
     */
    public String getRoleKey(String token) {
        Claims claims = validateToken(token);
        if (claims != null) {
            return claims.get("roleKey").toString();
        }
        return null;
    }
}

package com.campus.running.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * JWT属性测试
 * **Feature: campus-running-admin, Property 2: 未认证请求重定向**
 * **验证: 需求 1.3**
 */
class JwtPropertyTest {

    private static final String SECRET = "campus-running-admin-jwt-secret-key-2024-very-long-secret";
    private static final long EXPIRATION = 86400000L;
    
    private SecretKey getSigningKey() {
        byte[] keyBytes = SECRET.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Property 2: 有效Token应该能正确解析用户名
     * 对于任意用户名，生成的Token应该能正确解析回原用户名
     */
    @Property(tries = 100)
    void validTokenShouldParseUsername(
            @ForAll @StringLength(min = 1, max = 50) @AlphaChars String username) {
        // Given: 生成Token
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION);
        
        String token = Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
        
        // When: 解析Token
        String parsedUsername = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
        
        // Then: 应该得到原用户名
        assertThat(parsedUsername).isEqualTo(username);
    }

    /**
     * Property 2: 使用错误密钥的Token应该验证失败
     * 对于任意Token，使用不同的密钥验证应该失败
     */
    @Property(tries = 100)
    void tokenWithWrongKeyShouldBeInvalid(
            @ForAll @StringLength(min = 1, max = 20) @AlphaChars String username) {
        // Given: 使用正确密钥生成Token
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION);
        
        String token = Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
        
        // When: 使用错误密钥验证
        String wrongSecret = "wrong-secret-key-that-is-long-enough-for-hmac-sha";
        SecretKey wrongKey = Keys.hmacShaKeyFor(wrongSecret.getBytes(StandardCharsets.UTF_8));
        
        boolean isValid;
        try {
            Jwts.parser()
                    .verifyWith(wrongKey)
                    .build()
                    .parseSignedClaims(token);
            isValid = true;
        } catch (Exception e) {
            isValid = false;
        }
        
        // Then: 验证应该失败
        assertThat(isValid).isFalse();
    }

    /**
     * Property 2: 空Token或无效格式Token应该验证失败
     */
    @Property(tries = 100)
    void invalidTokenFormatShouldFail(
            @ForAll @StringLength(min = 1, max = 50) @AlphaChars String randomString) {
        // Given: 随机字符串作为Token
        // When: 尝试验证
        boolean isValid;
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(randomString);
            isValid = true;
        } catch (Exception e) {
            isValid = false;
        }
        
        // Then: 验证应该失败
        assertThat(isValid).isFalse();
    }
}

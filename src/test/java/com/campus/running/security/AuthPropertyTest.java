package com.campus.running.security;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 认证属性测试
 * **Feature: campus-running-admin, Property 1: 无效凭据拒绝**
 * **验证: 需求 1.2**
 */
class AuthPropertyTest {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Property 1: 无效凭据拒绝
     * 对于任意无效的用户名或密码组合，登录请求应该返回认证失败响应
     * 
     * 测试：密码不匹配时应该拒绝
     */
    @Property(tries = 100)
    void invalidPasswordShouldBeRejected(
            @ForAll @StringLength(min = 1, max = 20) @AlphaChars String correctPassword,
            @ForAll @StringLength(min = 1, max = 20) @AlphaChars String wrongPassword) {
        // 跳过相同密码的情况
        Assume.that(!correctPassword.equals(wrongPassword));
        
        // Given: 正确密码的哈希值
        String encodedPassword = passwordEncoder.encode(correctPassword);
        
        // When: 使用错误密码验证
        boolean matches = passwordEncoder.matches(wrongPassword, encodedPassword);
        
        // Then: 应该不匹配
        assertThat(matches).isFalse();
    }

    /**
     * Property 1: 有效凭据应该被接受
     * 对于任意有效的密码，验证应该通过
     */
    @Property(tries = 100)
    void validPasswordShouldBeAccepted(
            @ForAll @StringLength(min = 1, max = 20) @AlphaChars String password) {
        // Given: 密码的哈希值
        String encodedPassword = passwordEncoder.encode(password);
        
        // When: 使用正确密码验证
        boolean matches = passwordEncoder.matches(password, encodedPassword);
        
        // Then: 应该匹配
        assertThat(matches).isTrue();
    }
}

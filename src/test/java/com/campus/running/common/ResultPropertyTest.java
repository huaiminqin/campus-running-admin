package com.campus.running.common;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * API响应格式一致性属性测试
 * **Feature: campus-running-admin, Property 15: API响应格式一致性**
 * **验证: 需求 6.2**
 * 
 * 对于任意API操作，响应应该包含明确的成功或失败状态码和消息
 */
class ResultPropertyTest {

    /**
     * Property 15: 成功响应格式一致性
     * 对于任意成功响应，应该包含状态码200和成功消息
     */
    @Property(tries = 100)
    void successResponseShouldHaveConsistentFormat(
            @ForAll @StringLength(min = 0, max = 100) String data) {
        // Given: 任意数据
        // When: 创建成功响应
        Result<String> result = Result.success(data);
        
        // Then: 响应应该包含明确的成功状态码和消息
        assertThat(result.getCode()).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getMessage()).isNotNull();
        assertThat(result.getMessage()).isNotEmpty();
        assertThat(result.isSuccess()).isTrue();
    }

    /**
     * Property 15: 失败响应格式一致性
     * 对于任意失败响应，应该包含非200状态码和错误消息
     */
    @Property(tries = 100)
    void errorResponseShouldHaveConsistentFormat(
            @ForAll @IntRange(min = 400, max = 599) int errorCode,
            @ForAll @StringLength(min = 1, max = 100) String errorMessage) {
        // Given: 任意错误码和错误消息
        // When: 创建失败响应
        Result<Object> result = Result.error(errorCode, errorMessage);
        
        // Then: 响应应该包含明确的失败状态码和消息
        assertThat(result.getCode()).isNotNull();
        assertThat(result.getCode()).isEqualTo(errorCode);
        assertThat(result.getMessage()).isNotNull();
        assertThat(result.getMessage()).isEqualTo(errorMessage);
        assertThat(result.isSuccess()).isFalse();
    }


    /**
     * Property 15: 响应数据完整性
     * 对于任意响应，code和message字段必须存在
     */
    @Property(tries = 100)
    void responseShouldAlwaysHaveCodeAndMessage(
            @ForAll @IntRange(min = 200, max = 599) int code,
            @ForAll @StringLength(min = 1, max = 100) String message) {
        // Given: 任意状态码和消息
        // When: 创建响应
        Result<Object> result = new Result<>(code, message, null);
        
        // Then: code和message字段必须存在
        assertThat(result.getCode()).isNotNull();
        assertThat(result.getMessage()).isNotNull();
    }

    /**
     * Property 15: 成功判断一致性
     * 对于任意响应，isSuccess()应该与code==200一致
     */
    @Property(tries = 100)
    void isSuccessShouldBeConsistentWithCode(
            @ForAll @IntRange(min = 200, max = 599) int code,
            @ForAll @StringLength(min = 1, max = 50) String message) {
        // Given: 任意状态码
        // When: 创建响应
        Result<Object> result = new Result<>(code, message, null);
        
        // Then: isSuccess()应该与code==200一致
        assertThat(result.isSuccess()).isEqualTo(code == 200);
    }
}

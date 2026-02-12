package com.campus.running.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 用户更新请求DTO
 */
@Data
public class UserUpdateRequest {
    
    private String nickname;
    private BigDecimal weight;
    private Integer collegeId;
    private Integer majorId;
    private String grade;
    private String className;
}

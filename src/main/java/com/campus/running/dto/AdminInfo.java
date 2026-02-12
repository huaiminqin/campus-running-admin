package com.campus.running.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理员信息DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminInfo {
    
    private Integer id;
    private String username;
    private String nickname;
}

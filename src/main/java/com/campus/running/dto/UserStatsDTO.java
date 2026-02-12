package com.campus.running.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 用户统计DTO
 * 需求: 2.3 - 用户跑步统计数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserStatsDTO {
    
    private Integer totalRecords;
    private BigDecimal totalDistance;
    private Integer totalDuration;
    private Integer totalSteps;
    private Integer totalCalories;
}

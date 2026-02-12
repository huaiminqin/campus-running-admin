package com.campus.running.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 仪表盘概览DTO
 * 需求: 5.1 - 核心指标
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardOverviewDTO {
    
    private Long userCount;
    private Long recordCount;
    private Long surveyCount;
    private BigDecimal totalDistance;
}

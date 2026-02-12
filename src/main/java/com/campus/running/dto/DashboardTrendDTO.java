package com.campus.running.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘趋势DTO
 * 需求: 5.2, 5.3 - 趋势数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardTrendDTO {
    
    private List<String> dates;
    private List<Long> recordCounts;
    private Map<String, Long> userActivityDistribution;
}

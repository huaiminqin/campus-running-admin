package com.campus.running.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 问卷统计DTO
 * 需求: 4.5 - 问卷统计
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SurveyStatsDTO {
    
    private Long totalCount;
    private Map<String, Long> frequencyDistribution;
    private Map<String, Long> purposeDistribution;
    private Map<Integer, Long> satisfactionDistribution;
}

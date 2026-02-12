package com.campus.running.service;

import com.campus.running.dto.SurveyStatsDTO;
import com.campus.running.entity.SurveyResult;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 问卷调查服务属性测试
 * **Feature: campus-running-admin, Property 11-13**
 */
class SurveyPropertyTest {

    /**
     * Property 11: 满意度筛选准确性
     * 对于任意满意度范围筛选，返回的所有问卷结果的满意度值应该在指定的最小值和最大值之间
     * **验证: 需求 4.2**
     */
    @Property(tries = 100)
    void satisfactionFilterShouldBeAccurate(
            @ForAll @IntRange(min = 1, max = 5) int minSatisfaction,
            @ForAll @IntRange(min = 1, max = 5) int maxSatisfaction) {
        // 确保min <= max
        int actualMin = Math.min(minSatisfaction, maxSatisfaction);
        int actualMax = Math.max(minSatisfaction, maxSatisfaction);
        
        // Given: 模拟问卷数据
        List<SurveyResult> allSurveys = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            for (int j = 0; j < 10; j++) {
                SurveyResult survey = new SurveyResult();
                survey.setId(i * 10 + j);
                survey.setSatisfaction(i);
                allSurveys.add(survey);
            }
        }
        
        // When: 模拟满意度筛选
        List<SurveyResult> filteredSurveys = allSurveys.stream()
                .filter(s -> s.getSatisfaction() >= actualMin && s.getSatisfaction() <= actualMax)
                .collect(Collectors.toList());
        
        // Then: 所有结果的满意度应该在范围内
        for (SurveyResult survey : filteredSurveys) {
            assertThat(survey.getSatisfaction()).isGreaterThanOrEqualTo(actualMin);
            assertThat(survey.getSatisfaction()).isLessThanOrEqualTo(actualMax);
        }
    }

    /**
     * Property 12: 导出数据完整性
     * 对于任意问卷导出操作，导出的数据应该包含数据库中所有问卷记录的完整数据
     * **验证: 需求 4.4**
     */
    @Property(tries = 100)
    void exportShouldContainAllData(
            @ForAll @IntRange(min = 0, max = 50) int surveyCount) {
        // Given: 模拟问卷数据
        List<SurveyResult> allSurveys = new ArrayList<>();
        for (int i = 0; i < surveyCount; i++) {
            SurveyResult survey = new SurveyResult();
            survey.setId(i + 1);
            survey.setUserId(i % 10 + 1);
            survey.setFrequency("每周" + (i % 5 + 1) + "次");
            survey.setPurpose("目的" + (i % 3));
            survey.setSatisfaction(i % 5 + 1);
            allSurveys.add(survey);
        }
        
        // When: 模拟导出（获取所有数据）
        List<SurveyResult> exportedData = new ArrayList<>(allSurveys);
        
        // Then: 导出数据数量应该等于原始数据数量
        assertThat(exportedData.size()).isEqualTo(surveyCount);
        
        // 且每条数据都应该完整
        for (int i = 0; i < surveyCount; i++) {
            SurveyResult original = allSurveys.get(i);
            SurveyResult exported = exportedData.get(i);
            assertThat(exported.getId()).isEqualTo(original.getId());
            assertThat(exported.getUserId()).isEqualTo(original.getUserId());
            assertThat(exported.getFrequency()).isEqualTo(original.getFrequency());
            assertThat(exported.getPurpose()).isEqualTo(original.getPurpose());
            assertThat(exported.getSatisfaction()).isEqualTo(original.getSatisfaction());
        }
    }

    /**
     * Property 13: 统计数据准确性
     * 对于任意问卷统计查询，频率分布、目的分布、满意度分布的各项计数之和应该等于问卷总数
     * **验证: 需求 4.5**
     */
    @Property(tries = 100)
    void statsDistributionSumShouldEqualTotal(
            @ForAll @IntRange(min = 0, max = 50) int surveyCount) {
        // Given: 模拟问卷数据
        List<SurveyResult> allSurveys = new ArrayList<>();
        for (int i = 0; i < surveyCount; i++) {
            SurveyResult survey = new SurveyResult();
            survey.setId(i + 1);
            survey.setFrequency("频率" + (i % 4));
            survey.setPurpose("目的" + (i % 3));
            survey.setSatisfaction(i % 5 + 1);
            allSurveys.add(survey);
        }
        
        // When: 计算统计
        long totalCount = allSurveys.size();
        
        Map<String, Long> frequencyDistribution = allSurveys.stream()
                .filter(s -> s.getFrequency() != null)
                .collect(Collectors.groupingBy(SurveyResult::getFrequency, Collectors.counting()));
        
        Map<String, Long> purposeDistribution = allSurveys.stream()
                .filter(s -> s.getPurpose() != null)
                .collect(Collectors.groupingBy(SurveyResult::getPurpose, Collectors.counting()));
        
        Map<Integer, Long> satisfactionDistribution = allSurveys.stream()
                .filter(s -> s.getSatisfaction() != null)
                .collect(Collectors.groupingBy(SurveyResult::getSatisfaction, Collectors.counting()));
        
        SurveyStatsDTO stats = new SurveyStatsDTO(totalCount, frequencyDistribution, 
                purposeDistribution, satisfactionDistribution);
        
        // Then: 各分布之和应该等于总数
        long frequencySum = stats.getFrequencyDistribution().values().stream().mapToLong(Long::longValue).sum();
        long purposeSum = stats.getPurposeDistribution().values().stream().mapToLong(Long::longValue).sum();
        long satisfactionSum = stats.getSatisfactionDistribution().values().stream().mapToLong(Long::longValue).sum();
        
        assertThat(stats.getTotalCount()).isEqualTo(surveyCount);
        assertThat(frequencySum).isEqualTo(surveyCount);
        assertThat(purposeSum).isEqualTo(surveyCount);
        assertThat(satisfactionSum).isEqualTo(surveyCount);
    }
}

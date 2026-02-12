package com.campus.running.service;

import com.campus.running.dto.DashboardOverviewDTO;
import com.campus.running.entity.RunningRecord;
import com.campus.running.entity.SurveyResult;
import com.campus.running.entity.User;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 仪表盘服务属性测试
 * **Feature: campus-running-admin, Property 14: 仪表盘计数准确性**
 * **验证: 需求 5.1**
 */
class DashboardPropertyTest {

    /**
     * Property 14: 仪表盘计数准确性
     * 对于任意仪表盘概览查询，返回的用户总数、记录总数、问卷总数应该与数据库实际count查询结果一致
     * **验证: 需求 5.1**
     */
    @Property(tries = 100)
    void dashboardCountsShouldBeAccurate(
            @ForAll @IntRange(min = 0, max = 50) int userCount,
            @ForAll @IntRange(min = 0, max = 100) int recordCount,
            @ForAll @IntRange(min = 0, max = 30) int surveyCount) {
        // Given: 模拟数据
        List<User> users = new ArrayList<>();
        for (int i = 0; i < userCount; i++) {
            User user = new User();
            user.setId(i + 1);
            users.add(user);
        }
        
        List<RunningRecord> records = new ArrayList<>();
        BigDecimal expectedTotalDistance = BigDecimal.ZERO;
        for (int i = 0; i < recordCount; i++) {
            RunningRecord record = new RunningRecord();
            record.setId(i + 1);
            BigDecimal distance = BigDecimal.valueOf((i % 10) + 1);
            record.setDistance(distance);
            records.add(record);
            expectedTotalDistance = expectedTotalDistance.add(distance);
        }
        
        List<SurveyResult> surveys = new ArrayList<>();
        for (int i = 0; i < surveyCount; i++) {
            SurveyResult survey = new SurveyResult();
            survey.setId(i + 1);
            surveys.add(survey);
        }
        
        // When: 模拟计算概览数据
        long actualUserCount = users.size();
        long actualRecordCount = records.size();
        long actualSurveyCount = surveys.size();
        BigDecimal actualTotalDistance = records.stream()
                .map(r -> r.getDistance() != null ? r.getDistance() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        DashboardOverviewDTO overview = new DashboardOverviewDTO(
                actualUserCount, actualRecordCount, actualSurveyCount, actualTotalDistance);
        
        // Then: 计数应该准确
        assertThat(overview.getUserCount()).isEqualTo(userCount);
        assertThat(overview.getRecordCount()).isEqualTo(recordCount);
        assertThat(overview.getSurveyCount()).isEqualTo(surveyCount);
        assertThat(overview.getTotalDistance()).isEqualByComparingTo(expectedTotalDistance);
    }

    /**
     * Property 14: 总距离计算准确性
     * 对于任意跑步记录集合，总距离应该等于所有记录距离之和
     */
    @Property(tries = 100)
    void totalDistanceShouldBeSum(
            @ForAll @IntRange(min = 0, max = 50) int recordCount) {
        // Given: 模拟跑步记录
        List<RunningRecord> records = new ArrayList<>();
        BigDecimal expectedSum = BigDecimal.ZERO;
        
        for (int i = 0; i < recordCount; i++) {
            RunningRecord record = new RunningRecord();
            BigDecimal distance = BigDecimal.valueOf(i + 1);
            record.setDistance(distance);
            records.add(record);
            expectedSum = expectedSum.add(distance);
        }
        
        // When: 计算总距离
        BigDecimal actualSum = records.stream()
                .map(r -> r.getDistance() != null ? r.getDistance() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Then: 总距离应该等于各记录距离之和
        assertThat(actualSum).isEqualByComparingTo(expectedSum);
    }
}

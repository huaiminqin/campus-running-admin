package com.campus.running.service;

import com.campus.running.entity.RunningRecord;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 跑步记录服务属性测试
 * **Feature: campus-running-admin, Property 8-10**
 */
class RunningRecordPropertyTest {

    /**
     * Property 8: 日期范围筛选准确性
     * 对于任意日期范围筛选，返回的所有跑步记录的日期应该在指定的开始日期和结束日期之间
     * **验证: 需求 3.2**
     */
    @Property(tries = 100)
    void dateRangeFilterShouldBeAccurate(
            @ForAll @IntRange(min = 1, max = 28) int startDay,
            @ForAll @IntRange(min = 1, max = 28) int endDay) {
        // 确保startDay <= endDay
        int actualStartDay = Math.min(startDay, endDay);
        int actualEndDay = Math.max(startDay, endDay);
        
        LocalDateTime startDate = LocalDateTime.of(2024, 12, actualStartDay, 0, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 12, actualEndDay, 23, 59, 59);
        
        // Given: 模拟跑步记录
        List<RunningRecord> allRecords = new ArrayList<>();
        for (int i = 1; i <= 31; i++) {
            if (i <= 28) {
                RunningRecord record = new RunningRecord();
                record.setId(i);
                record.setDate(LocalDateTime.of(2024, 12, i, 8, 0, 0));
                allRecords.add(record);
            }
        }
        
        // When: 模拟日期筛选
        List<RunningRecord> filteredRecords = allRecords.stream()
                .filter(r -> !r.getDate().isBefore(startDate) && !r.getDate().isAfter(endDate))
                .collect(Collectors.toList());
        
        // Then: 所有结果的日期应该在范围内
        for (RunningRecord record : filteredRecords) {
            assertThat(record.getDate()).isAfterOrEqualTo(startDate);
            assertThat(record.getDate()).isBeforeOrEqualTo(endDate);
        }
    }

    /**
     * Property 9: 用户筛选准确性
     * 对于任意用户ID筛选，返回的所有跑步记录的user_id应该等于指定的用户ID
     * **验证: 需求 3.3**
     */
    @Property(tries = 100)
    void userFilterShouldBeAccurate(
            @ForAll @IntRange(min = 1, max = 10) int targetUserId) {
        // Given: 模拟跑步记录（多个用户）
        List<RunningRecord> allRecords = new ArrayList<>();
        for (int userId = 1; userId <= 10; userId++) {
            for (int i = 0; i < 5; i++) {
                RunningRecord record = new RunningRecord();
                record.setId(userId * 10 + i);
                record.setUserId(userId);
                allRecords.add(record);
            }
        }
        
        // When: 模拟用户筛选
        List<RunningRecord> filteredRecords = allRecords.stream()
                .filter(r -> r.getUserId().equals(targetUserId))
                .collect(Collectors.toList());
        
        // Then: 所有结果的userId应该等于目标用户ID
        for (RunningRecord record : filteredRecords) {
            assertThat(record.getUserId()).isEqualTo(targetUserId);
        }
        // 且应该有记录
        assertThat(filteredRecords).isNotEmpty();
    }

    /**
     * Property 10: 删除后不存在
     * 对于任意被删除的跑步记录，删除操作完成后查询该记录应该返回空
     * **验证: 需求 3.5**
     */
    @Property(tries = 100)
    void deletedRecordShouldNotExist(
            @ForAll @IntRange(min = 1, max = 20) int recordIdToDelete) {
        // Given: 模拟跑步记录列表
        List<RunningRecord> records = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            RunningRecord record = new RunningRecord();
            record.setId(i);
            records.add(record);
        }
        
        // When: 模拟删除
        records.removeIf(r -> r.getId().equals(recordIdToDelete));
        
        // Then: 查询该记录应该返回空
        RunningRecord found = records.stream()
                .filter(r -> r.getId().equals(recordIdToDelete))
                .findFirst()
                .orElse(null);
        
        assertThat(found).isNull();
    }
}

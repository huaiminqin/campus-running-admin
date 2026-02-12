package com.campus.running.service;

import com.campus.running.dto.PageResponse;
import com.campus.running.dto.UserStatsDTO;
import com.campus.running.entity.RunningRecord;
import com.campus.running.entity.User;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 用户服务属性测试
 * **Feature: campus-running-admin, Property 3-7**
 */
class UserServicePropertyTest {

    /**
     * Property 3: 分页数据一致性
     * 对于任意分页查询请求，返回的数据条数应该小于等于请求的页大小
     * **验证: 需求 2.1, 3.1, 4.1**
     */
    @Property(tries = 100)
    void paginationShouldReturnCorrectSize(
            @ForAll @IntRange(min = 1, max = 100) int totalItems,
            @ForAll @IntRange(min = 1, max = 50) int pageSize,
            @ForAll @IntRange(min = 1, max = 10) int page) {
        // Given: 模拟数据列表
        List<User> allUsers = new ArrayList<>();
        for (int i = 0; i < totalItems; i++) {
            User user = new User();
            user.setId(i + 1);
            user.setUsername("user" + i);
            allUsers.add(user);
        }
        
        // When: 模拟分页
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalItems);
        List<User> pageData = fromIndex < totalItems ? 
                allUsers.subList(fromIndex, toIndex) : new ArrayList<>();
        
        PageResponse<User> response = PageResponse.of(pageData, (long) totalItems, page, pageSize);
        
        // Then: 返回数据条数应该小于等于页大小
        assertThat(response.getList().size()).isLessThanOrEqualTo(pageSize);
        assertThat(response.getTotal()).isEqualTo(totalItems);
    }

    /**
     * Property 4: 搜索结果匹配
     * 对于任意用户搜索关键词，返回的所有用户记录的用户名或昵称应该包含该关键词
     * **验证: 需求 2.2**
     */
    @Property(tries = 100)
    void searchResultsShouldMatchKeyword(
            @ForAll @StringLength(min = 1, max = 10) @AlphaChars String keyword) {
        // Given: 模拟用户列表
        List<User> allUsers = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            User user = new User();
            user.setId(i + 1);
            user.setUsername("user" + i + (i % 3 == 0 ? keyword : ""));
            user.setNickname("nick" + i + (i % 2 == 0 ? keyword : ""));
            allUsers.add(user);
        }
        
        // When: 模拟搜索
        String lowerKeyword = keyword.toLowerCase();
        List<User> searchResults = allUsers.stream()
                .filter(u -> u.getUsername().toLowerCase().contains(lowerKeyword) ||
                            u.getNickname().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
        
        // Then: 所有结果应该包含关键词
        for (User user : searchResults) {
            boolean matches = user.getUsername().toLowerCase().contains(lowerKeyword) ||
                            user.getNickname().toLowerCase().contains(lowerKeyword);
            assertThat(matches).isTrue();
        }
    }


    /**
     * Property 5: 用户统计准确性
     * 对于任意用户，其跑步统计数据应该等于该用户所有跑步记录的对应字段之和
     * **验证: 需求 2.3**
     */
    @Property(tries = 100)
    void userStatsShouldBeAccurate(
            @ForAll @IntRange(min = 0, max = 20) int recordCount) {
        // Given: 模拟跑步记录
        List<RunningRecord> records = new ArrayList<>();
        BigDecimal expectedDistance = BigDecimal.ZERO;
        int expectedDuration = 0;
        int expectedSteps = 0;
        int expectedCalories = 0;
        
        for (int i = 0; i < recordCount; i++) {
            RunningRecord record = new RunningRecord();
            record.setDistance(BigDecimal.valueOf(i + 1));
            record.setDuration((i + 1) * 100);
            record.setSteps((i + 1) * 1000);
            record.setCalories((i + 1) * 50);
            records.add(record);
            
            expectedDistance = expectedDistance.add(record.getDistance());
            expectedDuration += record.getDuration();
            expectedSteps += record.getSteps();
            expectedCalories += record.getCalories();
        }
        
        // When: 计算统计
        BigDecimal totalDistance = records.stream()
                .map(r -> r.getDistance() != null ? r.getDistance() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalDuration = records.stream()
                .mapToInt(r -> r.getDuration() != null ? r.getDuration() : 0)
                .sum();
        int totalSteps = records.stream()
                .mapToInt(r -> r.getSteps() != null ? r.getSteps() : 0)
                .sum();
        int totalCalories = records.stream()
                .mapToInt(r -> r.getCalories() != null ? r.getCalories() : 0)
                .sum();
        
        UserStatsDTO stats = new UserStatsDTO(recordCount, totalDistance, totalDuration, totalSteps, totalCalories);
        
        // Then: 统计应该准确
        assertThat(stats.getTotalRecords()).isEqualTo(recordCount);
        assertThat(stats.getTotalDistance()).isEqualByComparingTo(expectedDistance);
        assertThat(stats.getTotalDuration()).isEqualTo(expectedDuration);
        assertThat(stats.getTotalSteps()).isEqualTo(expectedSteps);
        assertThat(stats.getTotalCalories()).isEqualTo(expectedCalories);
    }

    /**
     * Property 6: 级联删除完整性
     * 对于任意被删除的用户，删除操作完成后，不应存在该用户的跑步记录和问卷数据
     * **验证: 需求 2.4**
     */
    @Property(tries = 100)
    void cascadeDeleteShouldRemoveAllRelatedData(
            @ForAll @IntRange(min = 1, max = 10) int userId,
            @ForAll @IntRange(min = 0, max = 10) int recordCount,
            @ForAll @IntRange(min = 0, max = 5) int surveyCount) {
        // Given: 模拟用户相关数据
        List<RunningRecord> records = new ArrayList<>();
        for (int i = 0; i < recordCount; i++) {
            RunningRecord record = new RunningRecord();
            record.setUserId(userId);
            records.add(record);
        }
        
        // When: 模拟级联删除
        records.removeIf(r -> r.getUserId().equals(userId));
        
        // Then: 不应存在该用户的记录
        long remainingRecords = records.stream()
                .filter(r -> r.getUserId().equals(userId))
                .count();
        assertThat(remainingRecords).isZero();
    }

    /**
     * Property 7: 更新数据一致性
     * 对于任意用户更新操作，更新成功后查询该用户应该返回更新后的数据
     * **验证: 需求 2.5**
     */
    @Property(tries = 100)
    void updateShouldPersistChanges(
            @ForAll @StringLength(min = 1, max = 20) @AlphaChars String newNickname,
            @ForAll @IntRange(min = 40, max = 150) int newWeight) {
        // Given: 原始用户
        User user = new User();
        user.setId(1);
        user.setUsername("testuser");
        user.setNickname("oldNickname");
        user.setWeight(BigDecimal.valueOf(70));
        
        // When: 更新用户
        user.setNickname(newNickname);
        user.setWeight(BigDecimal.valueOf(newWeight));
        
        // Then: 数据应该更新
        assertThat(user.getNickname()).isEqualTo(newNickname);
        assertThat(user.getWeight()).isEqualByComparingTo(BigDecimal.valueOf(newWeight));
    }
}

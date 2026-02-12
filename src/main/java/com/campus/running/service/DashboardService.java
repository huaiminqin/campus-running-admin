package com.campus.running.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.running.dto.DashboardOverviewDTO;
import com.campus.running.dto.DashboardRecentDTO;
import com.campus.running.dto.DashboardTrendDTO;
import com.campus.running.entity.RunningRecord;
import com.campus.running.entity.SurveyResult;
import com.campus.running.entity.User;
import com.campus.running.mapper.RunningRecordMapper;
import com.campus.running.mapper.SurveyResultMapper;
import com.campus.running.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 仪表盘服务
 * 需求: 5.1-5.4 - 仪表盘统计
 */
@Service
@RequiredArgsConstructor
public class DashboardService {
    
    private final UserMapper userMapper;
    private final RunningRecordMapper runningRecordMapper;
    private final SurveyResultMapper surveyResultMapper;
    
    /**
     * 获取概览数据
     * 需求 5.1: 显示用户总数、跑步记录总数、问卷提交总数、总跑步里程
     */
    public DashboardOverviewDTO getOverview() {
        Long userCount = userMapper.selectCount(null);
        Long recordCount = runningRecordMapper.selectCount(null);
        Long surveyCount = surveyResultMapper.selectCount(null);
        
        List<RunningRecord> allRecords = runningRecordMapper.selectList(null);
        BigDecimal totalDistance = allRecords.stream()
                .map(r -> r.getDistance() != null ? r.getDistance() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return new DashboardOverviewDTO(userCount, recordCount, surveyCount, totalDistance);
    }

    
    /**
     * 获取趋势数据
     * 需求 5.2: 近7天的跑步记录趋势
     * 需求 5.3: 用户活跃度分布
     */
    public DashboardTrendDTO getTrend() {
        LocalDate today = LocalDate.now();
        LocalDateTime startDate = today.minusDays(6).atStartOfDay();
        
        // 获取近7天的跑步记录
        List<RunningRecord> recentRecords = runningRecordMapper.selectList(
                new LambdaQueryWrapper<RunningRecord>()
                        .ge(RunningRecord::getDate, startDate)
                        .orderByAsc(RunningRecord::getDate));
        
        // 按日期分组统计
        Map<String, Long> dailyCounts = recentRecords.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getDate().toLocalDate().format(DateTimeFormatter.ofPattern("MM-dd")),
                        Collectors.counting()));
        
        // 生成近7天的日期列表
        List<String> dates = new ArrayList<>();
        List<Long> recordCounts = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            String dateStr = today.minusDays(i).format(DateTimeFormatter.ofPattern("MM-dd"));
            dates.add(dateStr);
            recordCounts.add(dailyCounts.getOrDefault(dateStr, 0L));
        }
        
        // 用户活跃度分布（按跑步次数分组）
        List<RunningRecord> allRecords = runningRecordMapper.selectList(null);
        Map<Integer, Long> userRecordCounts = allRecords.stream()
                .collect(Collectors.groupingBy(RunningRecord::getUserId, Collectors.counting()));
        
        Map<String, Long> activityDistribution = new LinkedHashMap<>();
        activityDistribution.put("0次", 0L);
        activityDistribution.put("1-5次", 0L);
        activityDistribution.put("6-10次", 0L);
        activityDistribution.put("10次以上", 0L);
        
        Long totalUsers = userMapper.selectCount(null);
        long activeUsers = userRecordCounts.size();
        activityDistribution.put("0次", totalUsers - activeUsers);
        
        for (Long count : userRecordCounts.values()) {
            if (count >= 1 && count <= 5) {
                activityDistribution.merge("1-5次", 1L, Long::sum);
            } else if (count >= 6 && count <= 10) {
                activityDistribution.merge("6-10次", 1L, Long::sum);
            } else if (count > 10) {
                activityDistribution.merge("10次以上", 1L, Long::sum);
            }
        }
        
        return new DashboardTrendDTO(dates, recordCounts, activityDistribution);
    }
    
    /**
     * 获取最近数据
     * 需求 5.4: 最近注册的用户列表和最近的跑步记录
     */
    public DashboardRecentDTO getRecent() {
        // 最近5个注册用户
        List<User> recentUsers = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .orderByDesc(User::getCreatedAt)
                        .last("LIMIT 5"));
        
        // 最近5条跑步记录
        List<RunningRecord> recentRecords = runningRecordMapper.selectList(
                new LambdaQueryWrapper<RunningRecord>()
                        .orderByDesc(RunningRecord::getDate)
                        .last("LIMIT 5"));
        
        return new DashboardRecentDTO(recentUsers, recentRecords);
    }
}

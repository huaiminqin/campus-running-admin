package com.campus.running.controller;

import com.campus.running.common.Result;
import com.campus.running.dto.CreateRecordRequest;
import com.campus.running.dto.PageResponse;
import com.campus.running.entity.RunningRecord;
import com.campus.running.service.RunningRecordService;
import com.campus.running.service.StudentAchievementService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 跑步记录管理控制器
 * 需求: 3.1-3.5 - 跑步记录管理
 */
@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class RunningRecordController {
    
    private final RunningRecordService runningRecordService;
    private final StudentAchievementService studentAchievementService;
    
    /**
     * 分页查询跑步记录
     * GET /api/records
     * 需求 3.1, 3.2, 3.3: 分页展示，支持日期和用户筛选
     */
    @GetMapping
    public Result<PageResponse<RunningRecord>> getRecordList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        PageResponse<RunningRecord> response = runningRecordService.getRecordList(
                page, size, userId, startDate, endDate);
        return Result.success(response);
    }
    
    /**
     * 获取跑步记录详情
     * GET /api/records/{id}
     * 需求 3.4: 显示记录完整信息
     */
    @GetMapping("/{id}")
    public Result<RunningRecord> getRecordById(@PathVariable Integer id) {
        RunningRecord record = runningRecordService.getRecordById(id);
        return Result.success(record);
    }
    
    /**
     * 删除跑步记录
     * DELETE /api/records/{id}
     * 需求 3.5: 删除记录
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteRecord(@PathVariable Integer id) {
        runningRecordService.deleteRecord(id);
        return Result.success("删除成功", null);
    }
    
    /**
     * 创建跑步记录
     * POST /api/records
     * 用于APP上传跑步数据
     */
    @PostMapping
    public Result<RunningRecord> createRecord(@RequestBody CreateRecordRequest request) {
        // 调试日志：打印接收到的请求数据
        System.out.println("=== 接收到跑步记录上传请求 ===");
        System.out.println("duration: " + request.getDuration());
        System.out.println("distance: " + request.getDistance());
        System.out.println("steps: " + request.getSteps());
        System.out.println("date: " + request.getDate());
        
        // 从Token获取当前用户ID，优先使用Token中的userId
        Integer tokenUserId = getCurrentUserId();
        
        RunningRecord record = new RunningRecord();
        // 使用Token中的userId覆盖请求中的userId（安全验证）
        if (tokenUserId != null) {
            record.setUserId(tokenUserId);
        } else {
            record.setUserId(request.getUserId());
        }
        record.setSemesterId(request.getSemesterId());
        record.setTaskId(request.getTaskId());
        record.setRouteId(request.getRouteId());
        // 将Double转换为BigDecimal
        if (request.getDistance() != null) {
            record.setDistance(BigDecimal.valueOf(request.getDistance()));
        }
        record.setDuration(request.getDuration());
        record.setSteps(request.getSteps());
        record.setCalories(request.getCalories());
        if (request.getPace() != null) {
            record.setPace(BigDecimal.valueOf(request.getPace()));
        }
        if (request.getAvgSpeed() != null) {
            record.setAvgSpeed(BigDecimal.valueOf(request.getAvgSpeed()));
        }
        record.setStartLocation(request.getStartLocation());
        record.setEndLocation(request.getEndLocation());
        record.setTrack(request.getTrack());
        
        // 解析日期字符串，确保始终设置日期
        if (request.getDate() != null && !request.getDate().isEmpty()) {
            try {
                // 尝试多种格式
                LocalDateTime dateTime;
                String dateStr = request.getDate();
                if (dateStr.contains("T")) {
                    dateTime = LocalDateTime.parse(dateStr);
                } else if (dateStr.length() == 16) {
                    // yyyy-MM-dd HH:mm
                    dateTime = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                } else {
                    // yyyy-MM-dd HH:mm:ss
                    dateTime = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                }
                record.setDate(dateTime);
            } catch (DateTimeParseException e) {
                // 解析失败，使用当前时间
                record.setDate(LocalDateTime.now());
            }
        } else {
            // 日期为空时，使用当前时间
            record.setDate(LocalDateTime.now());
        }
        
        RunningRecord created = runningRecordService.createRecord(record);
        
        // 自动更新学生成就（如果记录满足任务要求）
        try {
            studentAchievementService.updateAchievementForRecord(created);
        } catch (Exception e) {
            // 成就更新失败不影响记录创建
            // 记录日志但不抛出异常
        }
        
        return Result.success("上传成功", created);
    }
    
    /**
     * 从SecurityContext获取当前用户ID
     */
    private Integer getCurrentUserId() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getName() != null) {
                String name = auth.getName();
                // 格式: user:id
                if (name.startsWith("user:")) {
                    return Integer.parseInt(name.substring(5));
                }
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }
}

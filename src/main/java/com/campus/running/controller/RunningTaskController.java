package com.campus.running.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.running.common.Result;
import com.campus.running.entity.RunningTask;
import com.campus.running.entity.Semester;
import com.campus.running.entity.StudentAchievement;
import com.campus.running.mapper.RunningTaskMapper;
import com.campus.running.mapper.SemesterMapper;
import com.campus.running.mapper.StudentAchievementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class RunningTaskController {
    
    private final RunningTaskMapper taskMapper;
    private final StudentAchievementMapper achievementMapper;
    private final SemesterMapper semesterMapper;
    
    @GetMapping
    public Result<?> list(@RequestParam(required = false) Integer semesterId) {
        if (semesterId != null) {
            return Result.success(taskMapper.selectBySemesterId(semesterId));
        }
        return Result.success(taskMapper.selectAllWithSemester());
    }
    
    /**
     * 获取当前用户的任务列表（包含完成状态和任务状态）
     * APP端使用此接口
     * 
     * 任务状态规则：
     * - "completed" (已完成): 本学期任务且 isPassed = 1
     * - "ongoing" (进行中): 本学期任务（无论是否开始跑步）
     * - "pending" (未开始): 未来学期的任务
     * - "ended" (已结束): 过去学期的任务
     */
    @GetMapping("/my")
    public Result<?> myTasks() {
        // 获取当前用户ID
        Integer userId = getCurrentUserId();
        
        // 获取所有任务
        List<RunningTask> tasks = taskMapper.selectAllWithSemester();
        
        // 获取所有学期信息，用于判断任务状态
        List<Semester> semesters = semesterMapper.selectList(null);
        Map<Integer, Semester> semesterMap = new HashMap<>();
        for (Semester s : semesters) {
            semesterMap.put(s.getId(), s);
        }
        
        // 获取当前学期（is_current = 1 或根据日期判断）
        Semester currentSemester = findCurrentSemester(semesters);
        Integer currentSemesterId = currentSemester != null ? currentSemester.getId() : null;
        
        // 获取用户的完成情况
        Map<Integer, StudentAchievement> achievementMap = new HashMap<>();
        if (userId != null) {
            List<StudentAchievement> achievements = achievementMapper.selectByUserId(userId);
            for (StudentAchievement a : achievements) {
                achievementMap.put(a.getTaskId(), a);
            }
        }
        
        LocalDate today = LocalDate.now();
        
        // 组装返回数据
        List<Map<String, Object>> result = new ArrayList<>();
        for (RunningTask task : tasks) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", task.getId());
            item.put("semesterId", task.getSemesterId());
            item.put("name", task.getName());
            item.put("description", task.getDescription());
            item.put("minDistance", task.getMinDistance());
            item.put("maxDistance", task.getMaxDistance());
            item.put("minPace", task.getMinPace());
            item.put("maxPace", task.getMaxPace());
            item.put("requiredTimes", task.getRequiredTimes());
            item.put("startTime", task.getStartTime());
            item.put("endTime", task.getEndTime());
            item.put("createdAt", task.getCreatedAt());
            item.put("semesterName", task.getSemesterName());
            
            // 添加完成状态
            StudentAchievement achievement = achievementMap.get(task.getId());
            int completedTimes = 0;
            double totalDistance = 0;
            int isPassed = 0;
            if (achievement != null) {
                completedTimes = achievement.getCompletedTimes() != null ? achievement.getCompletedTimes() : 0;
                totalDistance = achievement.getTotalDistance() != null ? achievement.getTotalDistance().doubleValue() : 0;
                isPassed = achievement.getIsPassed() != null ? achievement.getIsPassed() : 0;
            }
            item.put("completedTimes", completedTimes);
            item.put("totalDistance", totalDistance);
            item.put("isPassed", isPassed);
            
            // 计算任务状态
            String taskStatus = calculateTaskStatus(task, semesterMap, currentSemesterId, isPassed, today);
            item.put("taskStatus", taskStatus);
            
            // 判断是否为新任务（当前学期且创建时间在7天内）
            boolean isNew = isNewTask(task, currentSemesterId);
            item.put("isNew", isNew);
            
            result.add(item);
        }
        
        return Result.success(result);
    }
    
    /**
     * 查找当前学期
     */
    private Semester findCurrentSemester(List<Semester> semesters) {
        LocalDate today = LocalDate.now();
        // 优先查找 is_current = 1 的学期
        for (Semester s : semesters) {
            if (s.getIsCurrent() != null && s.getIsCurrent() == 1) {
                return s;
            }
        }
        // 否则根据日期判断
        for (Semester s : semesters) {
            if (s.getStartDate() != null && s.getEndDate() != null) {
                if (!today.isBefore(s.getStartDate()) && !today.isAfter(s.getEndDate())) {
                    return s;
                }
            }
        }
        return null;
    }
    
    /**
     * 计算任务状态
     * @return "completed", "ongoing", "pending", "ended"
     */
    private String calculateTaskStatus(RunningTask task, Map<Integer, Semester> semesterMap, 
                                       Integer currentSemesterId, int isPassed, LocalDate today) {
        Integer taskSemesterId = task.getSemesterId();
        Semester taskSemester = semesterMap.get(taskSemesterId);
        
        if (taskSemester == null) {
            // 没有学期信息，默认为进行中
            return "ongoing";
        }
        
        // 首先根据学期的日期范围判断
        boolean isSemesterEnded = taskSemester.getEndDate() != null && today.isAfter(taskSemester.getEndDate());
        boolean isSemesterNotStarted = taskSemester.getStartDate() != null && today.isBefore(taskSemester.getStartDate());
        boolean isSemesterCurrent = !isSemesterEnded && !isSemesterNotStarted;
        
        // 如果任务所属学期已结束
        if (isSemesterEnded) {
            return "ended"; // 已结束
        }
        
        // 如果任务所属学期还未开始
        if (isSemesterNotStarted) {
            return "pending"; // 未开始
        }
        
        // 任务所属学期正在进行中（或者是当前学期）
        if (isPassed == 1) {
            return "completed"; // 已完成
        } else {
            return "ongoing"; // 进行中
        }
    }
    
    /**
     * 判断是否为新任务（当前学期且创建时间在7天内）
     */
    private boolean isNewTask(RunningTask task, Integer currentSemesterId) {
        if (currentSemesterId == null || !currentSemesterId.equals(task.getSemesterId())) {
            return false;
        }
        if (task.getCreatedAt() == null) {
            return false;
        }
        // 创建时间在7天内
        return task.getCreatedAt().isAfter(java.time.LocalDateTime.now().minusDays(7));
    }
    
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
    
    @GetMapping("/{id}")
    public Result<?> get(@PathVariable Integer id) {
        return Result.success(taskMapper.selectById(id));
    }
    
    @PostMapping
    public Result<?> create(@RequestBody RunningTask task) {
        taskMapper.insert(task);
        return Result.success(task);
    }
    
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody RunningTask task) {
        task.setId(id);
        taskMapper.updateById(task);
        return Result.success(taskMapper.selectById(id));
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        taskMapper.deleteById(id);
        return Result.success(null);
    }
}

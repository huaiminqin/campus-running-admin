package com.campus.running.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.running.dto.PageResponse;
import com.campus.running.dto.UserStatsDTO;
import com.campus.running.dto.UserUpdateRequest;
import com.campus.running.entity.RunningRecord;
import com.campus.running.entity.SurveyResult;
import com.campus.running.entity.User;
import com.campus.running.exception.ResourceNotFoundException;
import com.campus.running.mapper.RunningRecordMapper;
import com.campus.running.mapper.SurveyResultMapper;
import com.campus.running.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户服务
 * 需求: 2.1-2.5 - 用户管理
 */
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserMapper userMapper;
    private final RunningRecordMapper runningRecordMapper;
    private final SurveyResultMapper surveyResultMapper;
    
    /**
     * 分页查询用户列表
     * 需求 2.1: 以分页表格形式展示所有用户列表
     */
    public PageResponse<User> getUserList(Integer page, Integer size, String keyword, Integer collegeId, Integer majorId, String grade) {
        Page<User> pageParam = new Page<>(page, size);
        var result = userMapper.selectPageWithDetails(pageParam, keyword, collegeId, majorId, grade);
        return PageResponse.of(result.getRecords(), result.getTotal(), page, size);
    }
    
    // 兼容旧方法
    public PageResponse<User> getUserList(Integer page, Integer size, String keyword) {
        return getUserList(page, size, keyword, null, null, null);
    }
    
    /**
     * 创建用户
     */
    @Transactional
    public User createUser(User user) {
        // 设置默认密码
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword("$2a$10$placeholder"); // 会在登录时提示修改
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        userMapper.insert(user);
        return userMapper.selectByIdWithDetails(user.getId());
    }
    
    /**
     * 获取用户详情
     * 需求 2.3: 显示该用户的完整信息
     */
    public User getUserById(Integer id) {
        User user = userMapper.selectByIdWithDetails(id);
        if (user == null) {
            throw new ResourceNotFoundException("用户", id);
        }
        return user;
    }
    
    /**
     * 获取用户跑步统计
     * 需求 2.3: 显示用户跑步统计数据
     */
    public UserStatsDTO getUserStats(Integer userId) {
        // 验证用户存在
        getUserById(userId);
        
        List<RunningRecord> records = runningRecordMapper.selectList(
                new LambdaQueryWrapper<RunningRecord>().eq(RunningRecord::getUserId, userId));
        
        int totalRecords = records.size();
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
        
        return new UserStatsDTO(totalRecords, totalDistance, totalDuration, totalSteps, totalCalories);
    }
    
    /**
     * 更新用户信息
     * 需求 2.5: 更新用户数据并显示成功提示
     */
    @Transactional
    public User updateUser(Integer id, UserUpdateRequest request) {
        User user = getUserById(id);
        
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getWeight() != null) {
            user.setWeight(request.getWeight());
        }
        if (request.getCollegeId() != null) {
            user.setCollegeId(request.getCollegeId());
        }
        if (request.getMajorId() != null) {
            user.setMajorId(request.getMajorId());
        }
        if (request.getGrade() != null) {
            user.setGrade(request.getGrade());
        }
        if (request.getClassName() != null) {
            user.setClassName(request.getClassName());
        }
        
        userMapper.updateById(user);
        return userMapper.selectByIdWithDetails(id);
    }
    
    /**
     * 删除用户
     * 需求 2.4: 删除该用户及其关联的跑步记录和问卷数据
     */
    @Transactional
    public void deleteUser(Integer id) {
        // 验证用户存在
        getUserById(id);
        
        // 级联删除跑步记录
        runningRecordMapper.delete(
                new LambdaQueryWrapper<RunningRecord>().eq(RunningRecord::getUserId, id));
        
        // 级联删除问卷数据
        surveyResultMapper.delete(
                new LambdaQueryWrapper<SurveyResult>().eq(SurveyResult::getUserId, id));
        
        // 删除用户
        userMapper.deleteById(id);
    }
}

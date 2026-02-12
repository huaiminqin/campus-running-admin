package com.campus.running.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.running.dto.PageResponse;
import com.campus.running.entity.RunningRecord;
import com.campus.running.exception.ResourceNotFoundException;
import com.campus.running.mapper.RunningRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 跑步记录服务
 * 需求: 3.1-3.5 - 跑步记录管理
 */
@Service
@RequiredArgsConstructor
public class RunningRecordService {
    
    private final RunningRecordMapper runningRecordMapper;
    
    /**
     * 分页查询跑步记录
     * 需求 3.1: 以分页表格形式展示所有跑步记录
     * 需求 3.2: 日期范围筛选
     * 需求 3.3: 用户筛选
     */
    public PageResponse<RunningRecord> getRecordList(Integer page, Integer size, 
            Integer userId, String startDate, String endDate) {
        Page<RunningRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<RunningRecord> wrapper = new LambdaQueryWrapper<>();
        
        // 需求 3.3: 按用户筛选
        if (userId != null) {
            wrapper.eq(RunningRecord::getUserId, userId);
        }
        
        // 需求 3.2: 日期范围筛选
        if (startDate != null && !startDate.isEmpty()) {
            LocalDateTime start = LocalDateTime.parse(startDate + " 00:00:00", 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            wrapper.ge(RunningRecord::getDate, start);
        }
        if (endDate != null && !endDate.isEmpty()) {
            LocalDateTime end = LocalDateTime.parse(endDate + " 23:59:59", 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            wrapper.le(RunningRecord::getDate, end);
        }
        
        wrapper.orderByDesc(RunningRecord::getDate);
        
        Page<RunningRecord> result = runningRecordMapper.selectPage(pageParam, wrapper);
        return PageResponse.of(result.getRecords(), result.getTotal(), page, size);
    }
    
    /**
     * 获取跑步记录详情
     * 需求 3.4: 显示该条跑步记录的完整信息
     */
    public RunningRecord getRecordById(Integer id) {
        RunningRecord record = runningRecordMapper.selectById(id);
        if (record == null) {
            throw new ResourceNotFoundException("跑步记录", id);
        }
        return record;
    }
    
    /**
     * 删除跑步记录
     * 需求 3.5: 删除该条记录并更新列表
     */
    @Transactional
    public void deleteRecord(Integer id) {
        // 验证记录存在
        getRecordById(id);
        runningRecordMapper.deleteById(id);
    }
    
    /**
     * 获取用户的跑步记录列表
     */
    public List<RunningRecord> getRecordsByUserId(Integer userId) {
        return runningRecordMapper.selectList(
                new LambdaQueryWrapper<RunningRecord>()
                        .eq(RunningRecord::getUserId, userId)
                        .orderByDesc(RunningRecord::getDate));
    }
    
    /**
     * 创建跑步记录
     * 用于APP上传跑步数据
     */
    @Transactional
    public RunningRecord createRecord(RunningRecord record) {
        // 设置跑步日期（如果未提供）
        if (record.getDate() == null) {
            record.setDate(LocalDateTime.now());
        }
        // 设置创建时间
        if (record.getCreatedAt() == null) {
            record.setCreatedAt(LocalDateTime.now());
        }
        // 设置默认有效状态
        if (record.getIsValid() == null) {
            record.setIsValid(1);
        }
        runningRecordMapper.insert(record);
        return record;
    }
}

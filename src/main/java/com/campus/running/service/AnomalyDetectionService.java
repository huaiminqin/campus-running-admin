package com.campus.running.service;

import com.campus.running.dto.AnomalyRecordDTO;
import com.campus.running.entity.RunningRecord;
import com.campus.running.mapper.RunningRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 异常数据检测服务
 */
@Service
@RequiredArgsConstructor
public class AnomalyDetectionService {
    
    private final RunningRecordMapper runningRecordMapper;
    
    // 异常阈值配置
    private static final BigDecimal MAX_SPEED = new BigDecimal("25"); // 最大速度 25km/h
    private static final BigDecimal MIN_PACE = new BigDecimal("2");   // 最小配速 2min/km
    private static final BigDecimal MAX_DISTANCE = new BigDecimal("50"); // 单次最大距离 50km
    private static final int MAX_DURATION = 18000; // 最大时长 5小时(秒)
    private static final int MIN_STEPS_PER_KM = 500; // 每公里最少步数
    
    /**
     * 检测所有异常数据
     */
    public List<AnomalyRecordDTO> detectAllAnomalies() {
        List<RunningRecord> allRecords = runningRecordMapper.selectList(null);
        List<AnomalyRecordDTO> anomalies = new ArrayList<>();
        
        for (RunningRecord record : allRecords) {
            List<AnomalyRecordDTO> recordAnomalies = detectAnomalies(record);
            anomalies.addAll(recordAnomalies);
        }
        
        return anomalies;
    }
    
    /**
     * 检测单条记录的异常
     */
    public List<AnomalyRecordDTO> detectAnomalies(RunningRecord record) {
        List<AnomalyRecordDTO> anomalies = new ArrayList<>();
        
        // 1. 检测速度异常（距离/时间）
        if (record.getDistance() != null && record.getDuration() != null && record.getDuration() > 0) {
            BigDecimal hours = BigDecimal.valueOf(record.getDuration()).divide(BigDecimal.valueOf(3600), 4, BigDecimal.ROUND_HALF_UP);
            if (hours.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal speed = record.getDistance().divide(hours, 2, BigDecimal.ROUND_HALF_UP);
                if (speed.compareTo(MAX_SPEED) > 0) {
                    anomalies.add(new AnomalyRecordDTO(record, "SPEED_TOO_HIGH", 
                            "速度异常: " + speed + " km/h，超过正常跑步速度"));
                }
            }
        }
        
        // 2. 检测配速异常
        if (record.getPace() != null && record.getPace().compareTo(MIN_PACE) < 0) {
            anomalies.add(new AnomalyRecordDTO(record, "PACE_TOO_FAST", 
                    "配速异常: " + record.getPace() + " min/km，快于世界纪录"));
        }
        
        // 3. 检测距离异常
        if (record.getDistance() != null && record.getDistance().compareTo(MAX_DISTANCE) > 0) {
            anomalies.add(new AnomalyRecordDTO(record, "DISTANCE_TOO_LONG", 
                    "距离异常: " + record.getDistance() + " km，单次跑步距离过长"));
        }
        
        // 4. 检测时长异常
        if (record.getDuration() != null && record.getDuration() > MAX_DURATION) {
            anomalies.add(new AnomalyRecordDTO(record, "DURATION_TOO_LONG", 
                    "时长异常: " + (record.getDuration() / 60) + " 分钟，跑步时间过长"));
        }
        
        // 5. 检测步数与距离不匹配
        if (record.getSteps() != null && record.getDistance() != null && 
                record.getDistance().compareTo(BigDecimal.ONE) >= 0) {
            int distanceInt = record.getDistance().intValue();
            if (distanceInt > 0) {
                int stepsPerKm = record.getSteps() / distanceInt;
                if (stepsPerKm < MIN_STEPS_PER_KM) {
                    anomalies.add(new AnomalyRecordDTO(record, "STEPS_MISMATCH", 
                            "步数异常: 每公里仅 " + stepsPerKm + " 步，可能存在数据造假"));
                }
            }
        }
        
        // 6. 检测零值异常
        if (record.getDistance() != null && record.getDistance().compareTo(BigDecimal.ZERO) == 0 
                && record.getDuration() != null && record.getDuration() > 60) {
            anomalies.add(new AnomalyRecordDTO(record, "ZERO_DISTANCE", 
                    "数据异常: 有时长但距离为0"));
        }
        
        return anomalies;
    }
    
    /**
     * 获取异常统计
     */
    public AnomalyStats getAnomalyStats() {
        List<AnomalyRecordDTO> anomalies = detectAllAnomalies();
        long totalRecords = runningRecordMapper.selectCount(null);
        
        long speedAnomalies = anomalies.stream().filter(a -> "SPEED_TOO_HIGH".equals(a.getAnomalyType())).count();
        long paceAnomalies = anomalies.stream().filter(a -> "PACE_TOO_FAST".equals(a.getAnomalyType())).count();
        long distanceAnomalies = anomalies.stream().filter(a -> "DISTANCE_TOO_LONG".equals(a.getAnomalyType())).count();
        long stepsMismatch = anomalies.stream().filter(a -> "STEPS_MISMATCH".equals(a.getAnomalyType())).count();
        
        return new AnomalyStats(totalRecords, anomalies.size(), speedAnomalies, paceAnomalies, distanceAnomalies, stepsMismatch);
    }
    
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class AnomalyStats {
        private long totalRecords;
        private long anomalyCount;
        private long speedAnomalies;
        private long paceAnomalies;
        private long distanceAnomalies;
        private long stepsMismatch;
    }
}

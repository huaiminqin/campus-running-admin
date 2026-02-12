package com.campus.running.controller;

import com.campus.running.common.Result;
import com.campus.running.dto.AnomalyRecordDTO;
import com.campus.running.service.AnomalyDetectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 异常数据检测控制器
 */
@RestController
@RequestMapping("/api/anomaly")
@RequiredArgsConstructor
public class AnomalyController {
    
    private final AnomalyDetectionService anomalyDetectionService;
    
    /**
     * 获取所有异常数据
     * GET /api/anomaly/list
     */
    @GetMapping("/list")
    public Result<List<AnomalyRecordDTO>> getAnomalies() {
        List<AnomalyRecordDTO> anomalies = anomalyDetectionService.detectAllAnomalies();
        return Result.success(anomalies);
    }
    
    /**
     * 获取异常统计
     * GET /api/anomaly/stats
     */
    @GetMapping("/stats")
    public Result<AnomalyDetectionService.AnomalyStats> getAnomalyStats() {
        AnomalyDetectionService.AnomalyStats stats = anomalyDetectionService.getAnomalyStats();
        return Result.success(stats);
    }
}

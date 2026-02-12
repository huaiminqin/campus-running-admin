package com.campus.running.controller;

import com.campus.running.common.Result;
import com.campus.running.dto.DashboardOverviewDTO;
import com.campus.running.dto.DashboardRecentDTO;
import com.campus.running.dto.DashboardTrendDTO;
import com.campus.running.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仪表盘控制器
 * 需求: 5.1-5.4 - 仪表盘统计
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    /**
     * 获取概览数据
     * GET /api/dashboard/overview
     * 需求 5.1: 显示核心指标
     */
    @GetMapping("/overview")
    public Result<DashboardOverviewDTO> getOverview() {
        DashboardOverviewDTO overview = dashboardService.getOverview();
        return Result.success(overview);
    }
    
    /**
     * 获取趋势数据
     * GET /api/dashboard/trend
     * 需求 5.2, 5.3: 趋势图表数据
     */
    @GetMapping("/trend")
    public Result<DashboardTrendDTO> getTrend() {
        DashboardTrendDTO trend = dashboardService.getTrend();
        return Result.success(trend);
    }
    
    /**
     * 获取最近数据
     * GET /api/dashboard/recent
     * 需求 5.4: 最近数据列表
     */
    @GetMapping("/recent")
    public Result<DashboardRecentDTO> getRecent() {
        DashboardRecentDTO recent = dashboardService.getRecent();
        return Result.success(recent);
    }
}

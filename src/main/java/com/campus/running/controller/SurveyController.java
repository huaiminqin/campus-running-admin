package com.campus.running.controller;

import com.campus.running.common.Result;
import com.campus.running.dto.PageResponse;
import com.campus.running.dto.SurveyStatsDTO;
import com.campus.running.entity.SurveyResult;
import com.campus.running.service.SurveyService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 问卷调查管理控制器
 * 需求: 4.1-4.5 - 问卷调查管理
 */
@RestController
@RequestMapping("/api/surveys")
@RequiredArgsConstructor
public class SurveyController {
    
    private final SurveyService surveyService;
    
    /**
     * 提交问卷
     * POST /api/surveys
     * 用于APP提交问卷数据
     */
    @PostMapping
    public Result<SurveyResult> createSurvey(@RequestBody SurveyResult request) {
        SurveyResult created = surveyService.createSurvey(request);
        return Result.success("提交成功", created);
    }
    
    /**
     * 分页查询问卷结果
     * GET /api/surveys
     * 需求 4.1, 4.2: 分页展示，支持满意度筛选
     */
    @GetMapping
    public Result<PageResponse<SurveyResult>> getSurveyList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer minSatisfaction,
            @RequestParam(required = false) Integer maxSatisfaction) {
        PageResponse<SurveyResult> response = surveyService.getSurveyList(
                page, size, minSatisfaction, maxSatisfaction);
        return Result.success(response);
    }
    
    /**
     * 获取问卷详情
     * GET /api/surveys/{id}
     * 需求 4.3: 显示问卷完整信息
     */
    @GetMapping("/{id}")
    public Result<SurveyResult> getSurveyById(@PathVariable Integer id) {
        SurveyResult survey = surveyService.getSurveyById(id);
        return Result.success(survey);
    }
    
    /**
     * 获取问卷统计
     * GET /api/surveys/stats
     * 需求 4.5: 以图表形式展示统计数据
     */
    @GetMapping("/stats")
    public Result<SurveyStatsDTO> getSurveyStats() {
        SurveyStatsDTO stats = surveyService.getSurveyStats();
        return Result.success(stats);
    }
    
    /**
     * 导出问卷数据
     * GET /api/surveys/export
     * 需求 4.4: 生成Excel文件并下载
     */
    @GetMapping("/export")
    public void exportSurveys(HttpServletResponse response) throws IOException {
        byte[] data = surveyService.exportSurveys();
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("问卷调查结果.xlsx", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
        response.getOutputStream().write(data);
        response.getOutputStream().flush();
    }
}

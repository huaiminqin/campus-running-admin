package com.campus.running.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.running.dto.PageResponse;
import com.campus.running.dto.SurveyStatsDTO;
import com.campus.running.entity.SurveyResult;
import com.campus.running.exception.ResourceNotFoundException;
import com.campus.running.mapper.SurveyResultMapper;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 问卷调查服务
 * 需求: 4.1-4.5 - 问卷调查管理
 */
@Service
@RequiredArgsConstructor
public class SurveyService {
    
    private final SurveyResultMapper surveyResultMapper;
    
    /**
     * 分页查询问卷结果
     * 需求 4.1: 以分页表格形式展示所有问卷结果
     * 需求 4.2: 满意度范围筛选
     */
    public PageResponse<SurveyResult> getSurveyList(Integer page, Integer size,
            Integer minSatisfaction, Integer maxSatisfaction) {
        Page<SurveyResult> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SurveyResult> wrapper = new LambdaQueryWrapper<>();
        
        // 需求 4.2: 满意度筛选
        if (minSatisfaction != null) {
            wrapper.ge(SurveyResult::getSatisfaction, minSatisfaction);
        }
        if (maxSatisfaction != null) {
            wrapper.le(SurveyResult::getSatisfaction, maxSatisfaction);
        }
        
        wrapper.orderByDesc(SurveyResult::getCreatedAt);
        
        Page<SurveyResult> result = surveyResultMapper.selectPage(pageParam, wrapper);
        return PageResponse.of(result.getRecords(), result.getTotal(), page, size);
    }
    
    /**
     * 创建问卷
     * 用于APP提交问卷数据
     */
    public SurveyResult createSurvey(SurveyResult survey) {
        if (survey.getCreatedAt() == null) {
            survey.setCreatedAt(java.time.LocalDateTime.now());
        }
        surveyResultMapper.insert(survey);
        return survey;
    }
    
    /**
     * 获取问卷详情
     * 需求 4.3: 显示该问卷的完整信息
     */
    public SurveyResult getSurveyById(Integer id) {
        SurveyResult survey = surveyResultMapper.selectById(id);
        if (survey == null) {
            throw new ResourceNotFoundException("问卷", id);
        }
        return survey;
    }

    
    /**
     * 获取问卷统计
     * 需求 4.5: 以图表形式展示统计数据
     */
    public SurveyStatsDTO getSurveyStats() {
        List<SurveyResult> allSurveys = surveyResultMapper.selectList(null);
        
        long totalCount = allSurveys.size();
        
        // 跑步频率分布
        Map<String, Long> frequencyDistribution = allSurveys.stream()
                .filter(s -> s.getFrequency() != null)
                .collect(Collectors.groupingBy(SurveyResult::getFrequency, Collectors.counting()));
        
        // 跑步目的分布
        Map<String, Long> purposeDistribution = allSurveys.stream()
                .filter(s -> s.getPurpose() != null)
                .collect(Collectors.groupingBy(SurveyResult::getPurpose, Collectors.counting()));
        
        // 满意度分布
        Map<Integer, Long> satisfactionDistribution = allSurveys.stream()
                .filter(s -> s.getSatisfaction() != null)
                .collect(Collectors.groupingBy(SurveyResult::getSatisfaction, Collectors.counting()));
        
        return new SurveyStatsDTO(totalCount, frequencyDistribution, purposeDistribution, satisfactionDistribution);
    }
    
    /**
     * 导出问卷数据为Excel
     * 需求 4.4: 生成包含所有问卷数据的Excel文件
     */
    public byte[] exportSurveys() throws IOException {
        List<SurveyResult> allSurveys = surveyResultMapper.selectList(
                new LambdaQueryWrapper<SurveyResult>().orderByDesc(SurveyResult::getCreatedAt));
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("问卷调查结果");
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "用户ID", "跑步频率", "跑步目的", "满意度", "建议", "提交时间"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 填充数据
            int rowNum = 1;
            for (SurveyResult survey : allSurveys) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(survey.getId());
                row.createCell(1).setCellValue(survey.getUserId());
                row.createCell(2).setCellValue(survey.getFrequency() != null ? survey.getFrequency() : "");
                row.createCell(3).setCellValue(survey.getPurpose() != null ? survey.getPurpose() : "");
                row.createCell(4).setCellValue(survey.getSatisfaction() != null ? survey.getSatisfaction() : 0);
                row.createCell(5).setCellValue(survey.getSuggestion() != null ? survey.getSuggestion() : "");
                row.createCell(6).setCellValue(survey.getCreatedAt() != null ? survey.getCreatedAt().toString() : "");
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
}

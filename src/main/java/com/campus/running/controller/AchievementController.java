package com.campus.running.controller;

import com.campus.running.common.Result;
import com.campus.running.entity.StudentAchievement;
import com.campus.running.mapper.StudentAchievementMapper;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/achievements")
@RequiredArgsConstructor
public class AchievementController {
    
    private final StudentAchievementMapper achievementMapper;
    
    @GetMapping
    public Result<?> list(@RequestParam Integer semesterId, @RequestParam(required = false) Integer collegeId) {
        List<StudentAchievement> list;
        if (collegeId != null) {
            // 使用新方法，包含所有用户（包括没有跑步记录的新用户）
            list = achievementMapper.selectAllUsersBySemesterAndCollege(semesterId, collegeId);
        } else {
            // 使用新方法，包含所有用户（包括没有跑步记录的新用户）
            list = achievementMapper.selectAllUsersBySemester(semesterId);
        }
        return Result.success(list);
    }
    
    @GetMapping("/export")
    public void export(@RequestParam Integer semesterId, @RequestParam(required = false) Integer collegeId, HttpServletResponse response) throws IOException {
        List<StudentAchievement> list;
        if (collegeId != null) {
            // 使用新方法，包含所有用户
            list = achievementMapper.selectAllUsersBySemesterAndCollege(semesterId, collegeId);
        } else {
            // 使用新方法，包含所有用户
            list = achievementMapper.selectAllUsersBySemester(semesterId);
        }
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("跑步成绩");
        
        // 表头
        Row header = sheet.createRow(0);
        String[] headers = {"学号", "姓名", "学院", "专业", "班级", "任务", "完成次数", "要求次数", "总距离(km)", "是否达标", "成绩"};
        for (int i = 0; i < headers.length; i++) {
            header.createCell(i).setCellValue(headers[i]);
        }
        
        // 数据
        int rowNum = 1;
        for (StudentAchievement a : list) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(a.getStudentId());
            row.createCell(1).setCellValue(a.getStudentName());
            row.createCell(2).setCellValue(a.getCollegeName());
            row.createCell(3).setCellValue(a.getMajorName());
            row.createCell(4).setCellValue(a.getClassName());
            row.createCell(5).setCellValue(a.getTaskName());
            row.createCell(6).setCellValue(a.getCompletedTimes());
            row.createCell(7).setCellValue(a.getRequiredTimes());
            row.createCell(8).setCellValue(a.getTotalDistance() != null ? a.getTotalDistance().doubleValue() : 0);
            row.createCell(9).setCellValue(a.getIsPassed() == 1 ? "是" : "否");
            row.createCell(10).setCellValue(a.getScore() != null ? a.getScore().doubleValue() : 0);
        }
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=achievements.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }
}

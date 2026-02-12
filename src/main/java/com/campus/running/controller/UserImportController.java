package com.campus.running.controller;

import com.campus.running.common.Result;
import com.campus.running.dto.ImportResult;
import com.campus.running.service.UserImportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 用户批量导入控制器
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserImportController {
    
    private final UserImportService userImportService;
    
    /**
     * 批量导入学生
     * POST /api/users/import
     */
    @PostMapping("/import")
    public Result<ImportResult> importUsers(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }
        ImportResult result = userImportService.importUsers(file);
        return Result.success("导入完成", result);
    }
    
    /**
     * 下载导入模板
     * GET /api/users/import/template
     */
    @GetMapping("/import/template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        byte[] data = userImportService.generateTemplate();
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("学生导入模板.xlsx", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
        response.getOutputStream().write(data);
        response.getOutputStream().flush();
    }
}

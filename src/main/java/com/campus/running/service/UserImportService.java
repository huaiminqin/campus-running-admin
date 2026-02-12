package com.campus.running.service;

import com.campus.running.dto.ImportResult;
import com.campus.running.entity.User;
import com.campus.running.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户批量导入服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserImportService {
    
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 批量导入学生
     */
    @Transactional
    public ImportResult importUsers(MultipartFile file) throws IOException {
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;
        
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    User user = parseUserFromRow(row, i);
                    userMapper.insert(user);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    errors.add("第" + (i + 1) + "行: " + e.getMessage());
                }
            }
        }
        
        return new ImportResult(successCount, failCount, errors);
    }
    
    private User parseUserFromRow(Row row, int rowNum) {
        User user = new User();
        
        // 学号(必填)
        Cell studentIdCell = row.getCell(0);
        if (studentIdCell == null) {
            throw new IllegalArgumentException("学号不能为空");
        }
        String studentId = getCellStringValue(studentIdCell);
        if (studentId.isEmpty()) {
            throw new IllegalArgumentException("学号不能为空");
        }
        user.setStudentId(studentId);
        
        // 用户名(必填)
        Cell usernameCell = row.getCell(1);
        if (usernameCell == null) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        String username = getCellStringValue(usernameCell);
        if (username.isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        user.setUsername(username);
        
        // 密码(默认123456)
        Cell passwordCell = row.getCell(2);
        String password = passwordCell != null ? getCellStringValue(passwordCell) : "";
        if (password.isEmpty()) {
            password = "123456";
        }
        user.setPassword(passwordEncoder.encode(password));
        
        // 昵称
        Cell nicknameCell = row.getCell(3);
        String nickname = nicknameCell != null ? getCellStringValue(nicknameCell) : "";
        user.setNickname(nickname.isEmpty() ? username : nickname);
        
        // 体重
        Cell weightCell = row.getCell(4);
        if (weightCell != null && weightCell.getCellType() == CellType.NUMERIC) {
            user.setWeight(BigDecimal.valueOf(weightCell.getNumericCellValue()));
        }
        
        // 设置默认状态
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }
    
    private String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            default:
                return "";
        }
    }
    
    /**
     * 生成导入模板
     */
    public byte[] generateTemplate() throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("学生导入模板");
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"学号(必填)", "用户名(必填)", "密码(默认123456)", "昵称", "体重(kg)"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 示例数据
            Row exampleRow = sheet.createRow(1);
            exampleRow.createCell(0).setCellValue("2021001001");
            exampleRow.createCell(1).setCellValue("student001");
            exampleRow.createCell(2).setCellValue("123456");
            exampleRow.createCell(3).setCellValue("张三");
            exampleRow.createCell(4).setCellValue(65.5);
            
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }
}

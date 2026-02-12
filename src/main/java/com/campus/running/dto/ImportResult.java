package com.campus.running.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 批量导入结果DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImportResult {
    
    private Integer successCount;
    private Integer failCount;
    private List<String> errors;
}

package com.campus.running.dto;

import com.campus.running.entity.RunningRecord;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 异常数据记录DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnomalyRecordDTO {
    
    private RunningRecord record;
    private String anomalyType;
    private String description;
}

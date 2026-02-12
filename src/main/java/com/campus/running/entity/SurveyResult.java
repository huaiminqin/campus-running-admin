package com.campus.running.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 问卷调查结果实体类
 * 需求: 4.1 - 问卷调查管理
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("survey_results")
public class SurveyResult {
    
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer userId;
    
    private String frequency;
    
    private String purpose;
    
    private Integer satisfaction;
    
    private String suggestion;
    
    private LocalDateTime createdAt;
    
    /**
     * 关联的用户名（非数据库字段）
     */
    @TableField(exist = false)
    private String username;
}

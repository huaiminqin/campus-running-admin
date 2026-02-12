package com.campus.running.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 跑步记录实体类
 * 需求: 3.1 - 跑步记录管理
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("running_records")
public class RunningRecord {
    
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer userId;
    
    private Integer semesterId;
    
    private Integer taskId;
    
    private Integer routeId;
    
    private LocalDateTime date;
    
    private BigDecimal distance;
    
    private Integer duration;
    
    private Integer steps;
    
    private Integer calories;
    
    private BigDecimal pace;
    
    private BigDecimal avgSpeed;
    
    private String startLocation;
    
    private String endLocation;
    
    private String track;
    
    private Integer isValid;
    
    private String invalidReason;
    
    private LocalDateTime createdAt;
    
    @TableField(exist = false)
    private String username;
    
    @TableField(exist = false)
    private String studentId;
}

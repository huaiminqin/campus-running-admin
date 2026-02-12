package com.campus.running.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("running_tasks")
public class RunningTask {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer semesterId;
    private String name;
    private BigDecimal minDistance;
    private BigDecimal maxDistance;
    private BigDecimal minPace;
    private BigDecimal maxPace;
    private Integer requiredTimes;
    private LocalTime startTime;
    private LocalTime endTime;
    private String description;
    private LocalDateTime createdAt;
    
    @TableField(exist = false)
    private String semesterName;
}

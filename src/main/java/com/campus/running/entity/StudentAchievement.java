package com.campus.running.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("student_achievements")
public class StudentAchievement {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer userId;
    private Integer semesterId;
    private Integer taskId;
    private Integer completedTimes;
    private BigDecimal totalDistance;
    private Integer totalDuration;
    private Integer isPassed;
    private BigDecimal score;
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private String studentId;
    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String collegeName;
    @TableField(exist = false)
    private String majorName;
    @TableField(exist = false)
    private String className;
    @TableField(exist = false)
    private String taskName;
    @TableField(exist = false)
    private Integer requiredTimes;
}

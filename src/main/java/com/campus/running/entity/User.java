package com.campus.running.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户实体类（学生）
 * 需求: 2.1 - 用户管理
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("users")
public class User {
    
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private String studentId;
    
    private String username;
    
    private String password;
    
    private String nickname;
    
    private String gender;
    
    private String phone;
    
    private String email;
    
    private Integer collegeId;
    
    private Integer majorId;
    
    private String grade;
    
    private String className;
    
    private BigDecimal weight;
    
    private BigDecimal height;
    
    private String avatar;
    
    private Integer status;
    
    private LocalDateTime createdAt;
    
    @TableField(exist = false)
    private String collegeName;
    
    @TableField(exist = false)
    private String majorName;
}

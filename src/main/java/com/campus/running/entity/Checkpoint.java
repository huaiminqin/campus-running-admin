package com.campus.running.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("checkpoints")
public class Checkpoint {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer radius;
    private String description;
    private Integer isActive;
    private LocalDateTime createdAt;
}

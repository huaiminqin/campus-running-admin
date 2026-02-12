package com.campus.running.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("running_routes")
public class RunningRoute {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private BigDecimal distance;
    private String checkpointIds;
    private String description;
    private Integer isActive;
    private LocalDateTime createdAt;
}

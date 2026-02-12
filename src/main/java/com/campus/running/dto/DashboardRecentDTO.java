package com.campus.running.dto;

import com.campus.running.entity.RunningRecord;
import com.campus.running.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 仪表盘最近数据DTO
 * 需求: 5.4 - 最近数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardRecentDTO {
    
    private List<User> recentUsers;
    private List<RunningRecord> recentRecords;
}

package com.campus.running.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.running.entity.RunningRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 跑步记录Mapper接口
 */
@Mapper
public interface RunningRecordMapper extends BaseMapper<RunningRecord> {
    
    /**
     * 查询跑步记录列表（带用户名）
     */
    List<RunningRecord> selectRecordListWithUsername(@Param("userId") Integer userId,
                                                      @Param("startDate") String startDate,
                                                      @Param("endDate") String endDate);
}

package com.campus.running.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.running.entity.SurveyResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 问卷调查结果Mapper接口
 */
@Mapper
public interface SurveyResultMapper extends BaseMapper<SurveyResult> {
    
    /**
     * 查询问卷列表（带用户名）
     */
    List<SurveyResult> selectSurveyListWithUsername(@Param("minSatisfaction") Integer minSatisfaction,
                                                     @Param("maxSatisfaction") Integer maxSatisfaction);
}

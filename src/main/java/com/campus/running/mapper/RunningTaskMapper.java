package com.campus.running.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.running.entity.RunningTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface RunningTaskMapper extends BaseMapper<RunningTask> {
    
    @Select("SELECT t.*, s.name as semester_name FROM running_tasks t LEFT JOIN semesters s ON t.semester_id = s.id")
    List<RunningTask> selectAllWithSemester();
    
    @Select("SELECT t.*, s.name as semester_name FROM running_tasks t LEFT JOIN semesters s ON t.semester_id = s.id WHERE t.semester_id = #{semesterId}")
    List<RunningTask> selectBySemesterId(Integer semesterId);
}

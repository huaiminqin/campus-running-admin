package com.campus.running.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.running.entity.Major;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface MajorMapper extends BaseMapper<Major> {
    
    @Select("SELECT m.*, c.name as college_name FROM majors m LEFT JOIN colleges c ON m.college_id = c.id")
    List<Major> selectAllWithCollege();
    
    @Select("SELECT m.*, c.name as college_name FROM majors m LEFT JOIN colleges c ON m.college_id = c.id WHERE m.college_id = #{collegeId}")
    List<Major> selectByCollegeId(Integer collegeId);
}

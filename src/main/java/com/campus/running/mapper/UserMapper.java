package com.campus.running.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.running.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    @Select("<script>" +
            "SELECT u.*, c.name as college_name, m.name as major_name FROM users u " +
            "LEFT JOIN colleges c ON u.college_id = c.id " +
            "LEFT JOIN majors m ON u.major_id = m.id " +
            "<where>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            " AND (u.student_id LIKE CONCAT('%',#{keyword},'%') OR u.nickname LIKE CONCAT('%',#{keyword},'%') OR u.phone LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='collegeId != null'> AND u.college_id = #{collegeId}</if>" +
            "<if test='majorId != null'> AND u.major_id = #{majorId}</if>" +
            "<if test='grade != null and grade != \"\"'> AND u.grade = #{grade}</if>" +
            "</where>" +
            " ORDER BY u.id DESC" +
            "</script>")
    IPage<User> selectPageWithDetails(Page<User> page, @Param("keyword") String keyword, @Param("collegeId") Integer collegeId, @Param("majorId") Integer majorId, @Param("grade") String grade);
    
    @Select("SELECT u.*, c.name as college_name, m.name as major_name FROM users u " +
            "LEFT JOIN colleges c ON u.college_id = c.id " +
            "LEFT JOIN majors m ON u.major_id = m.id " +
            "WHERE u.id = #{id}")
    User selectByIdWithDetails(@Param("id") Integer id);
}

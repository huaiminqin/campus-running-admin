package com.campus.running.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.running.entity.StudentAchievement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface StudentAchievementMapper extends BaseMapper<StudentAchievement> {
    
    @Select("SELECT sa.*, u.student_id, u.nickname as student_name, c.name as college_name, m.name as major_name, u.class_name, t.name as task_name, t.required_times " +
            "FROM student_achievements sa " +
            "LEFT JOIN users u ON sa.user_id = u.id " +
            "LEFT JOIN colleges c ON u.college_id = c.id " +
            "LEFT JOIN majors m ON u.major_id = m.id " +
            "LEFT JOIN running_tasks t ON sa.task_id = t.id " +
            "WHERE sa.semester_id = #{semesterId}")
    List<StudentAchievement> selectBySemester(@Param("semesterId") Integer semesterId);
    
    @Select("SELECT sa.*, u.student_id, u.nickname as student_name, c.name as college_name, m.name as major_name, u.class_name, t.name as task_name, t.required_times " +
            "FROM student_achievements sa " +
            "LEFT JOIN users u ON sa.user_id = u.id " +
            "LEFT JOIN colleges c ON u.college_id = c.id " +
            "LEFT JOIN majors m ON u.major_id = m.id " +
            "LEFT JOIN running_tasks t ON sa.task_id = t.id " +
            "WHERE sa.semester_id = #{semesterId} AND u.college_id = #{collegeId}")
    List<StudentAchievement> selectBySemesterAndCollege(@Param("semesterId") Integer semesterId, @Param("collegeId") Integer collegeId);
    
    @Select("SELECT sa.*, t.name as task_name, t.required_times " +
            "FROM student_achievements sa " +
            "LEFT JOIN running_tasks t ON sa.task_id = t.id " +
            "WHERE sa.user_id = #{userId}")
    List<StudentAchievement> selectByUserId(@Param("userId") Integer userId);
    
    /**
     * 查询学期内所有用户的成绩（包括没有跑步记录的新用户）
     * 从users表开始LEFT JOIN，确保所有用户都能显示
     */
    @Select("SELECT " +
            "  u.id as user_id, " +
            "  u.student_id, " +
            "  u.nickname as student_name, " +
            "  c.name as college_name, " +
            "  m.name as major_name, " +
            "  u.class_name, " +
            "  t.id as task_id, " +
            "  t.name as task_name, " +
            "  t.required_times, " +
            "  #{semesterId} as semester_id, " +
            "  COALESCE(sa.completed_times, 0) as completed_times, " +
            "  COALESCE(sa.total_distance, 0) as total_distance, " +
            "  COALESCE(sa.is_passed, 0) as is_passed, " +
            "  sa.score " +
            "FROM users u " +
            "CROSS JOIN running_tasks t " +
            "LEFT JOIN colleges c ON u.college_id = c.id " +
            "LEFT JOIN majors m ON u.major_id = m.id " +
            "LEFT JOIN student_achievements sa ON sa.user_id = u.id AND sa.task_id = t.id AND sa.semester_id = #{semesterId} " +
            "WHERE t.semester_id = #{semesterId} AND u.status = 1")
    List<StudentAchievement> selectAllUsersBySemester(@Param("semesterId") Integer semesterId);
    
    /**
     * 查询学期内指定学院所有用户的成绩（包括没有跑步记录的新用户）
     */
    @Select("SELECT " +
            "  u.id as user_id, " +
            "  u.student_id, " +
            "  u.nickname as student_name, " +
            "  c.name as college_name, " +
            "  m.name as major_name, " +
            "  u.class_name, " +
            "  t.id as task_id, " +
            "  t.name as task_name, " +
            "  t.required_times, " +
            "  #{semesterId} as semester_id, " +
            "  COALESCE(sa.completed_times, 0) as completed_times, " +
            "  COALESCE(sa.total_distance, 0) as total_distance, " +
            "  COALESCE(sa.is_passed, 0) as is_passed, " +
            "  sa.score " +
            "FROM users u " +
            "CROSS JOIN running_tasks t " +
            "LEFT JOIN colleges c ON u.college_id = c.id " +
            "LEFT JOIN majors m ON u.major_id = m.id " +
            "LEFT JOIN student_achievements sa ON sa.user_id = u.id AND sa.task_id = t.id AND sa.semester_id = #{semesterId} " +
            "WHERE t.semester_id = #{semesterId} AND u.college_id = #{collegeId} AND u.status = 1")
    List<StudentAchievement> selectAllUsersBySemesterAndCollege(@Param("semesterId") Integer semesterId, @Param("collegeId") Integer collegeId);
}

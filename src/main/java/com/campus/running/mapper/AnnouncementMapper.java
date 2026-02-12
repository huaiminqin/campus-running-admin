package com.campus.running.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.running.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface AnnouncementMapper extends BaseMapper<Announcement> {
    
    @Select("SELECT a.*, ad.nickname as creator_name FROM announcements a LEFT JOIN admins ad ON a.created_by = ad.id ORDER BY a.is_top DESC, a.publish_time DESC")
    List<Announcement> selectAllWithCreator();
}

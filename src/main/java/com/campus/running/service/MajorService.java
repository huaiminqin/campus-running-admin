package com.campus.running.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.running.entity.Major;
import com.campus.running.mapper.MajorMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MajorService extends ServiceImpl<MajorMapper, Major> {
    
    public List<Major> listAll() {
        return baseMapper.selectAllWithCollege();
    }
    
    public List<Major> listByCollege(Integer collegeId) {
        return baseMapper.selectByCollegeId(collegeId);
    }
    
    public Major create(Major major) {
        save(major);
        return major;
    }
    
    public Major update(Integer id, Major major) {
        major.setId(id);
        updateById(major);
        return getById(id);
    }
    
    public void delete(Integer id) {
        removeById(id);
    }
}

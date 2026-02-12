package com.campus.running.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.running.entity.College;
import com.campus.running.mapper.CollegeMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CollegeService extends ServiceImpl<CollegeMapper, College> {
    
    public List<College> listAll() {
        return list();
    }
    
    public College create(College college) {
        save(college);
        return college;
    }
    
    public College update(Integer id, College college) {
        college.setId(id);
        updateById(college);
        return getById(id);
    }
    
    public void delete(Integer id) {
        removeById(id);
    }
}

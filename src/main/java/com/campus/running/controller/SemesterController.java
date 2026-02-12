package com.campus.running.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.campus.running.common.Result;
import com.campus.running.entity.Semester;
import com.campus.running.mapper.SemesterMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/semesters")
@RequiredArgsConstructor
public class SemesterController {
    
    private final SemesterMapper semesterMapper;
    
    @GetMapping
    public Result<?> list() {
        return Result.success(semesterMapper.selectList(new LambdaQueryWrapper<Semester>().orderByDesc(Semester::getStartDate)));
    }
    
    @GetMapping("/current")
    public Result<?> getCurrent() {
        return Result.success(semesterMapper.selectOne(new LambdaQueryWrapper<Semester>().eq(Semester::getIsCurrent, 1)));
    }
    
    @GetMapping("/{id}")
    public Result<?> get(@PathVariable Integer id) {
        return Result.success(semesterMapper.selectById(id));
    }
    
    @PostMapping
    public Result<?> create(@RequestBody Semester semester) {
        semesterMapper.insert(semester);
        return Result.success(semester);
    }
    
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Semester semester) {
        semester.setId(id);
        semesterMapper.updateById(semester);
        return Result.success(semesterMapper.selectById(id));
    }
    
    @PutMapping("/{id}/setCurrent")
    public Result<?> setCurrent(@PathVariable Integer id) {
        // 先取消所有当前学期
        semesterMapper.update(null, new LambdaUpdateWrapper<Semester>().set(Semester::getIsCurrent, 0));
        // 设置当前学期
        semesterMapper.update(null, new LambdaUpdateWrapper<Semester>().eq(Semester::getId, id).set(Semester::getIsCurrent, 1));
        return Result.success(null);
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        semesterMapper.deleteById(id);
        return Result.success(null);
    }
}

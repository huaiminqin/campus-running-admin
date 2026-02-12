package com.campus.running.controller;

import com.campus.running.common.Result;
import com.campus.running.entity.College;
import com.campus.running.service.CollegeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/colleges")
@RequiredArgsConstructor
public class CollegeController {
    
    private final CollegeService collegeService;
    
    @GetMapping
    public Result<?> list() {
        return Result.success(collegeService.listAll());
    }
    
    @GetMapping("/{id}")
    public Result<?> get(@PathVariable Integer id) {
        return Result.success(collegeService.getById(id));
    }
    
    @PostMapping
    public Result<?> create(@RequestBody College college) {
        return Result.success(collegeService.create(college));
    }
    
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody College college) {
        return Result.success(collegeService.update(id, college));
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        collegeService.delete(id);
        return Result.success(null);
    }
}

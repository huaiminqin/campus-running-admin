package com.campus.running.controller;

import com.campus.running.common.Result;
import com.campus.running.entity.Major;
import com.campus.running.service.MajorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/majors")
@RequiredArgsConstructor
public class MajorController {
    
    private final MajorService majorService;
    
    @GetMapping
    public Result<?> list(@RequestParam(required = false) Integer collegeId) {
        if (collegeId != null) {
            return Result.success(majorService.listByCollege(collegeId));
        }
        return Result.success(majorService.listAll());
    }
    
    @GetMapping("/{id}")
    public Result<?> get(@PathVariable Integer id) {
        return Result.success(majorService.getById(id));
    }
    
    @PostMapping
    public Result<?> create(@RequestBody Major major) {
        return Result.success(majorService.create(major));
    }
    
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Major major) {
        return Result.success(majorService.update(id, major));
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        majorService.delete(id);
        return Result.success(null);
    }
}

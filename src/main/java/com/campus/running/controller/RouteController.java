package com.campus.running.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.running.common.Result;
import com.campus.running.entity.RunningRoute;
import com.campus.running.mapper.RunningRouteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {
    
    private final RunningRouteMapper routeMapper;
    
    @GetMapping
    public Result<?> list() {
        return Result.success(routeMapper.selectList(new LambdaQueryWrapper<RunningRoute>().orderByAsc(RunningRoute::getId)));
    }
    
    @GetMapping("/{id}")
    public Result<?> get(@PathVariable Integer id) {
        return Result.success(routeMapper.selectById(id));
    }
    
    @PostMapping
    public Result<?> create(@RequestBody RunningRoute route) {
        routeMapper.insert(route);
        return Result.success(route);
    }
    
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody RunningRoute route) {
        route.setId(id);
        routeMapper.updateById(route);
        return Result.success(routeMapper.selectById(id));
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        routeMapper.deleteById(id);
        return Result.success(null);
    }
}

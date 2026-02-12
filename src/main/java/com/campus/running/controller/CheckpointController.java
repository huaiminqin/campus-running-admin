package com.campus.running.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.running.common.Result;
import com.campus.running.entity.Checkpoint;
import com.campus.running.mapper.CheckpointMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkpoints")
@RequiredArgsConstructor
public class CheckpointController {
    
    private final CheckpointMapper checkpointMapper;
    
    @GetMapping
    public Result<?> list() {
        return Result.success(checkpointMapper.selectList(new LambdaQueryWrapper<Checkpoint>().orderByAsc(Checkpoint::getId)));
    }
    
    @GetMapping("/{id}")
    public Result<?> get(@PathVariable Integer id) {
        return Result.success(checkpointMapper.selectById(id));
    }
    
    @PostMapping
    public Result<?> create(@RequestBody Checkpoint checkpoint) {
        checkpointMapper.insert(checkpoint);
        return Result.success(checkpoint);
    }
    
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Checkpoint checkpoint) {
        checkpoint.setId(id);
        checkpointMapper.updateById(checkpoint);
        return Result.success(checkpointMapper.selectById(id));
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        checkpointMapper.deleteById(id);
        return Result.success(null);
    }
}

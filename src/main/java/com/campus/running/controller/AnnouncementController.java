package com.campus.running.controller;

import com.campus.running.common.Result;
import com.campus.running.entity.Announcement;
import com.campus.running.mapper.AnnouncementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {
    
    private final AnnouncementMapper announcementMapper;
    
    @GetMapping
    public Result<?> list() {
        return Result.success(announcementMapper.selectAllWithCreator());
    }
    
    @GetMapping("/{id}")
    public Result<?> get(@PathVariable Integer id) {
        return Result.success(announcementMapper.selectById(id));
    }
    
    @PostMapping
    public Result<?> create(@RequestBody Announcement announcement) {
        announcement.setPublishTime(LocalDateTime.now());
        announcementMapper.insert(announcement);
        return Result.success(announcement);
    }
    
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Announcement announcement) {
        announcement.setId(id);
        announcementMapper.updateById(announcement);
        return Result.success(announcementMapper.selectById(id));
    }
    
    @PutMapping("/{id}/top")
    public Result<?> toggleTop(@PathVariable Integer id) {
        Announcement a = announcementMapper.selectById(id);
        a.setIsTop(a.getIsTop() == 1 ? 0 : 1);
        announcementMapper.updateById(a);
        return Result.success(null);
    }
    
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        announcementMapper.deleteById(id);
        return Result.success(null);
    }
}

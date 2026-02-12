package com.campus.running.controller;

import com.campus.running.common.Result;
import com.campus.running.dto.PageResponse;
import com.campus.running.dto.UserStatsDTO;
import com.campus.running.dto.UserUpdateRequest;
import com.campus.running.entity.User;
import com.campus.running.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 * 需求: 2.1-2.5 - 用户管理
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    /**
     * 分页查询用户列表
     * GET /api/users
     * 需求 2.1, 2.2: 分页展示用户列表，支持搜索
     */
    @GetMapping
    public Result<PageResponse<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer collegeId,
            @RequestParam(required = false) Integer majorId,
            @RequestParam(required = false) String grade) {
        PageResponse<User> response = userService.getUserList(page, size, keyword, collegeId, majorId, grade);
        return Result.success(response);
    }
    
    /**
     * 创建用户
     */
    @PostMapping
    public Result<User> createUser(@RequestBody User user) {
        User created = userService.createUser(user);
        return Result.success("创建成功", created);
    }
    
    /**
     * 获取用户详情
     * GET /api/users/{id}
     * 需求 2.3: 显示用户完整信息
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Integer id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }
    
    /**
     * 获取用户跑步统计
     * GET /api/users/{id}/stats
     * 需求 2.3: 显示用户跑步统计数据
     */
    @GetMapping("/{id}/stats")
    public Result<UserStatsDTO> getUserStats(@PathVariable Integer id) {
        UserStatsDTO stats = userService.getUserStats(id);
        return Result.success(stats);
    }
    
    /**
     * 更新用户信息
     * PUT /api/users/{id}
     * 需求 2.5: 更新用户数据
     */
    @PutMapping("/{id}")
    public Result<User> updateUser(@PathVariable Integer id, @RequestBody UserUpdateRequest request) {
        User user = userService.updateUser(id, request);
        return Result.success("更新成功", user);
    }
    
    /**
     * 删除用户
     * DELETE /api/users/{id}
     * 需求 2.4: 删除用户及关联数据
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return Result.success("删除成功", null);
    }
}

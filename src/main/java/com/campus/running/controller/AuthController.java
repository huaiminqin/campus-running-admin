package com.campus.running.controller;

import com.campus.running.common.Result;
import com.campus.running.dto.AdminInfo;
import com.campus.running.dto.LoginRequest;
import com.campus.running.dto.LoginResponse;
import com.campus.running.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 需求: 1.1, 1.2, 1.4 - 登录、登出、获取信息
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    /**
     * 管理员登录
     * POST /api/auth/login
     * 需求 1.1: 验证凭据并跳转到主页面
     * 需求 1.2: 错误凭据显示错误提示
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return Result.success("登录成功", response);
    }
    
    /**
     * 退出登录
     * POST /api/auth/logout
     * 需求 1.4: 清除登录状态并返回登录页面
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        // JWT是无状态的，客户端删除token即可
        return Result.success("退出成功", null);
    }
    
    /**
     * 获取当前登录管理员信息
     * GET /api/auth/info
     */
    @GetMapping("/info")
    public Result<AdminInfo> getInfo(Authentication authentication) {
        String username = authentication.getName();
        AdminInfo info = authService.getAdminInfo(username);
        return Result.success(info);
    }
}

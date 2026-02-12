package com.campus.running.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.running.dto.AdminInfo;
import com.campus.running.dto.LoginRequest;
import com.campus.running.dto.LoginResponse;
import com.campus.running.entity.Admin;
import com.campus.running.entity.User;
import com.campus.running.exception.AuthenticationException;
import com.campus.running.mapper.AdminMapper;
import com.campus.running.mapper.UserMapper;
import com.campus.running.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 认证服务
 * 需求: 1.1, 1.2, 1.4 - 登录、登出、获取信息
 * 支持管理员和学生用户登录
 */
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final AdminMapper adminMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    /**
     * 统一登录（支持管理员和学生用户）
     * 需求 1.1: 验证凭据并跳转到主页面
     * 需求 1.2: 错误凭据显示错误提示
     */
    public LoginResponse login(LoginRequest request) {
        // 先尝试管理员登录
        Admin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, request.getUsername()));
        
        if (admin != null && passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            String token = jwtUtil.generateToken(admin.getUsername());
            return new LoginResponse(token, admin.getUsername(), admin.getNickname());
        }
        
        // 再尝试学生用户登录（支持用户名或学号）
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, request.getUsername())
                    .or()
                    .eq(User::getStudentId, request.getUsername()));
        
        if (user != null && passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            String token = jwtUtil.generateToken("user:" + user.getId());
            return new LoginResponse(token, user.getUsername(), user.getNickname());
        }
        
        throw new AuthenticationException("用户名或密码错误");
    }
    
    /**
     * 获取当前登录管理员信息
     */
    public AdminInfo getAdminInfo(String username) {
        // 检查是否是学生用户
        if (username.startsWith("user:")) {
            Integer userId = Integer.parseInt(username.substring(5));
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new AuthenticationException("用户不存在");
            }
            return new AdminInfo(user.getId(), user.getUsername(), user.getNickname());
        }
        
        // 管理员
        Admin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, username));
        
        if (admin == null) {
            throw new AuthenticationException("管理员不存在");
        }
        
        return new AdminInfo(admin.getId(), admin.getUsername(), admin.getNickname());
    }
}

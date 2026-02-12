package com.campus.running.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.running.entity.Admin;
import com.campus.running.mapper.AdminMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器 - 确保管理员密码正确
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        Admin admin = adminMapper.selectOne(
            new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, "admin"));
        
        if (admin != null) {
            // 更新密码为正确的BCrypt哈希
            String encodedPassword = passwordEncoder.encode("admin123");
            admin.setPassword(encodedPassword);
            adminMapper.updateById(admin);
            log.info("管理员密码已更新，用户名: admin, 密码: admin123");
        }
    }
}

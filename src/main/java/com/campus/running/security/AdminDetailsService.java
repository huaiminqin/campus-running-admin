package com.campus.running.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.running.entity.Admin;
import com.campus.running.mapper.AdminMapper;
import com.campus.running.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * 用户详情服务
 * 支持管理员和学生用户
 */
@Service
@RequiredArgsConstructor
public class AdminDetailsService implements UserDetailsService {
    
    private final AdminMapper adminMapper;
    private final UserMapper userMapper;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 检查是否是学生用户（格式: user:id）
        if (username.startsWith("user:")) {
            Integer userId = Integer.parseInt(username.substring(5));
            com.campus.running.entity.User user = userMapper.selectById(userId);
            
            if (user == null) {
                throw new UsernameNotFoundException("用户不存在: " + username);
            }
            
            return new User(
                    username,
                    user.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
            );
        }
        
        // 管理员用户
        Admin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, username));
        
        if (admin == null) {
            throw new UsernameNotFoundException("管理员不存在: " + username);
        }
        
        return new User(
                admin.getUsername(),
                admin.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
    }
}

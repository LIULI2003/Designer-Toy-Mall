package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.common.BusinessException;
import com.toymall.common.JwtUtil;
import com.toymall.dto.LoginRequest;
import com.toymall.entity.AdminUser;
import com.toymall.mapper.AdminUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminUserService extends ServiceImpl<AdminUserMapper, AdminUser> {
    
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    public Map<String, Object> login(LoginRequest request) {
        AdminUser admin = baseMapper.selectOne(
            new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getUsername, request.getUsername())
        );
        
        if (admin == null) {
            throw new BusinessException("管理员账号或密码错误");
        }
        
        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new BusinessException("管理员账号或密码错误");
        }
        
        if (admin.getStatus() != null && admin.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        
        String token = jwtUtil.generateAdminToken(admin.getId(), admin.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("admin", Map.of(
            "id", admin.getId(),
            "username", admin.getUsername(),
            "nickname", admin.getNickname() != null ? admin.getNickname() : admin.getUsername(),
            "avatar", admin.getAvatar() != null ? admin.getAvatar() : ""
        ));
        
        return result;
    }
    
    public void initAdmin() {
        AdminUser existingAdmin = baseMapper.selectOne(
            new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getUsername, "admin")
        );

        if (existingAdmin == null) {
            AdminUser admin = new AdminUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setNickname("超级管理员");
            admin.setStatus(1);
            baseMapper.insert(admin);
        } else {
            existingAdmin.setPassword(passwordEncoder.encode("admin123"));
            existingAdmin.setNickname("超级管理员");
            existingAdmin.setStatus(1);
            baseMapper.updateById(existingAdmin);
        }
    }
}

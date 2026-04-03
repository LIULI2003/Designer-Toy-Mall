package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.common.BusinessException;
import com.toymall.common.JwtUtil;
import com.toymall.dto.LoginRequest;
import com.toymall.dto.RegisterRequest;
import com.toymall.dto.UserInfoVO;
import com.toymall.entity.User;
import com.toymall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService extends ServiceImpl<UserMapper, User> {
    
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    public Map<String, Object> login(LoginRequest request) {
        User user = baseMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername())
        );
        
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        
        if (user.getStatus() != null && !user.getStatus()) {
            throw new BusinessException("账号已被禁用");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", convertToVO(user));
        
        return result;
    }
    
    public Map<String, Object> register(RegisterRequest request) {
        if (baseMapper.exists(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()))) {
            throw new BusinessException("用户名已存在");
        }
        
        if (StringUtils.hasText(request.getEmail()) && 
            baseMapper.exists(new LambdaQueryWrapper<User>().eq(User::getEmail, request.getEmail()))) {
            throw new BusinessException("邮箱已被注册");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setNickname(request.getUsername());
        
        baseMapper.insert(user);
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", convertToVO(user));
        
        return result;
    }
    
    public UserInfoVO getUserInfo(Long userId) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToVO(user);
    }
    
    public UserInfoVO updateUserInfo(Long userId, UserInfoVO vo) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (StringUtils.hasText(vo.getNickname())) {
            user.setNickname(vo.getNickname());
        }
        if (StringUtils.hasText(vo.getEmail())) {
            user.setEmail(vo.getEmail());
        }
        if (StringUtils.hasText(vo.getPhone())) {
            user.setPhone(vo.getPhone());
        }
        if (StringUtils.hasText(vo.getAvatar())) {
            user.setAvatar(vo.getAvatar());
        }
        if (StringUtils.hasText(vo.getAddress())) {
            user.setAddress(vo.getAddress());
        }
        
        baseMapper.updateById(user);
        return convertToVO(user);
    }

    public UserInfoVO updateAvatar(Long userId, MultipartFile avatar, String nickname, Integer gender) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        try {
            String avatarUrl = saveAvatar(avatar);
            System.out.println("=== 保存头像成功: " + avatarUrl + " ===");
            user.setAvatar(avatarUrl);
        } catch (Exception e) {
            System.out.println("=== 头像保存失败: " + e.getMessage() + " ===");
            throw new BusinessException("头像上传失败");
        }

        if (StringUtils.hasText(nickname)) {
            user.setNickname(nickname);
        }
        if (gender != null) {
            user.setGender(gender);
        }

        System.out.println("=== 更新前的用户头像: " + user.getAvatar() + " ===");
        baseMapper.updateById(user);
        System.out.println("=== 更新后的用户头像: " + user.getAvatar() + " ===");
        return convertToVO(user);
    }

    private String saveAvatar(MultipartFile avatar) {
        if (avatar == null || avatar.isEmpty()) {
            throw new BusinessException("图片不能为空");
        }

        String originalFilename = avatar.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = System.currentTimeMillis() + "_" + (int)(Math.random() * 10000) + ext;

        String userDir = System.getProperty("user.dir").replace("\\", "/");
        String uploadDir = userDir + "/uploads/avatars/";
        java.io.File dir = new java.io.File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            java.io.File dest = new java.io.File(uploadDir + filename);
            avatar.transferTo(dest);
            return "/uploads/avatars/" + filename;
        } catch (java.io.IOException e) {
            throw new BusinessException("头像保存失败");
        }
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        baseMapper.updateById(user);
    }
    
    private UserInfoVO convertToVO(User user) {
        UserInfoVO vo = new UserInfoVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
    
    public IPage<User> getUserList(Integer page, Integer size, String keyword) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword)
                   .or()
                   .like(User::getNickname, keyword)
                   .or()
                   .like(User::getEmail, keyword);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        return baseMapper.selectPage(pageParam, wrapper);
    }
}

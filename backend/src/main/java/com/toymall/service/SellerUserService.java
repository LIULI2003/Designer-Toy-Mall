package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.common.BusinessException;
import com.toymall.common.JwtUtil;
import com.toymall.dto.LoginRequest;
import com.toymall.entity.SellerUser;
import com.toymall.mapper.SellerUserMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SellerUserService extends ServiceImpl<SellerUserMapper, SellerUser> {

    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostConstruct
    public void initSellerUsers() {
        String password = "seller123";
        String encodedPassword = passwordEncoder.encode(password);
        System.out.println("Generated BCrypt hash for '" + password + "': " + encodedPassword);

        LambdaQueryWrapper<SellerUser> wrapper = new LambdaQueryWrapper<SellerUser>().eq(SellerUser::getUsername, "popmart_admin");
        SellerUser existingUser = baseMapper.selectOne(wrapper);

        if (existingUser == null) {
            SellerUser sellerUser = new SellerUser();
            sellerUser.setSellerId(1L);
            sellerUser.setUsername("popmart_admin");
            sellerUser.setPassword(encodedPassword);
            sellerUser.setNickname("POP MART管理员");
            sellerUser.setStatus(1);
            baseMapper.insert(sellerUser);
            System.out.println("Created seller user: popmart_admin with password: " + password);
        } else {
            existingUser.setPassword(encodedPassword);
            baseMapper.updateById(existingUser);
            System.out.println("Updated seller user: popmart_admin password to: " + password);
        }

        LambdaQueryWrapper<SellerUser> wrapper2 = new LambdaQueryWrapper<SellerUser>().eq(SellerUser::getUsername, "dimoo_admin");
        SellerUser dimooUser = baseMapper.selectOne(wrapper2);
        if (dimooUser == null) {
            dimooUser = new SellerUser();
            dimooUser.setSellerId(2L);
            dimooUser.setUsername("dimoo_admin");
            dimooUser.setPassword(encodedPassword);
            dimooUser.setNickname("DIMOO管理员");
            dimooUser.setStatus(1);
            baseMapper.insert(dimooUser);
        } else {
            dimooUser.setPassword(encodedPassword);
            baseMapper.updateById(dimooUser);
        }

        LambdaQueryWrapper<SellerUser> wrapper3 = new LambdaQueryWrapper<SellerUser>().eq(SellerUser::getUsername, "gundam_admin");
        SellerUser gundamUser = baseMapper.selectOne(wrapper3);
        if (gundamUser == null) {
            gundamUser = new SellerUser();
            gundamUser.setSellerId(3L);
            gundamUser.setUsername("gundam_admin");
            gundamUser.setPassword(encodedPassword);
            gundamUser.setNickname("高达管理员");
            gundamUser.setStatus(1);
            baseMapper.insert(gundamUser);
        } else {
            gundamUser.setPassword(encodedPassword);
            baseMapper.updateById(gundamUser);
        }

        LambdaQueryWrapper<SellerUser> wrapper4 = new LambdaQueryWrapper<SellerUser>().eq(SellerUser::getUsername, "halo_admin");
        SellerUser haloUser = baseMapper.selectOne(wrapper4);
        if (haloUser == null) {
            haloUser = new SellerUser();
            haloUser.setSellerId(4L);
            haloUser.setUsername("halo_admin");
            haloUser.setPassword(encodedPassword);
            haloUser.setNickname("Halo管理员");
            haloUser.setStatus(1);
            baseMapper.insert(haloUser);
        } else {
            haloUser.setPassword(encodedPassword);
            baseMapper.updateById(haloUser);
        }

        LambdaQueryWrapper<SellerUser> wrapper5 = new LambdaQueryWrapper<SellerUser>().eq(SellerUser::getUsername, "wmodel_admin");
        SellerUser wmodelUser = baseMapper.selectOne(wrapper5);
        if (wmodelUser == null) {
            wmodelUser = new SellerUser();
            wmodelUser.setSellerId(5L);
            wmodelUser.setUsername("wmodel_admin");
            wmodelUser.setPassword(encodedPassword);
            wmodelUser.setNickname("W高达管理员");
            wmodelUser.setStatus(1);
            baseMapper.insert(wmodelUser);
        } else {
            wmodelUser.setPassword(encodedPassword);
            baseMapper.updateById(wmodelUser);
        }
    }

    public Map<String, Object> login(LoginRequest request) {
        SellerUser sellerUser = baseMapper.selectOne(
            new LambdaQueryWrapper<SellerUser>().eq(SellerUser::getUsername, request.getUsername())
        );

        if (sellerUser == null) {
            throw new BusinessException("商家账号或密码错误");
        }

        if (!passwordEncoder.matches(request.getPassword(), sellerUser.getPassword())) {
            throw new BusinessException("商家账号或密码错误");
        }

        if (sellerUser.getStatus() != null && sellerUser.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        String token = jwtUtil.generateSellerToken(sellerUser.getId(), sellerUser.getSellerId(), sellerUser.getUsername());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("sellerUser", Map.of(
            "id", sellerUser.getId(),
            "sellerId", sellerUser.getSellerId(),
            "username", sellerUser.getUsername(),
            "nickname", sellerUser.getNickname() != null ? sellerUser.getNickname() : sellerUser.getUsername(),
            "avatar", sellerUser.getAvatar() != null ? sellerUser.getAvatar() : ""
        ));

        return result;
    }
}
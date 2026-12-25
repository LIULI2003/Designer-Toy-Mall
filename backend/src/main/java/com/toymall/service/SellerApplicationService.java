package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.common.BusinessException;
import com.toymall.entity.Seller;
import com.toymall.entity.SellerApplication;
import com.toymall.entity.SellerUser;
import com.toymall.mapper.SellerApplicationMapper;
import com.toymall.mapper.SellerMapper;
import com.toymall.mapper.SellerUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SellerApplicationService extends ServiceImpl<SellerApplicationMapper, SellerApplication> {

    private final SellerUserMapper sellerUserMapper;
    private final SellerMapper sellerMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public SellerApplication submitApplication(Long userId, SellerApplication application) {
        if (userId != null) {
            LambdaQueryWrapper<SellerApplication> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SellerApplication::getUserId, userId);
            wrapper.eq(SellerApplication::getStatus, "PENDING");
            if (this.count(wrapper) > 0) {
                throw new BusinessException("您还有待审核的申请，请勿重复提交");
            }

            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SellerApplication::getUserId, userId);
            wrapper.eq(SellerApplication::getStatus, "APPROVED");
            if (this.count(wrapper) > 0) {
                throw new BusinessException("您已经是商家，无需重复申请");
            }
            application.setUserId(userId);
        } else {
            LambdaQueryWrapper<SellerApplication> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SellerApplication::getUsername, application.getUsername());
            wrapper.eq(SellerApplication::getStatus, "PENDING");
            if (this.count(wrapper) > 0) {
                throw new BusinessException("该用户名还有待审核的申请，请勿重复提交");
            }
        }
        application.setStatus("PENDING");
        this.save(application);
        return application;
    }

    public Page<SellerApplication> getApplicationList(String status, String keyword, Integer page, Integer size) {
        Page<SellerApplication> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SellerApplication> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq(SellerApplication::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(SellerApplication::getUsername, keyword)
                    .or().like(SellerApplication::getSellerName, keyword)
                    .or().like(SellerApplication::getBrandName, keyword));
        }
        wrapper.orderByDesc(SellerApplication::getCreatedAt);

        return this.page(pageParam, wrapper);
    }

    @Transactional
    public SellerApplication approveApplication(Long applicationId) {
        SellerApplication application = this.getById(applicationId);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        if (!"PENDING".equals(application.getStatus())) {
            throw new BusinessException("该申请已被处理");
        }

        // 生成6位随机数字密码
        String password = String.valueOf((int)(Math.random() * 900000 + 100000));
        
        application.setStatus("APPROVED");
        application.setPassword(password);
        this.updateById(application);

        Seller seller = new Seller();
        seller.setSellerName(application.getSellerName());
        seller.setBrandName(application.getBrandName());
        seller.setLogo(application.getLogo());
        seller.setStatus(1);
        seller.setCreatedAt(LocalDateTime.now());
        sellerMapper.insert(seller);

        SellerUser sellerUser = new SellerUser();
        sellerUser.setSellerId(seller.getId());
        sellerUser.setUsername(application.getUsername());
        sellerUser.setNickname(application.getSellerName());
        sellerUser.setStatus(1);
        sellerUser.setPassword(passwordEncoder.encode(password));
        sellerUserMapper.insert(sellerUser);

        return application;
    }

    @Transactional
    public SellerApplication rejectApplication(Long applicationId, String reason) {
        SellerApplication application = this.getById(applicationId);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        if (!"PENDING".equals(application.getStatus())) {
            throw new BusinessException("该申请已被处理");
        }

        application.setStatus("REJECTED");
        application.setRejectReason(reason);
        this.updateById(application);

        return application;
    }

    @Transactional
    public SellerApplication generatePassword(Long applicationId) {
        SellerApplication application = this.getById(applicationId);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        if (!"APPROVED".equals(application.getStatus())) {
            throw new BusinessException("只能为已通过的申请生成密码");
        }

        // 生成6位随机数字密码
        String password = String.valueOf((int)(Math.random() * 900000 + 100000));

        application.setPassword(password);
        this.updateById(application);

        // 同时更新对应的商家用户密码
        LambdaQueryWrapper<SellerUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SellerUser::getUsername, application.getUsername());
        SellerUser sellerUser = sellerUserMapper.selectOne(wrapper);
        if (sellerUser != null) {
            sellerUser.setPassword(passwordEncoder.encode(password));
            sellerUserMapper.updateById(sellerUser);
        }

        return application;
    }
}

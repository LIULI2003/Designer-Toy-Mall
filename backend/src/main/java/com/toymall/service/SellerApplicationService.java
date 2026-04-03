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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SellerApplicationService extends ServiceImpl<SellerApplicationMapper, SellerApplication> {

    private final SellerUserMapper sellerUserMapper;
    private final SellerMapper sellerMapper;

    @Transactional
    public SellerApplication submitApplication(Long userId, SellerApplication application) {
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

        application.setStatus("APPROVED");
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
        String tempPassword = UUID.randomUUID().toString().substring(0, 8);
        sellerUser.setPassword(tempPassword);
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
}

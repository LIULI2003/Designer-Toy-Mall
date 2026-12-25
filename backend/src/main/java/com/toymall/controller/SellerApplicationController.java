package com.toymall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toymall.common.Result;
import com.toymall.entity.SellerApplication;
import com.toymall.service.SellerApplicationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/seller-applications")
@RequiredArgsConstructor
public class SellerApplicationController {

    private final SellerApplicationService sellerApplicationService;

    @PostMapping
    public Result<SellerApplication> submitApplication(
            HttpServletRequest request,
            @RequestBody SellerApplication application) {
        Long userId = (Long) request.getAttribute("userId");
        SellerApplication result = sellerApplicationService.submitApplication(userId, application);
        return Result.success(result);
    }

    @GetMapping("/my")
    public Result<SellerApplication> getMyApplication(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.success(null);
        }
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.toymall.entity.SellerApplication>();
        wrapper.eq(com.toymall.entity.SellerApplication::getUserId, userId);
        wrapper.orderByDesc(com.toymall.entity.SellerApplication::getCreatedAt);
        wrapper.last("LIMIT 1");
        SellerApplication application = sellerApplicationService.getOne(wrapper);
        return Result.success(application);
    }

    @GetMapping("/status/{username}")
    public Result<SellerApplication> getApplicationByUsername(@PathVariable String username) {
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.toymall.entity.SellerApplication>();
        wrapper.eq(com.toymall.entity.SellerApplication::getUsername, username);
        wrapper.orderByDesc(com.toymall.entity.SellerApplication::getCreatedAt);
        wrapper.last("LIMIT 1");
        SellerApplication application = sellerApplicationService.getOne(wrapper);
        return Result.success(application);
    }
}

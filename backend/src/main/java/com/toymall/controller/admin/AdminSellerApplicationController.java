package com.toymall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toymall.common.Result;
import com.toymall.entity.SellerApplication;
import com.toymall.service.SellerApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/seller-applications")
@RequiredArgsConstructor
public class AdminSellerApplicationController {

    private final SellerApplicationService sellerApplicationService;

    @GetMapping
    public Result<Page<SellerApplication>> getApplicationList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<SellerApplication> result = sellerApplicationService.getApplicationList(status, keyword, page, size);
        return Result.success(result);
    }

    @PutMapping("/{id}/approve")
    public Result<Void> approveApplication(@PathVariable Long id) {
        sellerApplicationService.approveApplication(id);
        return Result.success(null);
    }

    @PutMapping("/{id}/reject")
    public Result<Void> rejectApplication(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, String> params) {
        String reason = params.get("reason");
        sellerApplicationService.rejectApplication(id, reason);
        return Result.success(null);
    }

    @GetMapping("/counts")
    public Result<java.util.Map<String, Object>> getCounts() {
        var pendingWrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.toymall.entity.SellerApplication>();
        pendingWrapper.eq(com.toymall.entity.SellerApplication::getStatus, "PENDING");
        long pending = sellerApplicationService.count(pendingWrapper);

        var approvedWrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.toymall.entity.SellerApplication>();
        approvedWrapper.eq(com.toymall.entity.SellerApplication::getStatus, "APPROVED");
        long approved = sellerApplicationService.count(approvedWrapper);

        var rejectedWrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.toymall.entity.SellerApplication>();
        rejectedWrapper.eq(com.toymall.entity.SellerApplication::getStatus, "REJECTED");
        long rejected = sellerApplicationService.count(rejectedWrapper);

        java.util.Map<String, Object> counts = new java.util.HashMap<>();
        counts.put("pending", pending);
        counts.put("approved", approved);
        counts.put("rejected", rejected);
        return Result.success(counts);
    }

    @PostMapping("/{id}/generate-password")
    public Result<SellerApplication> generatePassword(@PathVariable Long id) {
        SellerApplication application = sellerApplicationService.generatePassword(id);
        return Result.success(application);
    }
}

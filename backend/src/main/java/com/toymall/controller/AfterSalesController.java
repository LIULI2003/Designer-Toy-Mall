package com.toymall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.toymall.common.Result;
import com.toymall.entity.AfterSales;
import com.toymall.service.AfterSalesService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AfterSalesController {
    
    private final AfterSalesService afterSalesService;
    
    @PostMapping("/after-sales")
    public Result<AfterSales> createAfterSales(HttpServletRequest request, @RequestBody AfterSales afterSales) {
        Long userId = (Long) request.getAttribute("userId");
        AfterSales result = afterSalesService.createAfterSales(userId, afterSales);
        return Result.success(result);
    }
    
    @GetMapping("/after-sales")
    public Result<IPage<AfterSales>> getAfterSalesList(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<AfterSales> list = afterSalesService.getAfterSalesList(userId, status, page, size);
        return Result.success(list);
    }
    
    @PutMapping("/after-sales/cancel/{id}")
    public Result<AfterSales> cancelAfterSales(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        AfterSales result = afterSalesService.cancelAfterSales(userId, id);
        return Result.success(result);
    }
    
    @GetMapping("/admin/after-sales")
    public Result<IPage<AfterSales>> getAdminAfterSalesList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        IPage<AfterSales> list = afterSalesService.getAdminAfterSalesList(status, keyword, page, size);
        return Result.success(list);
    }
    
    @PutMapping("/admin/after-sales/handle")
    public Result<AfterSales> handleAfterSales(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String status = (String) params.get("status");
        String handleRemark = (String) params.get("handleRemark");
        AfterSales result = afterSalesService.handleAfterSales(id, status, handleRemark);
        return Result.success(result);
    }
    
    @DeleteMapping("/admin/after-sales/{id}")
    public Result<Void> deleteAfterSales(@PathVariable Long id) {
        afterSalesService.deleteAfterSales(id);
        return Result.success();
    }
}

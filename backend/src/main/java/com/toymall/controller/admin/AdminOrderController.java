package com.toymall.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.toymall.common.Result;
import com.toymall.entity.Order;
import com.toymall.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {
    
    private final OrderService orderService;
    
    @GetMapping
    public Result<IPage<Order>> getOrderList(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        IPage<Order> list = orderService.getAdminOrderList(status, page, size);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Order> getOrderDetail(@PathVariable Long id) {
        Order order = orderService.getOrderDetailById(id);
        return Result.success(order);
    }
    
    @PostMapping("/{id}/deliver")
    public Result<Order> deliveryOrder(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        String trackingNo = (String) params.get("trackingNo");
        String trackingCompany = (String) params.get("trackingCompany");
        Long warehouseId = params.get("warehouseId") != null ? Long.valueOf(params.get("warehouseId").toString()) : null;
        Order order = orderService.deliveryOrder(id, trackingNo, trackingCompany, warehouseId);
        return Result.success(order);
    }
}

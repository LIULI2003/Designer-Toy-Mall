package com.toymall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.toymall.common.Result;
import com.toymall.entity.Order;
import com.toymall.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderService orderService;
    
    @PostMapping
    public Result<Order> createOrder(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long addressId = Long.valueOf(params.get("addressId").toString());
        String remark = (String) params.get("remark");

        Order order;
        if (params.containsKey("isDirectBuy") && Boolean.TRUE.equals(params.get("isDirectBuy"))) {
            Object itemsObj = params.get("items");
            if (itemsObj instanceof java.util.List) {
                java.util.List<Map<String, Object>> items = (java.util.List<Map<String, Object>>) itemsObj;
                order = orderService.createDirectOrder(userId, addressId, remark, items);
            } else {
                throw new RuntimeException("无效的商品参数");
            }
        } else {
            order = orderService.createOrder(userId, addressId, remark);
        }
        return Result.success(order);
    }

    @GetMapping("/count")
    public Result<Long> getOrderCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        System.out.println("=== getOrderCount called, userId: " + userId + " ===");
        long count = orderService.getUserOrderCount(userId);
        System.out.println("=== order count: " + count + " ===");
        return Result.success(count);
    }

    @GetMapping
    public Result<IPage<Order>> getOrderList(
            HttpServletRequest request,
            @RequestParam(required = false) String status,
            @RequestParam(name = "pageNum", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<Order> list = orderService.getOrderList(userId, status, page, size);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Order> getOrderDetail(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Order order = orderService.getOrderDetail(userId, id);
        return Result.success(order);
    }
    
    @PostMapping("/{id}/cancel")
    public Result<Order> cancelOrder(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        String reason = params.get("reason");
        Order order = orderService.cancelOrder(userId, id, reason);
        return Result.success(order);
    }
    
    @PostMapping("/{id}/pay")
    public Result<Order> payOrder(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        String payType = params.get("payType");
        Order order = orderService.payOrder(userId, id, payType);
        return Result.success(order);
    }
    
    @PostMapping("/{id}/confirm")
    public Result<Order> confirmReceive(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Order order = orderService.confirmReceive(userId, id);
        return Result.success(order);
    }
}

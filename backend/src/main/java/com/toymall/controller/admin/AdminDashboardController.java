package com.toymall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toymall.common.Result;
import com.toymall.entity.AfterSales;
import com.toymall.entity.Order;
import com.toymall.entity.OrderItem;
import com.toymall.entity.Product;
import com.toymall.entity.User;
import com.toymall.mapper.AfterSalesMapper;
import com.toymall.mapper.OrderItemMapper;
import com.toymall.mapper.OrderMapper;
import com.toymall.mapper.ProductMapper;
import com.toymall.mapper.UserMapper;
import com.toymall.service.OrderService;
import com.toymall.service.ProductService;
import com.toymall.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final OrderService orderService;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final AfterSalesMapper afterSalesMapper;

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();

        long productCount = productMapper.selectCount(null);
        long categoryCount = categoryService.list().size();
        long orderCount = orderMapper.selectCount(null);
        long userCount = userMapper.selectCount(null);
        long afterSalesCount = afterSalesMapper.selectCount(null);

        stats.put("productCount", productCount);
        stats.put("categoryCount", categoryCount);
        stats.put("orderCount", orderCount);
        stats.put("userCount", userCount);
        stats.put("afterSalesCount", afterSalesCount);

        return Result.success(stats);
    }

    @GetMapping("/recent-orders")
    public Result<List<Map<String, Object>>> getRecentOrders(@RequestParam(defaultValue = "5") Integer limit) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Order::getCreatedAt);
        wrapper.last("LIMIT " + limit);

        List<Order> orders = orderMapper.selectList(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Order order : orders) {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("id", order.getId());
            orderMap.put("order_no", order.getOrderNo());
            orderMap.put("total_amount", order.getTotalAmount());
            orderMap.put("order_status", order.getOrderStatus());
            orderMap.put("created_at", order.getCreatedAt());

            if (order.getUserId() != null) {
                User user = userMapper.selectById(order.getUserId());
                orderMap.put("username", user != null ? user.getUsername() : "未知用户");
            } else {
                orderMap.put("username", "未知用户");
            }

            result.add(orderMap);
        }

        return Result.success(result);
    }

    @GetMapping("/today-stats")
    public Result<Map<String, Object>> getTodayStats() {
        Map<String, Object> stats = new HashMap<>();

        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime endOfToday = LocalDate.now().plusDays(1).atStartOfDay();

        LambdaQueryWrapper<Order> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.ge(Order::getCreatedAt, startOfToday);
        countWrapper.lt(Order::getCreatedAt, endOfToday);
        long todayOrderCount = orderMapper.selectCount(countWrapper);

        LambdaQueryWrapper<Order> amountWrapper = new LambdaQueryWrapper<>();
        amountWrapper.ge(Order::getCreatedAt, startOfToday);
        amountWrapper.lt(Order::getCreatedAt, endOfToday);
        amountWrapper.in(Order::getOrderStatus, "CONFIRMED", "DELIVERED", "COMPLETED");
        List<Order> paidOrders = orderMapper.selectList(amountWrapper);
        double todaySalesAmount = paidOrders.stream()
                .mapToDouble(order -> order.getPayAmount() != null ? order.getPayAmount().doubleValue() : 0)
                .sum();

        stats.put("orderCount", todayOrderCount);
        stats.put("salesAmount", todaySalesAmount);

        return Result.success(stats);
    }

    @GetMapping("/sales-week")
    public Result<List<Map<String, Object>>> getWeeklySales() {
        List<Map<String, Object>> salesData = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(Order::getCreatedAt, startOfDay);
            wrapper.lt(Order::getCreatedAt, endOfDay);
            wrapper.in(Order::getOrderStatus, "CONFIRMED", "DELIVERED", "COMPLETED");

            List<Order> orders = orderMapper.selectList(wrapper);
            double dayAmount = orders.stream()
                    .mapToDouble(order -> order.getPayAmount() != null ? order.getPayAmount().doubleValue() : 0)
                    .sum();

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.toString());
            dayData.put("amount", dayAmount);
            salesData.add(dayData);
        }

        return Result.success(salesData);
    }

    @GetMapping("/sales-month")
    public Result<List<Map<String, Object>>> getMonthlySales() {
        List<Map<String, Object>> salesData = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 29; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(Order::getCreatedAt, startOfDay);
            wrapper.lt(Order::getCreatedAt, endOfDay);
            wrapper.in(Order::getOrderStatus, "CONFIRMED", "DELIVERED", "COMPLETED");

            List<Order> orders = orderMapper.selectList(wrapper);
            double dayAmount = orders.stream()
                    .mapToDouble(order -> order.getPayAmount() != null ? order.getPayAmount().doubleValue() : 0)
                    .sum();

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.toString());
            dayData.put("amount", dayAmount);
            salesData.add(dayData);
        }

        return Result.success(salesData);
    }

    @GetMapping("/order-status")
    public Result<List<Map<String, Object>>> getOrderStatusDistribution() {
        List<Map<String, Object>> statusData = new ArrayList<>();

        String[] statuses = {"PENDING", "CONFIRMED", "DELIVERED", "COMPLETED", "CANCELLED"};
        for (String status : statuses) {
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Order::getOrderStatus, status);
            long count = orderMapper.selectCount(wrapper);

            Map<String, Object> statusItem = new HashMap<>();
            statusItem.put("status", status);
            statusItem.put("count", count);
            statusData.add(statusItem);
        }

        return Result.success(statusData);
    }

    @GetMapping("/category-sales")
    public Result<List<Map<String, Object>>> getCategorySales() {
        List<Map<String, Object>> categoryData = new ArrayList<>();

        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.in(Order::getOrderStatus, "CONFIRMED", "DELIVERED", "COMPLETED");
        List<Order> paidOrders = orderMapper.selectList(orderWrapper);

        Map<Long, Double> categorySalesMap = new HashMap<>();

        for (Order order : paidOrders) {
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OrderItem::getOrderId, order.getId());
            List<OrderItem> items = orderItemMapper.selectList(itemWrapper);

            for (OrderItem item : items) {
                Product product = productMapper.selectById(item.getProductId());
                if (product != null && product.getCategoryId() != null) {
                    double amount = item.getTotalPrice() != null ? item.getTotalPrice().doubleValue() : 0;
                    categorySalesMap.merge(product.getCategoryId(), amount, Double::sum);
                }
            }
        }

        var categories = categoryService.list();
        for (var category : categories) {
            Map<String, Object> categoryItem = new HashMap<>();
            categoryItem.put("id", category.getId());
            categoryItem.put("name", category.getName());
            categoryItem.put("amount", categorySalesMap.getOrDefault(category.getId(), 0.0));
            categoryData.add(categoryItem);
        }

        return Result.success(categoryData);
    }
}

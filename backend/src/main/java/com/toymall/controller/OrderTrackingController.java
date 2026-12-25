package com.toymall.controller;

import com.toymall.common.Result;
import com.toymall.entity.Order;
import com.toymall.entity.OrderTracking;
import com.toymall.entity.WarehouseAddress;
import com.toymall.service.OrderService;
import com.toymall.service.OrderTrackingService;
import com.toymall.service.TrackingGeneratorService;
import com.toymall.service.WarehouseAddressService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tracking")
@Slf4j
public class OrderTrackingController {

    @Autowired
    private OrderTrackingService orderTrackingService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private WarehouseAddressService warehouseAddressService;

    @Autowired
    private TrackingGeneratorService trackingGeneratorService;

    @GetMapping("/order/{orderId}")
    public Result getByOrderId(@PathVariable Long orderId) {
        log.info("查询订单 {} 的物流轨迹", orderId);
        Result result = orderTrackingService.getByOrderId(orderId);
        log.info("查询结果: {}", result);
        return result;
    }

    @GetMapping("/orderNo/{orderNo}")
    public Result getByOrderNo(@PathVariable String orderNo) {
        return orderTrackingService.getByOrderNo(orderNo);
    }

    @GetMapping("/latest/{orderId}")
    public Result getLatestByOrderId(@PathVariable Long orderId) {
        return orderTrackingService.getLatestByOrderId(orderId);
    }

    @PostMapping("/add")
    public Result addTracking(@RequestBody OrderTracking tracking) {
        return orderTrackingService.addTracking(tracking);
    }

    @PostMapping("/addByOrderNo/{orderNo}")
    public Result addTrackingByOrderNo(@PathVariable String orderNo, @RequestBody OrderTracking tracking) {
        return orderTrackingService.addTrackingByOrderNo(orderNo, tracking);
    }

    @PutMapping("/update")
    public Result updateTracking(@RequestBody OrderTracking tracking) {
        return orderTrackingService.updateTracking(tracking);
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteTracking(@PathVariable Long id) {
        return orderTrackingService.deleteTracking(id);
    }

    /**
     * 手动为订单生成物流轨迹（调试用）
     */
    @PostMapping("/generate/{orderId}")
    public Result generateTracking(@PathVariable Long orderId, @RequestParam(required = false) Long warehouseId) {
        log.info("手动为订单 {} 生成物流轨迹", orderId);

        try {
            Order order = orderService.getOrderDetailById(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }

            // 如果 warehouseId 为空，尝试从订单获取或使用第一个仓库
            if (warehouseId == null) {
                warehouseId = order.getWarehouseId();
            }
            if (warehouseId == null) {
                List<WarehouseAddress> warehouses = warehouseAddressService.getEnabledWarehouseList();
                if (!warehouses.isEmpty()) {
                    warehouseId = warehouses.get(0).getId();
                }
            }

            WarehouseAddress warehouse = null;
            if (warehouseId != null) {
                warehouse = warehouseAddressService.getWarehouseById(warehouseId);
            }

            if (warehouse == null) {
                return Result.error("找不到仓库信息");
            }

            log.info("使用仓库: {}", warehouse);

            List<OrderTracking> trackings = trackingGeneratorService.generateTracking(order, warehouse);
            return Result.success(trackings);
        } catch (Exception e) {
            log.error("生成物流轨迹失败", e);
            return Result.error("生成失败: " + e.getMessage());
        }
    }
}

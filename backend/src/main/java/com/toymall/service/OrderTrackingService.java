package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.toymall.common.Result;
import com.toymall.entity.Order;
import com.toymall.entity.OrderTracking;
import com.toymall.mapper.OrderMapper;
import com.toymall.mapper.OrderTrackingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class OrderTrackingService {

    @Autowired
    private OrderTrackingMapper orderTrackingMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    public Result getByOrderId(Long orderId) {
        LambdaQueryWrapper<OrderTracking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderTracking::getOrderId, orderId)
               .orderByAsc(OrderTracking::getSortOrder)
               .orderByDesc(OrderTracking::getCreatedAt);
        List<OrderTracking> trackings = orderTrackingMapper.selectList(wrapper);
        return Result.success(trackings);
    }
    
    public Result getByOrderNo(String orderNo) {
        LambdaQueryWrapper<OrderTracking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderTracking::getOrderNo, orderNo)
               .orderByAsc(OrderTracking::getSortOrder)
               .orderByDesc(OrderTracking::getCreatedAt);
        List<OrderTracking> trackings = orderTrackingMapper.selectList(wrapper);
        return Result.success(trackings);
    }
    
    @Transactional
    public Result addTracking(OrderTracking tracking) {
        if (tracking.getOrderId() != null) {
            Order order = orderMapper.selectById(tracking.getOrderId());
            if (order != null) {
                tracking.setOrderNo(order.getOrderNo());
                tracking.setTrackingNo(order.getTrackingNo());
            }
        }
        orderTrackingMapper.insert(tracking);
        return Result.success(tracking);
    }
    
    @Transactional
    public Result addTrackingByOrderNo(String orderNo, OrderTracking tracking) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        if (order != null) {
            tracking.setOrderId(order.getId());
            tracking.setOrderNo(orderNo);
            tracking.setTrackingNo(order.getTrackingNo());
            orderTrackingMapper.insert(tracking);
            return Result.success(tracking);
        }
        return Result.error("订单不存在");
    }
    
    @Transactional
    public Result deleteTracking(Long id) {
        orderTrackingMapper.deleteById(id);
        return Result.success();
    }
    
    @Transactional
    public Result updateTracking(OrderTracking tracking) {
        orderTrackingMapper.updateById(tracking);
        return Result.success(tracking);
    }
    
    public Result getLatestByOrderId(Long orderId) {
        LambdaQueryWrapper<OrderTracking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderTracking::getOrderId, orderId)
               .orderByDesc(OrderTracking::getCreatedAt)
               .last("LIMIT 1");
        OrderTracking tracking = orderTrackingMapper.selectOne(wrapper);
        return Result.success(tracking);
    }
}

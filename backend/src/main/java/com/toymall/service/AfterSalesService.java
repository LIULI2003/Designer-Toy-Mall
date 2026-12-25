package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.common.BusinessException;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AfterSalesService extends ServiceImpl<AfterSalesMapper, AfterSales> {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;

   @Transactional
public AfterSales createAfterSales(Long userId, AfterSales afterSales) {    
    Order order = orderMapper.selectById(afterSales.getOrderId());
    if (order == null || !order.getUserId().equals(userId)) {
        throw new BusinessException("订单不存在");
    }

    // 查找订单项获取sellerId
    LambdaQueryWrapper<OrderItem> orderItemWrapper = new LambdaQueryWrapper<>();
    orderItemWrapper.eq(OrderItem::getOrderId, afterSales.getOrderId())
                   .eq(OrderItem::getProductId, afterSales.getProductId());
    OrderItem orderItem = orderItemMapper.selectOne(orderItemWrapper);
    
    Long sellerId = null;
    
    if (orderItem != null) {
        if (orderItem.getSellerId() != null) {
            sellerId = orderItem.getSellerId();
        } else {
            // 尝试从商品信息中获取商家ID
            Product product = productMapper.selectById(afterSales.getProductId());
            if (product != null && product.getSellerId() != null) {
                sellerId = product.getSellerId();
            }
        }
    } else {
        Product product = productMapper.selectById(afterSales.getProductId());
        if (product != null && product.getSellerId() != null) {
            sellerId = product.getSellerId();
        }
    }
    
    if (sellerId != null) {
        afterSales.setSellerId(sellerId);
    }

    afterSales.setAfterSalesNo(generateAfterSalesNo());
    afterSales.setUserId(userId);
    afterSales.setStatus("PENDING");

    baseMapper.insert(afterSales);
    return afterSales;
}

    public Page<AfterSales> getAfterSalesList(Long userId, String status, Integer page, Integer size) {
        Page<AfterSales> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AfterSales> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AfterSales::getUserId, userId);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(AfterSales::getStatus, status);
        }
        wrapper.orderByDesc(AfterSales::getCreatedAt);
        Page<AfterSales> result = baseMapper.selectPage(pageParam, wrapper);

        for (AfterSales as : result.getRecords()) {
            fillProductInfo(as);
            Order order = orderMapper.selectById(as.getOrderId());
            if (order != null) {
                as.setOrderNo(order.getOrderNo());
            }
        }

        return result;
    }

    public Page<AfterSales> getAdminAfterSalesList(String status, String keyword, Integer page, Integer size) {
        Page<AfterSales> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AfterSales> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(AfterSales::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(AfterSales::getAfterSalesNo, keyword).or()
                   .like(AfterSales::getReason, keyword);
        }
        wrapper.orderByDesc(AfterSales::getCreatedAt);
        Page<AfterSales> result = baseMapper.selectPage(pageParam, wrapper);

        for (AfterSales as : result.getRecords()) {
            fillProductInfo(as);
            Order order = orderMapper.selectById(as.getOrderId());
            if (order != null) {
                as.setOrderNo(order.getOrderNo());
                User user = userMapper.selectById(order.getUserId());
                if (user != null) {
                    as.setUserNickname(user.getNickname() != null ? user.getNickname() : user.getUsername());
                    as.setUserAvatar(user.getAvatar());
                }
            }
        }

        return result;
    }

    private void fillProductInfo(AfterSales as) {
        if (as.getProductId() != null) {
            Product product = productMapper.selectById(as.getProductId());
            if (product != null) {
                as.setProductName(product.getName());
                as.setProductImage(product.getImage());
            }
        }
    }

    @Transactional
    public AfterSales cancelAfterSales(Long userId, Long id) {
        AfterSales afterSales = baseMapper.selectById(id);
        if (afterSales == null || !afterSales.getUserId().equals(userId)) {
            throw new BusinessException("售后单不存在");
        }

        if (!"PENDING".equals(afterSales.getStatus())) {
            throw new BusinessException("当前状态无法取消");
        }

        afterSales.setStatus("CANCELLED");
        baseMapper.updateById(afterSales);
        return afterSales;
    }

    @Transactional
    public AfterSales handleAfterSales(Long id, String status, String handleRemark) {
        AfterSales afterSales = baseMapper.selectById(id);
        if (afterSales == null) {
            throw new BusinessException("售后单不存在");
        }

        afterSales.setStatus(status);
        afterSales.setHandleRemark(handleRemark);

        if ("COMPLETED".equals(status)) {
            Order order = orderMapper.selectById(afterSales.getOrderId());
            if (order != null && "COMPLETED".equals(order.getOrderStatus())) {
                order.setOrderStatus("REFUNDED");
                orderMapper.updateById(order);
            }
        }

        baseMapper.updateById(afterSales);
        return afterSales;
    }

    @Transactional
    public void deleteAfterSales(Long id) {
        AfterSales afterSales = baseMapper.selectById(id);
        if (afterSales == null) {
            throw new BusinessException("售后单不存在");
        }

        if (!"CANCELLED".equals(afterSales.getStatus()) && !"REJECTED".equals(afterSales.getStatus())) {
            throw new BusinessException("只有已取消或已拒绝的售后单可以删除");
        }

        baseMapper.deleteById(id);
    }

    private String generateAfterSalesNo() {
        return "AS" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
               + String.format("%04d", (int)(Math.random() * 10000));
    }
}

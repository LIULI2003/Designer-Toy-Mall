package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.common.BusinessException;
import com.toymall.entity.*;
import com.toymall.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService extends ServiceImpl<OrderMapper, Order> {

    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final AddressMapper addressMapper;
    private final UserMapper userMapper;
    private final WarehouseAddressService warehouseAddressService;
    private final TrackingGeneratorService trackingGeneratorService;
    
    @Transactional
    public Order createOrder(Long userId, Long addressId, String remark) {
        LambdaQueryWrapper<Cart> cartWrapper = new LambdaQueryWrapper<>();
        cartWrapper.eq(Cart::getUserId, userId);
        cartWrapper.eq(Cart::getChecked, true);
        List<Cart> carts = cartMapper.selectList(cartWrapper);

        if (carts.isEmpty()) {
            throw new BusinessException("购物车为空");
        }

        return createOrderFromCarts(userId, addressId, remark, carts);
    }

    @Transactional
    public Order createDirectOrder(Long userId, Long addressId, String remark, List<Map<String, Object>> items) {
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setOrderStatus("PENDING");
        order.setPayStatus("UNPAID");
        order.setRemark(remark);

        String fullAddress = address.getProvince() + address.getCity() + address.getDistrict() + address.getAddress();
        order.setConsignee(address.getConsignee());
        order.setConsigneePhone(address.getPhone());
        order.setAddress(fullAddress);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Map<String, Object> item : items) {
            Long productId = Long.valueOf(item.get("productId").toString());
            Integer quantity = Integer.valueOf(item.get("quantity").toString());

            Product product = productMapper.selectById(productId);
            if (product == null || (product.getStatus() != null && !product.getStatus())) {
                throw new BusinessException("商品 " + product.getName() + " 已下架");
            }
            if (product.getStock() < quantity) {
                throw new BusinessException("商品 " + product.getName() + " 库存不足");
            }

            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(itemTotal);

            product.setStock(product.getStock() - quantity);
            productMapper.updateById(product);
        }

        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setCouponAmount(BigDecimal.ZERO);

        baseMapper.insert(order);

        for (Map<String, Object> item : items) {
            Long productId = Long.valueOf(item.get("productId").toString());
            Integer quantity = Integer.valueOf(item.get("quantity").toString());

            Product product = productMapper.selectById(productId);
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setSellerId(product.getSellerId());
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getImage());
            orderItem.setQuantity(quantity);
            orderItem.setPrice(product.getPrice());
            orderItem.setTotalPrice(itemTotal);
            orderItemMapper.insert(orderItem);
        }

        return order;
    }

    private Order createOrderFromCarts(Long userId, Long addressId, String remark, List<Cart> carts) {
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setOrderStatus("PENDING");
        order.setPayStatus("UNPAID");
        order.setRemark(remark);

        String fullAddress = address.getProvince() + address.getCity() + address.getDistrict() + address.getAddress();
        order.setConsignee(address.getConsignee());
        order.setConsigneePhone(address.getPhone());
        order.setAddress(fullAddress);

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal payAmount = BigDecimal.ZERO;

        for (Cart cart : carts) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product == null || (product.getStatus() != null && !product.getStatus())) {
                throw new BusinessException("商品 " + product.getName() + " 已下架");
            }
            if (product.getStock() < cart.getQuantity()) {
                throw new BusinessException("商品 " + product.getName() + " 库存不足");
            }

            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            product.setStock(product.getStock() - cart.getQuantity());
            productMapper.updateById(product);
        }

        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setCouponAmount(BigDecimal.ZERO);

        baseMapper.insert(order);

        for (Cart cart : carts) {
            Product product = productMapper.selectById(cart.getProductId());
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setSellerId(product.getSellerId());
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getImage());
            orderItem.setQuantity(cart.getQuantity());
            orderItem.setPrice(product.getPrice());
            orderItem.setTotalPrice(itemTotal);
            orderItemMapper.insert(orderItem);
        }

        LambdaQueryWrapper<Cart> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(Cart::getUserId, userId);
        deleteWrapper.eq(Cart::getChecked, true);
        cartMapper.delete(deleteWrapper);

        return order;
    }
    
    public Page<Order> getOrderList(Long userId, String status, Integer page, Integer size) {
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Order::getOrderStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedAt);
        
        Page<Order> orderPage = baseMapper.selectPage(pageParam, wrapper);
        
        // 为每个订单加载商品信息
        for (Order order : orderPage.getRecords()) {
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OrderItem::getOrderId, order.getId());
            List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
            order.setOrderItems(items);
        }
        
        return orderPage;
    }
    
    public Order getOrderDetail(Long userId, Long orderId) {
        Order order = baseMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, orderId);
        List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
        order.setOrderItems(items);
        
        return order;
    }
    
    @Transactional
    public Order cancelOrder(Long userId, Long orderId, String reason) {
        Order order = baseMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        
        if (!"PENDING".equals(order.getOrderStatus()) && !"CONFIRMED".equals(order.getOrderStatus())) {
            throw new BusinessException("订单无法取消");
        }
        
        order.setOrderStatus("CANCELLED");
        order.setRemark((order.getRemark() != null ? order.getRemark() + "; " : "") + "取消原因: " + reason);
        
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId);
        List<OrderItem> items = orderItemMapper.selectList(wrapper);
        
        for (OrderItem item : items) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                // 只有已支付的订单取消时才减少销量
                if ("PAID".equals(order.getPayStatus())) {
                    product.setSalesCount(product.getSalesCount() - item.getQuantity());
                }
                productMapper.updateById(product);
            }
        }
        
        baseMapper.updateById(order);
        return order;
    }
    
    @Transactional
    public Order payOrder(Long userId, Long orderId, String payType) {
        Order order = baseMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        
        if (!"UNPAID".equals(order.getPayStatus())) {
            throw new BusinessException("订单已支付");
        }
        
        order.setPayType(payType);
        order.setPayStatus("PAID");
        order.setOrderStatus("CONFIRMED");
        order.setPayTime(LocalDateTime.now());
        
        // 支付成功时才增加销量
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, orderId);
        List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
        for (OrderItem item : items) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                product.setSalesCount(product.getSalesCount() + item.getQuantity());
                productMapper.updateById(product);
            }
        }
        
        baseMapper.updateById(order);
        return order;
    }
    
    @Transactional
    public Order confirmReceive(Long userId, Long orderId) {
        Order order = baseMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        
        if (!"DELIVERED".equals(order.getOrderStatus())) {
            throw new BusinessException("订单未发货");
        }
        
        order.setOrderStatus("COMPLETED");
        order.setReceiveTime(LocalDateTime.now());
        
        baseMapper.updateById(order);
        return order;
    }
    
    private String generateOrderNo() {
        return "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) 
               + String.format("%04d", (int)(Math.random() * 10000));
    }
    
    public Page<Order> getAdminOrderList(String status, Integer page, Integer size) {
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Order::getOrderStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedAt);
        Page<Order> orderPage = baseMapper.selectPage(pageParam, wrapper);

        for (Order order : orderPage.getRecords()) {
            if (order.getUserId() != null) {
                User user = userMapper.selectById(order.getUserId());
                if (user != null) {
                    order.setUsername(user.getUsername());
                    order.setUserAvatar(user.getAvatar());
                }
            }

            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OrderItem::getOrderId, order.getId());
            List<OrderItem> items = orderItemMapper.selectList(itemWrapper);

            List<Map<String, Object>> itemMaps = items.stream().map(item -> {
                Map<String, Object> map = new HashMap<>();
                map.put("productName", item.getProductName());
                map.put("productImage", item.getProductImage());
                map.put("price", item.getPrice());
                map.put("quantity", item.getQuantity());
                map.put("totalPrice", item.getTotalPrice());
                return map;
            }).toList();
            order.setItems(itemMaps);
        }

        return orderPage;
    }
    
    public Order getOrderDetailById(Long orderId) {
        Order order = baseMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, orderId);
        List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
        order.setOrderItems(items);
        
        return order;
    }
    
    @Transactional
    public Order deliveryOrder(Long orderId, String trackingNo, String trackingCompany, Long warehouseId) {
        Order order = baseMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        if (!"CONFIRMED".equals(order.getOrderStatus())) {
            throw new BusinessException("订单状态不正确，无法发货");
        }
        
        order.setOrderStatus("DELIVERED");
        order.setDeliveryTime(LocalDateTime.now());
        order.setTrackingNo(trackingNo);
        order.setTrackingCompany(trackingCompany);
        
        WarehouseAddress warehouse = null;
        if (warehouseId != null) {
            warehouse = warehouseAddressService.getWarehouseById(warehouseId);
            if (warehouse != null) {
                order.setWarehouseId(warehouseId);
                order.setWarehouseName(warehouse.getName());
                order.setWarehouseAddress(warehouse.getProvince() + warehouse.getCity() + warehouse.getAddress());
            }
        }
        
        baseMapper.updateById(order);
        
        // 生成物流轨迹
        if (warehouse != null) {
            trackingGeneratorService.generateTracking(order, warehouse);
        }
        
        return order;
    }
    
    public long getTodayOrderCount() {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Order::getCreatedAt, LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0));
        return baseMapper.selectCount(wrapper);
    }

    public long getUserOrderCount(Long userId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        return baseMapper.selectCount(wrapper);
    }
    
    public double getTodaySalesAmount() {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Order::getCreatedAt, LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0));
        wrapper.in(Order::getOrderStatus, "CONFIRMED", "DELIVERED", "COMPLETED"); // 已支付、已发货、已完成的订单
        List<Order> orders = baseMapper.selectList(wrapper);
        return orders.stream().mapToDouble(order -> order.getPayAmount().doubleValue()).sum();
    }
}

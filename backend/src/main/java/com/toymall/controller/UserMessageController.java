package com.toymall.controller;

import com.toymall.common.Result;
import com.toymall.entity.Order;
import com.toymall.entity.OrderItem;
import com.toymall.entity.Product;
import com.toymall.entity.SellerMessage;
import com.toymall.entity.SellerUser;
import com.toymall.mapper.OrderItemMapper;
import com.toymall.mapper.OrderMapper;
import com.toymall.mapper.ProductMapper;
import com.toymall.mapper.SellerMessageMapper;
import com.toymall.mapper.SellerUserMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Slf4j
public class UserMessageController {

    private final SellerMessageMapper sellerMessageMapper;
    private final ProductMapper productMapper;
    private final SellerUserMapper sellerUserMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    private static final Pattern ORDER_NO_PATTERN = Pattern.compile("【订单咨询】订单号：([A-Z0-9]+)");

    @PostMapping("/to-seller/{productId}")
    public Result<SellerMessage> sendToSeller(
            @PathVariable Long productId,
            @RequestBody Map<String, String> params,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            log.warn("用户未登录，无法发送消息");
            return Result.error(401, "请先登录");
        }

        Long sellerId = null;

        if (productId != null && productId > 0) {
            Product product = productMapper.selectById(productId);
            if (product == null) {
                log.warn("商品不存在, productId={}", productId);
                return Result.error(404, "商品不存在");
            }
            sellerId = product.getSellerId();
            log.info("用户 {} 向商家 {} 咨询商品 {}", userId, sellerId, productId);
        } else if (params.containsKey("sellerId")) {
            sellerId = Long.parseLong(params.get("sellerId"));
            log.info("用户 {} 向商家 {} 发送消息", userId, sellerId);
        }

        if (sellerId == null) {
            log.error("无法确定商家，productId={}, params={}", productId, params);
            return Result.error(400, "无法确定商家");
        }

        SellerMessage message = new SellerMessage();
        message.setSellerId(sellerId);
        message.setUserId(userId);
        message.setSenderType("USER");
        message.setContent(params.get("content"));
        message.setIsRead(0);

        // 如果是订单咨询消息，解析并保存orderId
        String content = params.get("content");
        if (content != null && content.startsWith("【订单咨询】订单号：")) {
            Matcher matcher = ORDER_NO_PATTERN.matcher(content);
            if (matcher.find()) {
                String orderNo = matcher.group(1);
                LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
                orderWrapper.eq(Order::getOrderNo, orderNo);
                Order order = orderMapper.selectOne(orderWrapper);
                if (order != null) {
                    message.setOrderId(order.getId());
                    log.info("订单咨询消息，关联订单: orderId={}, orderNo={}", order.getId(), orderNo);
                }
            }
        }

        sellerMessageMapper.insert(message);

        log.info("消息发送成功, messageId={}, sellerId={}, userId={}, content={}", 
                message.getId(), sellerId, userId, params.get("content"));
        return Result.success(message);
    }

    @GetMapping("/history/{sellerId}")
    public Result<Map<String, Object>> getHistory(
            @PathVariable Long sellerId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            log.warn("用户未登录，无法获取消息历史");
            Map<String, Object> result = new HashMap<>();
            result.put("messages", new ArrayList<>());
            result.put("unreadCount", 0);
            return Result.success(result);
        }

        log.info("用户 {} 获取与商家 {} 的消息历史", userId, sellerId);
        
        LambdaQueryWrapper<SellerMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SellerMessage::getSellerId, sellerId)
               .eq(SellerMessage::getUserId, userId)
               .orderByAsc(SellerMessage::getCreatedAt);

        List<SellerMessage> messages = sellerMessageMapper.selectList(wrapper);
        log.info("获取到 {} 条消息", messages.size());

        // 为每条消息补充订单数据（如果有orderId）
        for (SellerMessage msg : messages) {
            if (msg.getOrderId() != null) {
                try {
                    Order order = orderMapper.selectById(msg.getOrderId());
                    if (order != null) {
                        // 查询订单项
                        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
                        itemWrapper.eq(OrderItem::getOrderId, order.getId());
                        List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
                        order.setOrderItems(orderItems);
                        
                        // 将订单数据设置到消息对象中
                        msg.setOrderData(order);
                    }
                } catch (Exception e) {
                    log.error("获取订单数据失败，orderId={}", msg.getOrderId(), e);
                }
            }
        }

        LambdaQueryWrapper<SellerMessage> unreadWrapper = new LambdaQueryWrapper<>();
        unreadWrapper.eq(SellerMessage::getSellerId, sellerId)
                    .eq(SellerMessage::getUserId, userId)
                    .eq(SellerMessage::getSenderType, "SELLER")
                    .eq(SellerMessage::getIsRead, 0);

        long unreadCount = sellerMessageMapper.selectCount(unreadWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("messages", messages);
        result.put("unreadCount", unreadCount);

        return Result.success(result);
    }

    @PutMapping("/read/{sellerId}")
    public Result<Void> markAsRead(
            @PathVariable Long sellerId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }

        LambdaQueryWrapper<SellerMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SellerMessage::getSellerId, sellerId)
               .eq(SellerMessage::getUserId, userId)
               .eq(SellerMessage::getSenderType, "SELLER")
               .eq(SellerMessage::getIsRead, 0);

        List<SellerMessage> unreadMessages = sellerMessageMapper.selectList(wrapper);
        for (SellerMessage msg : unreadMessages) {
            msg.setIsRead(1);
            sellerMessageMapper.updateById(msg);
        }

        return Result.success(null);
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Object>> getTotalUnreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("count", 0);
            return Result.success(result);
        }

        LambdaQueryWrapper<SellerMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SellerMessage::getUserId, userId)
               .eq(SellerMessage::getSenderType, "SELLER")
               .eq(SellerMessage::getIsRead, 0);

        long count = sellerMessageMapper.selectCount(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }

    @GetMapping("/conversations")
    public Result<List<Map<String, Object>>> getConversations(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.success(new ArrayList<>());
        }

        log.info("用户 {} 获取消息会话列表", userId);

        LambdaQueryWrapper<SellerMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SellerMessage::getUserId, userId);
        wrapper.orderByDesc(SellerMessage::getCreatedAt);
        List<SellerMessage> allMessages = sellerMessageMapper.selectList(wrapper);

        Map<Long, Map<String, Object>> conversationMap = new LinkedHashMap<>();
        for (SellerMessage msg : allMessages) {
            if (!conversationMap.containsKey(msg.getSellerId())) {
                Map<String, Object> conv = new HashMap<>();
                conv.put("sellerId", msg.getSellerId());
                conv.put("lastMessage", msg.getContent());
                conv.put("lastTime", msg.getCreatedAt());
                conv.put("unread", msg.getSenderType().equals("SELLER") && msg.getIsRead() == 0 ? 1 : 0);

                SellerUser seller = sellerUserMapper.selectById(msg.getSellerId());
                if (seller != null) {
                    conv.put("sellerName", seller.getNickname() != null ? seller.getNickname() : seller.getUsername());
                }

                conversationMap.put(msg.getSellerId(), conv);
            } else {
                Map<String, Object> conv = conversationMap.get(msg.getSellerId());
                if (msg.getSenderType().equals("SELLER") && msg.getIsRead() == 0) {
                    conv.put("unread", (int) conv.get("unread") + 1);
                }
            }
        }

        return Result.success(new ArrayList<>(conversationMap.values()));
    }
}
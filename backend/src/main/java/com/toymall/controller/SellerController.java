package com.toymall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toymall.entity.Product;
import com.toymall.entity.Seller;
import com.toymall.entity.SellerMessage;
import com.toymall.mapper.ProductMapper;
import com.toymall.mapper.SellerMapper;
import com.toymall.mapper.SellerMessageMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sellers")
public class SellerController {
    
    private static final Logger log = LoggerFactory.getLogger(SellerController.class);

    @Autowired
    private SellerMapper sellerMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private SellerMessageMapper sellerMessageMapper;

    @Autowired
    private com.toymall.mapper.AfterSalesMapper afterSalesMapper;

    @GetMapping
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        Page<Seller> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Seller> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Seller::getStatus, 1);

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Seller::getSellerName, keyword)
                    .or().like(Seller::getBrandName, keyword));
        }
        wrapper.orderByDesc(Seller::getCreatedAt);
        Page<Seller> result = sellerMapper.selectPage(pageInfo, wrapper);

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "success");
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("pages", result.getPages());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        res.put("data", data);
        return res;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Seller seller = sellerMapper.selectById(id);
        if (seller == null || seller.getStatus() != 1) {
            Map<String, Object> res = new HashMap<>();
            res.put("code", 404);
            res.put("message", "商家不存在");
            return res;
        }

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "success");
        res.put("data", seller);
        return res;
    }

    @GetMapping("/{id}/products")
    public Map<String, Object> getSellerProducts(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Page<Product> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getSellerId, id)
               .eq(Product::getStatus, 1)
               .orderByDesc(Product::getCreatedAt);
        Page<Product> result = productMapper.selectPage(pageInfo, wrapper);

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "success");
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("pages", result.getPages());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        res.put("data", data);
        return res;
    }

    @GetMapping("/messages")
    public Map<String, Object> getMessages(
            HttpServletRequest request,
            @RequestParam(required = false) Long sellerId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        
        log.info("查询商家消息, userId={}, sellerId={}", userId, sellerId);

        Page<SellerMessage> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<SellerMessage> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(SellerMessage::getSellerId, sellerId)
               .eq(SellerMessage::getUserId, userId)
               .orderByDesc(SellerMessage::getCreatedAt);
        Page<SellerMessage> result = sellerMessageMapper.selectPage(pageInfo, wrapper);
        
        log.info("查询结果, 总记录数={}", result.getTotal());

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "success");
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        res.put("data", data);
        return res;
    }

    @PostMapping("/messages")
    public Map<String, Object> sendMessage(HttpServletRequest request, @RequestBody SellerMessage message) {
        Long userId = (Long) request.getAttribute("userId");
        message.setUserId(userId);
        message.setSenderType("USER");
        message.setIsRead(0);
        sellerMessageMapper.insert(message);

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "发送成功");
        return res;
    }

    @GetMapping("/messages/unread")
    public Map<String, Object> getUnreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        LambdaQueryWrapper<SellerMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SellerMessage::getUserId, userId)
               .eq(SellerMessage::getSenderType, "SELLER")
               .eq(SellerMessage::getIsRead, 0);
        long count = sellerMessageMapper.selectCount(wrapper);

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "success");
        res.put("data", count);
        return res;
    }

    @PutMapping("/messages/read")
    public Map<String, Object> markAsRead(@RequestBody Map<String, Object> params) {
        List<Long> ids = (List<Long>) params.get("ids");
        if (ids != null && !ids.isEmpty()) {
            ids.forEach(id -> {
                SellerMessage msg = new SellerMessage();
                msg.setId(id);
                msg.setIsRead(1);
                sellerMessageMapper.updateById(msg);
            });
        }
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "已标记为已读");
        return res;
    }

    @GetMapping("/after-sales")
    public Map<String, Object> getAfterSalesList(
            HttpServletRequest request,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        Page<com.toymall.entity.AfterSales> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<com.toymall.entity.AfterSales> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(com.toymall.entity.AfterSales::getSellerId, sellerId);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(com.toymall.entity.AfterSales::getStatus, status);
        }
        wrapper.orderByDesc(com.toymall.entity.AfterSales::getCreatedAt);
        Page<com.toymall.entity.AfterSales> result = afterSalesMapper.selectPage(pageInfo, wrapper);

        for (com.toymall.entity.AfterSales as : result.getRecords()) {
            if (as.getProductId() != null) {
                Product product = productMapper.selectById(as.getProductId());
                if (product != null) {
                    as.setProductName(product.getName());
                    as.setProductImage(product.getImage());
                }
            }
        }

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("data", result.getRecords());
        res.put("total", result.getTotal());
        res.put("page", result.getCurrent());
        res.put("pageSize", result.getSize());
        return res;
    }

    @GetMapping("/after-sales/counts")
    public Map<String, Object> getAfterSalesCounts(HttpServletRequest request) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        LambdaQueryWrapper<com.toymall.entity.AfterSales> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(com.toymall.entity.AfterSales::getSellerId, sellerId);

        long total = afterSalesMapper.selectCount(wrapper);

        wrapper.eq(com.toymall.entity.AfterSales::getStatus, "PENDING");
        long pending = afterSalesMapper.selectCount(wrapper);

        wrapper.eq(com.toymall.entity.AfterSales::getStatus, "COMPLETED");
        long completed = afterSalesMapper.selectCount(wrapper);

        wrapper.eq(com.toymall.entity.AfterSales::getStatus, "REJECTED");
        long rejected = afterSalesMapper.selectCount(wrapper);

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("data", Map.of(
            "total", total,
            "pending", pending,
            "completed", completed,
            "rejected", rejected
        ));
        return res;
    }

    @PutMapping("/after-sales/{id}/handle")
    public Map<String, Object> handleAfterSales(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        com.toymall.entity.AfterSales afterSales = afterSalesMapper.selectById(id);
        if (afterSales == null || !afterSales.getSellerId().equals(sellerId)) {
            Map<String, Object> res = new HashMap<>();
            res.put("code", 403);
            res.put("message", "无权操作此售后单");
            return res;
        }

        String status = (String) params.get("status");
        String handleRemark = (String) params.get("handleRemark");

        afterSales.setStatus(status);
        afterSales.setHandleRemark(handleRemark);
        afterSalesMapper.updateById(afterSales);

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "处理成功");
        return res;
    }
}
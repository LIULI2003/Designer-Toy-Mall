package com.toymall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toymall.entity.Product;
import com.toymall.entity.Seller;
import com.toymall.entity.SellerMessage;
import com.toymall.mapper.ProductMapper;
import com.toymall.mapper.SellerMapper;
import com.toymall.mapper.SellerMessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/sellers")
public class AdminSellerController {

    @Autowired
    private SellerMapper sellerMapper;

    @Autowired
    private SellerMessageMapper sellerMessageMapper;

    @Autowired
    private ProductMapper productMapper;

    @GetMapping
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<Seller> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Seller> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Seller::getSellerName, keyword)
                   .or()
                   .like(Seller::getBrandName, keyword);
        }
        if (status != null) {
            wrapper.eq(Seller::getStatus, status);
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
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "success");
        res.put("data", seller);
        return res;
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Seller seller) {
        sellerMapper.insert(seller);
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "添加成功");
        return res;
    }

    @PutMapping
    public Map<String, Object> update(@RequestBody Seller seller) {
        sellerMapper.updateById(seller);
        
        // 同步更新该商家下所有商品的品牌信息
        Seller updatedSeller = sellerMapper.selectById(seller.getId());
        if (updatedSeller != null) {
            String brandName = StringUtils.hasText(updatedSeller.getBrandName()) 
                ? updatedSeller.getBrandName() 
                : updatedSeller.getSellerName();
            
            LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Product::getSellerId, updatedSeller.getId());
            List<Product> products = productMapper.selectList(wrapper);
            
            for (Product product : products) {
                product.setBrand(brandName);
                productMapper.updateById(product);
            }
        }
        
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "修改成功");
        return res;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        sellerMapper.deleteById(id);
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "删除成功");
        return res;
    }

    @PutMapping("/status")
    public Map<String, Object> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        Seller seller = new Seller();
        seller.setId(id);
        seller.setStatus(status);
        sellerMapper.updateById(seller);
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "状态更新成功");
        return res;
    }

    @GetMapping("/messages")
    public Map<String, Object> getMessages(
            @RequestParam Long sellerId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Page<SellerMessage> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<SellerMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SellerMessage::getSellerId, sellerId)
               .orderByAsc(SellerMessage::getCreatedAt);
        Page<SellerMessage> result = sellerMessageMapper.selectPage(pageInfo, wrapper);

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
    public Map<String, Object> sendMessage(@RequestBody SellerMessage message) {
        message.setSenderType("ADMIN");
        message.setIsRead(0);
        sellerMessageMapper.insert(message);
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "发送成功");
        return res;
    }

    @GetMapping("/messages/unread")
    public Map<String, Object> getUnreadCount() {
        LambdaQueryWrapper<SellerMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SellerMessage::getSenderType, "SELLER")
               .or()
               .eq(SellerMessage::getSenderType, "USER")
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

    @GetMapping("/brands")
    public Map<String, Object> getBrands() {
        LambdaQueryWrapper<Seller> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Seller::getStatus, 1)
               .select(Seller::getBrandName);
        List<Seller> sellers = sellerMapper.selectList(wrapper);

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "success");
        res.put("data", sellers.stream().map(Seller::getBrandName).distinct().toList());
        return res;
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        long total = sellerMapper.selectCount(null);
        LambdaQueryWrapper<Seller> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.eq(Seller::getStatus, 1);
        long active = sellerMapper.selectCount(activeWrapper);

        LambdaQueryWrapper<Seller> inactiveWrapper = new LambdaQueryWrapper<>();
        inactiveWrapper.eq(Seller::getStatus, 0);
        long inactive = sellerMapper.selectCount(inactiveWrapper);

        LambdaQueryWrapper<SellerMessage> unreadWrapper = new LambdaQueryWrapper<>();
        unreadWrapper.eq(SellerMessage::getSenderType, "SELLER")
                    .eq(SellerMessage::getIsRead, 0);
        long unreadMessages = sellerMessageMapper.selectCount(unreadWrapper);

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("message", "success");
        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        data.put("active", active);
        data.put("inactive", inactive);
        data.put("unreadMessages", unreadMessages);
        res.put("data", data);
        return res;
    }
}
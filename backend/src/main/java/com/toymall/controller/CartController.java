package com.toymall.controller;

import com.toymall.common.Result;
import com.toymall.entity.Cart;
import com.toymall.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    
    private final CartService cartService;
    
    @GetMapping
    public Result<List<Cart>> getCartList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.success(List.of());
        }
        List<Cart> list = cartService.getCartList(userId);
        return Result.success(list);
    }
    
    @PostMapping
    public Result<Cart> addToCart(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        Long productId = Long.valueOf(params.get("productId").toString());
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        Cart cart = cartService.addToCart(userId, productId, quantity);
        return Result.success(cart);
    }
    
    @PutMapping("/quantity")
    public Result<Cart> updateQuantity(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = Long.valueOf(params.get("productId").toString());
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        Cart cart = cartService.updateQuantity(userId, productId, quantity);
        return Result.success(cart);
    }
    
    @PutMapping("/checked")
    public Result<Void> updateChecked(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = Long.valueOf(params.get("productId").toString());
        Boolean checked = Boolean.valueOf(params.get("checked").toString());
        cartService.updateChecked(userId, productId, checked);
        return Result.success();
    }
    
    @DeleteMapping("/{productId}")
    public Result<Void> deleteCartItem(HttpServletRequest request, @PathVariable Long productId) {
        Long userId = (Long) request.getAttribute("userId");
        cartService.deleteCartItem(userId, productId);
        return Result.success();
    }
    
    @DeleteMapping
    public Result<Void> clearCart(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        cartService.clearCart(userId);
        return Result.success();
    }
    
    @PostMapping("/batch")
    public Result<Void> batchDeleteCartItems(HttpServletRequest request, @RequestBody Map<String, List<Integer>> params) {
        Long userId = (Long) request.getAttribute("userId");
        List<Integer> idsInt = params.get("ids");
        List<Long> ids = idsInt.stream().map(Integer::longValue).collect(Collectors.toList());
        cartService.batchDelete(userId, ids);
        return Result.success();
    }
    
    @GetMapping("/total")
    public Result<BigDecimal> calculateTotal(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        BigDecimal total = cartService.calculateTotal(userId);
        return Result.success(total);
    }
}

package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.common.BusinessException;
import com.toymall.entity.Cart;
import com.toymall.entity.Product;
import com.toymall.mapper.CartMapper;
import com.toymall.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService extends ServiceImpl<CartMapper, Cart> {

    private final ProductMapper productMapper;
    private final CartCacheService cartCacheService;
    
    public List<Cart> getCartList(Long userId) {
        List<Cart> cached = cartCacheService.getCartList(userId);
        if (cached != null) {
            return cached;
        }

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        wrapper.orderByDesc(Cart::getCreatedAt);
        List<Cart> carts = baseMapper.selectList(wrapper);

        for (Cart cart : carts) {
            Product product = productMapper.selectById(cart.getProductId());
            cart.setProduct(product);
            
            if (cart.getChecked() == null) {
                cart.setChecked(true);
            }
        }

        if (!carts.isEmpty()) {
            cartCacheService.setCartList(userId, carts);
        }
        return carts;
    }
    
    public Cart addToCart(Long userId, Long productId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null || (product.getStatus() != null && !product.getStatus())) {
            throw new BusinessException("商品不存在");
        }

        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        wrapper.eq(Cart::getProductId, productId);
        Cart existingCart = baseMapper.selectOne(wrapper);

        if (existingCart != null) {
            existingCart.setQuantity(existingCart.getQuantity() + quantity);
            if (existingCart.getQuantity() > product.getStock()) {
                throw new BusinessException("库存不足");
            }
            baseMapper.updateById(existingCart);
            cartCacheService.evictCartList(userId);
            return existingCart;
        }

        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setProductId(productId);
        cart.setQuantity(quantity);
        cart.setChecked(true);
        baseMapper.insert(cart);

        cart.setProduct(product);
        cartCacheService.evictCartList(userId);
        return cart;
    }
    
    public Cart updateQuantity(Long userId, Long productId, Integer quantity) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        wrapper.eq(Cart::getProductId, productId);
        Cart cart = baseMapper.selectOne(wrapper);

        if (cart == null) {
            throw new BusinessException("购物车商品不存在");
        }

        Product product = productMapper.selectById(productId);
        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }

        cart.setQuantity(quantity);
        baseMapper.updateById(cart);

        cart.setProduct(product);
        cartCacheService.evictCartList(userId);
        return cart;
    }
    
    public void updateChecked(Long userId, Long productId, Boolean checked) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        wrapper.eq(Cart::getProductId, productId);
        Cart cart = baseMapper.selectOne(wrapper);

        if (cart != null) {
            cart.setChecked(checked);
            baseMapper.updateById(cart);
            cartCacheService.evictCartList(userId);
        }
    }
    
    @Transactional
    public void deleteCartItem(Long userId, Long productId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        wrapper.eq(Cart::getProductId, productId);
        baseMapper.delete(wrapper);
        cartCacheService.evictCartList(userId);
    }

    @Transactional
    public void clearCart(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        baseMapper.delete(wrapper);
        cartCacheService.evictCartList(userId);
    }

    @Transactional
    public void batchDelete(Long userId, List<Long> productIds) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        wrapper.in(Cart::getProductId, productIds);
        baseMapper.delete(wrapper);
        cartCacheService.evictCartList(userId);
    }
    
    public BigDecimal calculateTotal(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        wrapper.eq(Cart::getChecked, true);
        List<Cart> carts = baseMapper.selectList(wrapper);
        
        BigDecimal total = BigDecimal.ZERO;
        for (Cart cart : carts) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product != null && product.getPrice() != null) {
                total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity())));
            }
        }
        
        return total;
    }
}

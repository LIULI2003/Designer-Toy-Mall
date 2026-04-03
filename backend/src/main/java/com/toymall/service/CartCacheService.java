package com.toymall.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.toymall.entity.Cart;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartCacheService {

    private final RedisService redisService;

    private static final String CART_KEY_PREFIX = "cart:user:";
    private static final long CART_TTL = 60;

    public List<Cart> getCartList(Long userId) {
        return redisService.get(CART_KEY_PREFIX + userId, new TypeReference<List<Cart>>() {});
    }

    public void setCartList(Long userId, List<Cart> carts) {
        redisService.set(CART_KEY_PREFIX + userId, carts, CART_TTL, TimeUnit.MINUTES);
    }

    public void evictCartList(Long userId) {
        redisService.delete(CART_KEY_PREFIX + userId);
    }

    public void evictAllUserCarts() {
        redisService.deleteByPattern(CART_KEY_PREFIX + "*");
    }
}
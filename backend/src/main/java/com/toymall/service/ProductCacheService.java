package com.toymall.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.toymall.entity.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductCacheService {

    private final RedisService redisService;

    private static final String HOT_PRODUCTS_KEY = "product:hot:list";
    private static final String NEW_PRODUCTS_KEY = "product:new:list";
    private static final String RECOMMEND_PRODUCTS_KEY = "product:recommend:list";
    private static final String PRODUCT_DETAIL_KEY_PREFIX = "product:detail:";
    private static final long CACHE_TTL = 30;

    public List<Product> getHotProducts() {
        return redisService.get(HOT_PRODUCTS_KEY, new TypeReference<List<Product>>() {});
    }

    public void setHotProducts(List<Product> products) {
        redisService.set(HOT_PRODUCTS_KEY, products, CACHE_TTL, TimeUnit.MINUTES);
    }

    public void evictHotProducts() {
        redisService.delete(HOT_PRODUCTS_KEY);
    }

    public List<Product> getNewProducts() {
        return redisService.get(NEW_PRODUCTS_KEY, new TypeReference<List<Product>>() {});
    }

    public void setNewProducts(List<Product> products) {
        redisService.set(NEW_PRODUCTS_KEY, products, CACHE_TTL, TimeUnit.MINUTES);
    }

    public void evictNewProducts() {
        redisService.delete(NEW_PRODUCTS_KEY);
    }

    public List<Product> getRecommendProducts() {
        return redisService.get(RECOMMEND_PRODUCTS_KEY, new TypeReference<List<Product>>() {});
    }

    public void setRecommendProducts(List<Product> products) {
        redisService.set(RECOMMEND_PRODUCTS_KEY, products, CACHE_TTL, TimeUnit.MINUTES);
    }

    public void evictRecommendProducts() {
        redisService.delete(RECOMMEND_PRODUCTS_KEY);
    }

    public Product getProductDetail(Long productId) {
        return redisService.get(PRODUCT_DETAIL_KEY_PREFIX + productId, Product.class);
    }

    public void setProductDetail(Long productId, Product product) {
        redisService.set(PRODUCT_DETAIL_KEY_PREFIX + productId, product, CACHE_TTL, TimeUnit.MINUTES);
    }

    public void evictProductDetail(Long productId) {
        redisService.delete(PRODUCT_DETAIL_KEY_PREFIX + productId);
    }

    public void evictAllProductCaches() {
        redisService.deleteByPattern("product:*");
    }
}
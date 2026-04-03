package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.common.BusinessException;
import com.toymall.entity.Favorite;
import com.toymall.entity.Product;
import com.toymall.mapper.FavoriteMapper;
import com.toymall.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteService extends ServiceImpl<FavoriteMapper, Favorite> {
    
    private final ProductMapper productMapper;
    
    public List<Product> getFavoriteList(Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.orderByDesc(Favorite::getCreatedAt);
        List<Favorite> favorites = baseMapper.selectList(wrapper);

        List<Product> products = new ArrayList<>();
        for (Favorite favorite : favorites) {
            Product product = productMapper.selectById(favorite.getProductId());
            if (product != null && (product.getStatus() == null || product.getStatus())) {
                product.setMainImage(product.getImage());
                products.add(product);
            }
        }

        return products;
    }
    
    public Favorite addFavorite(Long userId, Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || (product.getStatus() != null && !product.getStatus())) {
            throw new BusinessException("商品不存在");
        }
        
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getProductId, productId);
        Favorite existing = baseMapper.selectOne(wrapper);
        
        if (existing != null) {
            return existing;
        }
        
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        baseMapper.insert(favorite);
        
        return favorite;
    }
    
    @Transactional
    public void deleteFavorite(Long userId, Long productId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getProductId, productId);
        baseMapper.delete(wrapper);
    }
    
    public boolean checkFavorite(Long userId, Long productId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getProductId, productId);
        return baseMapper.exists(wrapper);
    }
    
    @Transactional
    public void batchAddFavorite(Long userId, List<Long> productIds) {
        for (Long productId : productIds) {
            addFavorite(userId, productId);
        }
    }
}

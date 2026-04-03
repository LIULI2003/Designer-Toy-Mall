package com.toymall.controller;

import com.toymall.common.Result;
import com.toymall.entity.Favorite;
import com.toymall.entity.Product;
import com.toymall.service.FavoriteService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {
    
    private final FavoriteService favoriteService;
    
    @GetMapping
    public Result<List<Product>> getFavoriteList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Product> list = favoriteService.getFavoriteList(userId);
        return Result.success(list);
    }
    
    @PostMapping
    public Result<Favorite> addFavorite(HttpServletRequest request, @RequestBody Map<String, Long> params) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        Long productId = params.get("productId");
        Favorite favorite = favoriteService.addFavorite(userId, productId);
        return Result.success(favorite);
    }
    
    @DeleteMapping
    public Result<Void> deleteFavorite(HttpServletRequest request, @RequestBody Map<String, Long> params) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        Long productId = params.get("productId");
        favoriteService.deleteFavorite(userId, productId);
        return Result.success();
    }
    
    @GetMapping("/check")
    public Result<Boolean> checkFavorite(HttpServletRequest request, @RequestParam Long productId) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.success(false);
        }
        boolean isFavorite = favoriteService.checkFavorite(userId, productId);
        return Result.success(isFavorite);
    }
    
    @PostMapping("/batch")
    public Result<Void> batchAddFavorite(HttpServletRequest request, @RequestBody Map<String, List<Integer>> params) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        List<Integer> productIdsInt = params.get("productIds");
        List<Long> productIds = productIdsInt.stream().map(Integer::longValue).collect(Collectors.toList());
        favoriteService.batchAddFavorite(userId, productIds);
        return Result.success();
    }
}

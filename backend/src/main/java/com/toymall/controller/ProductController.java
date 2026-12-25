package com.toymall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toymall.common.Result;
import com.toymall.entity.Product;
import com.toymall.entity.ProductReview;
import com.toymall.entity.User;
import com.toymall.mapper.ProductReviewMapper;
import com.toymall.mapper.UserMapper;
import com.toymall.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductReviewMapper productReviewMapper;
    private final UserMapper userMapper;

    @GetMapping("/products")
    public Result<IPage<Product>> getProductList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId1,
            @RequestParam(required = false) Long categoryId2,
            @RequestParam(required = false) String sortBy) {
        IPage<Product> list = productService.getProductList(page, size, keyword, categoryId1, categoryId2, sortBy);
        return Result.success(list);
    }
    
    @GetMapping("/products/{id}")
    public Result<Product> getProductDetail(@PathVariable Long id) {
        Product product = productService.getProductDetail(id);
        return Result.success(product);
    }
    
    @GetMapping("/products/hot")
    public Result<List<Product>> getHotProducts(@RequestParam(defaultValue = "10") Integer limit) {
        List<Product> list = productService.getHotProducts(limit);
        return Result.success(list);
    }
    
    @GetMapping("/products/new")
    public Result<List<Product>> getNewProducts(@RequestParam(defaultValue = "10") Integer limit) {
        List<Product> list = productService.getNewProducts(limit);
        return Result.success(list);
    }
    
    @GetMapping("/products/recommend")
    public Result<List<Product>> getRecommendProducts(@RequestParam(defaultValue = "10") Integer limit) {
        List<Product> list = productService.getRecommendProducts(limit);
        return Result.success(list);
    }

    @GetMapping("/products/{id}/related")
    public Result<List<Product>> getRelatedProducts(@PathVariable Long id) {
        List<Product> list = productService.getRelatedProducts(id, 8);
        return Result.success(list);
    }

    @GetMapping("/products/{id}/reviews")
    public Result<Map<String, Object>> getProductReviews(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("userId");
        Page<ProductReview> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<ProductReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductReview::getProductId, id);
        wrapper.eq(ProductReview::getIsShow, 1);
        wrapper.orderByDesc(ProductReview::getCreatedAt);
        Page<ProductReview> result = productReviewMapper.selectPage(pageInfo, wrapper);

        for (ProductReview review : result.getRecords()) {
            User user = userMapper.selectById(review.getUserId());
            if (user != null) {
                review.setUsername(user.getNickname() != null ? user.getNickname() : user.getUsername());
                review.setAvatar(user.getAvatar());
            }
            if (currentUserId != null && currentUserId.equals(review.getUserId())) {
                review.setIsOwner(true);
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("pages", result.getPages());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());

        return Result.success(data);
    }

    @PostMapping("/products/{id}/reviews")
    public Result<ProductReview> createReview(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }

        ProductReview review = new ProductReview();
        review.setProductId(id);
        review.setUserId(userId);

        Object ratingObj = params.get("rating");
        if (ratingObj instanceof Double) {
            review.setRating(((Double) ratingObj).intValue());
        } else if (ratingObj instanceof Integer) {
            review.setRating((Integer) ratingObj);
        } else if (ratingObj instanceof Number) {
            review.setRating(((Number) ratingObj).intValue());
        }

        review.setContent((String) params.get("content"));
        review.setImages((String) params.get("images"));
        review.setIsShow(1);
        productReviewMapper.insert(review);

        return Result.success(review);
    }

    @DeleteMapping("/products/reviews/{reviewId}")
    public Result<Void> deleteReview(
            @PathVariable Long reviewId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }

        ProductReview review = productReviewMapper.selectById(reviewId);
        if (review == null) {
            return Result.error(404, "评价不存在");
        }

        if (!review.getUserId().equals(userId)) {
            return Result.error(403, "只能删除自己的评价");
        }

        productReviewMapper.deleteById(reviewId);
        return Result.success(null);
    }
}

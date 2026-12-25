package com.toymall.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.toymall.common.BusinessException;
import com.toymall.common.Result;
import com.toymall.entity.Product;
import com.toymall.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {
    
    private final ProductService productService;
    
    @GetMapping
    public Result<IPage<Product>> getProductList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean status) {
        IPage<Product> list = productService.getAdminProductList(page, size, keyword, categoryId, status);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Product> getProductDetail(@PathVariable Long id) {
        Product product = productService.getProductDetail(id);
        return Result.success(product);
    }
    
    @PostMapping
    public Result<Product> createProduct(@RequestBody Product product) {
        Product result = productService.createProduct(product);
        return Result.success(result);
    }
    
    @PutMapping("/{id}")
    public Result<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        Product result = productService.updateProduct(id, product);
        return Result.success(result);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return Result.success();
    }
    
    @PutMapping("/status")
    public Result<Void> updateProductStatus(@RequestBody Map<String, Object> params) {
        Long productId = Long.valueOf(params.get("productId").toString());
        
        Object statusObj = params.get("status");
        Boolean status;
        if (statusObj instanceof Boolean) {
            status = (Boolean) statusObj;
        } else if (statusObj instanceof Integer) {
            status = ((Integer) statusObj) == 1;
        } else if (statusObj instanceof String) {
            status = "1".equals(statusObj) || "true".equalsIgnoreCase((String) statusObj);
        } else {
            status = false;
        }
        
        Product product = productService.getById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        product.setStatus(status);
        productService.updateById(product);
        return Result.success();
    }
}

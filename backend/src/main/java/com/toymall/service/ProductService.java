package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.common.BusinessException;
import com.toymall.entity.Category;
import com.toymall.entity.Product;
import com.toymall.entity.Seller;
import com.toymall.mapper.ProductMapper;
import com.toymall.mapper.SellerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService extends ServiceImpl<ProductMapper, Product> {

    private final CategoryService categoryService;
    private final SellerMapper sellerMapper;
    private final ProductCacheService productCacheService;
    private final AiSearchService aiSearchService;
    private final ProductKnowledgeBaseService knowledgeBaseService;

    public IPage<Product> getProductList(Integer page, Integer size, String keyword, Long categoryId1, Long categoryId2, String sortBy) {
        Page<Product> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Product::getStatus, true);

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Product::getName, keyword);
        }

        if (categoryId2 != null) {
            wrapper.eq(Product::getCategoryId, categoryId2);
        } else if (categoryId1 != null) {
            List<Category> children = categoryService.getChildrenCategories(categoryId1);
            if (children.isEmpty()) {
                wrapper.eq(Product::getCategoryId, categoryId1);
            } else {
                List<Long> categoryIds = children.stream()
                    .map(Category::getId)
                    .collect(Collectors.toList());
                wrapper.in(Product::getCategoryId, categoryIds);
            }
        }

        if ("sales".equals(sortBy)) {
            wrapper.orderByDesc(Product::getSalesCount);
        } else if ("price_asc".equals(sortBy)) {
            wrapper.orderByAsc(Product::getPrice);
        } else if ("price_desc".equals(sortBy)) {
            wrapper.orderByDesc(Product::getPrice);
        } else {
            wrapper.orderByDesc(Product::getCreatedAt);
        }

        IPage<Product> result = baseMapper.selectPage(pageParam, wrapper);
        result.getRecords().forEach(p -> {
            p.setMainImage(p.getImage());
            fillSellerAndBrandInfo(p);
        });
        return result;
    }
    
    public Product getProductDetail(Long id) {
        Product cached = productCacheService.getProductDetail(id);
        if (cached != null) {
            return cached;
        }

        Product product = baseMapper.selectById(id);
        if (product == null || (product.getStatus() != null && !product.getStatus())) {
            throw new BusinessException("商品不存在");
        }
        product.setMainImage(product.getImage());
        fillSellerAndBrandInfo(product);

        productCacheService.setProductDetail(id, product);
        return product;
    }

    private void fillSellerAndBrandInfo(Product product) {
        if (product.getSellerId() != null) {
            Seller seller = sellerMapper.selectById(product.getSellerId());
            if (seller != null) {
                product.setSellerName(seller.getSellerName());
                product.setSellerAvatar(seller.getLogo());
                String brandName = StringUtils.hasText(seller.getBrandName()) 
                    ? seller.getBrandName() 
                    : seller.getSellerName();
                product.setBrand(brandName);
            }
        }
    }
    
    public List<Product> getHotProducts(Integer limit) {
        List<Product> cached = productCacheService.getHotProducts();
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, true);
        wrapper.eq(Product::getIsHot, true);
        wrapper.orderByDesc(Product::getSalesCount);
        wrapper.last("LIMIT " + limit);
        List<Product> list = baseMapper.selectList(wrapper);
        list.forEach(p -> {
            p.setMainImage(p.getImage());
            fillSellerAndBrandInfo(p);
        });

        if (!list.isEmpty()) {
            productCacheService.setHotProducts(list);
        }
        return list;
    }

    public List<Product> getNewProducts(Integer limit) {
        List<Product> cached = productCacheService.getNewProducts();
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, true);
        wrapper.eq(Product::getIsNew, true);
        wrapper.orderByDesc(Product::getCreatedAt);
        wrapper.last("LIMIT " + limit);
        List<Product> list = baseMapper.selectList(wrapper);
        list.forEach(p -> {
            p.setMainImage(p.getImage());
            fillSellerAndBrandInfo(p);
        });

        if (!list.isEmpty()) {
            productCacheService.setNewProducts(list);
        }
        return list;
    }

    public List<Product> getRecommendProducts(Integer limit) {
        List<Product> cached = productCacheService.getRecommendProducts();
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, true);
        wrapper.eq(Product::getIsRecommend, true);
        wrapper.orderByDesc(Product::getSalesCount);
        wrapper.last("LIMIT " + limit);
        List<Product> list = baseMapper.selectList(wrapper);
        list.forEach(p -> {
            p.setMainImage(p.getImage());
            fillSellerAndBrandInfo(p);
        });

        if (!list.isEmpty()) {
            productCacheService.setRecommendProducts(list);
        }
        return list;
    }
    
    public Product createProduct(Product product) {
        syncBrandWithSeller(product);
        // 兼容mainImage和image两个字段
        if (product.getMainImage() != null) {
            product.setImage(product.getMainImage());
        }
        baseMapper.insert(product);
        product.setMainImage(product.getImage());
        productCacheService.evictAllProductCaches();
        aiSearchService.evictIndex();
        knowledgeBaseService.rebuild();
        return product;
    }
    
    public Product updateProduct(Long id, Product product) {
        Product existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("商品不存在");
        }

        if (StringUtils.hasText(product.getName())) {
            existing.setName(product.getName());
        }
        if (product.getDescription() != null) {
            existing.setDescription(product.getDescription());
        }
        if (product.getPrice() != null) {
            existing.setPrice(product.getPrice());
        }
        if (product.getOriginalPrice() != null) {
            existing.setOriginalPrice(product.getOriginalPrice());
        }
        if (product.getStock() != null) {
            existing.setStock(product.getStock());
        }
        // 兼容mainImage和image两个字段
        if (StringUtils.hasText(product.getMainImage())) {
            existing.setImage(product.getMainImage());
        } else if (StringUtils.hasText(product.getImage())) {
            existing.setImage(product.getImage());
        }
        if (StringUtils.hasText(product.getImages())) {
            existing.setImages(product.getImages());
        }
        if (product.getCategoryId() != null) {
            existing.setCategoryId(product.getCategoryId());
        }
        if (product.getIsHot() != null) {
            existing.setIsHot(product.getIsHot());
        }
        if (product.getIsNew() != null) {
            existing.setIsNew(product.getIsNew());
        }
        if (product.getIsRecommend() != null) {
            existing.setIsRecommend(product.getIsRecommend());
        }
        if (product.getStatus() != null) {
            existing.setStatus(product.getStatus());
        }
        if (product.getSellerId() != null) {
            existing.setSellerId(product.getSellerId());
        }

        syncBrandWithSeller(existing);

        baseMapper.updateById(existing);
        existing.setMainImage(existing.getImage());
        productCacheService.evictAllProductCaches();
        aiSearchService.evictIndex();
        knowledgeBaseService.rebuild();
        productCacheService.evictProductDetail(id);
        return existing;
    }

    private void syncBrandWithSeller(Product product) {
        if (product.getSellerId() != null) {
            Seller seller = sellerMapper.selectById(product.getSellerId());
            if (seller != null) {
                String brandName = StringUtils.hasText(seller.getBrandName()) 
                    ? seller.getBrandName() 
                    : seller.getSellerName();
                product.setBrand(brandName);
            }
        }
    }
    
    public void deleteProduct(Long id) {
        Product product = baseMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        baseMapper.deleteById(id);
        productCacheService.evictAllProductCaches();
        aiSearchService.evictIndex();
        knowledgeBaseService.rebuild();
        productCacheService.evictProductDetail(id);
    }
    
    public IPage<Product> getAdminProductList(Integer page, Integer size, String keyword, Long categoryId, Boolean status) {
        Page<Product> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Product::getName, keyword);
        }

        if (categoryId != null) {
            List<Category> children = categoryService.getChildrenCategories(categoryId);
            if (children.isEmpty()) {
                wrapper.eq(Product::getCategoryId, categoryId);
            } else {
                List<Long> categoryIds = children.stream()
                    .map(Category::getId)
                    .collect(Collectors.toList());
                wrapper.in(Product::getCategoryId, categoryIds);
            }
        }

        wrapper.orderByDesc(Product::getCreatedAt);

        IPage<Product> result = baseMapper.selectPage(pageParam, wrapper);
        result.getRecords().forEach(p -> p.setMainImage(p.getImage()));
        return result;
    }
    
    public Product getById(Long id) {
        return baseMapper.selectById(id);
    }

    public List<Product> getRelatedProducts(Long productId, int limit) {
        Product product = baseMapper.selectById(productId);
        if (product == null) {
            return List.of();
        }

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, true);
        wrapper.ne(Product::getId, productId);
        
        if (product.getCategoryId() != null) {
            wrapper.eq(Product::getCategoryId, product.getCategoryId());
        }
        
        wrapper.orderByDesc(Product::getSalesCount);
        wrapper.last("LIMIT " + limit);
        
        List<Product> list = baseMapper.selectList(wrapper);
        list.forEach(p -> {
            p.setMainImage(p.getImage());
            fillSellerAndBrandInfo(p);
        });
        
        return list;
    }
}

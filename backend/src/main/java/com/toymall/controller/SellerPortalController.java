package com.toymall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toymall.common.Result;
import com.toymall.entity.Order;
import com.toymall.entity.OrderItem;
import com.toymall.entity.Product;
import com.toymall.entity.Seller;
import com.toymall.mapper.OrderItemMapper;
import com.toymall.mapper.OrderMapper;
import com.toymall.mapper.ProductMapper;
import com.toymall.mapper.SellerMapper;
import com.toymall.mapper.ProductReviewMapper;
import com.toymall.mapper.SellerMessageMapper;
import com.toymall.mapper.UserMapper;
import com.toymall.mapper.CategoryMapper;
import com.toymall.entity.Category;
import com.toymall.entity.ProductReview;
import com.toymall.entity.SellerMessage;
import com.toymall.entity.User;
import com.toymall.entity.AfterSales;
import com.toymall.service.OrderService;
import com.toymall.service.ProductService;
import com.toymall.mapper.AfterSalesMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/seller")
@RequiredArgsConstructor
@Slf4j
public class SellerPortalController {

    private final ProductMapper productMapper;
    private final ProductService productService;
    private final OrderService orderService;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final SellerMapper sellerMapper;
    private final ProductReviewMapper productReviewMapper;
    private final SellerMessageMapper sellerMessageMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final AfterSalesMapper afterSalesMapper;

    @GetMapping("/info")
    public Result<Map<String, Object>> getSellerInfo(HttpServletRequest request) {
        Long sellerId = (Long) request.getAttribute("sellerId");
        Seller seller = sellerMapper.selectById(sellerId);

        Map<String, Object> data = new HashMap<>();
        data.put("id", seller.getId());
        data.put("sellerName", seller.getSellerName());
        data.put("brandName", seller.getBrandName());
        data.put("logo", seller.getLogo());
        data.put("description", seller.getDescription());

        return Result.success(data);
    }

    @GetMapping("/products")
    public Result<Map<String, Object>> getProducts(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        Page<Product> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getSellerId, sellerId);

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getName, keyword);
        }

        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }

        wrapper.orderByDesc(Product::getCreatedAt);
        Page<Product> result = productMapper.selectPage(pageInfo, wrapper);

        // 设置每个商品的mainImage字段
        for (Product product : result.getRecords()) {
            product.setMainImage(product.getImage());
        }

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("pages", result.getPages());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());

        return Result.success(data);
    }

    @PostMapping("/products")
    public Result<Product> createProduct(HttpServletRequest request, @RequestBody Product product) {
        Long sellerId = (Long) request.getAttribute("sellerId");
        product.setSellerId(sellerId);
        product.setStatus(true);
        
        // 兼容前端传的是mainImage字段，映射到数据库image字段
        if (product.getMainImage() != null) {
            product.setImage(product.getMainImage());
        }
        
        productMapper.insert(product);
        
        // 设置返回的mainImage字段
        product.setMainImage(product.getImage());
        return Result.success(product);
    }

    @PutMapping("/products/{id}")
    public Result<Product> updateProduct(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestBody Product product) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        Product existing = productMapper.selectById(id);
        if (existing == null || !existing.getSellerId().equals(sellerId)) {
            return Result.error(403, "无权操作此商品");
        }

        if (product.getName() != null) existing.setName(product.getName());
        if (product.getDescription() != null) existing.setDescription(product.getDescription());
        if (product.getPrice() != null) existing.setPrice(product.getPrice());
        if (product.getOriginalPrice() != null) existing.setOriginalPrice(product.getOriginalPrice());
        if (product.getStock() != null) existing.setStock(product.getStock());
        // 兼容mainImage和image两个字段
        if (product.getMainImage() != null) {
            existing.setImage(product.getMainImage());
        } else if (product.getImage() != null) {
            existing.setImage(product.getImage());
        }
        if (product.getImages() != null) existing.setImages(product.getImages());
        if (product.getCategoryId() != null) existing.setCategoryId(product.getCategoryId());
        if (product.getIsHot() != null) existing.setIsHot(product.getIsHot());
        if (product.getIsNew() != null) existing.setIsNew(product.getIsNew());
        if (product.getIsRecommend() != null) existing.setIsRecommend(product.getIsRecommend());
        if (product.getStatus() != null) existing.setStatus(product.getStatus());
        if (product.getBrand() != null) existing.setBrand(product.getBrand());

        productMapper.updateById(existing);
        existing.setMainImage(existing.getImage());
        return Result.success(existing);
    }

    @DeleteMapping("/products/{id}")
    public Result<Void> deleteProduct(HttpServletRequest request, @PathVariable Long id) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        Product existing = productMapper.selectById(id);
        if (existing == null || !existing.getSellerId().equals(sellerId)) {
            return Result.error(403, "无权操作此商品");
        }

        productMapper.deleteById(id);
        return Result.success(null);
    }

    @PutMapping("/products/{id}/status")
    public Result<Void> toggleProductStatus(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        Product existing = productMapper.selectById(id);
        if (existing == null || !existing.getSellerId().equals(sellerId)) {
            return Result.error(403, "无权操作此商品");
        }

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
        existing.setStatus(status);
        productMapper.updateById(existing);
        return Result.success(null);
    }

    @GetMapping("/orders")
    public Result<Map<String, Object>> getOrders(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        List<Long> productIds = productMapper.selectList(
            new LambdaQueryWrapper<Product>().eq(Product::getSellerId, sellerId)
        ).stream().map(Product::getId).collect(Collectors.toList());

        if (productIds.isEmpty()) {
            Map<String, Object> data = new HashMap<>();
            data.put("records", List.of());
            data.put("total", 0L);
            return Result.success(data);
        }

        List<Long> orderIds = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().in(OrderItem::getProductId, productIds)
        ).stream().map(OrderItem::getOrderId).distinct().collect(Collectors.toList());

        if (orderIds.isEmpty()) {
            Map<String, Object> data = new HashMap<>();
            data.put("records", List.of());
            data.put("total", 0L);
            return Result.success(data);
        }

        Page<Order> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Order::getId, orderIds);

        if (status != null && !status.isEmpty()) {
            wrapper.eq(Order::getOrderStatus, status);
        }

        wrapper.orderByDesc(Order::getCreatedAt);
        Page<Order> result = orderMapper.selectPage(pageInfo, wrapper);

        for (Order order : result.getRecords()) {
            List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                    .eq(OrderItem::getOrderId, order.getId())
                    .in(OrderItem::getProductId, productIds)
            );
            order.setOrderItems(items);

            List<Map<String, Object>> itemMaps = items.stream().map(item -> {
                Map<String, Object> map = new HashMap<>();
                map.put("productName", item.getProductName());
                map.put("productImage", item.getProductImage());
                map.put("price", item.getPrice());
                map.put("quantity", item.getQuantity());
                map.put("totalPrice", item.getTotalPrice());
                return map;
            }).toList();
            order.setItems(itemMaps);

            if (order.getUserId() != null) {
                User user = userMapper.selectById(order.getUserId());
                if (user != null) {
                    order.setUsername(user.getUsername());
                    order.setUserAvatar(user.getAvatar());
                }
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

    @PutMapping("/orders/{id}/status")
    public Result<Void> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        String status = (String) params.get("status");

        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error(404, "订单不存在");
        }

        order.setOrderStatus(status);
        orderMapper.updateById(order);
        return Result.success(null);
    }

    @PostMapping("/orders/{id}/deliver")
    public Result<Order> deliveryOrder(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        String trackingNo = (String) params.get("trackingNo");
        String trackingCompany = (String) params.get("trackingCompany");
        Long warehouseId = params.get("warehouseId") != null ? Long.valueOf(params.get("warehouseId").toString()) : null;
        Order order = orderService.deliveryOrder(id, trackingNo, trackingCompany, warehouseId);
        return Result.success(order);
    }

    @GetMapping("/dashboard/stats")
    public Result<Map<String, Object>> getDashboardStats(HttpServletRequest request) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        List<Product> products = productMapper.selectList(
            new LambdaQueryWrapper<Product>().eq(Product::getSellerId, sellerId)
        );
        long productCount = products.size();

        long soldCount = products.stream()
            .mapToLong(p -> p.getSalesCount() != null ? p.getSalesCount() : 0)
            .sum();

        BigDecimal totalSales = products.stream()
            .map(p -> {
                if (p.getPrice() != null && p.getSalesCount() != null) {
                    return p.getPrice().multiply(BigDecimal.valueOf(p.getSalesCount()));
                }
                return BigDecimal.ZERO;
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Long> productIds = products.stream().map(Product::getId).collect(Collectors.toList());
        long orderCount = 0;
        if (!productIds.isEmpty()) {
            List<Long> orderIds = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().in(OrderItem::getProductId, productIds)
            ).stream().map(OrderItem::getOrderId).distinct().collect(Collectors.toList());
            orderCount = orderIds.size();
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("productCount", productCount);
        stats.put("soldCount", soldCount);
        stats.put("totalSales", totalSales);
        stats.put("orderCount", orderCount);

        return Result.success(stats);
    }

    @GetMapping("/dashboard/databoard")
    public Result<Map<String, Object>> getDataBoardStats(HttpServletRequest request) {
        Long sellerId = (Long) request.getAttribute("sellerId");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        LocalDateTime startOfWeek = now.toLocalDate().minusDays(7).atStartOfDay();
        LocalDateTime startOfMonth = now.toLocalDate().withDayOfMonth(1).atStartOfDay();

        List<Product> products = productMapper.selectList(
            new LambdaQueryWrapper<Product>().eq(Product::getSellerId, sellerId)
        );
        List<Long> productIds = products.stream().map(Product::getId).collect(Collectors.toList());

        Map<String, Object> stats = new HashMap<>();

        long productCount = products.size();
        long soldCount = products.stream().mapToLong(p -> p.getSalesCount() != null ? p.getSalesCount() : 0).sum();

        List<Order> allOrders = new ArrayList<>();
        List<Order> paidOrders = new ArrayList<>();
        if (!productIds.isEmpty()) {
            List<Long> orderIds = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().in(OrderItem::getProductId, productIds)
            ).stream().map(OrderItem::getOrderId).distinct().collect(Collectors.toList());

            if (!orderIds.isEmpty()) {
                allOrders = orderMapper.selectList(
                    new LambdaQueryWrapper<Order>().in(Order::getId, orderIds)
                );
                paidOrders = allOrders.stream()
                    .filter(o -> o.getOrderStatus() != null &&
                        (o.getOrderStatus().equals("CONFIRMED") ||
                         o.getOrderStatus().equals("DELIVERED") ||
                         o.getOrderStatus().equals("COMPLETED")))
                    .collect(Collectors.toList());
            }
        }

        BigDecimal totalSales = paidOrders.stream()
            .map(o -> o.getPayAmount() != null ? o.getPayAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalOrderCount = allOrders.size();
        long pendingOrderCount = allOrders.stream().filter(o -> "CONFIRMED".equals(o.getOrderStatus())).count();
        long deliveredOrderCount = allOrders.stream().filter(o -> "DELIVERED".equals(o.getOrderStatus())).count();
        long completedOrderCount = paidOrders.stream().filter(o -> "COMPLETED".equals(o.getOrderStatus())).count();
        long cancelledOrderCount = allOrders.stream().filter(o -> "CANCELLED".equals(o.getOrderStatus())).count();
        long todayOrderCount = allOrders.stream().filter(o -> o.getCreatedAt() != null && o.getCreatedAt().isAfter(startOfDay)).count();

        BigDecimal todaySales = allOrders.stream()
            .filter(o -> o.getCreatedAt() != null && o.getCreatedAt().isAfter(startOfDay))
            .map(o -> o.getPayAmount() != null ? o.getPayAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        long lowStockCount = products.stream().filter(p -> p.getStock() != null && p.getStock() < 10).count();

        long reviewCount = 0;
        if (!productIds.isEmpty()) {
            reviewCount = productReviewMapper.selectCount(
                new LambdaQueryWrapper<ProductReview>().in(ProductReview::getProductId, productIds)
                    .apply("reply_content is null")
            );
        }

        long unreadMessageCount = sellerMessageMapper.selectCount(
            new LambdaQueryWrapper<SellerMessage>()
                .eq(SellerMessage::getSellerId, sellerId)
                .eq(SellerMessage::getIsRead, 0)
        );

        List<Order> weekOrders = allOrders.stream()
            .filter(o -> o.getCreatedAt() != null && o.getCreatedAt().isAfter(startOfWeek))
            .collect(Collectors.toList());

        BigDecimal weekSales = weekOrders.stream()
            .map(o -> o.getPayAmount() != null ? o.getPayAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal monthSales = allOrders.stream()
            .filter(o -> o.getCreatedAt() != null && o.getCreatedAt().isAfter(startOfMonth))
            .map(o -> o.getPayAmount() != null ? o.getPayAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> salesTrend = new HashMap<>();
        List<String> weekLabels = new ArrayList<>();
        List<Long> weekSalesData = new ArrayList<>();
        List<Long> weekOrdersData = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = now.toLocalDate().minusDays(i);
            weekLabels.add((date.getMonthValue()) + "/" + date.getDayOfMonth());

            final LocalDate finalDate = date;
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

            List<Order> dayOrders = allOrders.stream()
                .filter(o -> o.getCreatedAt() != null &&
                    !o.getCreatedAt().isBefore(dayStart) &&
                    o.getCreatedAt().isBefore(dayEnd))
                .collect(Collectors.toList());

            long daySalesAmount = dayOrders.stream()
                .map(o -> o.getPayAmount() != null ? o.getPayAmount() : BigDecimal.ZERO)
                .mapToLong(BigDecimal::longValue)
                .sum();

            weekSalesData.add(daySalesAmount);
            weekOrdersData.add((long) dayOrders.size());
        }
        salesTrend.put("labels", weekLabels);
        salesTrend.put("sales", weekSalesData);
        salesTrend.put("orders", weekOrdersData);

        Map<String, Object> monthTrend = new HashMap<>();
        List<String> monthLabels = new ArrayList<>();
        List<Long> monthSalesData = new ArrayList<>();
        List<Long> monthOrdersData = new ArrayList<>();

        int currentMonth = now.getMonthValue();
        for (int i = 0; i < currentMonth; i++) {
            LocalDate date = LocalDate.of(now.getYear(), i + 1, 1);
            monthLabels.add((i + 1) + "月");

            final LocalDate finalDate = date;
            final LocalDate nextMonth = date.plusMonths(1);

            List<Order> monthOrders = allOrders.stream()
                .filter(o -> o.getCreatedAt() != null &&
                    !o.getCreatedAt().isBefore(finalDate.atStartOfDay()) &&
                    o.getCreatedAt().isBefore(nextMonth.atStartOfDay()))
                .collect(Collectors.toList());

            long monthSalesAmount = monthOrders.stream()
                .map(o -> o.getPayAmount() != null ? o.getPayAmount() : BigDecimal.ZERO)
                .mapToLong(BigDecimal::longValue)
                .sum();

            monthSalesData.add(monthSalesAmount);
            monthOrdersData.add((long) monthOrders.size());
        }
        monthTrend.put("labels", monthLabels);
        monthTrend.put("sales", monthSalesData);
        monthTrend.put("orders", monthOrdersData);

        Map<String, Object> orderStatusDist = new HashMap<>();
        orderStatusDist.put("pending", pendingOrderCount + deliveredOrderCount);
        orderStatusDist.put("completed", completedOrderCount);
        orderStatusDist.put("cancelled", cancelledOrderCount);
        orderStatusDist.put("other", totalOrderCount - pendingOrderCount - deliveredOrderCount - completedOrderCount - cancelledOrderCount);

        Map<Long, Long> productSalesCount = new HashMap<>();
        if (!productIds.isEmpty()) {
            List<OrderItem> orderItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().in(OrderItem::getProductId, productIds)
            );
            for (OrderItem item : orderItems) {
                Order order = orderMapper.selectById(item.getOrderId());
                if (order != null && order.getOrderStatus() != null &&
                    (order.getOrderStatus().equals("CONFIRMED") ||
                     order.getOrderStatus().equals("DELIVERED") ||
                     order.getOrderStatus().equals("COMPLETED"))) {
                    productSalesCount.merge(item.getProductId(), (long) item.getQuantity(), Long::sum);
                }
            }
        }

        List<Product> topProducts = products.stream()
            .sorted((a, b) -> {
                long salesA = productSalesCount.getOrDefault(a.getId(), 0L);
                long salesB = productSalesCount.getOrDefault(b.getId(), 0L);
                return Long.compare(salesB, salesA);
            })
            .limit(10)
            .collect(Collectors.toList());

        List<Map<String, Object>> topProductList = new ArrayList<>();
        for (Product p : topProducts) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", p.getName());
            item.put("sales", productSalesCount.getOrDefault(p.getId(), 0L));
            item.put("image", p.getImage());
            topProductList.add(item);
        }

        Map<String, Object> categoryDist = new HashMap<>();
        Map<Long, Long> categorySales = new HashMap<>();
        for (Product p : products) {
            if (p.getCategoryId() != null) {
                long sales = productSalesCount.getOrDefault(p.getId(), 0L);
                categorySales.merge(p.getCategoryId(), sales, Long::sum);
            }
        }
        categoryDist.put("categories", categorySales.entrySet().stream()
            .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
            .limit(5)
            .map(e -> {
                Map<String, Object> cat = new HashMap<>();
                cat.put("id", e.getKey());
                cat.put("value", e.getValue());
                Category category = categoryMapper.selectById(e.getKey());
                if (category != null) {
                    cat.put("name", category.getName());
                } else {
                    cat.put("name", "类目 " + e.getKey());
                }
                return cat;
            })
            .collect(Collectors.toList()));

        Map<String, Object> priceDist = new HashMap<>();
        List<Map<String, Object>> priceRanges = new ArrayList<>();
        
        long price0_30 = 0;
        long price30_50 = 0;
        long price50_80 = 0;
        long price80_120 = 0;
        long price120_200 = 0;
        long price200_350 = 0;
        long price350_500 = 0;
        long price500_800 = 0;
        long price800_1200 = 0;
        long price1200_plus = 0;
        
        for (Order order : allOrders) {
            if (order.getPayAmount() != null) {
                double price = order.getPayAmount().doubleValue();
                if (price < 30) {
                    price0_30++;
                } else if (price < 50) {
                    price30_50++;
                } else if (price < 80) {
                    price50_80++;
                } else if (price < 120) {
                    price80_120++;
                } else if (price < 200) {
                    price120_200++;
                } else if (price < 350) {
                    price200_350++;
                } else if (price < 500) {
                    price350_500++;
                } else if (price < 800) {
                    price500_800++;
                } else if (price < 1200) {
                    price800_1200++;
                } else {
                    price1200_plus++;
                }
            }
        }
        
        priceRanges.add(Map.of("name", "0-30元", "value", price0_30));
        priceRanges.add(Map.of("name", "30-50元", "value", price30_50));
        priceRanges.add(Map.of("name", "50-80元", "value", price50_80));
        priceRanges.add(Map.of("name", "80-120元", "value", price80_120));
        priceRanges.add(Map.of("name", "120-200元", "value", price120_200));
        priceRanges.add(Map.of("name", "200-350元", "value", price200_350));
        priceRanges.add(Map.of("name", "350-500元", "value", price350_500));
        priceRanges.add(Map.of("name", "500-800元", "value", price500_800));
        priceRanges.add(Map.of("name", "800-1200元", "value", price800_1200));
        priceRanges.add(Map.of("name", "1200元以上", "value", price1200_plus));
        
        priceDist.put("ranges", priceRanges);

        stats.put("productCount", productCount);
        stats.put("soldCount", soldCount);
        stats.put("totalSales", totalSales);
        stats.put("totalOrders", totalOrderCount);
        stats.put("pendingOrders", pendingOrderCount);
        stats.put("completedOrders", completedOrderCount);
        stats.put("cancelledOrders", cancelledOrderCount);
        stats.put("todayOrders", todayOrderCount);
        stats.put("todaySales", todaySales);
        stats.put("weekSales", weekSales);
        stats.put("monthSales", monthSales);
        stats.put("lowStockCount", lowStockCount);
        stats.put("reviewCount", reviewCount);
        stats.put("unreadMessages", unreadMessageCount);
        stats.put("salesTrendWeek", salesTrend);
        stats.put("salesTrendMonth", monthTrend);
        stats.put("orderStatusDist", orderStatusDist);
        stats.put("topProducts", topProductList);
        stats.put("categoryDist", categoryDist);
        stats.put("priceDist", priceDist);

        return Result.success(stats);
    }

    @GetMapping("/reviews")
    public Result<Map<String, Object>> getReviews(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) Long productId) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        List<Long> productIds = productMapper.selectList(
            new LambdaQueryWrapper<Product>().eq(Product::getSellerId, sellerId)
        ).stream().map(Product::getId).collect(Collectors.toList());

        if (productIds.isEmpty()) {
            Map<String, Object> data = new HashMap<>();
            data.put("records", List.of());
            data.put("total", 0L);
            return Result.success(data);
        }

        Page<ProductReview> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<ProductReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ProductReview::getProductId, productIds);

        if (rating != null) {
            wrapper.eq(ProductReview::getRating, rating);
        }

        if (productId != null) {
            wrapper.eq(ProductReview::getProductId, productId);
        }

        wrapper.orderByDesc(ProductReview::getCreatedAt);
        Page<ProductReview> result = productReviewMapper.selectPage(pageInfo, wrapper);

        for (ProductReview review : result.getRecords()) {
            Product product = productMapper.selectById(review.getProductId());
            if (product != null) {
                review.setProductName(product.getName());
                review.setProductImage(product.getImage());
            }
            User user = userMapper.selectById(review.getUserId());
            if (user != null) {
                review.setUsername(user.getUsername());
                review.setAvatar(user.getAvatar());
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

    @PutMapping("/reviews/{id}/show")
    public Result<Void> toggleReviewShow(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        ProductReview review = productReviewMapper.selectById(id);
        if (review == null) {
            return Result.error(404, "评价不存在");
        }

        Product product = productMapper.selectById(review.getProductId());
        if (product == null || !product.getSellerId().equals(sellerId)) {
            return Result.error(403, "无权操作此评价");
        }

        Integer isShowInt = (Integer) params.get("isShow");
        review.setIsShow(isShowInt != null && isShowInt == 1 ? 1 : 0);
        productReviewMapper.updateById(review);
        return Result.success(null);
    }

    @GetMapping("/reviews/stats")
    public Result<Map<String, Object>> getReviewStats(HttpServletRequest request) {
        Long sellerId = (Long) request.getAttribute("sellerId");
        
        // 获取商家所有商品ID
        List<Product> productList = productMapper.selectList(
            new LambdaQueryWrapper<Product>().eq(Product::getSellerId, sellerId)
        );
        List<Long> productIds = productList.stream().map(Product::getId).collect(Collectors.toList());
        
        if (productIds.isEmpty()) {
            Map<String, Object> stats = new HashMap<>();
            stats.put("total", 0);
            stats.put("good", 0);
            stats.put("medium", 0);
            stats.put("bad", 0);
            stats.put("noReply", 0);
            return Result.success(stats);
        }
        
        // 总评价数
        long total = productReviewMapper.selectCount(
            new LambdaQueryWrapper<ProductReview>().in(ProductReview::getProductId, productIds)
        );
        
        // 好评 (4-5星)
        long good = productReviewMapper.selectCount(
            new LambdaQueryWrapper<ProductReview>()
                .in(ProductReview::getProductId, productIds)
                .ge(ProductReview::getRating, 4)
        );
        
        // 中评 (3星)
        long medium = productReviewMapper.selectCount(
            new LambdaQueryWrapper<ProductReview>()
                .in(ProductReview::getProductId, productIds)
                .eq(ProductReview::getRating, 3)
        );
        
        // 差评 (1-2星)
        long bad = productReviewMapper.selectCount(
            new LambdaQueryWrapper<ProductReview>()
                .in(ProductReview::getProductId, productIds)
                .le(ProductReview::getRating, 2)
        );
        
        // 待回复（reply_content 为空）
        long noReply = productReviewMapper.selectCount(
            new LambdaQueryWrapper<ProductReview>()
                .in(ProductReview::getProductId, productIds)
                .isNull(ProductReview::getReplyContent)
        );
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("good", good);
        stats.put("medium", medium);
        stats.put("bad", bad);
        stats.put("noReply", noReply);
        
        return Result.success(stats);
    }

    @GetMapping("/consultations")
    public Result<Map<String, Object>> getConsultations(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer isRead) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        // 获取所有用户消息
        LambdaQueryWrapper<SellerMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SellerMessage::getSellerId, sellerId);
        wrapper.eq(SellerMessage::getSenderType, "USER");
        if (isRead != null) {
            wrapper.eq(SellerMessage::getIsRead, isRead);
        }
        wrapper.orderByDesc(SellerMessage::getCreatedAt);
        List<SellerMessage> allMessages = sellerMessageMapper.selectList(wrapper);

        // 按用户分组，只保留每个用户的最新一条消息
        Map<Long, SellerMessage> latestMessagesByUser = new LinkedHashMap<>();
        for (SellerMessage msg : allMessages) {
            if (!latestMessagesByUser.containsKey(msg.getUserId())) {
                latestMessagesByUser.put(msg.getUserId(), msg);
            }
        }

        // 转换为列表并分页
        List<SellerMessage> records = new ArrayList<>(latestMessagesByUser.values());
        
        // 计算分页
        int total = records.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        if (start < total) {
            records = records.subList(start, end);
        } else {
            records = new ArrayList<>();
        }

        // 填充用户信息和订单数据
        for (SellerMessage msg : records) {
            User user = userMapper.selectById(msg.getUserId());
            if (user != null) {
                msg.setUsername(user.getUsername());
                msg.setNickname(user.getNickname());
                msg.setAvatar(user.getAvatar());
            } else {
                msg.setUsername("未知用户");
                msg.setNickname("未知用户");
            }
            
            // 优先使用 orderId 字段查询订单，如果没有则尝试从内容解析
            if (msg.getOrderId() != null) {
                Order order = orderMapper.selectById(msg.getOrderId());
                if (order != null) {
                    List<OrderItem> items = orderItemMapper.selectList(
                        new LambdaQueryWrapper<OrderItem>()
                            .eq(OrderItem::getOrderId, order.getId())
                    );
                    order.setOrderItems(items);
                    msg.setOrderData(order);
                }
            } else if (msg.getContent() != null && msg.getContent().contains("【订单咨询】")) {
                // 尝试从消息内容中解析订单号（支持中英文冒号）
                String content = msg.getContent();
                String orderNoStr = null;
                
                // 先尝试中文冒号
                int orderNoIndex = content.indexOf("订单号：");
                if (orderNoIndex != -1) {
                    orderNoStr = content.substring(orderNoIndex + "订单号：".length());
                } else {
                    // 再尝试英文冒号
                    orderNoIndex = content.indexOf("订单号: ");
                    if (orderNoIndex != -1) {
                        orderNoStr = content.substring(orderNoIndex + "订单号: ".length());
                    }
                }
                
                if (orderNoStr != null) {
                    // 找到后面的换行或结束
                    int endIndex = orderNoStr.indexOf("\n");
                    if (endIndex != -1) {
                        orderNoStr = orderNoStr.substring(0, endIndex);
                    }
                    orderNoStr = orderNoStr.trim();
                    // 根据订单号查询订单
                    LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
                    orderWrapper.eq(Order::getOrderNo, orderNoStr);
                    Order order = orderMapper.selectOne(orderWrapper);
                    if (order != null) {
                        List<OrderItem> items = orderItemMapper.selectList(
                            new LambdaQueryWrapper<OrderItem>()
                                .eq(OrderItem::getOrderId, order.getId())
                        );
                        order.setOrderItems(items);
                        msg.setOrderData(order);
                    }
                }
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total);
        data.put("pages", (total + size - 1) / size);
        data.put("current", page);
        data.put("size", size);

        return Result.success(data);
    }

    @GetMapping("/consultations/{id}")
    public Result<Map<String, Object>> getConsultationDetail(
            HttpServletRequest request,
            @PathVariable Long id) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        SellerMessage message = sellerMessageMapper.selectById(id);
        if (message == null) {
            return Result.error(404, "咨询不存在");
        }

        if (!message.getSellerId().equals(sellerId)) {
            return Result.error(403, "无权查看此咨询");
        }

        // 获取用户信息
        User user = userMapper.selectById(message.getUserId());
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);

        // 获取完整对话历史
        LambdaQueryWrapper<SellerMessage> historyWrapper = new LambdaQueryWrapper<>();
        historyWrapper.eq(SellerMessage::getSellerId, sellerId);
        historyWrapper.eq(SellerMessage::getUserId, message.getUserId());
        historyWrapper.orderByAsc(SellerMessage::getCreatedAt);
        List<SellerMessage> history = sellerMessageMapper.selectList(historyWrapper);
        
        // 为历史消息中的订单消息加载订单数据
        for (SellerMessage msg : history) {
            // 优先使用 orderId 字段查询订单，如果没有则尝试从内容解析
            if (msg.getOrderId() != null) {
                Order order = orderMapper.selectById(msg.getOrderId());
                if (order != null) {
                    List<OrderItem> items = orderItemMapper.selectList(
                        new LambdaQueryWrapper<OrderItem>()
                            .eq(OrderItem::getOrderId, order.getId())
                    );
                    order.setOrderItems(items);
                    msg.setOrderData(order);
                }
            } else if (msg.getContent() != null && msg.getContent().contains("【订单咨询】")) {
                // 尝试从消息内容中解析订单号（支持中英文冒号）
                String content = msg.getContent();
                String orderNoStr = null;
                
                // 先尝试中文冒号
                int orderNoIndex = content.indexOf("订单号：");
                if (orderNoIndex != -1) {
                    orderNoStr = content.substring(orderNoIndex + "订单号：".length());
                } else {
                    // 再尝试英文冒号
                    orderNoIndex = content.indexOf("订单号: ");
                    if (orderNoIndex != -1) {
                        orderNoStr = content.substring(orderNoIndex + "订单号: ".length());
                    }
                }
                
                if (orderNoStr != null) {
                    // 找到后面的换行或结束
                    int endIndex = orderNoStr.indexOf("\n");
                    if (endIndex != -1) {
                        orderNoStr = orderNoStr.substring(0, endIndex);
                    }
                    orderNoStr = orderNoStr.trim();
                    // 根据订单号查询订单
                    LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
                    orderWrapper.eq(Order::getOrderNo, orderNoStr);
                    Order order = orderMapper.selectOne(orderWrapper);
                    if (order != null) {
                        List<OrderItem> items = orderItemMapper.selectList(
                            new LambdaQueryWrapper<OrderItem>()
                                .eq(OrderItem::getOrderId, order.getId())
                        );
                        order.setOrderItems(items);
                        msg.setOrderData(order);
                    }
                }
            }
        }
        result.put("history", history);

        // 标记未读消息为已读
        if (message.getIsRead() == 0) {
            message.setIsRead(1);
            sellerMessageMapper.updateById(message);
        }

        return Result.success(result);
    }

    @PostMapping("/consultations/{id}/reply")
    public Result<Void> replyConsultation(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        SellerMessage originalMessage = sellerMessageMapper.selectById(id);
        if (originalMessage == null) {
            return Result.error(404, "咨询不存在");
        }

        if (!originalMessage.getSellerId().equals(sellerId)) {
            return Result.error(403, "无权回复此咨询");
        }

        SellerMessage reply = new SellerMessage();
        reply.setSellerId(sellerId);
        reply.setUserId(originalMessage.getUserId());
        reply.setSenderType("SELLER");
        reply.setContent(params.get("content"));
        reply.setIsRead(1);
        sellerMessageMapper.insert(reply);

        originalMessage.setIsRead(1);
        sellerMessageMapper.updateById(originalMessage);

        return Result.success(null);
    }

    @GetMapping("/consultations/unread-count")
    public Result<Map<String, Object>> getUnreadCount(HttpServletRequest request) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        long count = sellerMessageMapper.selectCount(
            new LambdaQueryWrapper<SellerMessage>()
                .eq(SellerMessage::getSellerId, sellerId)
                .eq(SellerMessage::getSenderType, "USER")
                .eq(SellerMessage::getIsRead, 0)
        );

        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }

    @DeleteMapping("/consultations/{id}")
    public Result<Void> deleteConsultation(
            HttpServletRequest request,
            @PathVariable Long id) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        SellerMessage message = sellerMessageMapper.selectById(id);
        if (message == null) {
            return Result.error(404, "消息不存在");
        }

        if (!message.getSellerId().equals(sellerId)) {
            return Result.error(403, "无权删除此消息");
        }

        sellerMessageMapper.deleteById(id);
        log.info("商家 {} 删除消息 id={}", sellerId, id);
        return Result.success(null);
    }

    @DeleteMapping("/consultations/batch-delete")
    public Result<Void> batchDeleteConsultations(
            HttpServletRequest request,
            @RequestBody Map<String, List<Long>> params) {
        Long sellerId = (Long) request.getAttribute("sellerId");
        List<Long> ids = params.get("ids");

        if (ids == null || ids.isEmpty()) {
            return Result.error(400, "请选择要删除的消息");
        }

        for (Long id : ids) {
            SellerMessage message = sellerMessageMapper.selectById(id);
            if (message == null) {
                continue;
            }
            if (!message.getSellerId().equals(sellerId)) {
                continue;
            }
            sellerMessageMapper.deleteById(id);
        }

        log.info("商家 {} 批量删除消息 ids={}", sellerId, ids);
        return Result.success(null);
    }

    @GetMapping("/dashboard/order-status")
    public Result<List<Map<String, Object>>> getOrderStatusDistribution(HttpServletRequest request) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        List<Product> products = productMapper.selectList(
            new LambdaQueryWrapper<Product>().eq(Product::getSellerId, sellerId)
        );
        List<Long> productIds = products.stream().map(Product::getId).collect(Collectors.toList());

        List<Order> allOrders = new ArrayList<>();
        if (!productIds.isEmpty()) {
            List<Long> orderIds = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().in(OrderItem::getProductId, productIds)
            ).stream().map(OrderItem::getOrderId).distinct().collect(Collectors.toList());

            if (!orderIds.isEmpty()) {
                allOrders = orderMapper.selectList(
                    new LambdaQueryWrapper<Order>().in(Order::getId, orderIds)
                );
            }
        }

        List<Map<String, Object>> statusData = new ArrayList<>();
        String[] statuses = {"PENDING", "CONFIRMED", "DELIVERED", "COMPLETED", "CANCELLED"};
        for (String status : statuses) {
            long count = allOrders.stream()
                .filter(o -> status.equals(o.getOrderStatus()))
                .count();

            Map<String, Object> statusItem = new HashMap<>();
            statusItem.put("status", status);
            statusItem.put("count", count);
            statusData.add(statusItem);
        }

        return Result.success(statusData);
    }

    @GetMapping("/orders/{id}")
    public Result<Order> getOrderDetail(HttpServletRequest request, @PathVariable Long id) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        List<Product> products = productMapper.selectList(
            new LambdaQueryWrapper<Product>().eq(Product::getSellerId, sellerId)
        );
        List<Long> productIds = products.stream().map(Product::getId).collect(Collectors.toList());

        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error(404, "订单不存在");
        }

        // 验证商家是否有权限查看此订单
        if (!productIds.isEmpty()) {
            List<Long> orderIds = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                    .in(OrderItem::getProductId, productIds)
                    .eq(OrderItem::getOrderId, id)
            ).stream().map(OrderItem::getOrderId).distinct().collect(Collectors.toList());

            if (orderIds.isEmpty()) {
                return Result.error(403, "无权查看此订单");
            }
        } else {
            return Result.error(403, "无权查看此订单");
        }

        List<OrderItem> items = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, id)
                .in(OrderItem::getProductId, productIds)
        );
        order.setOrderItems(items);

        List<Map<String, Object>> itemMaps = items.stream().map(item -> {
            Map<String, Object> map = new HashMap<>();
            map.put("productName", item.getProductName());
            map.put("productImage", item.getProductImage());
            map.put("price", item.getPrice());
            map.put("quantity", item.getQuantity());
            map.put("totalPrice", item.getTotalPrice());
            return map;
        }).toList();
        order.setItems(itemMaps);

        if (order.getUserId() != null) {
            User user = userMapper.selectById(order.getUserId());
            if (user != null) {
                order.setUsername(user.getUsername());
                order.setUserAvatar(user.getAvatar());
            }
        }

        return Result.success(order);
    }

    @GetMapping("/orders/user/{userId}")
    public Result<Map<String, Object>> getUserOrders(
            HttpServletRequest request,
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        List<Long> productIds = productMapper.selectList(
            new LambdaQueryWrapper<Product>().eq(Product::getSellerId, sellerId)
        ).stream().map(Product::getId).collect(Collectors.toList());

        if (productIds.isEmpty()) {
            Map<String, Object> data = new HashMap<>();
            data.put("records", List.of());
            data.put("total", 0L);
            return Result.success(data);
        }

        List<Long> orderIds = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().in(OrderItem::getProductId, productIds)
        ).stream().map(OrderItem::getOrderId).distinct().collect(Collectors.toList());

        if (orderIds.isEmpty()) {
            Map<String, Object> data = new HashMap<>();
            data.put("records", List.of());
            data.put("total", 0L);
            return Result.success(data);
        }

        Page<Order> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Order::getId, orderIds);
        wrapper.eq(Order::getUserId, userId);
        wrapper.orderByDesc(Order::getCreatedAt);
        Page<Order> result = orderMapper.selectPage(pageInfo, wrapper);

        for (Order order : result.getRecords()) {
            List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                    .eq(OrderItem::getOrderId, order.getId())
                    .in(OrderItem::getProductId, productIds)
            );
            order.setOrderItems(items);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("pages", result.getPages());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());

        return Result.success(data);
    }

    @PutMapping("/consultations/{id}/mark-read")
    public Result<Void> markConsultationRead(
            HttpServletRequest request,
            @PathVariable Long id) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        SellerMessage message = sellerMessageMapper.selectById(id);
        if (message == null) {
            return Result.error(404, "咨询不存在");
        }

        if (!message.getSellerId().equals(sellerId)) {
            return Result.error(403, "无权操作此咨询");
        }

        message.setIsRead(1);
        sellerMessageMapper.updateById(message);

        return Result.success(null);
    }

    @GetMapping("/after-sales")
    public Result<Map<String, Object>> getAfterSalesList(
            HttpServletRequest request,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        Page<AfterSales> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<AfterSales> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(AfterSales::getSellerId, sellerId);

        if (status != null && !status.isEmpty()) {
            wrapper.eq(AfterSales::getStatus, status);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(AfterSales::getAfterSalesNo, keyword)
                    .or().like(AfterSales::getReason, keyword));
        }
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(AfterSales::getCreatedAt, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(AfterSales::getCreatedAt, endDate + " 23:59:59");
        }
        wrapper.orderByDesc(AfterSales::getCreatedAt);

        Page<AfterSales> result = afterSalesMapper.selectPage(pageInfo, wrapper);

        for (AfterSales as : result.getRecords()) {
            if (as.getProductId() != null) {
                Product product = productMapper.selectById(as.getProductId());
                if (product != null) {
                    as.setProductName(product.getName());
                    as.setProductImage(product.getImage());
                }
                LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
                itemWrapper.eq(OrderItem::getOrderId, as.getOrderId())
                           .eq(OrderItem::getProductId, as.getProductId());
                OrderItem orderItem = orderItemMapper.selectOne(itemWrapper);
                if (orderItem != null) {
                    as.setQuantity(orderItem.getQuantity());
                    as.setOrderItemPrice(orderItem.getPrice());
                }
            }
            if (as.getOrderId() != null) {
                Order order = orderMapper.selectById(as.getOrderId());
                if (order != null) {
                    as.setOrderNo(order.getOrderNo());
                }
            }
            if (as.getUserId() != null) {
                User user = userMapper.selectById(as.getUserId());
                if (user != null) {
                    as.setUserNickname(user.getNickname());
                    as.setUserAvatar(user.getAvatar());
                }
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

    @GetMapping("/after-sales/counts")
    public Result<Map<String, Object>> getAfterSalesCounts(HttpServletRequest request) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        LambdaQueryWrapper<AfterSales> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AfterSales::getSellerId, sellerId);

        long total = afterSalesMapper.selectCount(wrapper);

        LambdaQueryWrapper<AfterSales> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(AfterSales::getSellerId, sellerId)
                      .eq(AfterSales::getStatus, "PENDING");
        long pending = afterSalesMapper.selectCount(pendingWrapper);

        LambdaQueryWrapper<AfterSales> completedWrapper = new LambdaQueryWrapper<>();
        completedWrapper.eq(AfterSales::getSellerId, sellerId)
                         .eq(AfterSales::getStatus, "COMPLETED");
        long completed = afterSalesMapper.selectCount(completedWrapper);

        LambdaQueryWrapper<AfterSales> rejectedWrapper = new LambdaQueryWrapper<>();
        rejectedWrapper.eq(AfterSales::getSellerId, sellerId)
                       .eq(AfterSales::getStatus, "REJECTED");
        long rejected = afterSalesMapper.selectCount(rejectedWrapper);

        Map<String, Object> counts = new HashMap<>();
        counts.put("total", total);
        counts.put("pending", pending);
        counts.put("completed", completed);
        counts.put("rejected", rejected);

        return Result.success(counts);
    }

    @PutMapping("/after-sales/{id}/handle")
    public Result<Void> handleAfterSales(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        Long sellerId = (Long) request.getAttribute("sellerId");

        AfterSales afterSales = afterSalesMapper.selectById(id);
        if (afterSales == null || !afterSales.getSellerId().equals(sellerId)) {
            return Result.error(403, "无权操作此售后单");
        }

        String status = (String) params.get("status");
        String handleRemark = (String) params.get("handleRemark");

        afterSales.setStatus(status);
        afterSales.setHandleRemark(handleRemark);
        afterSalesMapper.updateById(afterSales);

        return Result.success(null);
    }
}
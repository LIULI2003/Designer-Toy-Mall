package com.toymall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("products")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private String image;
    private String images;
    @TableField(exist = false)
    private String imageData;
    @TableField(exist = false)
    private String imagesData;
    private Long categoryId;
    private Boolean isHot;
    private Boolean isNew;
    private Boolean isRecommend;
    private Boolean status;
    private Integer salesCount = 0;
    private String brand;
    private Long sellerId;

    @TableField(exist = false)
    private String mainImage;

    @TableField(exist = false)
    private String sellerName;

    @TableField(exist = false)
    private String sellerAvatar;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}

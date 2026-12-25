package com.toymall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("product_reviews")
public class ProductReview {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productId;

    private Long orderId;

    private Long userId;

    private Long sellerId;

    private Integer rating;

    private String content;

    private String images;

    private Integer isShow;

    @TableField(exist = false)
    private String productName;

    @TableField(exist = false)
    private String productImage;

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private String avatar;

    @TableField(exist = false)
    private Boolean isOwner;

    private String replyContent;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
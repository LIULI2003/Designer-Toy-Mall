package com.toymall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("after_sales")
public class AfterSales {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String afterSalesNo;
    private Long orderId;
    private Long userId;
    private Long sellerId;
    private Long productId;
    private String type;
    private String status;
    private BigDecimal amount;
    private String reason;
    private String description;
    private String images;
    private String handleRemark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String productName;

    @TableField(exist = false)
    private String productImage;

    @TableField(exist = false)
    private String orderNo;

    @TableField(exist = false)
    private String userNickname;

    @TableField(exist = false)
    private String userAvatar;

    @TableField(exist = false)
    private Integer quantity;

    @TableField(exist = false)
    private BigDecimal orderItemPrice;
}

package com.toymall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@TableName("orders")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String orderNo;
    private Long userId;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private BigDecimal freightAmount;
    private BigDecimal couponAmount;
    private String payType;
    private String orderStatus;
    private String payStatus;
    private String consignee;
    private String consigneePhone;
    private String address;
    private String remark;
    private LocalDateTime payTime;
    private LocalDateTime deliveryTime;
    private LocalDateTime receiveTime;
    private String trackingNo;
    private String trackingCompany;
    private Long warehouseId;
    private String warehouseName;
    private String warehouseAddress;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private List<OrderItem> orderItems;

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private String userAvatar;

    @TableField(exist = false)
    private List<Map<String, Object>> items;
}

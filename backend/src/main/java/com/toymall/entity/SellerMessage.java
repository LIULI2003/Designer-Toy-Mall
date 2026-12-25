package com.toymall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("seller_messages")
public class SellerMessage {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sellerId;

    private Long userId;

    private String senderType;

    private String content;

    private Integer isRead;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private String nickname;

    @TableField(exist = false)
    private String avatar;

    private Long orderId;

    @TableField(exist = false)
    private Object orderData;
}
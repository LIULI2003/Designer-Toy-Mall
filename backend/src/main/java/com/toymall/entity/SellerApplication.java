package com.toymall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("seller_applications")
public class SellerApplication {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String username;
    private String phone;
    private String email;

    private String sellerName;
    private String brandName;
    private String logo;
    private String businessLicense;
    private String idCard;

    private String status;
    private String rejectReason;
    private String password;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String userAvatar;
}

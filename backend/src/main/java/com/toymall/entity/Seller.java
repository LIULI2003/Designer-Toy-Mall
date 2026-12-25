package com.toymall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sellers")
public class Seller {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String sellerName;

    private String brandName;

    private String contactPerson;

    private String contactPhone;

    private String contactEmail;

    private String description;

    private String logo;
    @TableField(exist = false)
    private String logoData;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}

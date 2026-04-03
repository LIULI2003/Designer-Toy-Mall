package com.toymall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("addresses")
public class Address {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    private String consignee;
    private String phone;
    private String address;
    private String province;
    private String city;
    private String district;
    private String township;
    private String zipCode;
    private Boolean isDefault;
}

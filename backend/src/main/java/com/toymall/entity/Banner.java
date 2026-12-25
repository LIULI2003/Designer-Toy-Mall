package com.toymall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("banners")
public class Banner {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;
    private String image;
    @TableField(exist = false)
    private String imageData;
    private String link;
    private Integer sortOrder;
    private Boolean status;
}

package com.toymall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.List;

@Data
@TableName("categories")
public class Category {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    private Long parentId;
    private String icon;
    private Integer sortOrder;
    private Boolean status;
    
    @TableField(exist = false)
    private List<Category> children;
}

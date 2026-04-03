package com.toymall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.toymall.entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}

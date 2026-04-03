package com.toymall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.toymall.entity.Cart;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CartMapper extends BaseMapper<Cart> {
}

package com.toymall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.toymall.entity.Seller;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SellerMapper extends BaseMapper<Seller> {
}
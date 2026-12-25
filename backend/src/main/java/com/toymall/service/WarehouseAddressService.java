package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.entity.WarehouseAddress;
import com.toymall.mapper.WarehouseAddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseAddressService extends ServiceImpl<WarehouseAddressMapper, WarehouseAddress> {
    
    public List<WarehouseAddress> getEnabledWarehouseList() {
        LambdaQueryWrapper<WarehouseAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WarehouseAddress::getStatus, 1);
        wrapper.orderByAsc(WarehouseAddress::getSortOrder);
        wrapper.orderByAsc(WarehouseAddress::getId);
        return baseMapper.selectList(wrapper);
    }
    
    public WarehouseAddress getWarehouseById(Long id) {
        return baseMapper.selectById(id);
    }
}

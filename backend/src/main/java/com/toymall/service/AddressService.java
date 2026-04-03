package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.common.BusinessException;
import com.toymall.entity.Address;
import com.toymall.mapper.AddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService extends ServiceImpl<AddressMapper, Address> {
    
    public List<Address> getAddressList(Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId);
        wrapper.orderByDesc(Address::getIsDefault);
        wrapper.orderByDesc(Address::getId);
        return baseMapper.selectList(wrapper);
    }
    
    public Address getDefaultAddress(Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId);
        wrapper.eq(Address::getIsDefault, true);
        return baseMapper.selectOne(wrapper);
    }
    
    @Transactional
    public Address addAddress(Long userId, Address address) {
        if (address.getIsDefault() != null && address.getIsDefault()) {
            clearDefaultAddress(userId);
        }
        
        address.setUserId(userId);
        baseMapper.insert(address);
        return address;
    }
    
    @Transactional
    public Address updateAddress(Long userId, Long id, Address address) {
        Address existing = baseMapper.selectById(id);
        if (existing == null || !existing.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        
        if (address.getIsDefault() != null && address.getIsDefault()) {
            clearDefaultAddress(userId);
        }
        
        if (address.getConsignee() != null) {
            existing.setConsignee(address.getConsignee());
        }
        if (address.getPhone() != null) {
            existing.setPhone(address.getPhone());
        }
        if (address.getAddress() != null) {
            existing.setAddress(address.getAddress());
        }
        if (address.getProvince() != null) {
            existing.setProvince(address.getProvince());
        }
        if (address.getCity() != null) {
            existing.setCity(address.getCity());
        }
        if (address.getDistrict() != null) {
            existing.setDistrict(address.getDistrict());
        }
        if (address.getZipCode() != null) {
            existing.setZipCode(address.getZipCode());
        }
        if (address.getIsDefault() != null) {
            existing.setIsDefault(address.getIsDefault());
        }
        
        baseMapper.updateById(existing);
        return existing;
    }
    
    @Transactional
    public void deleteAddress(Long userId, Long id) {
        Address address = baseMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        baseMapper.deleteById(id);
    }
    
    private void clearDefaultAddress(Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId);
        wrapper.eq(Address::getIsDefault, true);
        List<Address> defaultAddresses = baseMapper.selectList(wrapper);
        
        for (Address addr : defaultAddresses) {
            addr.setIsDefault(false);
            baseMapper.updateById(addr);
        }
    }
}

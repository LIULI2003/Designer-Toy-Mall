package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.entity.Banner;
import com.toymall.mapper.BannerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BannerService extends ServiceImpl<BannerMapper, Banner> {
    
    public List<Banner> getBannerList() {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Banner::getStatus, true);
        wrapper.orderByAsc(Banner::getSortOrder);
        return baseMapper.selectList(wrapper);
    }
    
    public Banner createBanner(Banner banner) {
        baseMapper.insert(banner);
        return banner;
    }
    
    public Banner updateBanner(Long id, Banner banner) {
        Banner existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new RuntimeException("Banner不存在");
        }
        
        if (banner.getTitle() != null) {
            existing.setTitle(banner.getTitle());
        }
        if (banner.getImage() != null) {
            existing.setImage(banner.getImage());
        }
        if (banner.getLink() != null) {
            existing.setLink(banner.getLink());
        }
        if (banner.getSortOrder() != null) {
            existing.setSortOrder(banner.getSortOrder());
        }
        if (banner.getStatus() != null) {
            existing.setStatus(banner.getStatus());
        }
        
        baseMapper.updateById(existing);
        return existing;
    }
    
    public void deleteBanner(Long id) {
        baseMapper.deleteById(id);
    }
}

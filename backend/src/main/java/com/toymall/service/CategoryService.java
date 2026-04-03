package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toymall.common.BusinessException;
import com.toymall.entity.Category;
import com.toymall.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService extends ServiceImpl<CategoryMapper, Category> {
    
    public List<Category> getCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, true);
        wrapper.orderByAsc(Category::getSortOrder);
        return baseMapper.selectList(wrapper);
    }
    
    public List<Category> getTreeCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, true);
        wrapper.orderByAsc(Category::getSortOrder);
        List<Category> allCategories = baseMapper.selectList(wrapper);
        
        Map<Long, List<Category>> parentMap = allCategories.stream()
            .filter(c -> c.getParentId() == null || c.getParentId() == 0)
            .collect(Collectors.groupingBy(c -> c.getParentId() != null ? c.getParentId() : 0L));
        
        List<Category> rootCategories = allCategories.stream()
            .filter(c -> c.getParentId() == null || c.getParentId() == 0)
            .collect(Collectors.toList());
        
        for (Category root : rootCategories) {
            List<Category> children = allCategories.stream()
                .filter(c -> c.getParentId() != null && c.getParentId().equals(root.getId()))
                .collect(Collectors.toList());
            root.setChildren(children);
        }
        
        return rootCategories;
    }
    
    public List<Category> getChildrenCategories(Long parentId) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, true);
        wrapper.eq(Category::getParentId, parentId);
        wrapper.orderByAsc(Category::getSortOrder);
        return baseMapper.selectList(wrapper);
    }
    
    public Category createCategory(Category category) {
        baseMapper.insert(category);
        return category;
    }
    
    public Category updateCategory(Long id, Category category) {
        Category existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("分类不存在");
        }
        
        if (category.getName() != null) {
            existing.setName(category.getName());
        }
        if (category.getParentId() != null) {
            existing.setParentId(category.getParentId());
        }
        if (category.getIcon() != null) {
            existing.setIcon(category.getIcon());
        }
        if (category.getSortOrder() != null) {
            existing.setSortOrder(category.getSortOrder());
        }
        if (category.getStatus() != null) {
            existing.setStatus(category.getStatus());
        }
        
        baseMapper.updateById(existing);
        return existing;
    }
    
    public void deleteCategory(Long id) {
        Category category = baseMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        long count = baseMapper.selectCount(
            new LambdaQueryWrapper<Category>().eq(Category::getParentId, id)
        );
        if (count > 0) {
            throw new BusinessException("该分类下有子分类，无法删除");
        }
        
        baseMapper.deleteById(id);
    }
}

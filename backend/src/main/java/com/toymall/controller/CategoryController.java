package com.toymall.controller;

import com.toymall.common.Result;
import com.toymall.entity.Category;
import com.toymall.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CategoryController {
    
    private final CategoryService categoryService;
    
    @GetMapping("/categories")
    public Result<List<Category>> getCategories() {
        List<Category> list = categoryService.getCategories();
        return Result.success(list);
    }
    
    @GetMapping("/categories/tree")
    public Result<List<Category>> getTreeCategories() {
        List<Category> list = categoryService.getTreeCategories();
        return Result.success(list);
    }
    
    @GetMapping("/categories/children/{parentId}")
    public Result<List<Category>> getChildrenCategories(@PathVariable Long parentId) {
        List<Category> list = categoryService.getChildrenCategories(parentId);
        return Result.success(list);
    }
}

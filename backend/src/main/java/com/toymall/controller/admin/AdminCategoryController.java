package com.toymall.controller.admin;

import com.toymall.common.Result;
import com.toymall.entity.Category;
import com.toymall.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {
    
    private final CategoryService categoryService;
    
    @GetMapping
    public Result<List<Category>> getCategoryList() {
        List<Category> list = categoryService.getCategories();
        return Result.success(list);
    }
    
    @GetMapping("/tree")
    public Result<List<Category>> getTreeCategories() {
        List<Category> list = categoryService.getTreeCategories();
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Category> getCategoryDetail(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        return Result.success(category);
    }
    
    @PostMapping
    public Result<Category> createCategory(@RequestBody Category category) {
        Category result = categoryService.createCategory(category);
        return Result.success(result);
    }
    
    @PutMapping("/{id}")
    public Result<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        Category result = categoryService.updateCategory(id, category);
        return Result.success(result);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }
}

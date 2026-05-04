package com.rainbowforest.productcatalogservice.service;

import com.rainbowforest.productcatalogservice.entity.Category;
import java.util.List;

public interface CategoryService {
    List<Category> getAllCategories();
    Category saveCategory(Category category);
    
    // Đã đồng bộ về kiểu Integer
    Category getCategoryById(Integer id); 
    void deleteCategory(Integer id);
}
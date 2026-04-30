package com.babyshop.service;

import com.babyshop.common.Result;
import com.babyshop.entity.ProductCategory;

import java.util.List;

public interface ProductCategoryService {
    
    List<ProductCategory> getAllCategories();
    
    List<ProductCategory> getTree();
    
    ProductCategory getDetail(Long id);
    
    Result<ProductCategory> addCategory(ProductCategory category);
    
    Result<ProductCategory> updateCategory(ProductCategory category);
    
    Result<?> deleteCategory(Long id);
}

package com.babyshop.service;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.Product;

import java.util.List;

public interface ProductService {
    
    PageResult<Product> getPage(Integer pageNum, Integer pageSize, Long categoryId, String keyword, Integer status);
    
    Product getDetail(Long id);
    
    List<Product> getByCategoryId(Long categoryId);
    
    List<Product> getHotProducts();
    
    List<Product> getNewProducts();
    
    Result<Product> addProduct(Product product);
    
    Result<Product> updateProduct(Product product);
    
    Result<?> deleteProduct(List<Long> ids);
    
    Result<?> updateStock(Long id, Integer stock);
}

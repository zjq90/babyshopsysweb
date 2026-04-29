package com.babyshop.service;

import com.babyshop.entity.Product;
import com.babyshop.entity.ProductSku;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    
    Optional<Product> findById(Long id);
    
    Optional<Product> findByProductCode(String productCode);
    
    Optional<Product> findByBarcode(String barcode);
    
    List<Product> findAll();
    
    List<Product> findByCategoryId(Long categoryId);
    
    List<Product> findByStatus(Integer status);
    
    List<Product> searchByKeyword(String keyword);
    
    Product save(Product product);
    
    void deleteById(Long id);
    
    boolean existsByProductCode(String productCode);
    
    Product createProduct(Product product);
    
    Product updateProduct(Long id, Product product);
    
    Object searchByBarcodeOrCode(String code);
    
    List<ProductSku> getSkusByProductId(Long productId);
}

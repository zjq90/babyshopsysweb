package com.babyshop.repository;

import com.babyshop.entity.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {
    
    List<ProductCategory> findByParentId(Long parentId);
    
    List<ProductCategory> findByStatus(Integer status);
    
    List<ProductCategory> findByParentIdAndStatus(Long parentId, Integer status);
}

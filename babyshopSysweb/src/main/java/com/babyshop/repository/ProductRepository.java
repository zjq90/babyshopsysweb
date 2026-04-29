package com.babyshop.repository;

import com.babyshop.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    Optional<Product> findByProductCode(String productCode);
    
    Optional<Product> findByBarcode(String barcode);
    
    List<Product> findByCategoryId(Long categoryId);
    
    List<Product> findByStatus(Integer status);
    
    @Query("SELECT p FROM Product p WHERE p.name LIKE %?1% OR p.productCode LIKE %?1% OR p.barcode LIKE %?1%")
    List<Product> searchByKeyword(String keyword);
    
    boolean existsByProductCode(String productCode);
}

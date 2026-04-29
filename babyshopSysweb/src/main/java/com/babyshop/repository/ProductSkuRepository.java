package com.babyshop.repository;

import com.babyshop.entity.ProductSku;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductSkuRepository extends JpaRepository<ProductSku, Long> {
    
    List<ProductSku> findByProductId(Long productId);
    
    Optional<ProductSku> findBySkuCode(String skuCode);
    
    Optional<ProductSku> findBySkuBarcode(String skuBarcode);
    
    List<ProductSku> findByStatus(Integer status);
    
    @Query("SELECT s FROM ProductSku s WHERE s.skuCode = ?1 OR s.skuBarcode = ?1")
    Optional<ProductSku> findBySkuCodeOrBarcode(String code);
    
    boolean existsBySkuCode(String skuCode);
}

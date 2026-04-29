package com.babyshop.repository;

import com.babyshop.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    List<OrderItem> findByOrderId(Long orderId);
    
    List<OrderItem> findByOrderNo(String orderNo);
    
    List<OrderItem> findByProductSkuId(Long skuId);
}

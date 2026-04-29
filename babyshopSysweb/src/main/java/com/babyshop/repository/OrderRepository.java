package com.babyshop.repository;

import com.babyshop.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    Optional<Order> findByOrderNo(String orderNo);
    
    List<Order> findByMemberId(Long memberId);
    
    List<Order> findByOrderStatus(Integer orderStatus);
    
    List<Order> findByIsSuspended(Integer isSuspended);
    
    @Query("SELECT o FROM Order o WHERE o.createTime BETWEEN ?1 AND ?2 ORDER BY o.createTime DESC")
    List<Order> findByCreateTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    @Query("SELECT o FROM Order o WHERE o.orderStatus = ?1 AND o.createTime BETWEEN ?2 AND ?3 ORDER BY o.createTime DESC")
    List<Order> findByStatusAndTimeRange(Integer status, LocalDateTime startTime, LocalDateTime endTime);
    
    @Query("SELECT o FROM Order o WHERE o.orderNo LIKE %?1% OR o.memberId IN (SELECT m.id FROM Member m WHERE m.name LIKE %?1% OR m.phone LIKE %?1%) ORDER BY o.createTime DESC")
    List<Order> searchByKeyword(String keyword);
    
    @Query("SELECT COALESCE(SUM(o.payAmount), 0) FROM Order o WHERE o.orderStatus = 2 AND o.createTime BETWEEN ?1 AND ?2")
    java.math.BigDecimal sumPayAmountByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderStatus = 2 AND o.createTime BETWEEN ?1 AND ?2")
    Long countCompletedOrdersByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
}

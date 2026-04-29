package com.babyshop.service;

import com.babyshop.entity.Order;
import com.babyshop.entity.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface OrderService {
    
    Optional<Order> findById(Long id);
    
    Optional<Order> findByOrderNo(String orderNo);
    
    List<Order> findAll();
    
    List<Order> findByMemberId(Long memberId);
    
    List<Order> findByOrderStatus(Integer orderStatus);
    
    List<Order> findByIsSuspended(Integer isSuspended);
    
    List<Order> findByCreateTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    List<Order> searchByKeyword(String keyword);
    
    Order save(Order order);
    
    void deleteById(Long id);
    
    String generateOrderNo();
    
    Order createOrder(Order order, List<OrderItem> items);
    
    Order updateOrder(Long id, Order order);
    
    Order suspendOrder(Long orderId, String reason);
    
    Order resumeOrder(Long orderId);
    
    Order cancelOrder(Long orderId);
    
    Order completeOrder(Long orderId);
    
    Order payOrder(Long orderId, Integer paymentMethod, Map<String, Object> paymentParams);
    
    BigDecimal calculateTotalAmount(List<OrderItem> items);
    
    Map<String, Object> getSalesStatistics(LocalDateTime startTime, LocalDateTime endTime);
    
    List<OrderItem> getOrderItemsByOrderId(Long orderId);
    
    OrderItem addOrderItem(OrderItem item);
    
    void removeOrderItem(Long itemId);
}

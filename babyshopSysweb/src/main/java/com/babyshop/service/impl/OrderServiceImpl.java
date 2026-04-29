package com.babyshop.service.impl;

import com.babyshop.entity.*;
import com.babyshop.repository.*;
import com.babyshop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private MemberRepository memberRepository;
    
    @Autowired
    private InventoryRepository inventoryRepository;
    
    @Autowired
    private ProductBatchRepository batchRepository;
    
    @Autowired
    private SystemConfigRepository configRepository;
    
    @Autowired
    private PaymentRecordRepository paymentRecordRepository;
    
    @Override
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }
    
    @Override
    public Optional<Order> findByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo);
    }
    
    @Override
    public List<Order> findAll() {
        return orderRepository.findAll();
    }
    
    @Override
    public List<Order> findByMemberId(Long memberId) {
        return orderRepository.findByMemberId(memberId);
    }
    
    @Override
    public List<Order> findByOrderStatus(Integer orderStatus) {
        return orderRepository.findByOrderStatus(orderStatus);
    }
    
    @Override
    public List<Order> findByIsSuspended(Integer isSuspended) {
        return orderRepository.findByIsSuspended(isSuspended);
    }
    
    @Override
    public List<Order> findByCreateTimeBetween(LocalDateTime startTime, LocalDateTime endTime) {
        return orderRepository.findByCreateTimeBetween(startTime, endTime);
    }
    
    @Override
    public List<Order> searchByKeyword(String keyword) {
        return orderRepository.searchByKeyword(keyword);
    }
    
    @Override
    public Order save(Order order) {
        return orderRepository.save(order);
    }
    
    @Override
    @Transactional
    public void deleteById(Long id) {
        orderRepository.deleteById(id);
    }
    
    @Override
    public String generateOrderNo() {
        String prefix = "SO";
        Optional<SystemConfig> configOpt = configRepository.findByConfigKey("system.order.prefix");
        if (configOpt.isPresent()) {
            prefix = configOpt.get().getConfigValue();
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String random = String.format("%04d", new Random().nextInt(10000));
        
        return prefix + timestamp + random;
    }
    
    @Override
    @Transactional
    public Order createOrder(Order order, List<OrderItem> items) {
        String orderNo = generateOrderNo();
        order.setOrderNo(orderNo);
        
        BigDecimal totalAmount = calculateTotalAmount(items);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setOrderStatus(0);
        order.setIsSuspended(0);
        
        Order savedOrder = orderRepository.save(order);
        
        for (OrderItem item : items) {
            item.setOrderId(savedOrder.getId());
            item.setOrderNo(orderNo);
            orderItemRepository.save(item);
        }
        
        return savedOrder;
    }
    
    @Override
    @Transactional
    public Order updateOrder(Long id, Order order) {
        Optional<Order> existingOrderOpt = orderRepository.findById(id);
        if (!existingOrderOpt.isPresent()) {
            throw new RuntimeException("订单不存在");
        }
        Order existingOrder = existingOrderOpt.get();
        
        if (order.getMemberId() != null) {
            existingOrder.setMemberId(order.getMemberId());
        }
        if (order.getDiscountAmount() != null) {
            existingOrder.setDiscountAmount(order.getDiscountAmount());
        }
        if (order.getRemark() != null) {
            existingOrder.setRemark(order.getRemark());
        }
        
        return orderRepository.save(existingOrder);
    }
    
    @Override
    @Transactional
    public Order suspendOrder(Long orderId, String reason) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (!orderOpt.isPresent()) {
            throw new RuntimeException("订单不存在");
        }
        Order order = orderOpt.get();
        
        order.setIsSuspended(1);
        order.setSuspendedReason(reason);
        order.setSuspendedTime(LocalDateTime.now());
        
        return orderRepository.save(order);
    }
    
    @Override
    @Transactional
    public Order resumeOrder(Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (!orderOpt.isPresent()) {
            throw new RuntimeException("订单不存在");
        }
        Order order = orderOpt.get();
        
        order.setIsSuspended(0);
        
        return orderRepository.save(order);
    }
    
    @Override
    @Transactional
    public Order cancelOrder(Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (!orderOpt.isPresent()) {
            throw new RuntimeException("订单不存在");
        }
        Order order = orderOpt.get();
        
        order.setOrderStatus(3);
        
        return orderRepository.save(order);
    }
    
    @Override
    @Transactional
    public Order completeOrder(Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (!orderOpt.isPresent()) {
            throw new RuntimeException("订单不存在");
        }
        Order order = orderOpt.get();
        
        order.setOrderStatus(2);
        
        return orderRepository.save(order);
    }
    
    @Override
    @Transactional
    public Order payOrder(Long orderId, Integer paymentMethod, Map<String, Object> paymentParams) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (!orderOpt.isPresent()) {
            throw new RuntimeException("订单不存在");
        }
        Order order = orderOpt.get();
        
        order.setPaymentMethod(paymentMethod);
        order.setOrderStatus(1);
        order.setPaymentTime(LocalDateTime.now());
        
        Order savedOrder = orderRepository.save(order);
        
        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setOrderId(orderId);
        paymentRecord.setOrderNo(order.getOrderNo());
        paymentRecord.setPaymentMethod(paymentMethod);
        paymentRecord.setPaymentAmount(order.getPayAmount());
        paymentRecord.setPaymentStatus(1);
        paymentRecord.setPaymentTime(LocalDateTime.now());
        
        if (paymentParams != null && paymentParams.containsKey("transactionId")) {
            paymentRecord.setTransactionId((String) paymentParams.get("transactionId"));
        }
        
        paymentRecordRepository.save(paymentRecord);
        
        deductInventory(orderId);
        
        if (order.getMemberId() != null) {
            addMemberPoints(order);
        }
        
        return savedOrder;
    }
    
    private void deductInventory(Long orderId) {
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        
        for (OrderItem item : items) {
            List<Inventory> inventories = inventoryRepository.findAvailableInventoryBySkuId(item.getProductSkuId());
            int remainingQty = item.getQuantity();
            
            for (Inventory inv : inventories) {
                if (remainingQty <= 0) break;
                
                int deductQty = Math.min(inv.getQuantity(), remainingQty);
                inventoryRepository.deductInventory(inv.getId(), deductQty);
                remainingQty -= deductQty;
            }
            
            if (remainingQty > 0) {
                throw new RuntimeException("库存不足：" + item.getProductName());
            }
        }
    }
    
    private void addMemberPoints(Order order) {
        Long memberId = order.getMemberId();
        if (memberId == null) return;
        
        int pointsEarned = order.getPayAmount().intValue();
        memberRepository.addPoints(memberId, pointsEarned);
    }
    
    @Override
    public BigDecimal calculateTotalAmount(List<OrderItem> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            total = total.add(item.getTotalPrice());
        }
        return total;
    }
    
    @Override
    public Map<String, Object> getSalesStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> stats = new HashMap<>();
        
        BigDecimal totalAmount = orderRepository.sumPayAmountByTimeRange(startTime, endTime);
        Long orderCount = orderRepository.countCompletedOrdersByTimeRange(startTime, endTime);
        
        stats.put("totalAmount", totalAmount != null ? totalAmount : BigDecimal.ZERO);
        stats.put("orderCount", orderCount != null ? orderCount : 0L);
        stats.put("avgOrderAmount", orderCount != null && orderCount > 0 
            ? totalAmount.divide(new BigDecimal(orderCount), 2, BigDecimal.ROUND_HALF_UP) 
            : BigDecimal.ZERO);
        
        return stats;
    }
    
    @Override
    public List<OrderItem> getOrderItemsByOrderId(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }
    
    @Override
    @Transactional
    public OrderItem addOrderItem(OrderItem item) {
        return orderItemRepository.save(item);
    }
    
    @Override
    @Transactional
    public void removeOrderItem(Long itemId) {
        orderItemRepository.deleteById(itemId);
    }
}

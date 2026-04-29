package com.babyshop.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "`order`")
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "order_no", nullable = false, unique = true)
    private String orderNo;
    
    @Column(name = "member_id")
    private Long memberId;
    
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;
    
    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount;
    
    @Column(name = "points_deduction", precision = 10, scale = 2)
    private BigDecimal pointsDeduction;
    
    @Column(name = "points_used")
    private Integer pointsUsed;
    
    @Column(name = "pay_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal payAmount;
    
    @Column(name = "order_status")
    private Integer orderStatus;
    
    @Column(name = "payment_method")
    private Integer paymentMethod;
    
    @Column(name = "payment_time")
    private LocalDateTime paymentTime;
    
    @Column(name = "is_suspended")
    private Integer isSuspended;
    
    @Column(name = "suspended_reason")
    private String suspendedReason;
    
    @Column(name = "suspended_time")
    private LocalDateTime suspendedTime;
    
    @Column(name = "operator_id")
    private Long operatorId;
    
    @Column(name = "cashier_name")
    private String cashierName;
    
    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;
    
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
    
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}

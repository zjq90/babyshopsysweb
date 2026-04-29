package com.babyshop.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "expiry_alert")
public class ExpiryAlert {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "batch_id", nullable = false)
    private Long batchId;
    
    @Column(name = "product_sku_id", nullable = false)
    private Long productSkuId;
    
    @Column(name = "alert_level")
    private Integer alertLevel;
    
    @Column(name = "days_remaining")
    private Integer daysRemaining;
    
    @Column(name = "alert_time")
    private LocalDateTime alertTime;
    
    @Column(name = "is_handled")
    private Integer isHandled;
    
    @Column(name = "handle_time")
    private LocalDateTime handleTime;
    
    @Column(name = "handle_note", columnDefinition = "TEXT")
    private String handleNote;
    
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
    
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}

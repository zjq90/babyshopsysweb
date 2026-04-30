package com.babyshop.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "expired_product")
public class ExpiredProduct {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "batch_id", nullable = false)
    private Long batchId;
    
    @Column(name = "product_sku_id", nullable = false)
    private Long productSkuId;
    
    @Column(name = "product_id", nullable = false)
    private Long productId;
    
    @Column(name = "product_name", length = 200)
    private String productName;
    
    @Column(name = "sku_spec", length = 200)
    private String skuSpec;
    
    @Column(name = "batch_no", length = 100)
    private String batchNo;
    
    @Column(name = "expiry_date")
    private LocalDate expiryDate;
    
    @Column(name = "expired_date")
    private LocalDate expiredDate;
    
    @Column(name = "supplier", length = 200)
    private String supplier;
    
    @Column(name = "quantity")
    private Integer quantity;
    
    @Column(name = "remaining_quantity")
    private Integer remainingQuantity;
    
    @Column(name = "processed_quantity")
    private Integer processedQuantity;
    
    @Column(name = "cost_price", precision = 10, scale = 2)
    private BigDecimal costPrice;
    
    @Column(name = "total_cost", precision = 10, scale = 2)
    private BigDecimal totalCost;
    
    @Column(name = "status")
    private Integer status;
    
    @Column(name = "is_processed")
    private Integer isProcessed;
    
    @Column(name = "inventory_id")
    private Long inventoryId;
    
    @Column(name = "warehouse_id")
    private Long warehouseId;
    
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;
    
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
    
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}
